export interface Viewer {
  displayName: string
  csrfToken: string
}

export type SessionResult =
  | { kind: 'authenticated'; viewer: Viewer }
  | { kind: 'unauthenticated' }
  | { kind: 'error' }

function validViewer(value: unknown): value is { authenticated: true; displayName: string; csrfToken: string } {
  if (value === null || typeof value !== 'object') return false
  const body = value as Record<string, unknown>
  return body.authenticated === true
    && typeof body.displayName === 'string'
    && body.displayName.trim().length > 0
    && body.displayName.length <= 120
    && typeof body.csrfToken === 'string'
    && /^[A-Za-z0-9_-]{43}$/.test(body.csrfToken)
}

export async function loadSession(signal?: AbortSignal): Promise<SessionResult> {
  try {
    const response = await fetch('/api/session', {
      method: 'GET',
      credentials: 'same-origin',
      cache: 'no-store',
      headers: { Accept: 'application/json' },
      signal,
    })
    if ([401, 403, 404].includes(response.status)) return { kind: 'unauthenticated' }
    if (!response.ok) return { kind: 'error' }
    const payload: unknown = await response.json()
    if (!validViewer(payload)) return { kind: 'error' }
    return {
      kind: 'authenticated',
      viewer: { displayName: payload.displayName, csrfToken: payload.csrfToken },
    }
  } catch (error) {
    if (signal?.aborted) throw error
    return { kind: 'error' }
  }
}

export async function revokeSession(viewer: Viewer): Promise<boolean> {
  if (!/^[A-Za-z0-9_-]{43}$/.test(viewer.csrfToken)) return false
  try {
    const response = await fetch('/api/session/logout', {
      method: 'POST',
      credentials: 'same-origin',
      cache: 'no-store',
      headers: { 'X-CSRF-Token': viewer.csrfToken, Accept: 'application/json' },
    })
    return response.status === 204
  } catch {
    return false
  }
}
