export interface Viewer {
  displayName: string
  csrfToken: string
  userId?: string
  email?: string
  organizationId?: string
  organizationName?: string
  role?: string
}

export type SessionResult =
  | { kind: 'authenticated'; viewer: Viewer }
  | { kind: 'unauthenticated' }
  | { kind: 'error' }

const CSRF_PATTERN = /^[A-Za-z0-9_-]{43}$/

function optionalString(value: unknown): string | undefined {
  return typeof value === 'string' && value.trim().length > 0 ? value : undefined
}

function parseViewer(value: unknown): Viewer | null {
  if (value === null || typeof value !== 'object') return null
  const body = value as Record<string, unknown>
  if (
    body.authenticated !== true
    || typeof body.displayName !== 'string'
    || body.displayName.trim().length === 0
    || body.displayName.length > 120
    || typeof body.csrfToken !== 'string'
    || !CSRF_PATTERN.test(body.csrfToken)
  ) {
    return null
  }
  return {
    displayName: body.displayName,
    csrfToken: body.csrfToken,
    userId: optionalString(body.userId),
    email: optionalString(body.email),
    organizationId: optionalString(body.organizationId),
    organizationName: optionalString(body.organizationName),
    role: optionalString(body.role),
  }
}

export async function fetchCsrfToken(signal?: AbortSignal): Promise<string> {
  const response = await fetch('/api/auth/csrf', {
    method: 'GET',
    credentials: 'same-origin',
    cache: 'no-store',
    headers: { Accept: 'application/json' },
    signal,
  })
  if (!response.ok) {
    throw new Error('Unable to initialize security token. Please try again.')
  }
  const payload: unknown = await response.json()
  if (
    payload === null
    || typeof payload !== 'object'
    || typeof (payload as Record<string, unknown>).token !== 'string'
    || !CSRF_PATTERN.test((payload as Record<string, unknown>).token as string)
  ) {
    throw new Error('Invalid security token response.')
  }
  return (payload as { token: string }).token
}

export async function registerAccount(input: {
  email: string
  displayName: string
  password: string
  organizationName?: string
}): Promise<string> {
  const csrfToken = await fetchCsrfToken()
  const response = await fetch('/api/auth/register', {
    method: 'POST',
    credentials: 'same-origin',
    cache: 'no-store',
    headers: {
      'Content-Type': 'application/json',
      Accept: 'application/json',
      'X-CSRF-Token': csrfToken,
    },
    body: JSON.stringify({
      email: input.email.trim(),
      displayName: input.displayName.trim(),
      password: input.password,
      organizationName: input.organizationName?.trim() || undefined,
    }),
  })
  if (response.status === 202 || response.ok) {
    const body = (await response.json().catch(() => null)) as { message?: string } | null
    return body?.message || 'Account created. You can now sign in.'
  }
  if (response.status === 400) {
    throw new Error('Please check your email, display name, and password (at least 8 characters).')
  }
  throw new Error('Registration failed. Please try again.')
}

export async function loginAccount(input: {
  email: string
  password: string
}): Promise<Viewer> {
  const csrfToken = await fetchCsrfToken()
  const response = await fetch('/api/auth/login', {
    method: 'POST',
    credentials: 'same-origin',
    cache: 'no-store',
    headers: {
      'Content-Type': 'application/json',
      Accept: 'application/json',
      'X-CSRF-Token': csrfToken,
    },
    body: JSON.stringify({
      email: input.email.trim(),
      password: input.password,
    }),
  })
  if (response.status === 401 || response.status === 403) {
    throw new Error('Invalid email or password.')
  }
  if (response.status === 400) {
    throw new Error('Please enter both your email and password.')
  }
  if (!response.ok) {
    throw new Error('Sign-in failed. Please try again.')
  }
  const payload: unknown = await response.json()
  const viewer = parseViewer(payload)
  if (!viewer) {
    throw new Error('Unexpected session response from server.')
  }
  return viewer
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
    const viewer = parseViewer(payload)
    if (!viewer) return { kind: 'error' }
    return { kind: 'authenticated', viewer }
  } catch (error) {
    if (signal?.aborted) throw error
    return { kind: 'error' }
  }
}

export async function revokeSession(viewer: Viewer): Promise<boolean> {
  if (!CSRF_PATTERN.test(viewer.csrfToken)) return false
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
