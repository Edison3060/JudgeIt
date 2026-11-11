import { afterEach, describe, expect, it, vi } from 'vitest'
import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react'
import { App } from '../App'

const sessionReply = { authenticated: true, displayName: 'Synthetic Auditor', csrfToken: 'A'.repeat(43) }

afterEach(() => {
  cleanup()
  vi.unstubAllGlobals()
  window.history.replaceState({}, '', '/')
})

describe('Session 06 protected shell hostile synthetic fixtures', () => {
  for (const status of [401, 403, 404]) {
    it(`does not render a protected deep link when server replies ${status}`, async () => {
      window.history.pushState({}, '', '/evidence')
      const fetchMock = vi.fn().mockResolvedValue({ status, ok: false })
      vi.stubGlobal('fetch', fetchMock)
      render(<App />)

      expect(await screen.findByRole('heading', { name: 'Audit evidence with a clear chain of custody' })).toBeTruthy()
      expect(window.location.pathname).toBe('/login')
      expect(screen.queryByRole('heading', { name: 'Evidence queue' })).toBeNull()
      expect(screen.getByText(/Sign-in is not enabled yet/)).toBeTruthy()
      expect(fetchMock.mock.calls[0][1]).toMatchObject({ credentials: 'same-origin', cache: 'no-store' })
    })
  }

  it('renders accessible network failure without releasing protected content, then retries', async () => {
    window.history.pushState({}, '', '/evidence')
    const fetchMock = vi.fn()
      .mockRejectedValueOnce(new Error('offline'))
      .mockResolvedValueOnce({ status: 200, ok: true, json: async () => sessionReply })
    vi.stubGlobal('fetch', fetchMock)
    render(<App />)

    expect(await screen.findByRole('alert')).toBeTruthy()
    expect(screen.queryByRole('heading', { name: 'Evidence queue' })).toBeNull()
    fireEvent.click(screen.getByRole('button', { name: 'Try again' }))
    expect(await screen.findByRole('heading', { name: 'Evidence queue' })).toBeTruthy()
    expect(fetchMock).toHaveBeenCalledTimes(2)
  })

  it('does not trust malformed HTTP 200 session fields', async () => {
    window.history.pushState({}, '', '/evidence')
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
      status: 200, ok: true,
      json: async () => ({ authenticated: true, displayName: 'Unverified', csrfToken: 'bad' }),
    }))
    render(<App />)

    expect(await screen.findByRole('alert')).toBeTruthy()
    expect(screen.queryByRole('heading', { name: 'Evidence queue' })).toBeNull()
  })

  it('does not report sign-out when a server refuses to revoke', async () => {
    window.history.pushState({}, '', '/evidence')
    const fetchMock = vi.fn().mockImplementation(async (url: string) =>
      url === '/api/session/logout'
        ? { status: 500, ok: false }
        : { status: 200, ok: true, json: async () => sessionReply })
    vi.stubGlobal('fetch', fetchMock)
    render(<App />)

    expect(await screen.findByRole('heading', { name: 'Evidence queue' })).toBeTruthy()
    fireEvent.click(screen.getByRole('button', { name: 'Sign out' }))
    expect(await screen.findByRole('alert')).toBeTruthy()
    expect(screen.getByText(/Your session may still be active/)).toBeTruthy()
    expect(window.location.pathname).toBe('/evidence')
    expect(fetchMock.mock.calls.some(call => call[0] === '/api/session/logout')).toBe(true)
  })
})
