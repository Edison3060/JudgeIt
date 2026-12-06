import { afterEach, describe, expect, it, vi } from 'vitest'
import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { App } from '../App'

const CSRF = 'D'.repeat(43)
const ORG_ID = '11111111-1111-4111-8111-111111111111'
const CLIENT_ID = '22222222-2222-4222-8222-222222222222'
const ENG_ID = '33333333-3333-4333-8333-333333333333'
const REPORT_ID = '99999999-9999-4999-8999-999999999999'
const EXPORT_ID = 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa'

const AUTH_SESSION = {
  authenticated: true,
  userId: '77777777-7777-4777-8777-777777777777',
  email: 'auditor@example.com',
  displayName: 'Lead Auditor',
  organizationId: ORG_ID,
  organizationName: 'Acme Audit',
  role: 'ADMIN',
  csrfToken: CSRF,
}

const WORKSPACE = {
  organizationId: ORG_ID,
  organizationName: 'Acme Audit',
  clients: [
    {
      clientId: CLIENT_ID,
      name: 'Default Client',
      engagements: [
        {
          engagementId: ENG_ID,
          clientId: CLIENT_ID,
          name: 'Initial Engagement',
          sourceEngagementId: 12,
          issuerNamespace: 'research',
          sourceLogCount: 1,
          findingCount: 1,
        },
      ],
    },
  ],
}

afterEach(() => {
  cleanup()
  vi.unstubAllGlobals()
  window.sessionStorage.clear()
  window.history.replaceState({}, '', '/')
})

describe('Reports and Resolve Exports UI', () => {
  it('generates and approves a client PDF report and exposes download link', async () => {
    window.history.pushState({}, '', '/reports')
    const draftReport = {
      reportId: REPORT_ID,
      engagementId: ENG_ID,
      title: 'Q4 Security Report',
      status: 'DRAFT',
      findingCount: 1,
      contentSha256: 'b'.repeat(64),
      createdBy: AUTH_SESSION.userId,
      approvedBy: null,
      createdAt: '2026-12-06T03:00:00Z',
      approvedAt: null,
    }
    const fetchMock = vi.fn().mockImplementation(async (url: string, init?: RequestInit) => {
      if (url === '/api/session') return { status: 200, ok: true, json: async () => AUTH_SESSION }
      if (url === '/api/v1/workspaces') return { status: 200, ok: true, json: async () => WORKSPACE }
      if (url === `/api/v1/engagements/${ENG_ID}/reports` && (!init?.method || init.method === 'GET')) {
        return { status: 200, ok: true, json: async () => [] }
      }
      if (url === `/api/v1/engagements/${ENG_ID}/reports` && init?.method === 'POST') {
        return { status: 201, ok: true, json: async () => draftReport }
      }
      if (url === `/api/v1/engagements/${ENG_ID}/reports/${REPORT_ID}/approve` && init?.method === 'POST') {
        return {
          status: 200,
          ok: true,
          json: async () => ({
            ...draftReport,
            status: 'APPROVED',
            approvedBy: AUTH_SESSION.userId,
            approvedAt: '2026-12-06T03:05:00Z',
          }),
        }
      }
      return { status: 404, ok: false }
    })
    vi.stubGlobal('fetch', fetchMock)

    render(<App />)
    await screen.findByText(/Finalize findings and generate your first report above/)
    fireEvent.click(screen.getByRole('button', { name: 'Generate PDF Report' }))
    expect(await screen.findByText('Q4 Security Report')).toBeTruthy()

    fireEvent.click(screen.getByRole('button', { name: 'Approve Report' }))
    expect(await screen.findByText('APPROVED')).toBeTruthy()
    const downloadLink = screen.getByRole('link', { name: 'Download PDF' })
    expect(downloadLink.getAttribute('href')).toBe(`/api/v1/engagements/${ENG_ID}/reports/${REPORT_ID}/pdf`)
  })

  it('generates a rescore-remediation/1 export and exposes download link for Resolve', async () => {
    window.history.pushState({}, '', '/exports')
    const fetchMock = vi.fn().mockImplementation(async (url: string, init?: RequestInit) => {
      if (url === '/api/session') return { status: 200, ok: true, json: async () => AUTH_SESSION }
      if (url === '/api/v1/workspaces') return { status: 200, ok: true, json: async () => WORKSPACE }
      if (url === `/api/v1/engagements/${ENG_ID}/exports` && (!init?.method || init.method === 'GET')) {
        return { status: 200, ok: true, json: async () => [] }
      }
      if (url === `/api/v1/engagements/${ENG_ID}/exports/remediation` && init?.method === 'POST') {
        return {
          status: 201,
          ok: true,
          json: async () => ({
            exportId: EXPORT_ID,
            engagementId: ENG_ID,
            schemaVersion: 'rescore-remediation/1',
            taskCount: 2,
            payloadSha256: 'c'.repeat(64),
            exportedBy: AUTH_SESSION.userId,
            exportedAt: '2026-12-06T03:10:00Z',
          }),
        }
      }
      return { status: 404, ok: false }
    })
    vi.stubGlobal('fetch', fetchMock)

    render(<App />)
    await screen.findByText(/No remediation exports have been generated/)
    fireEvent.click(screen.getByRole('button', { name: 'Generate Resolve JSON Export' }))
    expect(await screen.findByText('2 remediation tasks')).toBeTruthy()
    const downloadLink = screen.getByRole('link', { name: 'Download JSON for Resolve' })
    expect(downloadLink.getAttribute('href')).toBe(
      `/api/v1/engagements/${ENG_ID}/exports/${EXPORT_ID}/download`,
    )
  })
})
