import { afterEach, describe, expect, it, vi } from 'vitest'
import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react'
import { App } from '../App'

const CSRF = 'B'.repeat(43)
const ORG_ID = '11111111-1111-4111-8111-111111111111'
const CLIENT_ID = '22222222-2222-4222-8222-222222222222'
const ENG_ID = '33333333-3333-4333-8333-333333333333'
const BATCH_ID = '44444444-4444-4444-8444-444444444444'
const EVENT_ID = '55555555-5555-4555-8555-555555555555'
const LOG_ID = '66666666-6666-4666-8666-666666666666'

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
          sourceEngagementId: null,
          issuerNamespace: 'research',
          sourceLogCount: 0,
          findingCount: 0,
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

describe('Production Auth, Workspace switcher, and Research Imports page', () => {
  it('signs in with CSRF bootstrap and loads workspace engagement switcher', async () => {
    window.history.pushState({}, '', '/login')
    const fetchMock = vi.fn().mockImplementation(async (url: string, init?: RequestInit) => {
      if (url === '/api/session') return { status: 403, ok: false }
      if (url === '/api/auth/csrf') {
        return { status: 200, ok: true, json: async () => ({ headerName: 'X-CSRF-Token', token: CSRF }) }
      }
      if (url === '/api/auth/login' && init?.method === 'POST') {
        return { status: 200, ok: true, json: async () => AUTH_SESSION }
      }
      if (url === '/api/v1/workspaces') {
        return { status: 200, ok: true, json: async () => WORKSPACE }
      }
      return { status: 404, ok: false }
    })
    vi.stubGlobal('fetch', fetchMock)

    render(<App />)
    const emailInput = await screen.findByLabelText('Email')
    fireEvent.change(emailInput, { target: { value: 'auditor@example.com' } })
    fireEvent.change(screen.getByLabelText('Password'), { target: { value: 'CorrectHorse123!' } })
    fireEvent.click(screen.getByRole('button', { name: 'Sign in' }))

    expect(await screen.findByRole('heading', { name: 'Evidence queue' })).toBeTruthy()
    const select = await screen.findByLabelText('Active engagement')
    expect((select as HTMLSelectElement).value).toBe(ENG_ID)

    const loginCall = fetchMock.mock.calls.find(call => call[0] === '/api/auth/login')
    expect(loginCall?.[1]).toMatchObject({
      method: 'POST',
      credentials: 'same-origin',
      headers: { 'X-CSRF-Token': CSRF, 'Content-Type': 'application/json' },
    })
  })

  it('registers a new auditor account with CSRF token and redirects to login', async () => {
    window.history.pushState({}, '', '/register')
    const fetchMock = vi.fn().mockImplementation(async (url: string, init?: RequestInit) => {
      if (url === '/api/session') return { status: 403, ok: false }
      if (url === '/api/auth/csrf') {
        return { status: 200, ok: true, json: async () => ({ headerName: 'X-CSRF-Token', token: CSRF }) }
      }
      if (url === '/api/auth/register' && init?.method === 'POST') {
        return {
          status: 202,
          ok: true,
          json: async () => ({ message: 'Account created. You can now sign in.' }),
        }
      }
      return { status: 404, ok: false }
    })
    vi.stubGlobal('fetch', fetchMock)

    render(<App />)
    fireEvent.change(await screen.findByLabelText('Display name'), { target: { value: 'New Auditor' } })
    fireEvent.change(screen.getByLabelText('Email'), { target: { value: 'new@example.com' } })
    fireEvent.change(screen.getByLabelText('Password'), { target: { value: 'StrongPass123!' } })
    fireEvent.change(screen.getByLabelText('Confirm password'), { target: { value: 'StrongPass123!' } })
    fireEvent.click(screen.getByRole('button', { name: 'Create account' }))

    expect(await screen.findByText('Account created. You can now sign in.')).toBeTruthy()
    await waitFor(() => expect(window.location.pathname).toBe('/login'))
  })

  it('uploads a Research JSON file on /imports and renders receipt and batch history', async () => {
    window.history.pushState({}, '', '/imports')
    let uploaded = false
    const fetchMock = vi.fn().mockImplementation(async (url: string, init?: RequestInit) => {
      if (url === '/api/session') return { status: 200, ok: true, json: async () => AUTH_SESSION }
      if (url === '/api/v1/workspaces') return { status: 200, ok: true, json: async () => WORKSPACE }
      if (url === `/api/v1/engagements/${ENG_ID}/imports` && (!init?.method || init.method === 'GET')) {
        return {
          status: 200,
          ok: true,
          json: async () =>
            uploaded
              ? [
                  {
                    batchId: BATCH_ID,
                    sourceEngagementId: 12,
                    sourceFilename: 'q4.audit-evidence.json',
                    fileSha256: 'a'.repeat(64),
                    selectedCount: 1,
                    omittedCount: 0,
                    attemptCount: 1,
                    importedAt: '2026-12-06T07:00:00Z',
                  },
                ]
              : [],
        }
      }
      if (url === `/api/v1/engagements/${ENG_ID}/imports` && init?.method === 'POST') {
        uploaded = true
        return {
          status: 201,
          ok: true,
          json: async () => ({
            batchId: BATCH_ID,
            eventId: EVENT_ID,
            engagementId: ENG_ID,
            sourceEngagementId: 12,
            sourceFilename: 'q4.audit-evidence.json',
            fileSha256: 'a'.repeat(64),
            newSourceLogs: 1,
            reusedSourceLogs: 0,
            omittedLogs: 0,
            repeatedFile: false,
            importedAt: '2026-12-06T07:00:00Z',
            sourceLogIds: [LOG_ID],
          }),
        }
      }
      return { status: 404, ok: false }
    })
    vi.stubGlobal('fetch', fetchMock)

    render(<App />)
    expect(await screen.findByRole('heading', { name: 'Import Research evidence' })).toBeTruthy()
    const file = new File(['{"engagementId":12}'], 'q4.audit-evidence.json', { type: 'application/json' })
    const input = document.querySelector('input[type="file"]') as HTMLInputElement
    fireEvent.change(input, { target: { files: [file] } })
    fireEvent.click(screen.getByRole('button', { name: 'Import evidence' }))

    expect(await screen.findByRole('region', { name: 'Import receipt' })).toBeTruthy()
    expect(screen.getByText('Import recorded')).toBeTruthy()
    expect(await screen.findByText('q4.audit-evidence.json')).toBeTruthy()
  })
})
