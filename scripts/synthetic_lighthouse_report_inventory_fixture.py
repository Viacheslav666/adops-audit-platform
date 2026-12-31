"""Synthetic owner LHR bytes, not an actual provider report. Used by the original V036 parser."""
import hashlib
import json
from datetime import datetime, timedelta, timezone

PRIVATE = "synthetic-v079-private-"
AUDIT_KINDS = ("JS_UNUSED", "CSS_UNUSED", "IMAGE_RESPONSIVE")
NATIVE_KEYS = ("unused-javascript", "unused-css-rules", "uses-responsive-images")
VARIANTS = {
    "zero": ("PSI_NATIVE_LHR_EXPORT", 1, ("MEASURED", "MISSING", "UNAVAILABLE")),
    "all": ("OPENSEO_NATIVE_EXPORT", 1, ("MEASURED", "MEASURED", "MEASURED")),
    "local": ("NATIVE_LOCAL", 1, ("MEASURED", "MEASURED", "MEASURED")),
    "stale": ("NATIVE_LOCAL", 31, ("MISSING", "UNAVAILABLE", "MISSING")),
    "unmeasured": ("PSI_NATIVE_LHR_EXPORT", 1, ("MISSING", "UNAVAILABLE", "MISSING")),
}


def utc(t):
    return t.astimezone(timezone.utc).isoformat(timespec="microseconds").replace("+00:00", "Z")


def make_raw(variant, now):
    origin, days, states = VARIANTS[variant]
    target = "https://example.com/" + PRIVATE + variant
    res = "https://cdn.example.com/" + PRIVATE + variant + ".js"
    audits = {}
    for key, state in zip(NATIVE_KEYS, states):
        if state == "MISSING":
            continue
        if state == "UNAVAILABLE":
            audits[key] = {"id": key, "scoreDisplayMode": "notApplicable", "score": None}
        else:
            items = [] if variant == "zero" else [{"url": res, "totalBytes": 1000, "wastedBytes": 250}]
            audits[key] = {"id": key, "scoreDisplayMode": "metricSavings", "score": 1 if not items else 0.5,
                           "details": {"type": "opportunity", "items": items}}
    report = {"lighthouseVersion": "12.8.2", "gatherMode": "navigation", "requestedUrl": target,
              "mainDocumentUrl": target, "finalDisplayedUrl": target, "fetchTime": utc((now.replace(microsecond=0) if variant == "zero" else now) - timedelta(days=days)),
              "runWarnings": [], "runtimeError": None,
              "configSettings": {"formFactor": "mobile", "screenEmulation": {"disabled": False, "mobile": True,
                                "width": 390, "height": 844, "deviceScaleFactor": 1.75}},
              "audits": audits, "categories": {"performance": {"score": 0.5}}}
    # Deliberately omit optional finalUrl for the positive zero case; no presence inference.
    if variant != "zero":
        report["finalUrl"] = target
    return json.dumps(report, separators=(",", ":")).encode(), origin


def verify_receipt(variant, raw, receipt):
    report = json.loads(raw)
    origin, _, states = VARIANTS[variant]
    assert receipt["sourceVersion"] == "12.8.2" and receipt["declaredOrigin"] == origin
    assert receipt["sourceTrust"] == "OWNER_UPLOADED_UNVERIFIED"
    assert receipt["pageUrlSha256"] == hashlib.sha256(report["requestedUrl"].encode()).hexdigest()
    assert receipt["rawFileSha256"] == hashlib.sha256(raw).hexdigest() and receipt["rawFileBytes"] == len(raw)
    assert utc(datetime.fromisoformat(receipt["observedAt"])) == report["fetchTime"]
    viewport = {"width": 390, "height": 844, "dprMilli": 1750}
    assert receipt["formFactor"] == "mobile" and receipt["configuredViewport"] == viewport
    assert receipt["populationCoverageKnown"] is False and receipt["authorizesMetricPass"] is False
    actual = receipt["audits"]
    assert [(a["auditKind"], a["state"]) for a in actual] == list(zip(AUDIT_KINDS, states))
    for a in actual:
        if a["state"] == "MEASURED":
            count = 0 if variant == "zero" else 1
            assert a["reportedItemCount"] == a["retainedItemCount"] == len(a["items"]) == count
        else:
            assert a["reportedItemCount"] is None and a["retainedItemCount"] is None and not a["items"]
    return {"declaredOrigin": origin, "lighthouseVersion": "12.8.2", "observedAt": report["fetchTime"],
            "formFactor": "mobile", "configuredViewport": viewport,
            "auditStates": [{"auditKind": k, "state": s} for k, s in zip(AUDIT_KINDS, states)]}
