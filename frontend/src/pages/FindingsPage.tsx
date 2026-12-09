import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import {
  createFinding,
  getEvidenceDetail,
  listEvidence,
  listFindings,
  type EvidenceSummary,
  type FindingStatus,
  type FindingSummary,
} from '../lib/api'
import { useWorkspace } from '../lib/workspace'
import { AnimatedNumber } from '../components/AnimatedNumber'

const STATUS_STYLES: Record<FindingStatus, string> = {
  DRAFT: 'bg-bg-inset text-text-muted',
  IN_REVIEW: 'bg-warning-soft text-warning',
  FINALIZED: 'bg-success-soft text-success',
  WITHDRAWN: 'bg-danger-soft text-danger',
}

const SEVERITY_STYLES: Record<string, string> = {
  CRITICAL: 'bg-danger text-white',
  HIGH: 'bg-danger-soft text-danger',
  MEDIUM: 'bg-warning-soft text-warning',
  LOW: 'bg-primary-soft text-primary',
  NONE: 'bg-bg-inset text-text-muted',
}

const inputClass =
  'bg-bg-canvas border border-border-default rounded-lg px-3 py-2 w-full text-sm text-text-strong focus:outline-none focus:ring-2 focus:ring-primary focus:border-primary'

export function FindingsPage() {
  const ctx = useWorkspace()
  const navigate = useNavigate()
  const [searchParams, setSearchParams] = useSearchParams()
  const promoteLogId = searchParams.get('promote')

  const [findings, setFindings] = useState<FindingSummary[]>([])
  const [evidence, setEvidence] = useState<EvidenceSummary[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [statusFilter, setStatusFilter] = useState<FindingStatus | ''>('')

  const [showCreate, setShowCreate] = useState(Boolean(promoteLogId))
  const [title, setTitle] = useState('')
  const [assetRef, setAssetRef] = useState('')
  const [description, setDescription] = useState('')
  const [impact, setImpact] = useState('')
  const [remediation, setRemediation] = useState('')
  const [selectedLogs, setSelectedLogs] = useState<string[]>(promoteLogId ? [promoteLogId] : [])
  const [cvssVector, setCvssVector] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [formError, setFormError] = useState('')

  const engagementId = ctx?.activeEngagement?.engagementId ?? null
  const csrfToken = ctx?.viewer.csrfToken ?? ''

  const loadAll = useCallback(
    async (signal?: AbortSignal) => {
      if (!engagementId) return
      setLoading(true)
      setError('')
      try {
        const [fRows, eRows] = await Promise.all([
          listFindings(engagementId, signal),
          listEvidence(engagementId, '', signal),
        ])
        if (!signal?.aborted) {
          setFindings(fRows)
          setEvidence(eRows)
        }
      } catch (err) {
        if (!signal?.aborted) {
          setError(err instanceof Error ? err.message : 'Unable to load findings.')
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
    void loadAll(abort.signal)
    return () => abort.abort()
  }, [engagementId, loadAll])

  useEffect(() => {
    if (!engagementId || !promoteLogId) return
    setShowCreate(true)
    setSelectedLogs([promoteLogId])
    const abort = new AbortController()
    void getEvidenceDetail(engagementId, promoteLogId, abort.signal)
      .then(detail => {
        if (abort.signal.aborted) return
        setTitle(detail.title ?? 'Security Finding')
        setAssetRef(detail.target ?? 'app:target')
        setDescription(detail.description ?? detail.result ?? '')
      })
      .catch(() => {
        // Keep form open even if prefill fails.
      })
    return () => abort.abort()
  }, [engagementId, promoteLogId])

  const filtered = useMemo(
    () => (statusFilter ? findings.filter(f => f.status === statusFilter) : findings),
    [findings, statusFilter],
  )

  const counts = useMemo(
    () => ({
      total: findings.length,
      draft: findings.filter(f => f.status === 'DRAFT').length,
      inReview: findings.filter(f => f.status === 'IN_REVIEW').length,
      finalized: findings.filter(f => f.status === 'FINALIZED').length,
    }),
    [findings],
  )

  function toggleLogSelection(id: string) {
    setSelectedLogs(prev => (prev.includes(id) ? prev.filter(item => item !== id) : [...prev, id]))
  }

  async function handleCreate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!engagementId || submitting) return
    setFormError('')
    if (selectedLogs.length === 0) {
      setFormError('Select at least one imported source evidence log.')
      return
    }
    setSubmitting(true)
    try {
      const created = await createFinding(engagementId, csrfToken, {
        title: title.trim(),
        assetRef: assetRef.trim(),
        description: description.trim(),
        impact: impact.trim(),
        remediation: remediation.trim(),
        sourceLogIds: selectedLogs,
        cvssVector: cvssVector.trim() || undefined,
      })
      if (promoteLogId) {
        setSearchParams({}, { replace: true })
      }
      await ctx?.refreshWorkspace()
      navigate(`/findings/${created.findingId}`)
    } catch (err) {
      setFormError(err instanceof Error ? err.message : 'Unable to create finding.')
    } finally {
      setSubmitting(false)
    }
  }

  if (!ctx?.workspace || !ctx.activeEngagement) {
    return (
      <section className="panel">
        <p className="eyebrow">AUDIT WORKSPACE</p>
        <h1>Findings</h1>
        <p role="status" className="muted">No findings have been loaded.</p>
      </section>
    )
  }

  return (
    <div className="flex flex-col gap-6">
      <section className="panel">
        <div className="flex flex-wrap items-start justify-between gap-4 mb-5">
          <div>
            <p className="eyebrow">FINDING AUTHORING &amp; LIFECYCLE</p>
            <h1 className="!mb-1">Findings</h1>
            <p className="text-sm text-text-muted m-0">
              Author, score (CVSS v4.0), review, and finalize findings for{' '}
              <strong className="text-text-strong">{ctx.activeEngagement.name}</strong>.
            </p>
          </div>
          <button
            type="button"
            onClick={() => setShowCreate(open => !open)}
            className="px-4 py-2 rounded-lg text-sm font-medium bg-primary text-white hover:bg-primary-hover transition-colors"
          >
            {showCreate ? 'Close editor' : '+ New Draft Finding'}
          </button>
        </div>

        <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 mb-5">
          <div className="rounded-lg border border-border-subtle bg-bg-app p-3">
            <div className="text-xs text-text-muted">Total</div>
            <div className="text-xl font-bold text-text-strong"><AnimatedNumber value={counts.total} /></div>
          </div>
          <div className="rounded-lg border border-border-subtle bg-bg-app p-3">
            <div className="text-xs text-text-muted">Draft</div>
            <div className="text-xl font-bold text-text-strong"><AnimatedNumber value={counts.draft} /></div>
          </div>
          <div className="rounded-lg border border-border-subtle bg-bg-app p-3">
            <div className="text-xs text-text-muted">In review</div>
            <div className="text-xl font-bold text-warning"><AnimatedNumber value={counts.inReview} /></div>
          </div>
          <div className="rounded-lg border border-border-subtle bg-bg-app p-3">
            <div className="text-xs text-text-muted">Finalized</div>
            <div className="text-xl font-bold text-success"><AnimatedNumber value={counts.finalized} /></div>
          </div>
        </div>

        {showCreate && (
          <form
            onSubmit={handleCreate}
            className="mb-6 rounded-xl border border-primary/40 bg-bg-app p-5 flex flex-col gap-4"
          >
            <h2 className="!m-0 text-base font-semibold text-text-strong">Create Draft Finding</h2>

            <div className="grid gap-4 md:grid-cols-2">
              <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
                Title
                <input
                  type="text"
                  required
                  maxLength={200}
                  value={title}
                  onChange={e => setTitle(e.target.value)}
                  placeholder="e.g. Broken Access Control on /api/admin"
                  className={inputClass}
                />
              </label>

              <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
                Asset reference
                <input
                  type="text"
                  required
                  maxLength={200}
                  value={assetRef}
                  onChange={e => setAssetRef(e.target.value)}
                  placeholder="e.g. api.example.com"
                  className={inputClass}
                />
              </label>
            </div>

            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
              Description
              <textarea
                required
                rows={3}
                value={description}
                onChange={e => setDescription(e.target.value)}
                placeholder="Technical details of the vulnerability observed in the evidence"
                className={inputClass}
              />
            </label>

            <div className="grid gap-4 md:grid-cols-2">
              <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
                Business / Security Impact
                <textarea
                  required
                  rows={3}
                  value={impact}
                  onChange={e => setImpact(e.target.value)}
                  placeholder="What an attacker can achieve if exploited"
                  className={inputClass}
                />
              </label>

              <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
                Remediation guidance
                <textarea
                  required
                  rows={3}
                  value={remediation}
                  onChange={e => setRemediation(e.target.value)}
                  placeholder="Actionable fix guidance exported to Resolve"
                  className={inputClass}
                />
              </label>
            </div>

            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
              Optional CVSS v4.0 vector
              <input
                type="text"
                value={cvssVector}
                onChange={e => setCvssVector(e.target.value)}
                placeholder="CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:H/VI:H/VA:N/SC:N/SI:N/SA:N"
                className={`${inputClass} font-mono text-xs`}
              />
            </label>

            <fieldset className="border border-border-subtle rounded-lg p-3 bg-bg-card">
              <legend className="text-xs font-semibold text-text-strong px-1">
                Linked source evidence ({selectedLogs.length} selected)
              </legend>
              {evidence.length === 0 ? (
                <p className="text-xs text-text-muted m-0">
                  No imported evidence yet.{' '}
                  <Link to="/imports" className="text-primary underline">Import a Research JSON export</Link> first.
                </p>
              ) : (
                <div className="flex flex-col gap-1.5 max-h-40 overflow-y-auto">
                  {evidence.map(ev => (
                    <label key={ev.sourceLogId} className="flex items-center gap-2 text-xs text-text-strong cursor-pointer">
                      <input
                        type="checkbox"
                        checked={selectedLogs.includes(ev.sourceLogId)}
                        onChange={() => toggleLogSelection(ev.sourceLogId)}
                      />
                      <span className="font-medium truncate">{ev.title ?? 'Untitled source log'}</span>
                      <span className="font-mono text-[11px] text-text-muted">({ev.sourceLogId.slice(0, 8)})</span>
                    </label>
                  ))}
                </div>
              )}
            </fieldset>

            {formError && (
              <div role="alert" className="bg-danger-soft border border-danger/30 text-danger rounded-lg p-3 text-xs font-medium">
                {formError}
              </div>
            )}

            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setShowCreate(false)}
                className="px-3.5 py-2 rounded-lg text-sm font-medium border border-border-default bg-bg-canvas text-text-muted hover:text-text-strong"
              >
                Cancel
              </button>
              <button
                type="submit"
                disabled={submitting}
                className="px-4 py-2 rounded-lg text-sm font-medium bg-primary text-white hover:bg-primary-hover disabled:opacity-50"
              >
                {submitting ? 'Creating…' : 'Create Draft Finding'}
              </button>
            </div>
          </form>
        )}

        <div className="flex flex-wrap items-center gap-2 mb-4" role="group" aria-label="Filter by status">
          {(['', 'DRAFT', 'IN_REVIEW', 'FINALIZED', 'WITHDRAWN'] as const).map(st => (
            <button
              key={st || 'ALL'}
              type="button"
              onClick={() => setStatusFilter(st)}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition-colors ${
                statusFilter === st
                  ? 'bg-primary text-white'
                  : 'bg-bg-inset text-text-muted hover:text-text-strong'
              }`}
            >
              {st ? st.replace('_', ' ') : 'All'}
            </button>
          ))}
        </div>

        {error && <p role="alert" className="notice error text-sm mb-4">{error}</p>}

        {loading ? (
          <p role="status" className="text-sm text-text-muted py-6">Loading findings…</p>
        ) : filtered.length === 0 ? (
          <div className="rounded-xl border border-dashed border-border-default p-8 text-center">
            <p role="status" className="text-sm text-text-muted m-0">
              No findings match this filter yet.
            </p>
          </div>
        ) : (
          <div className="flex flex-col gap-3">
            {filtered.map(finding => (
              <Link
                key={finding.findingId}
                to={`/findings/${finding.findingId}`}
                className="block rounded-xl border border-border-subtle bg-bg-canvas hover:border-primary p-4 transition-colors"
              >
                <div className="flex flex-wrap items-start justify-between gap-2">
                  <div className="min-w-0">
                    <h2 className="!m-0 text-base font-semibold text-text-strong">{finding.title}</h2>
                    <p className="text-xs text-text-muted mt-1 m-0">
                      Asset: <span className="font-mono text-text-strong">{finding.assetRef}</span> ·{' '}
                      {finding.sourceLogCount} evidence · {finding.referenceCount} refs
                    </p>
                  </div>
                  <div className="flex flex-wrap items-center gap-1.5 shrink-0">
                    {finding.cvssScore !== null && (
                      <span
                        className={`text-[11px] px-2 py-0.5 rounded font-bold ${
                          SEVERITY_STYLES[finding.severity ?? 'NONE'] ?? 'bg-bg-inset text-text-muted'
                        }`}
                      >
                        CVSS {finding.cvssScore.toFixed(1)} {finding.severity}
                      </span>
                    )}
                    {finding.priority && (
                      <span className="text-[11px] px-2 py-0.5 rounded font-semibold bg-bg-inset text-text-strong">
                        {finding.priority}
                      </span>
                    )}
                    <span className={`text-[11px] px-2 py-0.5 rounded font-bold ${STATUS_STYLES[finding.status]}`}>
                      {finding.status.replace('_', ' ')}
                    </span>
                  </div>
                </div>
                {finding.effectiveDueAt && (
                  <p className="text-xs text-text-muted mt-2 m-0">
                    SLA due: <time dateTime={finding.effectiveDueAt}>{new Date(finding.effectiveDueAt).toLocaleString()}</time>
                  </p>
                )}
              </Link>
            ))}
          </div>
        )}
      </section>
    </div>
  )
}
