#!/usr/bin/env sh
set -eu
ROOT="$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)"
cd "$ROOT"
python3 -m unittest discover -s tests -v
python3 - <<'PY'
import json
from pathlib import Path
from jsonschema import Draft202012Validator, FormatChecker
root = Path.cwd()
checks = (("research-legacy-v0.schema.json", "research-empty.json"),
          ("research-legacy-v0.schema.json", "research-multilog.json"),
          ("decision-register-v1.schema.json", "decisions-proposed.json"))
for schema_file in {entry[0] for entry in checks}:
    schema = json.loads((root / "contracts" / schema_file).read_text())
    Draft202012Validator.check_schema(schema)
for schema_file, fixture_file in checks:
    schema = json.loads((root / "contracts" / schema_file).read_text())
    fixture = json.loads((root / "fixtures" / fixture_file).read_text())
    Draft202012Validator(schema, format_checker=FormatChecker()).validate(fixture)
    print("PASS synthetic schema fixture", fixture_file)
print("PASS 2 schema definitions and 3 synthetic fixtures")
PY
