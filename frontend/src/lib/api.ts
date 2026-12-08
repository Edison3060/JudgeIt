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

export type EvidenceDisposition = 'PENDING' | 'REVIEWED' | 'LINKED' | 'NOT_ACTIONABLE'

export interface EvidenceSummary {
  sourceLogId: string
  title: string | null
  activityType: string | null
  outcome: string | null
  target: string | null
  authorName: string | null
  createdAt: string
  reviewState: string
  tags: string[]
  attachmentFilenames: string[]
  disposition: EvidenceDisposition
  dispositionRevision: number
  linkedFindingCount: number
  fileSha256: string
  importedAt: string
}

export interface DispositionHistoryEntry {
  revision: number
  disposition: EvidenceDisposition
  actorId: string
  decidedAt: string
}

export interface LinkedFindingSummary {
  findingId: string
  title: string
  status: string
}

export interface ProvenanceInfo {
  batchId: string
  sourceFilename: string
  fileSha256: string
  importedAt: string
}

export interface EvidenceDetailView {
  sourceLogId: string
  engagementId: string
  title: string | null
  activityType: string | null
  outcome: string | null
  target: string | null
  toolUsed: string | null
  authorName: string | null
  createdAt: string
  reviewState: string
  description: string | null
  result: string | null
  codeBlock: string | null
  codeLanguage: string | null
  tags: string[]
  attachmentFilenames: string[]
  disposition: EvidenceDisposition
  dispositionRevision: number
  dispositionHistory: DispositionHistoryEntry[]
  linkedFindings: LinkedFindingSummary[]
  provenance: ProvenanceInfo
}

export interface DispositionView {
  sourceLogId: string
  disposition: EvidenceDisposition
  revision: number
  decidedAt: string
}

export type FindingStatus = 'DRAFT' | 'IN_REVIEW' | 'FINALIZED' | 'WITHDRAWN'
export type FindingPriority = 'CRITICAL' | 'HIGH' | 'MEDIUM' | 'LOW'

export interface CvssView {
  standardVersion: string
  vector: string
  nomenclature: string
  baseScore: number
  score: number
  severity: string
  engine: string
  findingRevision: number
  recordedAt: string
}

export interface ReferenceView {
  type: string
  identifier: string
  source: string
  link: string | null
  verifiedOn: string
}

export interface ReviewAuditEntry {
  revision: number
  actorId: string
  priorStatus: string
  resultStatus: string
  recordedAt: string
}

export interface PriorityAuditEntry {
  findingRevision: number
  priorPriority: string | null
  priority: string
  rationale: string
  recordedBy: string
  recordedAt: string
}

export interface SlaExtensionEntry {
  revision: number
  priorDueAt: string
  dueAt: string
  actorId: string
  rationale: string
  recordedAt: string
}

export interface SlaView {
  policyVersion: number
  priority: string
  timezone: string
  startedAt: string
  originalDueAt: string
  effectiveDueAt: string
  extensions: SlaExtensionEntry[]
}

export interface FindingSummary {
  findingId: string
  engagementId: string
  title: string
  assetRef: string
  status: FindingStatus
  revision: number
  priority: string | null
  cvssScore: number | null
  severity: string | null
  effectiveDueAt: string | null
  sourceLogCount: number
  referenceCount: number
  createdAt: string
  updatedAt: string
}

