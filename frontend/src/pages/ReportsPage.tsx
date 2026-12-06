import { useCallback, useEffect, useRef, useState, type FormEvent } from 'react'
import {
  approveReport,
  generateReport,
  listReports,
  reportPdfUrl,
  type ReportSummary,
} from '../lib/api'
import { useWorkspace } from '../lib/workspace'

const inputClass =
  'bg-bg-canvas border border-border-default rounded-lg px-3 py-2 w-full text-sm text-text-strong focus:outline-none focus:ring-2 focus:ring-primary focus:border-primary'

export function ReportsPage() {
  const ctx = useWorkspace()
  const [reports, setReports] = useState<ReportSummary[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [busy, setBusy] = useState(false)
  const mutationSeq = useRef(0)

  const [title, setTitle] = useState('')
  const [executiveSummary, setExecutiveSummary] = useState('')
  const [scope, setScope] = useState('')
  const [methodology, setMethodology] = useState('')
  const [limitations, setLimitations] = useState('')

  const engagementId = ctx?.activeEngagement?.engagementId ?? null
  const csrfToken = ctx?.viewer.csrfToken ?? ''

  const loadReports = useCallback(
    async (signal?: AbortSignal) => {
      if (!engagementId) return
      const seq = mutationSeq.current
      setLoading(true)
      setError('')
      try {
        const rows = await listReports(engagementId, signal)
        if (!signal?.aborted && seq === mutationSeq.current) setReports(rows)
      } catch (err) {
        if (!signal?.aborted) {
          setError(err instanceof Error ? err.message : 'Unable to load reports.')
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
    void loadReports(abort.signal)
    return () => abort.abort()
  }, [engagementId, loadReports])

  async function handleGenerate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!engagementId || busy) return
    mutationSeq.current += 1
    setBusy(true)
    setError('')
    setNotice('')
    try {
      const created = await generateReport(engagementId, csrfToken, {
        title: title.trim() || undefined,
        executiveSummary: executiveSummary.trim() || undefined,
        scope: scope.trim() || undefined,
        methodology: methodology.trim() || undefined,
        limitations: limitations.trim() || undefined,
      })
      setReports(prev => [created, ...prev])
      setNotice('PDF report draft generated.')
      setTitle('')
      setExecutiveSummary('')
      setScope('')
      setMethodology('')
      setLimitations('')
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Unable to generate report. Finalize at least one finding first.',
      )
    } finally {
      setBusy(false)
    }
  }

  async function handleApprove(reportId: string) {
    if (!engagementId || busy) return
    mutationSeq.current += 1
    setBusy(true)
    setError('')
    setNotice('')
    try {
      const approved = await approveReport(engagementId, reportId, csrfToken)
      setReports(prev => prev.map(r => (r.reportId === reportId ? approved : r)))
      setNotice('Report approved for client distribution.')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to approve report.')
    } finally {
      setBusy(false)
    }
  }

  if (!ctx?.workspace || !ctx.activeEngagement) {
    return (
      <section className="panel">
        <p className="eyebrow">AUDIT WORKSPACE</p>
        <h1>Reports</h1>
        <p role="status" className="muted">No reviewed reports are available.</p>
      </section>
    )
  }

  return (
    <div className="flex flex-col gap-6">
      <section className="panel">
        <p className="eyebrow">CLIENT DELIVERABLES</p>
        <h1 className="!mb-1">Reports</h1>
        <p className="text-sm text-text-muted mb-5">
          Generate PDF audit reports from finalized findings for{' '}
          <strong className="text-text-strong">{ctx.activeEngagement.name}</strong>, approve them, and download the signed artifact.
        </p>

        {notice && (
          <p role="status" className="bg-success-soft text-success rounded-lg p-3 text-sm font-medium mb-4">
            {notice}
          </p>
        )}
        {error && (
          <p role="alert" className="notice error text-sm mb-4">{error}</p>
        )}

        <form onSubmit={handleGenerate} className="rounded-xl border border-border-subtle bg-bg-app p-5 flex flex-col gap-4 mb-6">
          <h2 className="!m-0 text-base font-semibold text-text-strong">Generate Client PDF Report</h2>
          <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
            Report title <span className="text-text-muted font-normal">(optional)</span>
            <input
              type="text"
              maxLength={200}
              value={title}
              onChange={e => setTitle(e.target.value)}
              placeholder={`${ctx.activeEngagement.name} Security Assessment Report`}
              className={inputClass}
            />
          </label>
          <div className="grid gap-4 md:grid-cols-2">
            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
              Executive summary <span className="text-text-muted font-normal">(optional)</span>
              <textarea
                rows={2}
                value={executiveSummary}
                onChange={e => setExecutiveSummary(e.target.value)}
                placeholder="High-level summary of assessment posture"
                className={inputClass}
              />
            </label>
            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
              Scope <span className="text-text-muted font-normal">(optional)</span>
              <textarea
                rows={2}
                value={scope}
                onChange={e => setScope(e.target.value)}
                placeholder="In-scope systems and testing boundaries"
                className={inputClass}
              />
            </label>
            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
              Methodology <span className="text-text-muted font-normal">(optional)</span>
              <textarea
                rows={2}
                value={methodology}
                onChange={e => setMethodology(e.target.value)}
                placeholder="OWASP / PTES testing methodology"
                className={inputClass}
              />
            </label>
            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
              Limitations <span className="text-text-muted font-normal">(optional)</span>
              <textarea
                rows={2}
                value={limitations}
                onChange={e => setLimitations(e.target.value)}
                placeholder="Timeboxes, environment constraints, or exclusions"
                className={inputClass}
              />
            </label>
          </div>
          <div className="flex justify-end">
            <button
              type="submit"
              disabled={busy}
              className="px-4 py-2 rounded-lg text-sm font-medium bg-primary text-white hover:bg-primary-hover disabled:opacity-50 transition-colors"
            >
              {busy ? 'Generating…' : 'Generate PDF Report'}
            </button>
          </div>
        </form>

        <h2 className="!mt-0 mb-3">Generated Reports</h2>
        {loading ? (
          <p role="status" className="text-sm text-text-muted">Loading reports…</p>
        ) : reports.length === 0 ? (
          <p role="status" className="text-sm text-text-muted">
            No reviewed reports are available. Finalize findings and generate your first report above.
          </p>
        ) : (
          <div className="flex flex-col gap-3">
            {reports.map(report => (
              <div
                key={report.reportId}
                className="rounded-xl border border-border-subtle bg-bg-canvas p-4 flex flex-wrap items-center justify-between gap-4"
              >
                <div className="min-w-0">
                  <div className="flex flex-wrap items-center gap-2">
                    <h3 className="!m-0 text-sm font-semibold text-text-strong">{report.title}</h3>
                    <span
                      className={`text-[10px] uppercase tracking-wide px-2 py-0.5 rounded font-bold ${
                        report.status === 'APPROVED'
                          ? 'bg-success-soft text-success'
                          : 'bg-warning-soft text-warning'
                      }`}
                    >
                      {report.status}
                    </span>
                  </div>
                  <p className="text-xs text-text-muted mt-1 m-0">
                    {report.findingCount} finalized finding{report.findingCount === 1 ? '' : 's'} · SHA-256{' '}
                    <code className="font-mono">{report.contentSha256.slice(0, 12)}…</code> · Created{' '}
                    {new Date(report.createdAt).toLocaleString()}
                  </p>
                </div>

                <div className="flex items-center gap-2 shrink-0">
                  {report.status === 'DRAFT' && (
                    <button
                      type="button"
                      disabled={busy}
                      onClick={() => void handleApprove(report.reportId)}
                      className="px-3 py-1.5 rounded-lg text-xs font-semibold bg-success text-white hover:opacity-90 disabled:opacity-50"
                    >
                      Approve Report
                    </button>
                  )}
                  <a
                    href={reportPdfUrl(engagementId!, report.reportId)}
                    download
                    className="px-3 py-1.5 rounded-lg text-xs font-semibold border border-border-default bg-bg-card text-text-strong hover:bg-bg-inset transition-colors"
                  >
                    Download PDF
                  </a>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  )
}
