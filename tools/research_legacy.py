"""Provisional local-only parser for Research's existing unversioned JSON export."""
import argparse
import hashlib
import json
import re
import sys
import uuid
from dataclasses import dataclass
from datetime import datetime
from pathlib import Path

MAX_BYTES = 2_000_000
MAX_LOGS = 1_000
MAX_ATTACHMENTS = 100
VERSION = "rescore.research.legacy.v0"
ISSUER = re.compile(r"[A-Za-z0-9][A-Za-z0-9._:-]{0,79}\Z")
SAFE_FILENAME = re.compile(r"[^/\\\x00-\x1f]+\Z")


class ContractError(ValueError):
    pass


def _pairs(pairs):
    out = {}
    for key, value in pairs:
        if key in out:
            raise ContractError("DUPLICATE_JSON_KEY")
        out[key] = value
    return out


def _reject_constant(_):
    raise ContractError("INVALID_JSON_CONSTANT")


def _uuid(value, label):
    if not isinstance(value, str):
        raise ContractError("INVALID_" + label)
    try:
        return str(uuid.UUID(value)) if str(uuid.UUID(value)) == value.lower() else _bad(label)
    except (ValueError, AttributeError):
        raise ContractError("INVALID_" + label) from None


def _bad(label):
    raise ContractError("INVALID_" + label)


def _timestamp(value):
    if not isinstance(value, str) or not value:
        raise ContractError("INVALID_TIMESTAMP")
    try:
        parsed = datetime.fromisoformat(value.replace("Z", "+00:00"))
        if parsed.tzinfo is None or parsed.utcoffset() is None:
            raise ValueError("timezone required")
    except ValueError:
        raise ContractError("INVALID_TIMESTAMP") from None


def _nullable_string(value, label):
    if value is not None and not isinstance(value, str):
        raise ContractError("INVALID_" + label)


@dataclass(frozen=True)
class ImportContext:
    organization_id: str
    client_id: str
    engagement_id: str
    issuer_namespace: str

    def validate(self):
        for label, value in (("ORGANIZATION", self.organization_id),
                             ("CLIENT", self.client_id), ("ENGAGEMENT", self.engagement_id)):
            _uuid(value, label)
        if not isinstance(self.issuer_namespace, str) or not ISSUER.fullmatch(self.issuer_namespace):
            raise ContractError("INVALID_ISSUER_NAMESPACE")


@dataclass(frozen=True)
class StagedEvidence:
    source_log_id: str
    review_state: str
    raw_log_json: bytes
    log_sha256: str
    attachment_filenames: tuple[str, ...]


@dataclass(frozen=True)
class StagedImport:
    local_schema_version: str
    context: ImportContext
    source_engagement_id: int
    source_sha256: str
    selected_log_count: int
    producer_total_log_count: int
    omitted_log_count: int
    evidence: tuple[StagedEvidence, ...]

    @property
    def missing_attachment_bytes(self):
        return any(log.attachment_filenames for log in self.evidence)


