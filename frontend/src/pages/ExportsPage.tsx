import { useCallback, useEffect, useRef, useState, type FormEvent } from 'react'
import {
  createRemediationExport,
  listExports,
  remediationExportDownloadUrl,
  type RemediationExportSummary,
} from '../lib/api'
import { useWorkspace } from '../lib/workspace'

const inputClass =
  'bg-bg-canvas border border-border-default rounded-lg px-3 py-2 w-full text-sm text-text-strong focus:outline-none focus:ring-2 focus:ring-primary focus:border-primary'

export function ExportsPage() {
  const ctx = useWorkspace()
  const [exportsList, setExportsList] = useState<RemediationExportSummary[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [busy, setBusy] = useState(false)
  const mutationSeq = useRef(0)

  const [producerNamespace, setProducerNamespace] = useState('')
  const [recipientTenantId, setRecipientTenantId] = useState('')

  const engagementId = ctx?.activeEngagement?.engagementId ?? null
  const csrfToken = ctx?.viewer.csrfToken ?? ''

  const loadExports = useCallback(
    async (signal?: AbortSignal) => {
      if (!engagementId) return
      const seq = mutationSeq.current
      setLoading(true)
      setError('')
      try {
        const rows = await listExports(engagementId, signal)
        if (!signal?.aborted && seq === mutationSeq.current) setExportsList(rows)
      } catch (err) {
        if (!signal?.aborted) {
          setError(err instanceof Error ? err.message : 'Unable to load remediation exports.')
        }
      } finally {
        if (!signal?.aborted) setLoading(false)
      }
    },
    [engagementId],
  )

  useEffect(() => {
    if (!engagementId) return
    const abort = new AbortController()
    void loadExports(abort.signal)
    return () => abort.abort()
  }, [engagementId, loadExports])

  async function handleExport(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!engagementId || busy) return
    mutationSeq.current += 1
    setBusy(true)
    setError('')
    setNotice('')
    try {
      const created = await createRemediationExport(engagementId, csrfToken, {
        producerNamespace,
        recipientTenantId,
      })
      setExportsList(prev => [created, ...prev])
      setNotice(`Generated ${created.schemaVersion} bundle with ${created.taskCount} remediation task(s).`)
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Unable to export remediation tasks. Ensure at least one finding is finalized with CVSS and SLA.',
      )
    } finally {
      setBusy(false)
    }
  }

  if (!ctx?.workspace || !ctx.activeEngagement) {
    return (
      <section className="panel">
        <p className="eyebrow">RESCORE → RESOLVE HANDOFF</p>
        <h1>Resolve Exports</h1>
        <p role="status" className="muted">
          Select an engagement to generate remediation task JSON bundles for Resolve.
        </p>
      </section>
    )
  }

  return (
    <div className="flex flex-col gap-6">
      <section className="panel">
        <p className="eyebrow">RESCORE → RESOLVE HANDOFF</p>
        <h1 className="!mb-1">Resolve Remediation Exports</h1>
        <p className="text-sm text-text-muted mb-5">
          Generate a signed-schema <code className="font-mono text-xs bg-bg-inset px-1.5 py-0.5 rounded">rescore-remediation/1</code>{' '}
          JSON bundle containing all finalized findings (with CVSS v4.0, SLA deadlines, and source log IDs) for upload into{' '}
          <strong className="text-text-strong">Resolve</strong>.
        </p>

        {notice && (
          <p role="status" className="bg-success-soft text-success rounded-lg p-3 text-sm font-medium mb-4">
            {notice}
          </p>
        )}
        {error && (
          <p role="alert" className="notice error text-sm mb-4">{error}</p>
        )}

        <form onSubmit={handleExport} className="rounded-xl border border-border-subtle bg-bg-app p-5 flex flex-col gap-4 mb-6">
          <h2 className="!m-0 text-base font-semibold text-text-strong">Create Remediation Export Bundle</h2>
          <div className="grid gap-4 md:grid-cols-2">
            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
              Producer namespace <span className="text-text-muted font-normal">(optional, defaults to engagement issuer)</span>
              <input
                type="text"
                value={producerNamespace}
                onChange={e => setProducerNamespace(e.target.value)}
                placeholder={ctx.activeEngagement.issuerNamespace || 'research'}
                className={inputClass}
              />
            </label>
            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
              Recipient Resolve tenant UUID <span className="text-text-muted font-normal">(optional)</span>
              <input
                type="text"
                value={recipientTenantId}
                onChange={e => setRecipientTenantId(e.target.value)}
                placeholder="Defaults to your Rescore organization UUID"
                className={`${inputClass} font-mono text-xs`}
              />
            </label>
          </div>
          <div className="flex justify-end">
            <button
              type="submit"
              disabled={busy}
              className="px-4 py-2 rounded-lg text-sm font-medium bg-primary text-white hover:bg-primary-hover disabled:opacity-50 transition-colors"
            >
              {busy ? 'Generating export…' : 'Generate Resolve JSON Export'}
            </button>
          </div>
        </form>

        <h2 className="!mt-0 mb-3">Export History</h2>
        {loading ? (
          <p role="status" className="text-sm text-text-muted">Loading exports…</p>
        ) : exportsList.length === 0 ? (
          <p role="status" className="text-sm text-text-muted">
            No remediation exports have been generated for this engagement yet.
          </p>
        ) : (
          <div className="flex flex-col gap-3">
            {exportsList.map(exp => (
              <div
                key={exp.exportId}
                className="rounded-xl border border-border-subtle bg-bg-canvas p-4 flex flex-wrap items-center justify-between gap-4"
              >
                <div className="min-w-0">
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="font-mono text-xs font-semibold px-2 py-0.5 rounded bg-primary-soft text-primary">
                      {exp.schemaVersion}
                    </span>
                    <span className="text-sm font-semibold text-text-strong">
                      {exp.taskCount} remediation task{exp.taskCount === 1 ? '' : 's'}
                    </span>
                  </div>
                  <p className="text-xs text-text-muted mt-1 m-0">
                    Export ID <code className="font-mono">{exp.exportId.slice(0, 8)}</code> · SHA-256{' '}
                    <code className="font-mono">{exp.payloadSha256.slice(0, 12)}…</code> ·{' '}
                    {new Date(exp.exportedAt).toLocaleString()}
                  </p>
                </div>

                <a
                  href={remediationExportDownloadUrl(engagementId!, exp.exportId)}
                  download
                  className="px-3.5 py-2 rounded-lg text-xs font-semibold bg-primary text-white hover:bg-primary-hover transition-colors shrink-0"
                >
                  Download JSON for Resolve
                </a>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  )
}
