import { afterEach, describe, expect, it, vi } from 'vitest'
import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { AppShell } from '../components/AppShell'

afterEach(() => {
  cleanup()
  document.documentElement.classList.remove('dark')
  window.localStorage.clear()
})

describe('AppShell layout, theme toggle, and suite navigation', () => {
  it('toggles light/dark theme and persists selection in localStorage', () => {
    render(
      <MemoryRouter initialEntries={['/evidence']}>
        <Routes>
          <Route
            element={
              <AppShell
                viewer={{ displayName: 'Lead Auditor', csrfToken: 'A'.repeat(43) }}
                onSignOut={vi.fn().mockResolvedValue(true)}
              />
            }
          >
            <Route path="/evidence" element={<h1>Evidence queue</h1>} />
          </Route>
        </Routes>
      </MemoryRouter>,
    )

    expect(document.documentElement.classList.contains('dark')).toBe(false)
    const toggle = screen.getByRole('button', { name: 'Switch to dark theme' })
    fireEvent.click(toggle)
    expect(document.documentElement.classList.contains('dark')).toBe(true)
    expect(window.localStorage.getItem('rescore-theme')).toBe('dark')

    const lightToggle = screen.getByRole('button', { name: 'Switch to light theme' })
    fireEvent.click(lightToggle)
    expect(document.documentElement.classList.contains('dark')).toBe(false)
    expect(window.localStorage.getItem('rescore-theme')).toBe('light')
  })

  it('renders suite navigation links and preserves primary nav active class', () => {
    render(
      <MemoryRouter initialEntries={['/findings']}>
        <Routes>
          <Route
            element={
              <AppShell
                viewer={{ displayName: 'Lead Auditor', csrfToken: 'A'.repeat(43) }}
                onSignOut={vi.fn().mockResolvedValue(true)}
              />
            }
          >
            <Route path="/findings" element={<h1>Findings</h1>} />
          </Route>
        </Routes>
      </MemoryRouter>,
    )

    const findingsLink = screen.getByRole('link', { name: 'Findings' })
    expect(findingsLink.classList.contains('active')).toBe(true)
    expect(screen.getByRole('link', { name: 'Research' }).getAttribute('href')).toBe('https://research.weilong.dev')
    expect(screen.getByRole('link', { name: 'Resolve' }).getAttribute('href')).toBe('https://resolve.weilong.dev')
    expect(screen.getByRole('link', { name: 'Result' }).getAttribute('href')).toBe('https://result.weilong.dev')
  })

  it('renders workspace load errors in an alert banner', async () => {
    const fetchSpy = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(
        JSON.stringify({
          ok: false,
          data: null,
          error: { code: 'INTERNAL_ERROR', message: 'Workspace service unavailable' },
        }),
        { status: 500, headers: { 'Content-Type': 'application/json' } },
      ),
    )

    const { WorkspaceProvider } = await import('../lib/workspace')
    render(
      <MemoryRouter initialEntries={['/evidence']}>
        <WorkspaceProvider
          viewer={{
            displayName: 'Lead Auditor',
            csrfToken: 'A'.repeat(43),
            organizationId: 'org-1',
          }}
        >
          <Routes>
            <Route
              element={
                <AppShell
                  viewer={{
                    displayName: 'Lead Auditor',
                    csrfToken: 'A'.repeat(43),
                    organizationId: 'org-1',
                  }}
                  onSignOut={vi.fn().mockResolvedValue(true)}
                />
              }
            >
              <Route path="/evidence" element={<h1>Evidence queue</h1>} />
            </Route>
          </Routes>
        </WorkspaceProvider>
      </MemoryRouter>,
    )

    const alert = await screen.findByRole('alert')
    expect(alert.textContent).toContain('Workspace service unavailable')
    expect(screen.getByRole('button', { name: 'Retry' })).toBeTruthy()
    fetchSpy.mockRestore()
  })

  it('defaults to dark theme when prefers-color-scheme: dark matches and no saved theme exists', async () => {
    const matchMediaMock = vi.fn().mockImplementation((query: string) => ({
      matches: query === '(prefers-color-scheme: dark)',
      media: query,
      onchange: null,
      addListener: vi.fn(),
      removeListener: vi.fn(),
      addEventListener: vi.fn(),
      removeEventListener: vi.fn(),
      dispatchEvent: vi.fn(),
    }))
    vi.stubGlobal('matchMedia', matchMediaMock)

    const { initTheme } = await import('../lib/theme')
    expect(initTheme()).toBe('dark')
    expect(document.documentElement.classList.contains('dark')).toBe(true)

    vi.unstubAllGlobals()
  })
})
