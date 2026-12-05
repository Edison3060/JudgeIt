import { useState } from 'react'
import { createRoot } from 'react-dom/client'
import { App } from '../src/App'
import { Imports } from '../src/pages/Imports'
import { ReviewQueue, type ReviewQueueItem } from '../src/pages/ReviewQueue'
import receipt from '../../fixtures/session-08-receipt.json'
import '../src/styles.css'

const mode = new URLSearchParams(location.search).get('mode')
const title = 'SyntheticEvidence'.repeat(22)
const sourceLogId = receipt.sources[0].sourceLogId

function Workflow() {
  const [items, setItems] = useState<ReviewQueueItem[]>([])
  const [filter, setFilter] = useState<ReviewQueueItem['review']['disposition'] | ''>('')
  return <main id="main" className="entry-panel">
    <Imports submit={async () => {
      if (mode === 'error') return { ok: true }
      setItems([{
        sourceLogId, title, sourceReviewState: 'APPROVED',
        review: { disposition: 'PENDING', revision: 1, actorId: null, decidedAt: null },
      }])
      return receipt
    }} />
    <ReviewQueue items={items.filter(item => !filter || item.review.disposition === filter)}
      filter={filter} onFilter={setFilter}
      onRecord={(id, disposition, revision) => {
        setItems(previous => previous.map(item => item.sourceLogId !== id ? item : {
          ...item, review: { ...item.review, disposition, revision: revision + 1 },
        }))
      }} />
  </main>
}

const root = createRoot(document.getElementById('root')!)
if (mode === 'shell') {
  history.replaceState({}, '', '/evidence')
  window.fetch = async () => Response.json({
    authenticated: true, displayName: 'SyntheticAuditor'.repeat(7), csrfToken: 'A'.repeat(43),
  })
  root.render(<App />)
} else {
  root.render(<Workflow />)
}
