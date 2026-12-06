import { afterEach, expect, it, vi } from 'vitest'
import { cleanup, fireEvent, render, screen, within } from '@testing-library/react'
import { Imports } from '../pages/Imports'
import receipt from '../../../fixtures/session-08-receipt.json'
import incompleteReceipt from '../../../fixtures/session-08-invalid-receipt.json'

afterEach(cleanup)

function selectFile() {
  const file = new File(['{}'], 'sample-evidence.json', { type: 'application/json' })
  fireEvent.change(screen.getByLabelText('Research JSON export'), { target: { files: [file] } })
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
    'Research engagement ID': '42',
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


it('clears earlier success and refuses to display an incomplete response', async () => {
  const submit = vi.fn().mockResolvedValueOnce(receipt).mockResolvedValueOnce(incompleteReceipt)
  render(<Imports submit={submit} />)
  selectFile()
  const button = screen.getByRole('button', { name: 'Import evidence' })
  fireEvent.click(button)
  await screen.findByRole('region', { name: 'Import receipt' })

  fireEvent.click(button)
  expect(screen.queryByRole('region', { name: 'Import receipt' })).toBeNull()
  expect((await screen.findByRole('alert')).textContent)
    .toBe('The import could not be confirmed. No receipt is available.')
  expect(screen.queryByText('Import recorded.')).toBeNull()
  expect(screen.queryByText(receipt.audit.actorId)).toBeNull()
})

it('uses bounded filename validation and shows a generic failure when the import rejects', async () => {
  const submit = vi.fn().mockRejectedValue(new Error('INTERNAL DETAIL'))
  render(<Imports submit={submit} />)
  const input = screen.getByLabelText('Research JSON export')
  const unsafe = new File(['{}'], 'upload.js.json')
  fireEvent.change(input, { target: { files: [unsafe] } })
  const button = screen.getByRole('button', { name: 'Import evidence' })
  fireEvent.click(button)
  expect(screen.getByRole('alert').textContent).toContain('Choose a nonempty JSON file')
  expect(submit).not.toHaveBeenCalled()

  selectFile()
  fireEvent.click(button)
  expect((await screen.findByRole('alert')).textContent)
    .toBe('The import could not be confirmed. No receipt is available.')
  expect(screen.queryByText('INTERNAL DETAIL')).toBeNull()
  expect(screen.queryByRole('region', { name: 'Import receipt' })).toBeNull()
})
