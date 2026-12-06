import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router-dom'
import {
  addFindingReference,
  extendFindingSla,
  getFinding,
  overrideFindingPriority,
  recordFindingCvss,
  transitionFindingStatus,
  updateDraftFinding,
  type FindingDetail,
  type FindingPriority,
  type FindingStatus,
} from '../lib/api'
import { useWorkspace } from '../lib/workspace'

const CVSS_METRICS = [
  { key: 'AV', label: 'Attack Vector', options: ['N', 'A', 'L', 'P'] },
  { key: 'AC', label: 'Attack Complexity', options: ['L', 'H'] },
  { key: 'AT', label: 'Attack Requirements', options: ['N', 'P'] },
  { key: 'PR', label: 'Privileges Required', options: ['N', 'L', 'H'] },
  { key: 'UI', label: 'User Interaction', options: ['N', 'P', 'A'] },
  { key: 'VC', label: 'Vuln Confidentiality', options: ['H', 'L', 'N'] },
  { key: 'VI', label: 'Vuln Integrity', options: ['H', 'L', 'N'] },
  { key: 'VA', label: 'Vuln Availability', options: ['H', 'L', 'N'] },
  { key: 'SC', label: 'Subseq Confidentiality', options: ['N', 'L', 'H'] },
  { key: 'SI', label: 'Subseq Integrity', options: ['N', 'L', 'H'] },
  { key: 'SA', label: 'Subseq Availability', options: ['N', 'L', 'H'] },
] as const

const DEFAULT_CVSS: Record<string, string> = {
  AV: 'N', AC: 'L', AT: 'N', PR: 'N', UI: 'N',
  VC: 'H', VI: 'H', VA: 'N', SC: 'N', SI: 'N', SA: 'N',
}

function buildCvssVector(values: Record<string, string>): string {
  return 'CVSS:4.0/' + CVSS_METRICS.map(m => `${m.key}:${values[m.key] ?? m.options[0]}`).join('/')
}

function parseCvssVector(vector: string): Record<string, string> {
  const next = { ...DEFAULT_CVSS }
  if (!vector.startsWith('CVSS:4.0/')) return next
  for (const part of vector.slice('CVSS:4.0/'.length).split('/')) {
    const [k, v] = part.split(':')
    if (k && v && k in next) next[k] = v
  }
  return next
}

const inputClass =
  'bg-bg-canvas border border-border-default rounded-lg px-3 py-2 w-full text-sm text-text-strong focus:outline-none focus:ring-2 focus:ring-primary focus:border-primary'

