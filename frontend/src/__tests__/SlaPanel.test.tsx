import { cleanup, render, screen } from '@testing-library/react'
import { afterEach, expect, it } from 'vitest'
import fixture from '../../../fixtures/session-16-sla.json'
import { SlaPanel, type SlaSnapshot } from '../components/SlaPanel'

const detail = { ...fixture.detail, clockStatus: 'ON_TRACK' } satisfies SlaSnapshot

afterEach(cleanup)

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
