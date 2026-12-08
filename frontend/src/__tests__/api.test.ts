import { afterEach, describe, expect, it, vi } from 'vitest'
import { ApiError, apiJson } from '../lib/api'

afterEach(() => {
  vi.restoreAllMocks()
})

describe('apiJson error parsing', () => {
  it('unpacks nested ApiEnvelope error message and code', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(
        JSON.stringify({
          ok: false,
          data: null,
          error: {
            code: 'CONFLICT',
            message: 'Request conflicts with current state',
          },
        }),
        { status: 409, headers: { 'Content-Type': 'application/json' } },
      ),
    )

    await expect(apiJson('/api/v1/workspaces')).rejects.toMatchObject({
      status: 409,
      code: 'CONFLICT',
      message: 'Request conflicts with current state',
    })
  })

  it('falls back to flat {message, code, error} payload strings', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(
        JSON.stringify({
          error: 'BAD_REQUEST',
          message: 'Client name is required',
        }),
        { status: 400, headers: { 'Content-Type': 'application/json' } },
      ),
    )

    let caught: unknown
    try {
      await apiJson('/api/v1/workspaces/clients', { method: 'POST', body: { name: '' } })
    } catch (err) {
      caught = err
    }

    expect(caught).toBeInstanceOf(ApiError)
    expect(caught).toMatchObject({
      status: 400,
      code: 'BAD_REQUEST',
      message: 'Client name is required',
    })
  })

  it('uses status fallback message when body is not JSON', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response('Bad Gateway', { status: 502 }),
    )

    await expect(apiJson('/api/v1/workspaces')).rejects.toMatchObject({
      status: 502,
      code: undefined,
      message: 'Request failed (HTTP 502).',
    })
  })
})
