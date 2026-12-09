import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import {
  getEvidenceDetail,
  listEvidence,
  updateEvidenceDisposition,
  type EvidenceDetailView,
  type EvidenceDisposition,
  type EvidenceSummary,
} from '../lib/api'
import { useWorkspace } from '../lib/workspace'
import { AnimatedNumber } from '../components/AnimatedNumber'

const DISPOSITION_LABELS: Record<EvidenceDisposition, string> = {
  PENDING: 'Pending',
  REVIEWED: 'Reviewed',
  LINKED: 'Linked',
  NOT_ACTIONABLE: 'Not actionable',
}

const DISPOSITION_STYLES: Record<EvidenceDisposition, string> = {
  PENDING: 'bg-warning-soft text-warning',
  REVIEWED: 'bg-primary-soft text-primary',
  LINKED: 'bg-success-soft text-success',
  NOT_ACTIONABLE: 'bg-bg-inset text-text-muted',
}

const DISPOSITIONS: EvidenceDisposition[] = ['PENDING', 'REVIEWED', 'LINKED', 'NOT_ACTIONABLE']

export function EvidencePage() {
  const ctx = useWorkspace()
  const navigate = useNavigate()
  const { sourceLogId: routeLogId } = useParams()

  const [filter, setFilter] = useState<EvidenceDisposition | ''>('')
  const [items, setItems] = useState<EvidenceSummary[]>([])
  const [loadingList, setLoadingList] = useState(false)
  const [listError, setListError] = useState('')

  const [selectedId, setSelectedId] = useState<string | null>(routeLogId ?? null)
  const [detail, setDetail] = useState<EvidenceDetailView | null>(null)
  const [loadingDetail, setLoadingDetail] = useState(false)
  const [detailError, setDetailError] = useState('')
  const [savingDisposition, setSavingDisposition] = useState(false)
  const [dispositionDraft, setDispositionDraft] = useState<EvidenceDisposition>('PENDING')

  const engagementId = ctx?.activeEngagement?.engagementId ?? null
  const csrfToken = ctx?.viewer.csrfToken ?? ''

  useEffect(() => {
    if (routeLogId) setSelectedId(routeLogId)
  }, [routeLogId])

  const loadList = useCallback(
    async (signal?: AbortSignal) => {
      if (!engagementId) return
      setLoadingList(true)
      setListError('')
      try {
        const rows = await listEvidence(engagementId, filter, signal)
        if (!signal?.aborted) setItems(rows)
      } catch (err) {
        if (!signal?.aborted) {
          setListError(err instanceof Error ? err.message : 'Unable to load evidence.')
        }
      } finally {
        if (!signal?.aborted) setLoadingList(false)
      }
    },
    [engagementId, filter],
  )

  useEffect(() => {
    if (!engagementId) return
    const abort = new AbortController()
    void loadList(abort.signal)
    return () => abort.abort()
  }, [engagementId, loadList])

  const loadDetail = useCallback(
    async (logId: string, signal?: AbortSignal) => {
      if (!engagementId) return
      setLoadingDetail(true)
      setDetailError('')
      try {
        const data = await getEvidenceDetail(engagementId, logId, signal)
        if (!signal?.aborted) {
          setDetail(data)
          setDispositionDraft(data.disposition)
        }
      } catch (err) {
        if (!signal?.aborted) {
          setDetail(null)
          setDetailError(err instanceof Error ? err.message : 'Unable to load evidence detail.')
        }
      } finally {
        if (!signal?.aborted) setLoadingDetail(false)
      }
    },
    [engagementId],
  )

  useEffect(() => {
    if (!engagementId || !selectedId) {
      setDetail(null)
      return
    }
    const abort = new AbortController()
    void loadDetail(selectedId, abort.signal)
    return () => abort.abort()
  }, [engagementId, selectedId, loadDetail])

  async function saveDisposition() {
    if (!engagementId || !detail || savingDisposition) return
    setSavingDisposition(true)
    setDetailError('')
    try {
      await updateEvidenceDisposition(engagementId, detail.sourceLogId, csrfToken, dispositionDraft)
      await Promise.all([loadDetail(detail.sourceLogId), loadList()])
    } catch (err) {
      setDetailError(err instanceof Error ? err.message : 'Unable to update disposition.')
    } finally {
      setSavingDisposition(false)
    }
  }

  if (!ctx?.workspace || !ctx.activeEngagement) {
    return (
      <section className="panel">
        <p className="eyebrow">AUDIT WORKSPACE</p>
        <h1>Evidence queue</h1>
        <p role="status" className="muted">
          No evidence loaded. Import a Research JSON export to begin review.
        </p>
      </section>
    )
  }

  return (
    <div className="flex flex-col gap-6">
      <section className="panel">
        <div className="flex flex-wrap items-start justify-between gap-4 mb-4">
          <div>
            <p className="eyebrow">IMMUTABLE SOURCE EVIDENCE</p>
            <h1 className="!mb-1">Evidence queue</h1>
            <p className="text-sm text-text-muted m-0">
              Review imported Research logs for <strong className="text-text-strong">{ctx.activeEngagement.name}</strong>{' '}
              and promote actionable observations to draft findings.
            </p>
          </div>
          <Link
            to="/imports"
            className="px-3.5 py-2 rounded-lg text-sm font-medium bg-primary text-white hover:bg-primary-hover transition-colors"
          >
            Import Research JSON
          </Link>
        </div>

        <div className="flex flex-wrap items-center gap-2 mb-4" role="group" aria-label="Filter by disposition">
          <button
            type="button"
            onClick={() => setFilter('')}
            className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition-colors ${
              filter === ''
                ? 'bg-primary text-white'
                : 'bg-bg-inset text-text-muted hover:text-text-strong'
            }`}
          >
            All
          </button>
          {DISPOSITIONS.map(value => (
            <button
              key={value}
              type="button"
              onClick={() => setFilter(value)}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition-colors ${
                filter === value
                  ? 'bg-primary text-white'
                  : 'bg-bg-inset text-text-muted hover:text-text-strong'
              }`}
            >
              {DISPOSITION_LABELS[value]}
            </button>
          ))}
        </div>

        {listError && (
          <p role="alert" className="notice error mb-4 text-sm">{listError}</p>
        )}

        {loadingList ? (
          <p role="status" className="text-sm text-text-muted py-6">Loading evidence queue…</p>
        ) : items.length === 0 ? (
          <div className="rounded-xl border border-dashed border-border-default p-8 text-center">
            <p role="status" className="text-sm text-text-muted m-0">
              No evidence matches this filter. Import an approved Research JSON export to populate the queue.
            </p>
          </div>
        ) : (
          <div className="grid gap-4 lg:grid-cols-12">
            <div className="lg:col-span-5 flex flex-col gap-2">
              {items.map(item => {
                const active = selectedId === item.sourceLogId
                return (
                  <button
                    key={item.sourceLogId}
                    type="button"
                    onClick={() => {
                      setSelectedId(item.sourceLogId)
                      navigate(`/evidence/${item.sourceLogId}`)
                    }}
                    className={`w-full text-left rounded-xl border p-3.5 transition-colors ${
                      active
                        ? 'border-primary bg-primary-soft/30'
                        : 'border-border-subtle bg-bg-canvas hover:border-border-strong'
                    }`}
                  >
                    <div className="flex items-start justify-between gap-2">
                      <span className="font-semibold text-sm text-text-strong break-words">
                        {item.title ?? 'Untitled source log'}
                      </span>
                      <span
                        className={`text-[10px] uppercase tracking-wide px-2 py-0.5 rounded font-bold shrink-0 ${DISPOSITION_STYLES[item.disposition]}`}
                      >
                        {DISPOSITION_LABELS[item.disposition]}
                      </span>
                    </div>
                    <div className="text-xs text-text-muted mt-1 flex flex-wrap gap-x-3 gap-y-1">
                      <span>{item.target ?? 'No target'}</span>
                      <span>State: {item.reviewState}</span>
                      {item.linkedFindingCount > 0 && (
                        <span className="text-success font-medium">
                          <AnimatedNumber value={item.linkedFindingCount} /> finding{item.linkedFindingCount === 1 ? '' : 's'}
                        </span>
                      )}
                    </div>
                  </button>
                )
              })}
            </div>

            <div className="lg:col-span-7">
              {loadingDetail ? (
                <div className="rounded-xl border border-border-subtle bg-bg-canvas p-6">
                  <p role="status" className="text-sm text-text-muted m-0">Loading evidence detail…</p>
                </div>
              ) : detailError ? (
                <div role="alert" className="notice error text-sm">{detailError}</div>
              ) : !detail ? (
                <div className="rounded-xl border border-dashed border-border-subtle p-8 text-center">
                  <p className="text-sm text-text-muted m-0">
                    Select an evidence log on the left to inspect its immutable snapshot and update its disposition.
                  </p>
                </div>
              ) : (
                <article className="rounded-xl border border-border-subtle bg-bg-canvas p-5 flex flex-col gap-4 break-words">
                  <div className="flex flex-wrap items-start justify-between gap-3 border-b border-border-subtle pb-4">
                    <div className="min-w-0">
                      <h2 className="!m-0 text-lg font-bold text-text-strong">
                        {detail.title ?? 'Untitled source log'}
                      </h2>
                      <p className="text-xs font-mono text-text-muted mt-1 m-0">
                        {detail.sourceLogId}
                      </p>
                    </div>
                    <button
                      type="button"
                      onClick={() => navigate(`/findings?promote=${encodeURIComponent(detail.sourceLogId)}`)}
                      className="px-3.5 py-2 rounded-lg text-xs font-semibold bg-primary text-white hover:bg-primary-hover transition-colors shrink-0"
                    >
                      Promote to Draft Finding
                    </button>
                  </div>

                  <dl className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs bg-bg-app rounded-lg p-3.5 m-0">
                    <div>
                      <dt className="text-text-muted font-medium">Target</dt>
                      <dd className="text-text-strong font-medium m-0 mt-0.5">{detail.target ?? 'No target supplied'}</dd>
                    </div>
                    <div>
                      <dt className="text-text-muted font-medium">Source review state</dt>
                      <dd className="text-text-strong font-medium m-0 mt-0.5">{detail.reviewState}</dd>
                    </div>
                    <div>
                      <dt className="text-text-muted font-medium">Author / Tool</dt>
                      <dd className="text-text-strong m-0 mt-0.5">
                        {detail.authorName ?? 'Unknown'}{detail.toolUsed ? ` · ${detail.toolUsed}` : ''}
                      </dd>
                    </div>
                    <div>
                      <dt className="text-text-muted font-medium">Source timestamp</dt>
                      <dd className="text-text-strong m-0 mt-0.5">{detail.createdAt}</dd>
                    </div>
                  </dl>

                  {detail.description !== null && (
                    <div>
                      <h3 className="text-xs font-semibold uppercase tracking-wider text-text-muted mb-1">Description</h3>
                      <div className="text-sm text-text whitespace-pre-wrap bg-bg-app rounded-lg p-3">
                        {detail.description}
                      </div>
                    </div>
                  )}

                  {detail.result !== null && (
                    <div>
                      <h3 className="text-xs font-semibold uppercase tracking-wider text-text-muted mb-1">Result</h3>
                      <div className="text-sm text-text whitespace-pre-wrap bg-bg-app rounded-lg p-3">
                        {detail.result}
                      </div>
                    </div>
                  )}

                  {detail.codeBlock !== null && (
                    <div>
                      <h3 className="text-xs font-semibold uppercase tracking-wider text-text-muted mb-1">
                        Source code {detail.codeLanguage ? `(${detail.codeLanguage})` : ''}
                      </h3>
                      <pre className="text-xs font-mono bg-bg-inset text-text-strong rounded-lg p-3 overflow-x-auto whitespace-pre-wrap m-0">
                        <code>{detail.codeBlock}</code>
                      </pre>
                    </div>
                  )}

                  <div>
                    <h3 className="text-xs font-semibold uppercase tracking-wider text-text-muted mb-1">Attachments</h3>
                    {detail.attachmentFilenames.length === 0 ? (
                      <p className="text-xs text-text-muted m-0">No attachment references supplied.</p>
                    ) : (
                      <>
                        <p className="text-xs text-text-muted m-0 mb-1.5">
                          Attachment metadata only. File contents are unavailable in Research JSON exports.
                        </p>
                        <ul className="list-disc pl-5 text-xs text-text-strong m-0">
                          {detail.attachmentFilenames.map((name, idx) => (
                            <li key={idx}>{name}</li>
                          ))}
                        </ul>
                      </>
                    )}
                  </div>

                  {detail.linkedFindings.length > 0 && (
                    <div>
                      <h3 className="text-xs font-semibold uppercase tracking-wider text-text-muted mb-1">Linked findings</h3>
                      <div className="flex flex-wrap gap-2">
                        {detail.linkedFindings.map(f => (
                          <Link
                            key={f.findingId}
                            to={`/findings/${f.findingId}`}
                            className="px-2.5 py-1 rounded-md text-xs font-medium bg-primary-soft text-primary hover:underline"
                          >
                            {f.title} ({f.status})
                          </Link>
                        ))}
                      </div>
                    </div>
                  )}

                  <div className="border-t border-border-subtle pt-4 flex flex-wrap items-end gap-3">
                    <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
                      Auditor disposition
                      <select
                        aria-label="Auditor disposition"
                        value={dispositionDraft}
                        onChange={e => setDispositionDraft(e.target.value as EvidenceDisposition)}
                        className="bg-bg-card border border-border-default rounded-lg px-3 py-1.5 text-sm text-text-strong"
                      >
                        {DISPOSITIONS.map(d => (
                          <option key={d} value={d}>{DISPOSITION_LABELS[d]}</option>
                        ))}
                      </select>
                    </label>
                    <button
                      type="button"
                      disabled={savingDisposition}
                      onClick={() => void saveDisposition()}
                      className="px-3.5 py-1.5 rounded-lg text-sm font-medium bg-primary text-white hover:bg-primary-hover disabled:opacity-50 transition-colors"
                    >
                      {savingDisposition ? 'Saving…' : 'Save disposition'}
                    </button>
                  </div>
                </article>
              )}
            </div>
          </div>
        )}
      </section>
    </div>
  )
}
