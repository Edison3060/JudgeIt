set -eu

root=$(CDPATH='' cd -- "$(dirname -- "$0")/.." && pwd)
resolve=$(CDPATH='' cd -- "${1:?pass a checkout of the pinned Resolve source}" && pwd)
build=$(mktemp -d)
trap 'rm -rf -- "$build"' EXIT HUP INT TERM
cd "$root"

PYTHONPATH="$root" python3 -c '
import sys
from pathlib import Path
from tools.remediation_contract import to_resolve_preview

sys.stdout.buffer.write(to_resolve_preview(Path(sys.argv[1]).read_bytes()))
' contracts/fixtures/session-23/rescore-legacy-synthetic.json > "$build/projected.json"

sources="$resolve/backend/src/main/java/io/muzoo/ssc/resolve"
stubs="$resolve/tests/isolation/session07/org/springframework"
javac -d "$build" \
    "$stubs/beans/factory/annotation/Value.java" \
    "$stubs/stereotype/Service.java" \
    "$stubs/transaction/annotation/Transactional.java" \
    "$sources/ingest/TaskParser.java" \
    "$sources/repository/ImportBatchRepository.java" \
    "$sources/service/TaskImportService.java" \
    "$resolve/tests/session07/ImportServiceSmoke.java" \
    tests/session23/ResolveHandoffSmoke.java
java -cp "$build" ResolveHandoffSmoke "$build/projected.json" contracts/fixtures/session-20/valid-finalized.json