export function FindingDetailPage() {
  const ctx = useWorkspace()
  const { findingId } = useParams()

  const [finding, setFinding] = useState<FindingDetail | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [busy, setBusy] = useState(false)

  // Draft fields
  const [title, setTitle] = useState('')
  const [assetRef, setAssetRef] = useState('')
  const [description, setDescription] = useState('')
  const [impact, setImpact] = useState('')
  const [remediation, setRemediation] = useState('')

  // CVSS
  const [metrics, setMetrics] = useState<Record<string, string>>(DEFAULT_CVSS)
  const [vectorInput, setVectorInput] = useState(() => buildCvssVector(DEFAULT_CVSS))

  // Reference
  const [refType, setRefType] = useState<'CVE' | 'CWE' | 'OWASP'>('CWE')
  const [refIdentifier, setRefIdentifier] = useState('')

  // Priority override
  const [priorityDraft, setPriorityDraft] = useState<FindingPriority>('HIGH')
  const [priorityRationale, setPriorityRationale] = useState('')

  // SLA extension
  const [extendDate, setExtendDate] = useState('')
  const [extendRationale, setExtendRationale] = useState('')

  const engagementId = ctx?.activeEngagement?.engagementId ?? null
  const csrfToken = ctx?.viewer.csrfToken ?? ''

  const hydrate = useCallback((data: FindingDetail) => {
    setFinding(data)
    setTitle(data.title)
    setAssetRef(data.assetRef)
    setDescription(data.description)
    setImpact(data.impact)
    setRemediation(data.remediation)
    if (data.cvss?.vector) {
      setVectorInput(data.cvss.vector)
      setMetrics(parseCvssVector(data.cvss.vector))
    }
    if (data.priority && ['CRITICAL', 'HIGH', 'MEDIUM', 'LOW'].includes(data.priority)) {
      setPriorityDraft(data.priority as FindingPriority)
    }
  }, [])

  const loadFinding = useCallback(
    async (signal?: AbortSignal) => {
      if (!engagementId || !findingId) return
      setLoading(true)
      setError('')
      try {
        const data = await getFinding(engagementId, findingId, signal)
        if (!signal?.aborted) hydrate(data)
      } catch (err) {
        if (!signal?.aborted) {
          setError(err instanceof Error ? err.message : 'Unable to load finding.')
        }
      } finally {
        if (!signal?.aborted) setLoading(false)
      }
    },
    [engagementId, findingId, hydrate],
  )

  useEffect(() => {
    const abort = new AbortController()
    void loadFinding(abort.signal)
    return () => abort.abort()
  }, [loadFinding])

  async function runAction(action: () => Promise<FindingDetail>, successMessage: string) {
    setBusy(true)
    setError('')
    setNotice('')
    try {
      const updated = await action()
      hydrate(updated)
      setNotice(successMessage)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Action failed.')
    } finally {
      setBusy(false)
    }
  }

  function onMetricChange(key: string, value: string) {
    const next = { ...metrics, [key]: value }
    setMetrics(next)
    setVectorInput(buildCvssVector(next))
  }

  async function handleSaveDraft(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!engagementId || !finding) return
    await runAction(
      () =>
        updateDraftFinding(engagementId, finding.findingId, csrfToken, {
          title: title.trim(),
          assetRef: assetRef.trim(),
          description: description.trim(),
          impact: impact.trim(),
          remediation: remediation.trim(),
          sourceLogIds: finding.sourceLogIds,
        }),
      'Draft finding updated.',
    )
  }

  async function handleRecordCvss(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!engagementId || !finding) return
    await runAction(
      () => recordFindingCvss(engagementId, finding.findingId, csrfToken, vectorInput.trim()),
      'CVSS v4.0 score recorded.',
    )
  }

  async function handleAddReference(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!engagementId || !finding || !refIdentifier.trim()) return
    await runAction(
      () => addFindingReference(engagementId, finding.findingId, csrfToken, refType, refIdentifier.trim()),
      `Added ${refType} reference.`,
    )
    setRefIdentifier('')
  }

  async function handleOverridePriority(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!engagementId || !finding) return
    await runAction(
      () => overrideFindingPriority(engagementId, finding.findingId, csrfToken, priorityDraft, priorityRationale.trim()),
      'Priority updated.',
    )
    setPriorityRationale('')
  }

  async function handleTransition(targetStatus: FindingStatus) {
    if (!engagementId || !finding) return
    await runAction(
      () => transitionFindingStatus(engagementId, finding.findingId, csrfToken, targetStatus),
      `Status changed to ${targetStatus.replace('_', ' ')}.`,
    )
  }

  async function handleExtendSla(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!engagementId || !finding || !extendDate) return
    const iso = new Date(extendDate).toISOString()
    await runAction(
      () => extendFindingSla(engagementId, finding.findingId, csrfToken, iso, extendRationale.trim()),
      'SLA deadline extended.',
    )
    setExtendDate('')
    setExtendRationale('')
  }

  if (loading) {
    return (
      <section className="panel">
        <p role="status" className="text-sm text-text-muted">Loading finding…</p>
      </section>
    )
  }

  if (!finding) {
    return (
      <section className="panel">
        <h1>Finding not found</h1>
        {error && <p role="alert" className="notice error text-sm">{error}</p>}
        <Link to="/findings" className="text-sm text-primary hover:underline">← Back to Findings</Link>
      </section>
    )
  }

  const isDraft = finding.status === 'DRAFT'
  const isOverdue = finding.sla ? Date.now() > Date.parse(finding.sla.effectiveDueAt) : false

  return (
    <div className="flex flex-col gap-6">
      <section className="panel">
        <div className="flex flex-wrap items-start justify-between gap-4 mb-4">
          <div className="min-w-0">
            <Link to="/findings" className="text-xs font-medium text-primary hover:underline">
              ← Back to Findings
            </Link>
            <h1 className="!mt-1 !mb-1 break-words">{finding.title}</h1>
            <p className="text-xs text-text-muted m-0">
              Status: <strong className="text-text-strong">{finding.status.replace('_', ' ')}</strong> · Revision {finding.revision} · Asset{' '}
              <code className="font-mono bg-bg-inset px-1.5 py-0.5 rounded">{finding.assetRef}</code>
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            {finding.status === 'DRAFT' && (
              <button
                type="button"
                disabled={busy}
                onClick={() => void handleTransition('IN_REVIEW')}
                className="px-3.5 py-2 rounded-lg text-xs font-semibold bg-primary text-white hover:bg-primary-hover disabled:opacity-50"
              >
                Submit for Review
              </button>
            )}
            {finding.status === 'IN_REVIEW' && (
              <>
                <button
                  type="button"
                  disabled={busy}
                  onClick={() => void handleTransition('DRAFT')}
                  className="px-3 py-2 rounded-lg text-xs font-semibold border border-border-default bg-bg-canvas text-text-strong hover:bg-bg-inset disabled:opacity-50"
                >
                  Return to Draft
                </button>
                <button
                  type="button"
                  disabled={busy || !finding.cvss}
                  title={!finding.cvss ? 'Record a CVSS v4.0 score before finalizing' : undefined}
                  onClick={() => void handleTransition('FINALIZED')}
                  className="px-3.5 py-2 rounded-lg text-xs font-semibold bg-success text-white hover:opacity-90 disabled:opacity-50"
                >
                  Finalize Finding
                </button>
              </>
            )}
            {finding.status !== 'WITHDRAWN' && (
              <button
                type="button"
                disabled={busy}
                onClick={() => void handleTransition('WITHDRAWN')}
                className="px-3 py-2 rounded-lg text-xs font-semibold border border-danger text-danger hover:bg-danger hover:text-white disabled:opacity-50 transition-colors"
              >
                Withdraw
              </button>
            )}
          </div>
        </div>

        {notice && (
          <p role="status" className="bg-success-soft text-success rounded-lg p-3 text-sm font-medium mb-4">
            {notice}
          </p>
        )}
        {error && (
          <p role="alert" className="notice error text-sm mb-4">{error}</p>
        )}

        <form onSubmit={handleSaveDraft} className="flex flex-col gap-4">
          <div className="grid gap-4 md:grid-cols-2">
            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
              Title
              <input
                type="text"
                disabled={!isDraft || busy}
                value={title}
                onChange={e => setTitle(e.target.value)}
                required
                className={inputClass}
              />
            </label>
            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
              Asset reference
              <input
                type="text"
                disabled={!isDraft || busy}
                value={assetRef}
                onChange={e => setAssetRef(e.target.value)}
                required
                className={inputClass}
              />
            </label>
          </div>
          <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
            Description
            <textarea
              rows={3}
              disabled={!isDraft || busy}
              value={description}
              onChange={e => setDescription(e.target.value)}
              required
              className={inputClass}
            />
          </label>
          <div className="grid gap-4 md:grid-cols-2">
            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
              Impact
              <textarea
                rows={3}
                disabled={!isDraft || busy}
                value={impact}
                onChange={e => setImpact(e.target.value)}
                required
                className={inputClass}
              />
            </label>
            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
              Remediation
              <textarea
                rows={3}
                disabled={!isDraft || busy}
                value={remediation}
                onChange={e => setRemediation(e.target.value)}
                required
                className={inputClass}
              />
            </label>
          </div>
          {isDraft && (
            <div className="flex justify-end">
              <button
                type="submit"
                disabled={busy}
                className="px-4 py-2 rounded-lg text-sm font-medium bg-primary text-white hover:bg-primary-hover disabled:opacity-50"
              >
                Save draft changes
              </button>
            </div>
          )}
        </form>
      </section>

      <div className="grid gap-6 lg:grid-cols-2">
        <section className="panel">
          <h2 className="!mt-0 mb-2">CVSS v4.0 Assessment</h2>
          {finding.cvss ? (
            <div className="mb-4 rounded-lg bg-bg-app border border-border-subtle p-3.5 text-sm">
              <div className="flex items-center justify-between">
                <span className="font-bold text-lg text-text-strong">
                  {finding.cvss.score.toFixed(1)} ({finding.cvss.severity})
                </span>
                <span className="text-xs text-text-muted">{finding.cvss.standardVersion} · {finding.cvss.nomenclature}</span>
              </div>
              <p className="font-mono text-xs text-text-muted mt-1 break-all m-0">{finding.cvss.vector}</p>
            </div>
          ) : (
            <p className="text-xs text-text-muted mb-3">No CVSS v4.0 score recorded yet. Required before finalizing.</p>
          )}

          {finding.status !== 'FINALIZED' && finding.status !== 'WITHDRAWN' && (
            <form onSubmit={handleRecordCvss} className="flex flex-col gap-3">
              <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
                {CVSS_METRICS.map(m => (
                  <label key={m.key} className="flex flex-col gap-1 text-[11px] font-medium text-text-muted">
                    {m.key} ({m.label})
                    <select
                      aria-label={m.key}
                      value={metrics[m.key]}
                      onChange={e => onMetricChange(m.key, e.target.value)}
                      className="bg-bg-canvas border border-border-default rounded px-2 py-1 text-xs text-text-strong"
                    >
                      {m.options.map(opt => (
                        <option key={opt} value={opt}>{opt}</option>
                      ))}
                    </select>
                  </label>
                ))}
              </div>
              <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
                CVSS v4.0 Vector
                <input
                  type="text"
                  value={vectorInput}
                  onChange={e => setVectorInput(e.target.value)}
                  className={`${inputClass} font-mono text-xs`}
                />
              </label>
              <button
                type="submit"
                disabled={busy}
                className="self-start px-3.5 py-2 rounded-lg text-xs font-semibold bg-primary text-white hover:bg-primary-hover disabled:opacity-50"
              >
                Calculate &amp; Save CVSS
              </button>
            </form>
          )}
        </section>

        <section className="panel flex flex-col gap-5">
          <div>
            <h2 className="!mt-0 mb-2">References (CVE / CWE / OWASP)</h2>
            {finding.references.length === 0 ? (
              <p className="text-xs text-text-muted">No references attached yet.</p>
            ) : (
              <ul className="flex flex-wrap gap-2 list-none p-0 m-0 mb-3">
                {finding.references.map(ref => (
                  <li
                    key={`${ref.type}-${ref.identifier}`}
                    className="px-2.5 py-1 rounded-md text-xs font-mono bg-bg-inset text-text-strong border border-border-subtle"
                  >
                    {ref.type}: {ref.identifier}
                  </li>
                ))}
              </ul>
            )}

            {finding.status !== 'WITHDRAWN' && (
              <form onSubmit={handleAddReference} className="flex flex-wrap items-end gap-2">
                <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
                  Type
                  <select
                    aria-label="Reference type"
                    value={refType}
                    onChange={e => setRefType(e.target.value as 'CVE' | 'CWE' | 'OWASP')}
                    className="bg-bg-canvas border border-border-default rounded-lg px-2.5 py-2 text-xs text-text-strong"
                  >
                    <option value="CWE">CWE</option>
                    <option value="CVE">CVE</option>
                    <option value="OWASP">OWASP</option>
                  </select>
                </label>
                <label className="flex flex-col gap-1 text-xs font-medium text-text-strong flex-1 min-w-[10rem]">
                  Identifier
                  <input
                    type="text"
                    value={refIdentifier}
                    onChange={e => setRefIdentifier(e.target.value)}
                    placeholder={refType === 'CVE' ? 'CVE-2025-12345' : refType === 'CWE' ? 'CWE-89' : 'A01:2021'}
                    className={inputClass}
                  />
                </label>
                <button
                  type="submit"
                  disabled={busy || !refIdentifier.trim()}
                  className="px-3.5 py-2 rounded-lg text-xs font-semibold bg-primary text-white hover:bg-primary-hover disabled:opacity-50"
                >
                  Add reference
                </button>
              </form>
            )}
          </div>

          <div className="border-t border-border-subtle pt-4">
            <h2 className="!mt-0 mb-2">Priority Override</h2>
            <p className="text-xs text-text-muted mb-2">
              Current priority: <strong className="text-text-strong">{finding.priority ?? 'Not set'}</strong>
              {finding.priorityRationale ? ` — ${finding.priorityRationale}` : ''}
            </p>
            {finding.status !== 'FINALIZED' && finding.status !== 'WITHDRAWN' && (
              <form onSubmit={handleOverridePriority} className="flex flex-col gap-2">
                <div className="flex flex-wrap gap-2">
                  <select
                    aria-label="Priority level"
                    value={priorityDraft}
                    onChange={e => setPriorityDraft(e.target.value as FindingPriority)}
                    className="bg-bg-canvas border border-border-default rounded-lg px-2.5 py-1.5 text-xs text-text-strong"
                  >
                    {(['CRITICAL', 'HIGH', 'MEDIUM', 'LOW'] as const).map(p => (
                      <option key={p} value={p}>{p}</option>
                    ))}
                  </select>
                  <input
                    type="text"
                    required
                    value={priorityRationale}
                    onChange={e => setPriorityRationale(e.target.value)}
                    placeholder="Rationale for priority override"
                    className="bg-bg-canvas border border-border-default rounded-lg px-3 py-1.5 text-xs text-text-strong flex-1 min-w-[12rem]"
                  />
                  <button
                    type="submit"
                    disabled={busy || !priorityRationale.trim()}
                    className="px-3 py-1.5 rounded-lg text-xs font-semibold bg-primary text-white hover:bg-primary-hover disabled:opacity-50"
                  >
                    Update priority
                  </button>
                </div>
              </form>
            )}
          </div>
        </section>
      </div>

      {finding.sla && (
        <section className="panel" aria-label="SLA tracking">
          <div className="flex flex-wrap items-center justify-between gap-2 mb-3">
            <h2 className="!m-0">Remediation SLA</h2>
            <span
              role="status"
              className={`text-xs font-bold px-2.5 py-1 rounded-full ${
                isOverdue ? 'bg-danger-soft text-danger' : 'bg-success-soft text-success'
              }`}
            >
              {isOverdue ? 'Overdue' : 'On track'}
            </span>
          </div>

          <dl className="grid grid-cols-1 sm:grid-cols-3 gap-3 text-xs bg-bg-app rounded-lg p-3.5 m-0 mb-4">
            <div>
              <dt className="text-text-muted">Policy / Timezone</dt>
              <dd className="text-text-strong font-medium m-0 mt-0.5">
                v{finding.sla.policyVersion} · {finding.sla.timezone} ({finding.sla.priority})
              </dd>
            </div>
            <div>
              <dt className="text-text-muted">Original deadline</dt>
              <dd className="text-text-strong font-medium m-0 mt-0.5">
                <time dateTime={finding.sla.originalDueAt}>{new Date(finding.sla.originalDueAt).toLocaleString()}</time>
              </dd>
            </div>
            <div>
              <dt className="text-text-muted">Effective deadline</dt>
              <dd className="text-text-strong font-bold m-0 mt-0.5">
                <time dateTime={finding.sla.effectiveDueAt}>{new Date(finding.sla.effectiveDueAt).toLocaleString()}</time>
              </dd>
            </div>
          </dl>

          <form onSubmit={handleExtendSla} className="flex flex-wrap items-end gap-3">
            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
              New deadline (UTC / local)
              <input
                type="datetime-local"
                required
                value={extendDate}
                onChange={e => setExtendDate(e.target.value)}
                className="bg-bg-canvas border border-border-default rounded-lg px-2.5 py-1.5 text-xs text-text-strong"
              />
            </label>
            <label className="flex flex-col gap-1 text-xs font-medium text-text-strong flex-1 min-w-[12rem]">
              Extension rationale
              <input
                type="text"
                required
                value={extendRationale}
                onChange={e => setExtendRationale(e.target.value)}
                placeholder="Approved remediation window adjustment"
                className="bg-bg-canvas border border-border-default rounded-lg px-3 py-1.5 text-xs text-text-strong"
              />
            </label>
            <button
              type="submit"
              disabled={busy}
              className="px-3.5 py-1.5 rounded-lg text-xs font-semibold bg-primary text-white hover:bg-primary-hover disabled:opacity-50"
            >
              Extend SLA
            </button>
          </form>
        </section>
      )}
    </div>
  )
}
