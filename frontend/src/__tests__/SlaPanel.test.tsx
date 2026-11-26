import { cleanup, render, screen } from '@testing-library/react'
import { afterEach, expect, it, vi } from 'vitest'
import fixture from '../../../fixtures/session-16-sla.json'
import { SlaPanel, type SlaSnapshot } from '../components/SlaPanel'

const detail = { ...fixture.detail, clockStatus: 'ON_TRACK' } satisfies SlaSnapshot

afterEach(() => {
  cleanup()
  vi.useRealTimers()
})

it('shows the same deadline and policy timezone as the offline projection', () => {
  render(<SlaPanel findingId={detail.findingId} snapshot={detail} />)
  const deadline = screen.getByText(fixture.projection.dueAt)
  expect(deadline.getAttribute('datetime')).toBe(fixture.projection.dueAt)
  expect(screen.getByText(fixture.projection.timezone)).toBeTruthy()
  expect(screen.getByText(detail.originalDueAt)).toBeTruthy()
  expect(screen.getByRole('status').textContent).toBe('On track')
  expect(screen.getByText(detail.overrideRationale)).toBeTruthy()
  expect(screen.getByText(detail.asOf)).toBeTruthy()
})

it('retains an authoritative overdue result through clock tampering and out-of-order responses', () => {
  vi.useFakeTimers()
  vi.setSystemTime(new Date('2000-01-01T00:00:00Z'))
  const overdue = {
    ...detail,
    clockStatus: 'OVERDUE',
    asOf: '2026-11-04T13:00:00.000000000Z',
  } satisfies SlaSnapshot
  const { rerender } = render(<SlaPanel findingId={detail.findingId} snapshot={detail} />)
  rerender(<SlaPanel findingId={detail.findingId} snapshot={overdue} />)
  expect(screen.getByRole('status').textContent).toBe('Overdue')
  rerender(<SlaPanel findingId={detail.findingId} snapshot={detail} />)
  expect(screen.getByRole('status').textContent).toBe('Overdue')
  rerender(<SlaPanel findingId={detail.findingId} snapshot={{
    ...detail, revision: '0', asOf: '2026-11-05T00:00:00.000000000Z',
  }} />)
  expect(screen.getByRole('status').textContent).toBe('Overdue')
})

it('hides details on missing, malformed revision or mismatched finding data and keeps rationale inert', () => {
  const rationale = '<em>Text-only approval</em>'
  const { container, rerender } = render(<SlaPanel findingId={detail.findingId} snapshot={{
    ...detail, overrideRationale: rationale,
  }} />)
  expect(screen.getByText(rationale).textContent).toBe(rationale)
  expect(container.querySelector('em')).toBeNull()
  rerender(<SlaPanel findingId={detail.findingId} snapshot={{ ...detail, revision: 'invalid' }} />)
  expect(screen.getByRole('status').textContent).toBe('SLA status unavailable.')
  rerender(<SlaPanel findingId="another-finding" snapshot={detail} />)
  expect(screen.getByRole('status').textContent).toBe('SLA status unavailable.')
  expect(screen.queryByText(rationale)).toBeNull()
})
