"""Synthetic V071 fixtures, rendered through the unchanged V045 offline normalizer.

No provider, file from the owner, credential or network access. The only CLI
output is canonical masked bytes generated from the deliberately synthetic native
report. Keep this helper separate from production source/evidence.
"""
import argparse
import hashlib
import json
import sys
import uuid
from pathlib import Path
from normalize_saved_serp_advanced import normalize

VARIANTS = ("alpha", "beta", "gamma", "duplicate-query", "adjacent-day", "context",
            "duplicate-rank", "unsafe", "correction", "unavailable", "rank-order")
ORIGIN = "https://example.com"
QUERY_PREFIX = "synthetic-v071-private-query-"
PRIVATE_URL = ORIGIN + "/synthetic-v071-private-url"
PRIVATE_TITLE = "synthetic-v071-private-title"
def native_fixture(variant):
    if variant not in VARIANTS:
        raise ValueError("Synthetic variant required")
    native_id = str(uuid.uuid5(uuid.NAMESPACE_URL, "synthetic-v071-"+variant))
    query = QUERY_PREFIX + ("alpha" if variant == "duplicate-query" else variant)
    stamp = "2001-01-03 00:00:00 +00:00" if variant == "adjacent-day" else (
        "2001-01-02 00:00:00 +00:00" if variant in ("alpha","duplicate-query") else "2001-01-02 23:59:59 +00:00")
    ranks = list(range(1,11))
    if variant == "gamma":
        ranks.remove(7)
    if variant == "duplicate-rank":
        ranks[-1] = 9
    if variant == "rank-order":
        ranks[1],ranks[2] = ranks[2],ranks[1]
    items = [{"type":"images","title":PRIVATE_TITLE}]
    for index, rank in enumerate(ranks):
        # Original ordinal differs from rankGroup; absolute rank is not group.
        # Both first two ranks deliberately retain the same URL hash.
        address = PRIVATE_URL + ("-duplicate" if rank in (1,2) else "-" + str(rank))
        if variant == "unsafe" and rank == 8:
            address = ORIGIN + "/synthetic-v071?restricted=fixture"
        items.append({"type":"organic","rank_group":rank,"rank_absolute":index+2,
                      "page":1,"position":"left","url":address,"title":PRIVATE_TITLE})
    items.append({"type":"organic","rank_group":11,"rank_absolute":len(items)+1,
                  "page":1,"position":"left","url":PRIVATE_URL+"-outside"})
    items.append({"type":"people_also_ask","rank_group":1,"rank_absolute":len(items)+1,
                  "page":1,"position":"left","items":[{"type":"people_also_ask_element",
                  "title":PRIVATE_TITLE,"expanded_element":None}]})
    if variant == "unavailable":
        items = None
    result = {"type":"organic","keyword":query,"location_code":2841 if variant == "context" else 2840,
              "language_code":"en","se_domain":"google.com","datetime":stamp,
              "spell":{"type":"did_you_mean","keyword":QUERY_PREFIX+"corrected"} if variant == "correction" else None,
              "items_count":0 if items is None else len(items),"item_types":["organic","images","people_also_ask"],"items":items}
    native = {"version":"0.1.20240101","status_code":20000,"tasks_count":1,"tasks_error":0,"tasks":[{
        "id":native_id,"status_code":20000,"result_count":1,
        "path":["v3","serp","google","organic","task_get","advanced",native_id],
        "data":{"api":"serp","function":"task_get","se":"google","se_type":"organic","device":"desktop","os":"windows","keyword":query},
        "result":[result]}]}
    return json.dumps(native,separators=(",",":"),ensure_ascii=True).encode("ascii")

def normalized_fixture(variant):
    raw = native_fixture(variant)
    normalized = normalize(raw, ORIGIN)
    assert json.loads(normalized)["nativeFileSha256"] == hashlib.sha256(raw).hexdigest()
    for term in (PRIVATE_TITLE, QUERY_PREFIX, PRIVATE_URL, "google.com", "synthetic-v071?"):
        assert term.encode("ascii") not in normalized
    return normalized

def main():
    parser = argparse.ArgumentParser(description="Generate an offline synthetic fixture through V045")
    parser.add_argument("--variant",choices=VARIANTS,required=True)
    parser.add_argument("--output",default="-")
    opts = parser.parse_args()
    masked = normalized_fixture(opts.variant)
    if opts.output == "-":
        sys.stdout.buffer.write(masked)
    else:
        with Path(opts.output).open("xb") as file:
            file.write(masked)

if __name__ == "__main__":
    main()
