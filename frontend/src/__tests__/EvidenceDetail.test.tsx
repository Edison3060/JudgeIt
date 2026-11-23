import { cleanup, render, screen } from '@testing-library/react'
import { afterEach, describe, expect, it } from 'vitest'
import { EvidenceDetail, type SourceEvidence } from '../pages/EvidenceDetail'

const source: SourceEvidence = {
  sourceLogId: '53f2d3a5-2a98-45ca-9ce5-8c78b9b21100',
  title: 'Sample finding',
  target: null,
  createdAt: '2026-11-06T09:00:00+00:00',
  reviewState: 'APPROVED',
  description: 'First line\n\n[reference](https://example.test/report)',
  result: '```text\nSynthetic observation\n```',
  codeBlock: 'line one\n  line two',
  codeLanguage: 'text',
  attachmentFilenames: ['screenshot.png'],
}

afterEach(cleanup)

describe('read-only evidence detail', () => {
  it('retains original text, whitespace and source labels', () => {
    const { container } = render(<EvidenceDetail evidence={source} />)

    expect(screen.getByRole('heading', { name: 'Sample finding' })).toBeTruthy()
    expect(screen.getByText(source.sourceLogId)).toBeTruthy()
    expect(screen.getByText(source.createdAt)).toBeTruthy()
    expect(screen.getByText('APPROVED')).toBeTruthy()
    expect(screen.getByText('No target supplied')).toBeTruthy()
    expect(screen.getByText(/First line/).textContent).toBe(source.description)
    expect(screen.getByText(/Synthetic observation/).textContent).toBe(source.result)
    expect(container.querySelector('pre code')?.textContent).toBe(source.codeBlock)
    expect(screen.getByText('screenshot.png')).toBeTruthy()
    expect(screen.getByText('Attachment metadata only. File contents are unavailable.')).toBeTruthy()
    expect(screen.queryByRole('link')).toBeNull()
    expect(screen.queryByRole('img')).toBeNull()
  })

  it('labels absent media and omits sections for absent text', () => {
    render(<EvidenceDetail evidence={{
      ...source, description: null, result: null, codeBlock: null, attachmentFilenames: [],
    }} />)
    expect(screen.getByText('No attachment references supplied.')).toBeTruthy()
    expect(screen.queryByRole('heading', { name: 'Description' })).toBeNull()
    expect(screen.queryByRole('heading', { name: 'Result' })).toBeNull()
    expect(screen.queryByRole('heading', { name: 'Source code' })).toBeNull()
  })

  it('uses text nodes for markup-like strings and scheme markers', () => {
    const marker = '<img onerror="fixture-marker">'
    const link = '[unsafe marker](javascript:void(0))'
    const { container } = render(<EvidenceDetail evidence={{
      ...source, title: marker, target: link, description: marker + link,
      result: '<script>fixture-marker</script>', codeBlock: marker,
      attachmentFilenames: [marker, link],
    }} />)

    expect(screen.getByRole('heading', { level: 1 }).textContent).toBe(marker)
    expect(container.textContent).toContain(marker + link)
    expect(container.textContent).toContain('<script>fixture-marker</script>')
    expect(container.querySelector('img, a, iframe, script, [onerror], [href], [src]')).toBeNull()
  })
})
