"""V075 synthetic V045 top-level block fixtures via the unchanged offline masker.
No provider, target, private data, or implicit wall-clock acquisition.
"""
import argparse
from datetime import datetime, timezone
import hashlib
import json
import re
import sys
import uuid
from normalize_saved_serp_advanced import normalize

ORIGIN = "https://example.com"
QUERY_PREFIX = "synthetic-v075-query-"
PRIVATE_URL = ORIGIN + "/fixture-shared"
PRIVATE_TITLE = "synthetic-v075-title"
PRIVATE_QUESTION = "synthetic-v075-question"
VARIANTS = ("standalone", "joint", "mixed", "corrected", "empty")


def native_fixture(variant, query_id, observed_at):
    if (variant not in VARIANTS or not re.fullmatch(r"[a-z0-9-]{1,48}", query_id)
            or not re.fullmatch(r"\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}Z", observed_at)):
        raise ValueError("Explicit bounded synthetic parameters required")
    observed = datetime.strptime(observed_at, "%Y-%m-%dT%H:%M:%SZ").replace(tzinfo=timezone.utc)
    stamp = observed.strftime("%Y-%m-%d %H:%M:%S +00:00")
    native_id = str(uuid.uuid5(uuid.NAMESPACE_URL, "synthetic-v075-" + variant + "-" + query_id))
    # Joint query identity must differ from the other explicit corpus members.
    query = QUERY_PREFIX + query_id
    def block(kind, group, absolute, **fields):
        return dict(type=kind, rank_group=group, rank_absolute=absolute, page=1, position="left", **fields)
    rows = []
    if variant == "joint":
        for rank in range(1, 11):
            address = PRIVATE_URL + "-" + str(rank) if rank <= 3 else (
                "https://fixture-" + query_id + "-" + str(rank) + ".example.com/fixture-item")
            rows.append(block("organic", rank, rank * 2, url=address, title=PRIVATE_TITLE))
    if variant in ("joint", "standalone"):
        count = 90 if variant == "joint" else 100
        for n in range(count):
            if variant == "standalone" and n % 17 == 0:
                rows.append(dict(type="results_container", items=[block("featured_snippet", 1, 1)]))
            absolute = n + 30
            group = n // 2 + 1
            if n % 2:
                rows.append(block("people_also_ask", group, absolute, items=[]))
            else:
                rows.append(block("featured_snippet", group, absolute))
    elif variant in ("mixed", "corrected"):
        rows.extend([
            block("organic", 1, 1, url=ORIGIN + "/fixture-organic", title=PRIVATE_TITLE),
            block("featured_snippet", 1, 2, url=ORIGIN + "/fixture-snippet"),
            dict(type="results_container", items=[block("featured_snippet", 2, 3)]),
            block("featured_snippet", 2, 4, url=ORIGIN + "/login"),
            block("people_also_ask", 1, 5, items=[dict(type="people_also_ask_element", title=PRIVATE_QUESTION,
                expanded_element=[dict(type="people_also_ask_expanded_element", url=ORIGIN + "/fixture-answer",
                                      description="synthetic-v075-answer")])]),
            dict(type="local_pack", items=[block("featured_snippet", 3, 6)]),
            block("people_also_ask", 2, 7, items=[]),
            block("ai_overview", 1, 8, asynchronous_ai_overview=False, items=[],
                  references=[dict(type="ai_overview_reference", url=ORIGIN + "/fixture-reference")]),
        ])
    else:
        rows.append(block("organic", 1, 1, url=ORIGIN + "/fixture-organic", title=PRIVATE_TITLE))
        # Listed flags and nested items do not establish retained top-level blocks.
        rows.append(dict(type="results_container", items=[block("featured_snippet", 1, 2),
                    block("people_also_ask", 1, 3, items=[])]))
    spell = {"type": "did_you_mean", "keyword": "synthetic-v075-alternate"} if variant == "corrected" else None
    result = dict(keyword=query, type="organic", location_code=2840, language_code="en",
                  se_domain="google.com", datetime=stamp, spell=spell,
                  item_types=["organic", "featured_snippet", "people_also_ask", "ai_overview", "local_pack"],
                  items_count=len(rows), items=rows)
    native = dict(version="0.1.20260101", status_code=20000, tasks_count=1, tasks_error=0, tasks=[dict(
        id=native_id, status_code=20000, result_count=1,
        path=["v3", "serp", "google", "organic", "task_get", "advanced", native_id],
        data=dict(api="serp", function="task_get", se="google", se_type="organic", device="desktop",
                  os="windows", keyword=query, tag="synthetic-v075-" + variant + "-" + query_id), result=[result])])
    return json.dumps(native, separators=(",", ":"), ensure_ascii=True).encode("ascii")


def normalized_fixture(variant, query_id, observed_at):
    raw = native_fixture(variant, query_id, observed_at)
    masked = normalize(raw, ORIGIN)
    parsed = json.loads(masked)
    assert parsed["nativeFileSha256"] == hashlib.sha256(raw).hexdigest()
    assert parsed["nativeFileBytes"] == len(raw) and parsed["observedAt"] == observed_at
    for term in (PRIVATE_TITLE, QUERY_PREFIX, PRIVATE_URL, PRIVATE_QUESTION, "google.com", "example.com",
                 "fixture-item", "synthetic-v075-answer", "synthetic-v075-alternate"):
        assert term.encode("ascii") not in masked
    return masked


def main():
    parser = argparse.ArgumentParser(description="Generate an offline synthetic V075 feature-block fixture")
    parser.add_argument("--variant", choices=VARIANTS, required=True)
    parser.add_argument("--query-id", required=True)
    parser.add_argument("--observed-at", required=True)
    options = parser.parse_args()
    sys.stdout.buffer.write(normalized_fixture(options.variant, options.query_id, options.observed_at))


if __name__ == "__main__":
    main()
