"""V072 synthetic native SERP overlap fixtures through the original V045 adapter.

No credentials, provider requests, owner data or domain access. Explicit canonical
UTC observation instant supplied by the caller; never silently refresh old V071
fixtures. Dense variants preserve the original ninety AI-block workload.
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
QUERY_PREFIX = "synthetic-v072-query-"
PRIVATE_URL = ORIGIN + "/fixture-shared"
PRIVATE_TITLE = "synthetic-v072-title"
VARIANTS = ("overlap10", "overlap3", "overlap2", "missing", "correction",
            "duplicate-rank", "unsafe", "rank-order", "backward-absolute", "not-retained")


def native_fixture(variant, query_id, density, observed_at):
    if (variant not in VARIANTS or not re.fullmatch(r"[a-z0-9-]{1,48}", query_id)
            or not isinstance(density, int) or not 0 <= density <= 20
            or not re.fullmatch(r"\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}Z", observed_at)):
        raise ValueError("Explicit bounded synthetic parameters required")
    # Validate canonical UTC whole seconds instead of accepting arbitrary native timestamp text.
    observed = datetime.strptime(observed_at, "%Y-%m-%dT%H:%M:%SZ").replace(tzinfo=timezone.utc)
    stamp = observed.strftime("%Y-%m-%d %H:%M:%S +00:00")
    native_id = str(uuid.uuid5(uuid.NAMESPACE_URL, "synthetic-v072-" + variant + "-" + query_id))
    query = QUERY_PREFIX + query_id
    def block(kind, group, absolute, **fields):
        return dict(type=kind, rank_group=group, rank_absolute=absolute, page=1, position="left", **fields)
    ranks = list(range(1, 11))
    if variant == "missing":
        ranks.remove(6)
    if variant == "duplicate-rank":
        ranks[5] = 5
    if variant == "rank-order":
        ranks[4], ranks[5] = ranks[5], ranks[4]
    common_distinct = 2 if variant == "overlap2" else 3 if variant == "overlap3" else 10
    items = []
    for index, rank in enumerate(ranks, 1):
        # Nonorganic container provides a deliberate gap in original ordinals.
        address = PRIVATE_URL + "-" + str((index - 1) % common_distinct + 1)
        if variant == "unsafe" and index == 5:
            address = ORIGIN + "/fixture?restricted=synthetic"
        absolute = 1 if variant == "backward-absolute" and index == 5 else index * 2
        if not density and index == 4:
            items.append(dict(type="results_container", items=[
                block("organic", 1, 1, url=ORIGIN + "/nested-fixture")]))
        items.append(block("organic", rank, absolute, url=address, title=PRIVATE_TITLE))
    if density:
        ref = dict(type="ai_overview_reference", url=ORIGIN + "/fixture-reference")
        for index in range(90):
            items.append(block("ai_overview", index + 1, index + 30,
                asynchronous_ai_overview=False, items=[dict(type="ai_overview_element",
                text="synthetic-v072-text", references=[ref] * density)], references=[]))
    else:
        items.extend([block("organic", 11, 23, url=ORIGIN + "/fixture-rank11"),
                      block("featured_snippet", 1, 24, url=ORIGIN + "/fixture-snippet")])
    if variant == "not-retained":
        items = None
    spell = dict(type="did_you_mean", keyword="synthetic-v072-correction") if variant == "correction" else None
    result = dict(keyword=query, type="organic", location_code=2840, language_code="en",
        se_domain="google.com", datetime=stamp, spell=spell,
        item_types=["organic", "featured_snippet", "ai_overview"], items_count=len(items or []), items=items)
    native = dict(version="0.1.20260101", status_code=20000, tasks_count=1, tasks_error=0, tasks=[dict(
        id=native_id, status_code=20000, result_count=1,
        path=["v3","serp","google","organic","task_get","advanced",native_id],
        data=dict(api="serp",function="task_get",se="google",se_type="organic",device="desktop",
            os="windows",keyword=query,tag="synthetic-v072-"+variant+"-"+query_id), result=[result])])
    return json.dumps(native, separators=(",", ":"), ensure_ascii=True).encode("ascii")


def normalized_fixture(variant, query_id, density, observed_at):
    raw = native_fixture(variant, query_id, density, observed_at)
    masked = normalize(raw, ORIGIN)
    parsed = json.loads(masked)
    assert parsed["nativeFileSha256"] == hashlib.sha256(raw).hexdigest()
    assert parsed["nativeFileBytes"] == len(raw) and parsed["observedAt"] == observed_at
    for term in (PRIVATE_TITLE, QUERY_PREFIX, PRIVATE_URL, "google.com", "synthetic-v072-text"):
        assert term.encode("ascii") not in masked
    return masked


def main():
    parser = argparse.ArgumentParser(description="Generate an offline synthetic V072 overlap fixture")
    parser.add_argument("--variant", choices=VARIANTS, required=True)
    parser.add_argument("--query-id", required=True)
    parser.add_argument("--density", type=int, required=True)
    parser.add_argument("--observed-at", required=True)
    options = parser.parse_args()
    sys.stdout.buffer.write(normalized_fixture(options.variant, options.query_id,
        options.density, options.observed_at))


if __name__ == "__main__":
    main()
