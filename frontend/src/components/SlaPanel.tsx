import { useState } from 'react'

export interface SlaSnapshot {
  readonly findingId: string
  readonly revision: string
  readonly policyVersion: string
  readonly timezone: string
  readonly originalDueAt: string
  readonly dueAt: string
  readonly clockStatus: 'ON_TRACK' | 'OVERDUE'
  readonly asOf: string
  readonly overrideRationale: string | null
}

interface SlaPanelProps {
  readonly findingId: string
  readonly snapshot: SlaSnapshot | null
}

function isNewer(incoming: SlaSnapshot, latest: SlaSnapshot): boolean {
  const revision = BigInt(incoming.revision)
  const latestRevision = BigInt(latest.revision)
  return revision > latestRevision || (revision === latestRevision && incoming.asOf > latest.asOf)
}

export function SlaPanel({ findingId, snapshot }: SlaPanelProps) {
  const matched = snapshot?.findingId === findingId
    && /^(0|[1-9][0-9]{0,18})$/.test(snapshot.revision)
    && (snapshot.clockStatus === 'ON_TRACK' || snapshot.clockStatus === 'OVERDUE')
    ? snapshot : null
  return <SlaPanelContent key={findingId} snapshot={matched} />
}

function SlaPanelContent({ snapshot }: { readonly snapshot: SlaSnapshot | null }) {
  const [latest, setLatest] = useState(snapshot)
  const display = snapshot && (!latest || isNewer(snapshot, latest)) ? snapshot : latest
  if (display !== latest) setLatest(display)

  return <section className="panel break-words" aria-label="Remediation deadline">
    <h2>Remediation deadline</h2>
    {!snapshot || !display ? <p role="status">SLA status unavailable.</p> : <dl>
      <dt>Policy version</dt><dd>{display.policyVersion}</dd>
      <dt>Policy timezone</dt><dd>{display.timezone}</dd>
      <dt>Original deadline</dt><dd><time dateTime={display.originalDueAt}>{display.originalDueAt}</time></dd>
      <dt>Current deadline</dt><dd><time dateTime={display.dueAt}>{display.dueAt}</time></dd>
      <dt>Clock status</dt><dd role="status">{display.clockStatus === 'OVERDUE' ? 'Overdue' : 'On track'}</dd>
      <dt>Server check</dt><dd><time dateTime={display.asOf}>{display.asOf}</time></dd>
      {display.overrideRationale !== null && <>
        <dt>Extension rationale</dt><dd className="whitespace-pre-wrap">{display.overrideRationale}</dd>
      </>}
    </dl>}
  </section>
}
