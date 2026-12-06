import { useEffect, useId, useRef, useState, type FormEvent } from 'react'

interface ImportReceipt {
  sourceEngagementId: string
  counts: {
    batchId: string
    newSourceLogs: number
    reusedSourceLogs: number
    unknownOmittedLogs: number
    repeatedFile: boolean
  }
  sources: { sourceLogId: string; missingAttachmentBytes: boolean }[]
  audit: { eventId: string; actorId: string; attemptedAt: string }
}

const MAX_BYTES = 2_000_000
const JSON_BASENAME = /^[A-Za-z0-9][A-Za-z0-9_ -]{0,114}\.json(?![\s\S])/
const UUID = /^[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}$/i
const UTC_TIMESTAMP = /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d{1,6})?Z(?![\s\S])/
const FAILED = 'The import could not be confirmed. No receipt is available.'

function isObject(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null && !Array.isArray(value)
}

function isUuid(value: unknown): value is string {
  return typeof value === 'string' && value.length === 36 && UUID.test(value)
}

function isCount(value: unknown, max: number): value is number {
  return typeof value === 'number' && Number.isInteger(value) && value >= 0 && value <= max
}

function isReceipt(value: unknown): value is ImportReceipt {
  if (!isObject(value) || !isObject(value.counts) || !isObject(value.audit)) return false
  const { counts, audit, sources, sourceEngagementId } = value
  if (typeof sourceEngagementId !== 'string' || !/^[1-9][0-9]{0,18}$/.test(sourceEngagementId)
    || /\s/.test(sourceEngagementId) || !isUuid(counts.batchId)
    || !isCount(counts.newSourceLogs, 1000) || !isCount(counts.reusedSourceLogs, 1000)
    || !isCount(counts.unknownOmittedLogs, 2_147_483_647)
    || typeof counts.repeatedFile !== 'boolean'
    || (counts.repeatedFile && counts.newSourceLogs !== 0)
    || !isUuid(audit.eventId) || !isUuid(audit.actorId)
    || typeof audit.attemptedAt !== 'string' || !UTC_TIMESTAMP.test(audit.attemptedAt)
    || !Number.isFinite(Date.parse(audit.attemptedAt)) || !Array.isArray(sources)
    || sources.length > 1000 || sources.length !== counts.newSourceLogs + counts.reusedSourceLogs) {
    return false
  }
  const ids = new Set<string>()
  for (const source of sources) {
    if (!isObject(source) || !isUuid(source.sourceLogId)
      || typeof source.missingAttachmentBytes !== 'boolean') return false
    ids.add(source.sourceLogId.toLowerCase())
  }
  return ids.size === sources.length
}

export function Imports({ submit }: { submit: (file: File, signal: AbortSignal) => Promise<unknown> }) {
  const [file, setFile] = useState<File>()
  const [receipt, setReceipt] = useState<ImportReceipt>()
  const [error, setError] = useState('')
  const [invalidFile, setInvalidFile] = useState(false)
  const fileId = useId()
  const errorId = useId()
  const [pending, setPending] = useState(false)
  const request = useRef<AbortController>()

  useEffect(() => () => request.current?.abort(), [])

  async function importFile(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (request.current) return
    setReceipt(undefined)
    setError('')
    setInvalidFile(false)
    if (!file || !JSON_BASENAME.test(file.name)
      || file.size === 0 || file.size > MAX_BYTES) {
      setInvalidFile(true)
      setError('Choose a nonempty JSON file up to 2 MB. Use letters, digits, spaces, hyphens or underscores in the name.')
      return
    }
    const active = new AbortController()
    request.current = active
    setPending(true)
    try {
      const result = await submit(file, active.signal)
      if (active.signal.aborted) return
      if (isReceipt(result)) setReceipt(result)
      else setError(FAILED)
    } catch {
      if (!active.signal.aborted) setError(FAILED)
    } finally {
      request.current = undefined
      if (!active.signal.aborted) setPending(false)
    }
  }

  return <section className="panel">
    <h1>Import Research evidence</h1>
    <form onSubmit={importFile}>
      <label htmlFor={fileId}>Research JSON export</label>
      <input id={fileId} type="file" accept=".json" disabled={pending}
        aria-invalid={invalidFile || undefined} aria-describedby={invalidFile ? errorId : undefined}
        onChange={event => {
          setFile(event.currentTarget.files?.[0])
          setReceipt(undefined)
          setError('')
          setInvalidFile(false)
        }} />
      <button type="submit" disabled={pending || !file}>Import evidence</button>
    </form>
    {pending && <p role="status">Importing evidence…</p>}
    {error && <p id={errorId} role="alert">{error}</p>}
    {receipt && <section aria-label="Import receipt">
      <h2>Import receipt</h2>
      <p role="status">{receipt.counts.repeatedFile ? 'Existing batch reused.' : 'Import recorded.'}</p>
      <dl>
        <dt>Batch ID</dt><dd>{receipt.counts.batchId}</dd>
        <dt>Research engagement ID</dt><dd>{receipt.sourceEngagementId}</dd>
        <dt>New logs</dt><dd>{receipt.counts.newSourceLogs}</dd>
        <dt>Reused logs</dt><dd>{receipt.counts.reusedSourceLogs}</dd>
        <dt>Omitted upstream</dt><dd>{receipt.counts.unknownOmittedLogs}</dd>
        <dt>Import actor ID</dt><dd>{receipt.audit.actorId}</dd>
        <dt>Recorded at</dt><dd><time dateTime={receipt.audit.attemptedAt}>{receipt.audit.attemptedAt}</time></dd>
      </dl>
      <p>Excluded upstream records and their review states are unavailable in this export.</p>
      <h3>Source log references</h3>
      {receipt.sources.length === 0
        ? <p>The export contained no source logs.</p>
        : <ul>{receipt.sources.map(source => <li key={source.sourceLogId}>
          <code>{source.sourceLogId}</code>
          {source.missingAttachmentBytes && ' · Attachment bytes unavailable'}
        </li>)}</ul>}
    </section>}
  </section>
}
