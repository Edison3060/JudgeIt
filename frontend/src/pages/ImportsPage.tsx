import { useCallback, useEffect, useId, useState, type DragEvent, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import {
  listImports,
  uploadImportFile,
  type ImportBatchSummary,
  type ProductionImportReceipt,
} from '../lib/api'
import { useWorkspace } from '../lib/workspace'

const MAX_BYTES = 2_000_000
const ALLOWED_FILENAME = /^[A-Za-z0-9_][A-Za-z0-9._ -]{0,194}\.json$/i

function formatTimestamp(iso: string): string {
  const date = new Date(iso)
  if (Number.isNaN(date.getTime())) return iso
  return date.toLocaleString()
}

export function ImportsPage() {
  const ctx = useWorkspace()
  const fileInputId = useId()
  const [selectedFile, setSelectedFile] = useState<File | null>(null)
  const [dragActive, setDragActive] = useState(false)
  const [uploading, setUploading] = useState(false)
  const [error, setError] = useState('')
  const [receipt, setReceipt] = useState<ProductionImportReceipt | null>(null)
  const [batches, setBatches] = useState<ImportBatchSummary[]>([])
  const [loadingBatches, setLoadingBatches] = useState(false)

  const engagementId = ctx?.activeEngagement?.engagementId ?? null
  const csrfToken = ctx?.viewer.csrfToken ?? ''

  const loadHistory = useCallback(
    async (signal?: AbortSignal) => {
      if (!engagementId) {
        setBatches([])
        return
      }
      setLoadingBatches(true)
      try {
        const rows = await listImports(engagementId, signal)
        if (!signal?.aborted) setBatches(rows)
      } catch {
        if (!signal?.aborted) setBatches([])
      } finally {
        if (!signal?.aborted) setLoadingBatches(false)
      }
    },
    [engagementId],
  )

  useEffect(() => {
    const abort = new AbortController()
    setReceipt(null)
    setError('')
    void loadHistory(abort.signal)
    return () => abort.abort()
  }, [loadHistory])

  function pickFile(candidate: File | null) {
    setReceipt(null)
    setError('')
    if (!candidate) {
      setSelectedFile(null)
      return
    }
    if (
      !ALLOWED_FILENAME.test(candidate.name)
      || candidate.name.includes('..')
      || candidate.size === 0
      || candidate.size > MAX_BYTES
    ) {
      setSelectedFile(null)
      setError('Choose a non-empty Research .json export file up to 2 MB.')
      return
    }
    setSelectedFile(candidate)
  }

  function onDrop(event: DragEvent<HTMLDivElement>) {
    event.preventDefault()
    setDragActive(false)
    const dropped = event.dataTransfer.files?.[0] ?? null
    pickFile(dropped)
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!selectedFile || !engagementId || uploading) return
    setError('')
    setReceipt(null)
    setUploading(true)
    try {
      const result = await uploadImportFile(engagementId, csrfToken, selectedFile)
      setReceipt(result)
      setSelectedFile(null)
      await loadHistory()
      await ctx?.refreshWorkspace()
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Import failed. Verify this is an approved Research JSON export.',
      )
    } finally {
      setUploading(false)
    }
  }

  if (!ctx?.activeEngagement) {
    return (
      <section className="panel">
        <p className="eyebrow">EVIDENCE INGEST</p>
        <h1>Import Research evidence</h1>
        <p role="status" className="muted">
          Select or create an engagement in the top bar to import Research JSON exports.
        </p>
      </section>
    )
  }

  return (
    <div className="flex flex-col gap-6">
      <section className="panel">
        <div className="flex flex-wrap items-start justify-between gap-4 mb-4">
          <div>
            <p className="eyebrow">RESEARCH → RESCORE HANDOFF</p>
            <h1 className="!mb-1">Import Research evidence</h1>
            <p className="text-sm text-text-muted m-0">
              Upload an approved <code className="font-mono text-xs bg-bg-inset px-1.5 py-0.5 rounded">*-evidence.json</code>{' '}
              export for <strong className="text-text-strong">{ctx.activeEngagement.name}</strong>.
              {ctx.activeEngagement.sourceEngagementId !== null && (
                <> Bound to Research engagement #{ctx.activeEngagement.sourceEngagementId}.</>
              )}
            </p>
          </div>
          <Link
            to="/evidence"
            className="px-3.5 py-2 rounded-lg text-sm font-medium border border-border-default bg-bg-canvas text-text-strong hover:bg-bg-inset transition-colors"
          >
            View evidence queue
          </Link>
        </div>

        <form onSubmit={handleSubmit} className="flex flex-col gap-4">
          <div
            onDragOver={event => {
              event.preventDefault()
              setDragActive(true)
            }}
            onDragLeave={() => setDragActive(false)}
            onDrop={onDrop}
            className={`rounded-xl border-2 border-dashed p-6 text-center transition-colors ${
              dragActive
                ? 'border-primary bg-primary-soft/40'
                : 'border-border-strong bg-bg-app/60 hover:border-primary/60'
            }`}
          >
            <label htmlFor={fileInputId} className="cursor-pointer flex flex-col items-center gap-2">
              <div className="w-11 h-11 rounded-full bg-primary-soft text-primary flex items-center justify-center" aria-hidden="true">
                <svg className="w-5 h-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                  <path strokeLinecap="round" strokeLinejoin="round" d="M12 16V4m0 0l-4 4m4-4l4 4M4 16v2a2 2 0 002 2h12a2 2 0 002-2v-2" />
                </svg>
              </div>
              <span className="text-sm font-semibold text-text-strong">
                {selectedFile ? selectedFile.name : 'Drop a Research JSON export here, or click to browse'}
              </span>
              <span className="text-xs text-text-muted">
                {selectedFile
                  ? `${(selectedFile.size / 1024).toFixed(1)} KB ready to import`
                  : 'Accepted: .json files up to 2 MB (immutable snapshot, attachment metadata only)'}
              </span>
              <input
                id={fileInputId}
                type="file"
                accept=".json,application/json"
                disabled={uploading}
                className="sr-only"
                onChange={event => pickFile(event.currentTarget.files?.[0] ?? null)}
              />
            </label>
          </div>

          {error && (
            <div role="alert" className="bg-danger-soft border border-danger/30 text-danger rounded-lg p-3 text-sm font-medium">
              {error}
            </div>
          )}

          <div className="flex items-center justify-end gap-3">
            {selectedFile && (
              <button
                type="button"
                onClick={() => setSelectedFile(null)}
                disabled={uploading}
                className="px-3.5 py-2 rounded-lg text-sm font-medium border border-border-default bg-bg-canvas text-text-muted hover:text-text-strong transition-colors"
              >
                Clear
              </button>
            )}
            <button
              type="submit"
              disabled={uploading || !selectedFile}
              className="px-4 py-2 rounded-lg text-sm font-medium bg-primary text-white hover:bg-primary-hover disabled:opacity-50 transition-colors"
            >
              {uploading ? 'Importing evidence…' : 'Import evidence'}
            </button>
          </div>
        </form>

        {receipt && (
          <section
            aria-label="Import receipt"
            className="mt-6 rounded-xl border border-success/40 bg-success-soft/40 p-5"
          >
            <div className="flex flex-wrap items-center justify-between gap-2 mb-3">
              <div>
                <h2 className="!m-0 text-base font-semibold text-text-strong">
                  {receipt.repeatedFile ? 'Existing batch reused (idempotent replay)' : 'Import recorded'}
                </h2>
                <p role="status" className="text-xs text-text-muted mt-0.5 m-0">
                  {receipt.sourceFilename} · Research engagement #{receipt.sourceEngagementId}
                </p>
              </div>
              <Link
                to="/evidence"
                className="px-3 py-1.5 rounded-lg text-xs font-semibold bg-primary text-white hover:bg-primary-hover transition-colors"
              >
                Review imported logs →
              </Link>
            </div>

            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-sm">
              <div className="bg-bg-card rounded-lg border border-border-subtle p-3">
                <div className="text-xs text-text-muted">New logs</div>
                <div className="text-lg font-bold text-text-strong">{receipt.newSourceLogs}</div>
              </div>
              <div className="bg-bg-card rounded-lg border border-border-subtle p-3">
                <div className="text-xs text-text-muted">Reused logs</div>
                <div className="text-lg font-bold text-text-strong">{receipt.reusedSourceLogs}</div>
              </div>
              <div className="bg-bg-card rounded-lg border border-border-subtle p-3">
                <div className="text-xs text-text-muted">Omitted upstream</div>
                <div className="text-lg font-bold text-text-strong">{receipt.omittedLogs}</div>
              </div>
              <div className="bg-bg-card rounded-lg border border-border-subtle p-3">
                <div className="text-xs text-text-muted">Batch SHA-256</div>
                <div className="text-xs font-mono text-text-strong truncate" title={receipt.fileSha256}>
                  {receipt.fileSha256.slice(0, 12)}…
                </div>
              </div>
            </div>
          </section>
        )}
      </section>

      <section className="panel">
        <h2 className="!mt-0 mb-3">Import history</h2>
        {loadingBatches ? (
          <p role="status" className="text-sm text-text-muted">Loading import batches…</p>
        ) : batches.length === 0 ? (
          <p role="status" className="text-sm text-text-muted">
            No Research exports have been imported into this engagement yet.
          </p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse text-sm">
              <thead>
                <tr className="border-b border-border-subtle text-xs uppercase tracking-wider text-text-muted">
                  <th className="py-2 pr-4 font-semibold">Filename</th>
                  <th className="py-2 pr-4 font-semibold">Logs</th>
                  <th className="py-2 pr-4 font-semibold">Omitted</th>
                  <th className="py-2 pr-4 font-semibold">Attempts</th>
                  <th className="py-2 pr-4 font-semibold">SHA-256</th>
                  <th className="py-2 font-semibold">Imported at</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-border-subtle">
                {batches.map(batch => (
                  <tr key={batch.batchId}>
                    <td className="py-2.5 pr-4 font-medium text-text-strong">{batch.sourceFilename}</td>
                    <td className="py-2.5 pr-4">{batch.selectedCount}</td>
                    <td className="py-2.5 pr-4">{batch.omittedCount}</td>
                    <td className="py-2.5 pr-4">{batch.attemptCount}</td>
                    <td className="py-2.5 pr-4 font-mono text-xs text-text-muted" title={batch.fileSha256}>
                      {batch.fileSha256.slice(0, 12)}…
                    </td>
                    <td className="py-2.5 text-xs text-text-muted">{formatTimestamp(batch.importedAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  )
}
