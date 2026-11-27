import json
import re
from datetime import datetime
from decimal import Decimal, InvalidOperation
from pathlib import Path

from jsonschema import Draft202012Validator, FormatChecker

MAX_BYTES = 1_000_000
PATCHIT_VERSION = "patchit-judgeit/0"
CONTRACT = Path(__file__).resolve().parents[1] / "contracts/remediation-tasks.schema.json"
formats = FormatChecker()


@formats.checks("date-time", raises=ValueError)
def _utc_seconds(value):
    return not isinstance(value, str) or (
        re.fullmatch(r"[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}Z", value)
        and datetime.fromisoformat(value).utcoffset() is not None
    )


SCHEMA = json.loads(CONTRACT.read_text(encoding="utf-8"))
Draft202012Validator.check_schema(SCHEMA)
VALIDATOR = Draft202012Validator(SCHEMA, format_checker=formats)


class ContractError(ValueError):
    pass


def _unique_object(pairs):
    result = {}
    for name, value in pairs:
        if name in result:
            raise ContractError("DUPLICATE_JSON_KEY")
        result[name] = value
    return result


def _decode_number(token):
    if len(token) > 32:
        raise ContractError("INVALID_NUMBER")
    try:
        value = Decimal(token)
    except InvalidOperation:
        raise ContractError("INVALID_NUMBER") from None
    if abs(value.as_tuple().exponent) > 32:
        raise ContractError("INVALID_NUMBER")
    return value


def _reject_constant(_token):
    raise ContractError("NONFINITE_NUMBER")


def validate(raw):
    if not isinstance(raw, bytes) or not 0 < len(raw) <= MAX_BYTES:
        raise ContractError("INVALID_PAYLOAD_SIZE")
    try:
        batch = json.loads(
            raw.decode("utf-8"), object_pairs_hook=_unique_object,
            parse_float=_decode_number, parse_int=_decode_number,
            parse_constant=_reject_constant,
        )
    except (UnicodeDecodeError, json.JSONDecodeError, RecursionError) as error:
        raise ContractError("INVALID_JSON") from error

    if VALIDATOR.is_type(batch, "object") and batch.get("schemaVersion") != SCHEMA["properties"]["schemaVersion"]["const"]:
        raise ContractError("UNSUPPORTED_SCHEMA_VERSION")
    if not VALIDATOR.is_valid(batch):
        raise ContractError("INVALID_CONTRACT")

    rows_by_key = set()
    for row in batch["tasks"]:
        if row["cvssScore"] != row["cvssScore"].quantize(Decimal("0.1")):
            raise ContractError("INVALID_SCORE_PRECISION")
        key = (row["sourceFindingId"], row["assetRef"])
        if key in rows_by_key:
            raise ContractError("DUPLICATE_FINDING_ASSET")
        rows_by_key.add(key)
    return batch


def to_patchit_preview(raw):
    batch = validate(raw)
    batch.pop("generatedAt")
    batch["schemaVersion"] = PATCHIT_VERSION
    for row in batch["tasks"]:
        row["cvssScore"] = float(row["cvssScore"])
    result = json.dumps(batch, ensure_ascii=True, allow_nan=False, separators=(",", ":")).encode("utf-8")
    if len(result) > MAX_BYTES:
        raise ContractError("INVALID_PAYLOAD_SIZE")
    return result