export interface FindingDetail {
  findingId: string
  engagementId: string
  title: string
  assetRef: string
  description: string
  impact: string
  remediation: string
  status: FindingStatus
  revision: number
  priority: string | null
  priorityRationale: string | null
  sourceLogIds: string[]
  cvss: CvssView | null
  references: ReferenceView[]
  reviewAudit: ReviewAuditEntry[]
  priorityAudit: PriorityAuditEntry[]
  sla: SlaView | null
  createdBy: string
  createdAt: string
  updatedAt: string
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

interface ApiErrorBody {
  error?: string | { code?: string; message?: string } | null
  message?: string
  code?: string
}

async function parseError(response: Response): Promise<ApiError> {
  const body = (await response.json().catch(() => null)) as ApiErrorBody | null
  const nestedError =
    body?.error && typeof body.error === 'object' ? body.error : null
  const code =
    (typeof nestedError?.code === 'string' && nestedError.code) ||
    (typeof body?.code === 'string' && body.code) ||
    (typeof body?.error === 'string' && body.error) ||
    undefined
  const serverMessage =
    (typeof nestedError?.message === 'string' && nestedError.message) ||
    (typeof body?.message === 'string' && body.message) ||
    undefined
  const fallback =
    response.status === 409
      ? 'Conflict: this resource or state transition is not allowed.'
      : response.status === 400
        ? 'The request could not be validated. Please check your input.'
        : response.status === 422
          ? 'The request cannot be completed in the current state.'
          : response.status === 403 || response.status === 401
            ? 'You are not authorized to perform this action.'
            : response.status === 404
              ? 'The requested resource was not found.'
              : `Request failed (HTTP ${response.status}).`
  return new ApiError(response.status, serverMessage || fallback, code)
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
      issuerNamespace: input.issuerNamespace?.trim() || 'research',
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

export function listEvidence(
  engagementId: string,
  disposition?: EvidenceDisposition | '',
  signal?: AbortSignal,
): Promise<EvidenceSummary[]> {
  const query = disposition ? `?disposition=${encodeURIComponent(disposition)}` : ''
  return apiJson<EvidenceSummary[]>(
    `/api/v1/engagements/${encodeURIComponent(engagementId)}/evidence${query}`,
    { signal },
  )
}

export function getEvidenceDetail(
  engagementId: string,
  sourceLogId: string,
  signal?: AbortSignal,
): Promise<EvidenceDetailView> {
  return apiJson<EvidenceDetailView>(
    `/api/v1/engagements/${encodeURIComponent(engagementId)}/evidence/${encodeURIComponent(sourceLogId)}`,
    { signal },
  )
}

export function updateEvidenceDisposition(
  engagementId: string,
  sourceLogId: string,
  csrfToken: string,
  disposition: EvidenceDisposition,
): Promise<DispositionView> {
  return apiJson<DispositionView>(
    `/api/v1/engagements/${encodeURIComponent(engagementId)}/evidence/${encodeURIComponent(sourceLogId)}/disposition`,
    {
      method: 'PUT',
      csrfToken,
      body: { disposition },
    },
  )
}

export function listFindings(engagementId: string, signal?: AbortSignal): Promise<FindingSummary[]> {
  return apiJson<FindingSummary[]>(
    `/api/v1/engagements/${encodeURIComponent(engagementId)}/findings`,
    { signal },
  )
}

export function createFinding(
  engagementId: string,
  csrfToken: string,
  input: {
    title: string
    assetRef: string
    description: string
    impact: string
    remediation: string
    sourceLogIds: string[]
    cvssVector?: string
    priority?: string
    priorityRationale?: string
  },
): Promise<FindingDetail> {
  return apiJson<FindingDetail>(
    `/api/v1/engagements/${encodeURIComponent(engagementId)}/findings`,
    {
      method: 'POST',
      csrfToken,
      body: input,
    },
  )
}

export function getFinding(
  engagementId: string,
  findingId: string,
  signal?: AbortSignal,
): Promise<FindingDetail> {
  return apiJson<FindingDetail>(
    `/api/v1/engagements/${encodeURIComponent(engagementId)}/findings/${encodeURIComponent(findingId)}`,
    { signal },
  )
}

export function updateDraftFinding(
  engagementId: string,
  findingId: string,
  csrfToken: string,
  input: {
    title: string
    assetRef: string
    description: string
    impact: string
    remediation: string
    sourceLogIds: string[]
  },
): Promise<FindingDetail> {
  return apiJson<FindingDetail>(
    `/api/v1/engagements/${encodeURIComponent(engagementId)}/findings/${encodeURIComponent(findingId)}`,
    {
      method: 'PUT',
      csrfToken,
      body: input,
    },
  )
}

export function recordFindingCvss(
  engagementId: string,
  findingId: string,
  csrfToken: string,
  vector: string,
): Promise<FindingDetail> {
  return apiJson<FindingDetail>(
    `/api/v1/engagements/${encodeURIComponent(engagementId)}/findings/${encodeURIComponent(findingId)}/cvss`,
    {
      method: 'PUT',
      csrfToken,
      body: { vector },
    },
  )
}

export function addFindingReference(
  engagementId: string,
  findingId: string,
  csrfToken: string,
  type: 'CVE' | 'CWE' | 'OWASP',
  identifier: string,
): Promise<FindingDetail> {
  return apiJson<FindingDetail>(
    `/api/v1/engagements/${encodeURIComponent(engagementId)}/findings/${encodeURIComponent(findingId)}/references`,
    {
      method: 'POST',
      csrfToken,
      body: { type, identifier },
    },
  )
}

export function overrideFindingPriority(
  engagementId: string,
  findingId: string,
  csrfToken: string,
  priority: FindingPriority,
  rationale: string,
): Promise<FindingDetail> {
  return apiJson<FindingDetail>(
    `/api/v1/engagements/${encodeURIComponent(engagementId)}/findings/${encodeURIComponent(findingId)}/priority`,
    {
      method: 'PUT',
      csrfToken,
      body: { priority, rationale },
    },
  )
}

export function transitionFindingStatus(
  engagementId: string,
  findingId: string,
  csrfToken: string,
  targetStatus: FindingStatus,
): Promise<FindingDetail> {
  return apiJson<FindingDetail>(
    `/api/v1/engagements/${encodeURIComponent(engagementId)}/findings/${encodeURIComponent(findingId)}/transition`,
    {
      method: 'POST',
      csrfToken,
      body: { targetStatus },
    },
  )
}

export function extendFindingSla(
  engagementId: string,
  findingId: string,
  csrfToken: string,
  dueAt: string,
  rationale: string,
): Promise<FindingDetail> {
  return apiJson<FindingDetail>(
    `/api/v1/engagements/${encodeURIComponent(engagementId)}/findings/${encodeURIComponent(findingId)}/sla/extensions`,
    {
      method: 'POST',
      csrfToken,
      body: { dueAt, rationale },
    },
  )
}

export interface ReportSummary {
  reportId: string
  engagementId: string
  title: string
  status: 'DRAFT' | 'APPROVED'
  findingCount: number
  contentSha256: string
  createdBy: string
  approvedBy: string | null
  createdAt: string
  approvedAt: string | null
}

export interface RemediationExportSummary {
  exportId: string
  engagementId: string
  schemaVersion: string
  taskCount: number
  payloadSha256: string
  exportedBy: string
  exportedAt: string
}

export function listReports(engagementId: string, signal?: AbortSignal): Promise<ReportSummary[]> {
  return apiJson<ReportSummary[]>(
    `/api/v1/engagements/${encodeURIComponent(engagementId)}/reports`,
    { signal },
  )
}

export function generateReport(
  engagementId: string,
  csrfToken: string,
  input: {
    title?: string
    executiveSummary?: string
    scope?: string
    methodology?: string
    limitations?: string
  },
): Promise<ReportSummary> {
  return apiJson<ReportSummary>(
    `/api/v1/engagements/${encodeURIComponent(engagementId)}/reports`,
    {
      method: 'POST',
      csrfToken,
      body: input,
    },
  )
}

export function approveReport(
  engagementId: string,
  reportId: string,
  csrfToken: string,
): Promise<ReportSummary> {
  return apiJson<ReportSummary>(
    `/api/v1/engagements/${encodeURIComponent(engagementId)}/reports/${encodeURIComponent(reportId)}/approve`,
    {
      method: 'POST',
      csrfToken,
    },
  )
}

export function reportPdfUrl(engagementId: string, reportId: string): string {
  return `/api/v1/engagements/${encodeURIComponent(engagementId)}/reports/${encodeURIComponent(reportId)}/pdf`
}

export function listExports(
  engagementId: string,
  signal?: AbortSignal,
): Promise<RemediationExportSummary[]> {
  return apiJson<RemediationExportSummary[]>(
    `/api/v1/engagements/${encodeURIComponent(engagementId)}/exports`,
    { signal },
  )
}

export function createRemediationExport(
  engagementId: string,
  csrfToken: string,
  input: { producerNamespace?: string; recipientTenantId?: string },
): Promise<RemediationExportSummary> {
  return apiJson<RemediationExportSummary>(
    `/api/v1/engagements/${encodeURIComponent(engagementId)}/exports/remediation`,
    {
      method: 'POST',
      csrfToken,
      body: {
        producerNamespace: input.producerNamespace?.trim() || undefined,
        recipientTenantId: input.recipientTenantId?.trim() || undefined,
      },
    },
  )
}

export function remediationExportDownloadUrl(engagementId: string, exportId: string): string {
  return `/api/v1/engagements/${encodeURIComponent(engagementId)}/exports/${encodeURIComponent(exportId)}/download`
}
