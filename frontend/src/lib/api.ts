export interface EngagementSummary {
  engagementId: string
  clientId: string
  name: string
  sourceEngagementId: number | null
  issuerNamespace: string
  sourceLogCount: number
  findingCount: number
}

export interface ClientSummary {
  clientId: string
  name: string
  engagements: EngagementSummary[]
}

export interface WorkspaceView {
  organizationId: string
  organizationName: string
  clients: ClientSummary[]
}

export interface ProductionImportReceipt {
  batchId: string
  eventId: string
  engagementId: string
  sourceEngagementId: number
  sourceFilename: string
  fileSha256: string
  newSourceLogs: number
  reusedSourceLogs: number
  omittedLogs: number
  repeatedFile: boolean
  importedAt: string
  sourceLogIds: string[]
}

export interface ImportBatchSummary {
  batchId: string
  sourceEngagementId: number
  sourceFilename: string
  fileSha256: string
  selectedCount: number
  omittedCount: number
  attemptCount: number
  importedAt: string
}

export class ApiError extends Error {
  readonly status: number
  readonly code?: string

  constructor(status: number, message: string, code?: string) {
    super(message)
    this.status = status
    this.code = code
  }
}

async function parseError(response: Response): Promise<ApiError> {
  const body = (await response.json().catch(() => null)) as
    | { error?: string; message?: string; code?: string }
    | null
  const code = body?.code || body?.error
  const fallback =
    response.status === 409
      ? 'Conflict: this resource or engagement binding already exists.'
      : response.status === 400
        ? 'The request could not be validated. Please check your input.'
        : response.status === 422
          ? 'The request cannot be completed in the current state.'
          : response.status === 403 || response.status === 401
            ? 'You are not authorized to perform this action.'
            : response.status === 404
              ? 'The requested resource was not found.'
              : `Request failed (HTTP ${response.status}).`
  return new ApiError(response.status, body?.message || fallback, code)
}

export async function apiJson<T>(
  path: string,
  options: {
    method?: string
    csrfToken?: string
    body?: unknown
    signal?: AbortSignal
  } = {},
): Promise<T> {
  const method = (options.method ?? 'GET').toUpperCase()
  const headers: Record<string, string> = { Accept: 'application/json' }
  if (options.body !== undefined) {
    headers['Content-Type'] = 'application/json'
  }
  if (method !== 'GET' && method !== 'HEAD' && options.csrfToken) {
    headers['X-CSRF-Token'] = options.csrfToken
  }
  const response = await fetch(path, {
    method,
    credentials: 'same-origin',
    cache: 'no-store',
    headers,
    body: options.body !== undefined ? JSON.stringify(options.body) : undefined,
    signal: options.signal,
  })
  if (!response.ok) {
    throw await parseError(response)
  }
  if (response.status === 204) {
    return undefined as T
  }
  return (await response.json()) as T
}

export function fetchWorkspace(signal?: AbortSignal): Promise<WorkspaceView> {
  return apiJson<WorkspaceView>('/api/v1/workspaces', { signal })
}

export function createClient(csrfToken: string, name: string): Promise<ClientSummary> {
  return apiJson<ClientSummary>('/api/v1/workspaces/clients', {
    method: 'POST',
    csrfToken,
    body: { name },
  })
}

export function createEngagement(
  csrfToken: string,
  input: { clientId: string; name: string; sourceEngagementId?: number | null; issuerNamespace?: string },
): Promise<EngagementSummary> {
  return apiJson<EngagementSummary>('/api/v1/workspaces/engagements', {
    method: 'POST',
    csrfToken,
    body: {
      clientId: input.clientId,
      name: input.name,
      sourceEngagementId: input.sourceEngagementId ?? null,
      issuerNamespace: input.issuerNamespace?.trim() || 'plogit',
    },
  })
}

export function listImports(engagementId: string, signal?: AbortSignal): Promise<ImportBatchSummary[]> {
  return apiJson<ImportBatchSummary[]>(`/api/v1/engagements/${encodeURIComponent(engagementId)}/imports`, {
    signal,
  })
}

export async function uploadImportFile(
  engagementId: string,
  csrfToken: string,
  file: File,
  signal?: AbortSignal,
): Promise<ProductionImportReceipt> {
  const form = new FormData()
  form.append('file', file, file.name)
  const response = await fetch(`/api/v1/engagements/${encodeURIComponent(engagementId)}/imports`, {
    method: 'POST',
    credentials: 'same-origin',
    cache: 'no-store',
    headers: {
      Accept: 'application/json',
      'X-CSRF-Token': csrfToken,
    },
    body: form,
    signal,
  })
  if (!response.ok) {
    throw await parseError(response)
  }
  return (await response.json()) as ProductionImportReceipt
}
