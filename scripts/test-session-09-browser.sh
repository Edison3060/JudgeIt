#!/bin/sh
set -eu

browser=$(command -v google-chrome || command -v chromium)
test -n "$browser"
"$browser" --version

work=$(mktemp -d frontend/session09-browser-XXXXXX)
server=
cleanup() {
  if [ -n "$server" ]; then
    kill "$server" 2>/dev/null || true
    wait "$server" 2>/dev/null || true
  fi
  rm -rf "$work"
}
trap cleanup EXIT
trap 'exit 1' INT TERM

cat > "$work/index.html" <<'HTML'
<!doctype html>
<div id="root"></div>
<script type="module" src="./fixture.tsx"></script>
HTML

cat > "$work/fixture.tsx" <<'TSX'
import { createRoot } from 'react-dom/client'
import { EvidenceDetail } from '../src/pages/EvidenceDetail'
import { SlaPanel } from '../src/components/SlaPanel'
import sla from '../../fixtures/session-16-sla.json'
import '../src/styles.css'

const marker = '<img onerror="fixture-marker">'
createRoot(document.getElementById('root')!).render(
  <><EvidenceDetail evidence={{
    sourceLogId: '53f2d3a5-2a98-45ca-9ce5-8c78b9b21100', title: 'Browser synthetic evidence',
    target: '[unsafe marker](javascript:void(0))', createdAt: '2026-11-06T09:00:00+00:00',
    reviewState: 'APPROVED', description: 'First line\n\n[reference](https://example.test/report)',
    result: marker, codeBlock: 'line one\n  line two',
    codeLanguage: 'text', attachmentFilenames: ['screenshot.png', marker],
  }} /><SlaPanel findingId={sla.detail.findingId} snapshot={{ ...sla.detail, clockStatus: 'ON_TRACK' }} /></>
)
TSX

(cd frontend && exec node node_modules/vite/bin/vite.js --host 127.0.0.1 --port 4175 --strictPort) > "$work/vite.log" 2>&1 &
server=$!
url="http://127.0.0.1:4175/${work#frontend/}/index.html"
curl --fail --silent --show-error --retry 10 --retry-connrefused --retry-delay 1 "$url" >/dev/null
if ! timeout 30 "$browser" --headless --no-sandbox --disable-gpu --disable-background-networking \
  --no-first-run --user-data-dir="$PWD/$work/profile" --virtual-time-budget=5000 --dump-dom "$url" \
  > "$work/result.html" 2> "$work/browser.log"; then
  cat "$work/browser.log" >&2
  exit 1
fi

python3 - "$work/result.html" <<'PY'
import html
import json
import re
import sys
from pathlib import Path

document = Path(sys.argv[1]).read_text()
match = re.search(r"<article\b[^>]*>(.*?)</article>", document, re.S)
assert match is not None, "Evidence component did not render"
article = match[1]
text = html.unescape(article)
assert "Browser synthetic evidence" in text
assert "First line\n\n[reference](https://example.test/report)" in text
assert "<code>line one\n  line two</code>" in article
assert "Attachment metadata only" in text and "screenshot.png" in text
assert '<img onerror="fixture-marker">' in text
assert "[unsafe marker](javascript:void(0))" in text
assert not re.search(r"<(?:a|img|iframe|script)\b", article, re.I)
assert not re.search(r"<[^>]+\s(?:on\w+|href|src)\s*=", article, re.I)
print("Browser checks passed: original text and code preserved, no active links, media or event attributes")
projection = json.loads(Path("fixtures/session-16-sla.json").read_text())["projection"]
sla = re.search(r'<section\b[^>]*aria-label="Remediation deadline"[^>]*>(.*?)</section>', document, re.S)
assert sla is not None, "SLA panel did not render"
assert f'<time datetime="{projection["dueAt"]}">{projection["dueAt"]}</time>' in sla[1]
assert projection["timezone"] in sla[1] and "On track" in sla[1]
print("Browser SLA deadline and timezone match the offline projection fixture")
PY