def stage(raw: bytes, context: ImportContext) -> StagedImport:
    context.validate()
    if not isinstance(raw, bytes) or not raw or len(raw) > MAX_BYTES:
        raise ContractError("INVALID_SIZE")
    try:
        data = json.loads(raw.decode("utf-8"), object_pairs_hook=_pairs, parse_constant=_reject_constant)
    except (UnicodeDecodeError, json.JSONDecodeError, RecursionError):
        raise ContractError("INVALID_JSON") from None
    if not isinstance(data, dict):
        raise ContractError("INVALID_ENVELOPE")
    if "schemaVersion" in data:
        raise ContractError("UNSUPPORTED_PRODUCER_VERSION")
    eid, total, logs = data.get("engagementId"), data.get("totalLogCount"), data.get("logs")
    if type(eid) is not int or eid < 1:
        raise ContractError("INVALID_SOURCE_ENGAGEMENT")
    if type(total) is not int or total < 0:
        raise ContractError("INVALID_TOTAL_COUNT")
    if not isinstance(logs, list) or len(logs) > MAX_LOGS or total < len(logs):
        raise ContractError("INVALID_LOG_COUNT")
    if not isinstance(data.get("engagementName"), str) or not data["engagementName"].strip():
        raise ContractError("INVALID_ENGAGEMENT_NAME")
    _timestamp(data.get("exportedAt"))
    for name in ("description", "startDate", "dueDate", "leaderName", "allowedHours",
                 "allowedTechniques", "forbiddenTechniques", "emergencyContacts", "outOfScope"):
        _nullable_string(data.get(name), name.upper())
    for name in ("members", "inScopeTargets"):
        if name in data and not isinstance(data[name], list):
            raise ContractError("INVALID_" + name.upper())
    staged = []
    seen = set()
    for log in logs:
        if not isinstance(log, dict):
            raise ContractError("INVALID_LOG")
        source_id = _uuid(log.get("id"), "LOG_ID")
        if source_id in seen:
            raise ContractError("DUPLICATE_LOG_ID")
        seen.add(source_id)
        state = log.get("reviewState")
        if state not in ("APPROVED", "EXPORTED"):
            raise ContractError("LOG_NOT_EXPORTABLE")
        _timestamp(log.get("createdAt"))
        for name in ("authorName", "activityType", "title", "description", "result",
                     "target", "toolUsed", "outcome", "codeBlock", "codeLanguage"):
            _nullable_string(log.get(name), name.upper())
        for name in ("tags", "attachmentFilenames"):
            items = log.get(name)
            if not isinstance(items, list) or len(items) > (MAX_ATTACHMENTS if name == "attachmentFilenames" else 100):
                raise ContractError("INVALID_" + name.upper())
            if not all(isinstance(item, str) for item in items):
                raise ContractError("INVALID_" + name.upper())
        for name in log["attachmentFilenames"]:
            if not name or name in (".", "..") or len(name) > 255 or not SAFE_FILENAME.fullmatch(name):
                raise ContractError("UNSAFE_ATTACHMENT_NAME")
        if any(k in log for k in ("attachmentBytes", "attachmentHashes", "contentHash", "evidenceManifest")):
            raise ContractError("UNSUPPORTED_ATTACHMENT_CLAIM")
        snapshot = json.dumps(log, ensure_ascii=False, sort_keys=True, separators=(",", ":"), allow_nan=False).encode("utf-8")
        staged.append(StagedEvidence(source_id, state, snapshot, hashlib.sha256(snapshot).hexdigest(),
                                     tuple(log["attachmentFilenames"])))
    return StagedImport(VERSION, context, eid, hashlib.sha256(raw).hexdigest(),
                        len(staged), total, total - len(staged), tuple(staged))


def main(argv=None):
    parser = argparse.ArgumentParser(description="Validate a synthetic Research export locally")
    parser.add_argument("file", type=Path)
    parser.add_argument("--organization-id", required=True)
    parser.add_argument("--client-id", required=True)
    parser.add_argument("--engagement-id", required=True)
    parser.add_argument("--issuer", required=True)
    args = parser.parse_args(argv)
    try:
        raw = args.file.read_bytes()
        result = stage(raw, ImportContext(args.organization_id, args.client_id,
                                          args.engagement_id, args.issuer))
    except (ContractError, OSError) as exc:
        print("REJECTED " + (str(exc) if isinstance(exc, ContractError) else "FILE_UNAVAILABLE"), file=sys.stderr)
        return 2
    print(json.dumps({"localSchemaVersion": result.local_schema_version,
                      "selectedLogCount": result.selected_log_count,
                      "producerTotalLogCount": result.producer_total_log_count,
                      "omittedLogCount": result.omitted_log_count,
                      "missingAttachmentBytes": result.missing_attachment_bytes,
                      "sourceSha256": result.source_sha256}, sort_keys=True))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
