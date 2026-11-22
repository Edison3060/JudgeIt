import { afterEach, expect, it, vi } from 'vitest'
import { cleanup, fireEvent, render, screen, within } from '@testing-library/react'
import { Imports } from '../pages/Imports'
import receipt from '../../../fixtures/session-08-receipt.json'

afterEach(cleanup)

function selectFile() {
  const file = new File(['{}'], 'sample-evidence.json', { type: 'application/json' })
  fireEvent.change(screen.getByLabelText('PLogIt JSON export'), { target: { files: [file] } })
  return file
}

it('displays accepted and omitted counts, original UUIDs and the committed actor timestamp', async () => {
  const submit = vi.fn().mockResolvedValue(receipt)
  render(<Imports submit={submit} />)
  const file = selectFile()
  fireEvent.click(screen.getByRole('button', { name: 'Import evidence' }))

  const result = await screen.findByRole('region', { name: 'Import receipt' })
  expect(submit).toHaveBeenCalledWith(file, expect.any(AbortSignal))
  expect(within(result).getByRole('status').textContent).toBe('Import recorded.')
  for (const [label, value] of Object.entries({
    'New logs': '2',
    'Reused logs': '0',
    'Omitted upstream': '2',
    'Batch ID': receipt.counts.batchId,
    'PLogIt engagement ID': '42',
    'Import actor ID': receipt.audit.actorId,
    'Recorded at': receipt.audit.attemptedAt,
  })) {
    expect(within(result).getByText(label).nextElementSibling?.textContent).toBe(value)
  }
  expect(within(result).getByText(receipt.sources[0].sourceLogId)).toBeTruthy()
  expect(within(result).getByText(receipt.sources[1].sourceLogId)).toBeTruthy()
  expect(within(result).getByText(/Attachment bytes unavailable/)).toBeTruthy()
  expect(within(result).getByText(/Excluded upstream records/)).toBeTruthy()
  expect(within(result).queryByRole('link')).toBeNull()
})
