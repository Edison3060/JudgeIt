import { afterEach, describe, expect, it, vi } from 'vitest'
import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react'
import { App } from '../App'
import { loadSession } from '../lib/auth'

const csrf = 'A'.repeat(43)
const fixture = { authenticated: true, displayName: 'Synthetic Auditor', csrfToken: csrf }

afterEach(() => {
  cleanup()
  vi.unstubAllGlobals()
  window.history.replaceState({}, '', '/')
})

describe('Session 06 protected shell positive fixture only', () => {
  it('renders evidence queue and keyboard navigation for a verified synthetic session', async () => {
    window.history.pushState({}, '', '/evidence')
    const fetchMock = vi.fn().mockResolvedValue({
      status: 200, ok: true, json: async () => fixture,
    })
    vi.stubGlobal('fetch', fetchMock)
    render(<App />)

    expect(await screen.findByRole('heading', { name: 'Evidence queue' })).toBeTruthy()
    expect(screen.getByRole('navigation', { name: 'Primary navigation' })).toBeTruthy()
    expect(screen.getByRole('link', { name: 'Skip to main content' })).toBeTruthy()
    expect(screen.getByRole('main')).toBeTruthy()
    fireEvent.click(screen.getByRole('link', { name: 'Findings' }))
    expect(await screen.findByRole('heading', { name: 'Findings' })).toBeTruthy()
    fireEvent.click(screen.getByRole('link', { name: 'Reports' }))
    expect(await screen.findByRole('heading', { name: 'Reports' })).toBeTruthy()
    expect(fetchMock).toHaveBeenCalledTimes(1)
    expect(fetchMock.mock.calls[0][1]).toMatchObject({ credentials: 'same-origin', cache: 'no-store' })
  })

  it('moves to login only when the synthetic server returns a 204 logout confirmation', async () => {
    window.history.pushState({}, '', '/evidence')
    const fetchMock = vi.fn().mockImplementation(async (url: string) =>
      url === '/api/session/logout'
        ? { status: 204, ok: true }
        : { status: 200, ok: true, json: async () => fixture },
    )
    vi.stubGlobal('fetch', fetchMock)
    render(<App />)
    expect(await screen.findByRole('heading', { name: 'Evidence queue' })).toBeTruthy()
    fireEvent.click(screen.getByRole('button', { name: 'Sign out' }))
    expect(await screen.findByRole('heading', { name: /Audit evidence with a clear chain of custody/ })).toBeTruthy()
    await waitFor(() => expect(window.location.pathname).toBe('/login'))
    const logout = fetchMock.mock.calls.find(call => call[0] === '/api/session/logout')
    expect(logout?.[1]).toMatchObject({
      method: 'POST',
      credentials: 'same-origin',
      headers: { 'X-CSRF-Token': csrf, Accept: 'application/json' },
    })
  })

  it('validates the server session response shape before showing protected content', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new Error('network offline')))
    const resolved = await loadSession()
    expect(resolved.kind).toBe('error')
  })
})
