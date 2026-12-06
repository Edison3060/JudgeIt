import { afterEach, describe, expect, it, vi } from 'vitest'
import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { App } from '../App'

const CSRF = 'C'.repeat(43)
const ORG_ID = '11111111-1111-4111-8111-111111111111'
const CLIENT_ID = '22222222-2222-4222-8222-222222222222'
const ENG_ID = '33333333-3333-4333-8333-333333333333'
const LOG_ID = '66666666-6666-4666-8666-666666666666'
const FINDING_ID = '88888888-8888-4888-8888-888888888888'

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

describe('Evidence review and Findings/CVSS/SLA workflow', () => {
  it('displays evidence queue, keeps untrusted markup inert, and updates disposition', async () => {
    window.history.pushState({}, '', '/evidence')
    let disposition = 'PENDING'
    const xssPayload = '<img src=x onerror=alert(1)>'

    const fetchMock = vi.fn().mockImplementation(async (url: string, init?: RequestInit) => {
      if (url === '/api/session') return { status: 200, ok: true, json: async () => AUTH_SESSION }
      if (url === '/api/v1/workspaces') return { status: 200, ok: true, json: async () => WORKSPACE }
      if (url.startsWith(`/api/v1/engagements/${ENG_ID}/evidence?`) || url === `/api/v1/engagements/${ENG_ID}/evidence`) {
        return {
          status: 200,
          ok: true,
          json: async () => [
            {
              sourceLogId: LOG_ID,
              title: 'SQL Injection on Login',
              activityType: 'EXPLOITATION',
              outcome: 'CONFIRMED',
              target: 'https://app.example.test/login',
              authorName: 'Pentester',
              createdAt: '2026-12-06T01:00:00Z',
              reviewState: 'APPROVED',
              tags: ['sqli'],
              attachmentFilenames: ['proof.png'],
              disposition,
              dispositionRevision: 1,
              linkedFindingCount: 0,
              fileSha256: 'a'.repeat(64),
              importedAt: '2026-12-06T02:00:00Z',
            },
          ],
        }
      }
      if (url === `/api/v1/engagements/${ENG_ID}/evidence/${LOG_ID}`) {
        return {
          status: 200,
          ok: true,
          json: async () => ({
            sourceLogId: LOG_ID,
            engagementId: ENG_ID,
            title: 'SQL Injection on Login',
            activityType: 'EXPLOITATION',
            outcome: 'CONFIRMED',
            target: 'https://app.example.test/login',
            toolUsed: 'sqlmap',
            authorName: 'Pentester',
            createdAt: '2026-12-06T01:00:00Z',
            reviewState: 'APPROVED',
            description: xssPayload,
            result: 'Confirmed union select',
            codeBlock: "' OR 1=1--",
            codeLanguage: 'sql',
            tags: ['sqli'],
            attachmentFilenames: ['proof.png'],
            disposition,
            dispositionRevision: 1,
            dispositionHistory: [],
            linkedFindings: [],
            provenance: {
              batchId: '44444444-4444-4444-8444-444444444444',
              sourceFilename: 'export-evidence.json',
              fileSha256: 'a'.repeat(64),
              importedAt: '2026-12-06T02:00:00Z',
            },
          }),
        }
      }
      if (url === `/api/v1/engagements/${ENG_ID}/evidence/${LOG_ID}/disposition` && init?.method === 'PUT') {
        disposition = 'REVIEWED'
        return {
          status: 200,
          ok: true,
          json: async () => ({
            sourceLogId: LOG_ID,
            disposition: 'REVIEWED',
            revision: 2,
            decidedAt: '2026-12-06T03:00:00Z',
          }),
        }
      }
      return { status: 404, ok: false }
    })
    vi.stubGlobal('fetch', fetchMock)

    const { container } = render(<App />)
    fireEvent.click(await screen.findByText('SQL Injection on Login'))
    expect(await screen.findByText(xssPayload)).toBeTruthy()
    expect(container.querySelector('img')).toBeNull()

    fireEvent.change(screen.getByLabelText('Auditor disposition'), { target: { value: 'REVIEWED' } })
    fireEvent.click(screen.getByRole('button', { name: 'Save disposition' }))
    expect(await screen.findByRole('button', { name: 'Promote to Draft Finding' })).toBeTruthy()
    expect(fetchMock.mock.calls.some(call => call[0].endsWith('/disposition'))).toBe(true)
  })

  it('records CVSS v4.0, adds a CWE reference, and transitions finding to FINALIZED with SLA', async () => {
    window.history.pushState({}, '', `/findings/${FINDING_ID}`)
    let finding = {
      findingId: FINDING_ID,
      engagementId: ENG_ID,
      title: 'SQL Injection on Login',
      assetRef: 'app.example.test',
      description: 'Unsanitized query parameter.',
      impact: 'Full DB compromise.',
      remediation: 'Use parameterized queries.',
      status: 'IN_REVIEW',
      revision: 2,
      priority: 'HIGH',
      priorityRationale: null as string | null,
      sourceLogIds: [LOG_ID],
      cvss: null as null | Record<string, unknown>,
      references: [] as Record<string, unknown>[],
      reviewAudit: [],
      priorityAudit: [],
      sla: null as null | Record<string, unknown>,
      createdBy: AUTH_SESSION.userId,
      createdAt: '2026-12-06T02:00:00Z',
      updatedAt: '2026-12-06T02:00:00Z',
    }

    const fetchMock = vi.fn().mockImplementation(async (url: string, init?: RequestInit) => {
      if (url === '/api/session') return { status: 200, ok: true, json: async () => AUTH_SESSION }
      if (url === '/api/v1/workspaces') return { status: 200, ok: true, json: async () => WORKSPACE }
      if (url === `/api/v1/engagements/${ENG_ID}/findings/${FINDING_ID}` && (!init?.method || init.method === 'GET')) {
        return { status: 200, ok: true, json: async () => finding }
      }
      if (url === `/api/v1/engagements/${ENG_ID}/findings/${FINDING_ID}/cvss` && init?.method === 'PUT') {
        finding = {
          ...finding,
          cvss: {
            standardVersion: '4.0',
            vector: 'CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:H/VI:H/VA:N/SC:N/SI:N/SA:N',
            nomenclature: 'CVSS-B',
            baseScore: 9.3,
            score: 9.3,
            severity: 'CRITICAL',
            engine: 'us.springett:cvss-calculator:1.5.1',
            findingRevision: 2,
            recordedAt: '2026-12-06T03:00:00Z',
          },
        }
        return { status: 200, ok: true, json: async () => finding }
      }
      if (url === `/api/v1/engagements/${ENG_ID}/findings/${FINDING_ID}/references` && init?.method === 'POST') {
        finding = {
          ...finding,
          references: [
            {
              type: 'CWE',
              identifier: 'CWE-89',
              source: 'MITRE',
              link: null,
              verifiedOn: '2026-12-06',
            },
          ],
        }
        return { status: 201, ok: true, json: async () => finding }
      }
      if (url === `/api/v1/engagements/${ENG_ID}/findings/${FINDING_ID}/transition` && init?.method === 'POST') {
        finding = {
          ...finding,
          status: 'FINALIZED',
          sla: {
            policyVersion: 1,
            priority: 'CRITICAL',
            timezone: 'UTC',
            startedAt: '2026-12-06T03:00:00Z',
            originalDueAt: '2026-12-13T03:00:00Z',
            effectiveDueAt: '2026-12-13T03:00:00Z',
            extensions: [],
          },
        }
        return { status: 200, ok: true, json: async () => finding }
      }
      return { status: 404, ok: false }
    })
    vi.stubGlobal('fetch', fetchMock)

    render(<App />)
    expect(await screen.findByRole('heading', { name: 'SQL Injection on Login' })).toBeTruthy()

    fireEvent.click(screen.getByRole('button', { name: /Calculate & Save CVSS/i }))
    expect(await screen.findByText('9.3 (CRITICAL)')).toBeTruthy()

    fireEvent.change(screen.getByLabelText('Identifier'), { target: { value: 'CWE-89' } })
    fireEvent.click(screen.getByRole('button', { name: 'Add reference' }))
    expect(await screen.findByText('CWE: CWE-89')).toBeTruthy()

    fireEvent.click(screen.getByRole('button', { name: 'Finalize Finding' }))
    expect(await screen.findByRole('region', { name: 'SLA tracking' })).toBeTruthy()
  })
})
