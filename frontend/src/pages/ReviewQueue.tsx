const labels = {
  PENDING: 'Pending',
  REVIEWED: 'Reviewed',
  LINKED: 'Linked',
  NOT_ACTIONABLE: 'Not actionable',
} as const

type Disposition = keyof typeof labels
const dispositions = Object.keys(labels) as Disposition[]

export interface ReviewQueueItem {
  readonly sourceLogId: string
  readonly title: string | null
  readonly sourceReviewState: string
  readonly review: {
    readonly disposition: Disposition
    readonly revision: number
    readonly actorId: string | null
    readonly decidedAt: string | null
  }
}

interface Props {
  readonly items: readonly ReviewQueueItem[]
  readonly filter: Disposition | ''
  readonly onFilter: (filter: Disposition | '') => void
  readonly onRecord: (sourceLogId: string, disposition: Disposition, revision: number) => void
  readonly onNext?: () => void
}

export function ReviewQueue({ items, filter, onFilter, onRecord, onNext }: Props) {
  return <section className="panel break-words">
    <h1>Evidence review queue</h1>
    <label>Filter by disposition
      <select value={filter} onChange={(event) => onFilter(event.target.value as Disposition | '')}>
        <option value="">All dispositions</option>
        {dispositions.map((value) => <option key={value} value={value}>{labels[value]}</option>)}
      </select>
    </label>
    {items.length === 0 ? <p role="status">No evidence matches this filter.</p> : <ul>
      {items.map(({ sourceLogId, title, sourceReviewState, review }) => <li key={sourceLogId}>
        <h2>{title ?? 'Untitled source log'}</h2>
        <dl>
          <dt>Source log ID</dt><dd><code>{sourceLogId}</code></dd>
          <dt>Source review state</dt><dd>{sourceReviewState}</dd>
          <dt>Auditor disposition</dt><dd>{labels[review.disposition]}</dd>
          {review.actorId && <><dt>Reviewer ID</dt><dd>{review.actorId}</dd></>}
          {review.decidedAt && <><dt>Decision time</dt><dd><time dateTime={review.decidedAt}>{review.decidedAt}</time></dd></>}
        </dl>
        <form key={review.revision} onSubmit={(event) => {
          event.preventDefault()
          const next = new FormData(event.currentTarget).get('disposition') as Disposition
          onRecord(sourceLogId, next, review.revision)
        }}>
          <label>New disposition
            <select name="disposition" defaultValue={review.disposition}>
              {dispositions.map((value) => <option key={value} value={value}>{labels[value]}</option>)}
            </select>
          </label>
          <button type="submit" aria-label={`Save disposition for ${sourceLogId}`}>Save disposition</button>
        </form>
      </li>)}
    </ul>}
    {onNext && <button type="button" onClick={onNext}>Next page</button>}
  </section>
}
