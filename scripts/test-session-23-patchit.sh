set -eu

root=$(CDPATH='' cd -- "$(dirname -- "$0")/.." && pwd)
patchit=$(CDPATH='' cd -- "${1:?pass a checkout of the pinned PatchIt source}" && pwd)
build=$(mktemp -d)
trap 'rm -rf -- "$build"' EXIT HUP INT TERM
cd "$root"

PYTHONPATH="$root" python3 -c '
import sys
from pathlib import Path
from tools.remediation_contract import to_patchit_preview

sys.stdout.buffer.write(to_patchit_preview(Path(sys.argv[1]).read_bytes()))
' contracts/fixtures/session-23/judgeit-legacy-synthetic.json > "$build/projected.json"

sources="$patchit/backend/src/main/java/io/muzoo/ssc/patchit"
stubs="$patchit/tests/isolation/session07/org/springframework"
javac -d "$build" \
    "$stubs/beans/factory/annotation/Value.java" \
    "$stubs/stereotype/Service.java" \
    "$stubs/transaction/annotation/Transactional.java" \
    "$sources/ingest/TaskParser.java" \
    "$sources/repository/ImportBatchRepository.java" \
    "$sources/service/TaskImportService.java" \
    "$patchit/tests/session07/ImportServiceSmoke.java" \
    tests/session23/PatchItHandoffSmoke.java
java -cp "$build" PatchItHandoffSmoke "$build/projected.json" contracts/fixtures/session-20/valid-finalized.json
