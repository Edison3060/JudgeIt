"""Fail-closed review gate for proposed schema-affecting JudgeIt decisions."""
import json
import re
from pathlib import Path

DECISION_VERSION = "judgeit.decisions.v1"
REQUIRED = frozenset({"findingLogCardinality", "customerNamespace", "cvssPolicy",
                      "slaCalendar", "reportPolicy", "evidencePrivacy"})
STATUS = frozenset({"APPROVED", "PROPOSED", "BLOCKED"})


class DecisionError(ValueError):
    pass


def validate(register):
    if not isinstance(register, dict) or register.get("schemaVersion") != DECISION_VERSION:
        raise DecisionError("INVALID_DECISION_VERSION")
    decisions = register.get("decisions")
    if not isinstance(decisions, list) or len(decisions) > 100:
        raise DecisionError("INVALID_DECISIONS")
    seen = set()
    for item in decisions:
        if not isinstance(item, dict):
            raise DecisionError("INVALID_DECISION")
        key, state, owner, version = (item.get(k) for k in ("key", "status", "owner", "version"))
        if not isinstance(key, str) or key not in REQUIRED or key in seen:
            raise DecisionError("DUPLICATE_OR_UNKNOWN_DECISION")
        seen.add(key)
        if not isinstance(state, str) or state not in STATUS or not isinstance(owner, str) or not re.fullmatch(r"[A-Za-z0-9._-]{1,80}", owner):
            raise DecisionError("INVALID_DECISION_METADATA")
        if type(version) is not int or version < 1:
            raise DecisionError("INVALID_DECISION_VERSION_NUMBER")
        if state == "APPROVED":
            if not isinstance(item.get("approvalRef"), str) or not re.fullmatch(r"[A-Za-z0-9:/._#-]{5,200}", item["approvalRef"]):
                raise DecisionError("APPROVAL_REF_REQUIRED")
            if not isinstance(item.get("choice"), str) or not item["choice"].strip():
                raise DecisionError("APPROVED_CHOICE_REQUIRED")
        elif item.get("approvalRef") is not None:
            raise DecisionError("UNAPPROVED_REF_FORBIDDEN")
    return frozenset(seen)


def require_approved(register, required=REQUIRED, approved_refs=None):
    found = validate(register)
    if not isinstance(required, (set, frozenset)) or not required <= REQUIRED:
        raise DecisionError("UNKNOWN_GATE_KEY")
    if not required <= found:
        raise DecisionError("MISSING_DECISION")
    selected = {item["key"]: item for item in register["decisions"] if item["key"] in required}
    if any(item["status"] != "APPROVED" for item in selected.values()):
        raise DecisionError("UNRESOLVED_DECISION")
    if not isinstance(approved_refs, dict) or any(
        approved_refs.get(key) != item["approvalRef"] for key, item in selected.items()
    ):
        raise DecisionError("UNVERIFIED_OWNER_APPROVAL")
    return True


def load(path):
    def pairs(items):
        result = {}
        for key, value in items:
            if key in result:
                raise DecisionError("DUPLICATE_JSON_KEY")
            result[key] = value
        return result
    raw = Path(path).read_bytes()
    if len(raw) > 100_000:
        raise DecisionError("INVALID_SIZE")
    try:
        obj = json.loads(raw.decode("utf-8"), object_pairs_hook=pairs)
    except (UnicodeDecodeError, json.JSONDecodeError):
        raise DecisionError("INVALID_JSON") from None
    validate(obj)
    return obj
