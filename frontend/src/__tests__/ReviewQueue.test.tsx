import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { afterEach, expect, test, vi } from 'vitest'
import { ReviewQueue, type ReviewQueueItem } from '../pages/ReviewQueue'

afterEach(cleanup)

const item: ReviewQueueItem = {
  sourceLogId: '00000000-0000-0000-0000-000000000001',
  title: 'Synthetic evidence',
  sourceReviewState: 'APPROVED',
  review: {
    disposition: 'REVIEWED',
    revision: 1,
    actorId: '00000000-0000-0000-0000-000000000002',
    decidedAt: '2026-11-23T00:00:00Z',
  },
}

test('shows independent review and source states and submits a versioned reopen', () => {
  const onFilter = vi.fn()
  const onRecord = vi.fn()
  const onNext = vi.fn()
  render(<ReviewQueue items={[item]} filter="" onFilter={onFilter} onRecord={onRecord} onNext={onNext} />)
  expect(screen.getByText('APPROVED')).toBeTruthy()
  expect(screen.getByText(item.review.actorId!)).toBeTruthy()
  expect(screen.getByText(item.review.decidedAt!).getAttribute('datetime')).toBe(item.review.decidedAt)
  fireEvent.change(screen.getByLabelText('Filter by disposition'), { target: { value: 'REVIEWED' } })
  expect(onFilter).toHaveBeenCalledWith('REVIEWED')
  fireEvent.change(screen.getByLabelText('New disposition'), { target: { value: 'PENDING' } })
  fireEvent.click(screen.getByRole('button', { name: `Save disposition for ${item.sourceLogId}` }))
  expect(onRecord).toHaveBeenCalledWith(item.sourceLogId, 'PENDING', 1)
  fireEvent.click(screen.getByRole('button', { name: 'Next page' }))
  expect(onNext).toHaveBeenCalledOnce()
})
