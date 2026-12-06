export const CI_JOBS = ['backend', 'frontend', 'semgrep', 'trivy-and-runtime']

export const RELEASE_EVIDENCE = {
  researchArtifact: 'MISSING_AUTHENTIC_RESEARCH_ARTIFACT',
  protectedImport: 'MISSING_PROTECTED_IMPORT_PROOF',
  resolveNative: 'MISSING_NATIVE_RESOLVE_PROOF',
  privateHttps: 'MISSING_PRIVATE_HTTPS_PROOF',
  privacy: 'MISSING_PRIVACY_SIGNOFF',
  operations: 'MISSING_OPERATIONS_PROOF',
  phase11: 'MISSING_PHASE_11_ACCEPTANCE',
  securityReview: 'MISSING_SECURITY_REVIEW',
  releaseReview: 'MISSING_RELEASE_REVIEW',
}

const FIELDS = [
  'schemaVersion', 'candidateSha', 'environment', 'acceptedJrs',
  'contracts', 'fixturePaths', 'migrations', 'pendingDecisions', 'rollbackRef',
  'nextTask', 'ci', 'evidence',
]

const SHA = /^[0-9a-f]{40}$/
const JR = /^JR-(?:00[1-9]|0[1-9][0-9]|1[0-9]{2}|2[0-3][0-9]|240)$/
const LABEL = /^[A-Za-z0-9][A-Za-z0-9._/#-]{0,159}$/

function record(value, keys, requireAll = true) {
  return value !== null && typeof value === 'object' && !Array.isArray(value)
    && Object.keys(value).every(key => keys.includes(key))
    && (!requireAll || keys.every(key => Object.hasOwn(value, key)))
}

function matches(value, pattern) {
  return typeof value === 'string' && pattern.exec(value)?.[0] === value
}

function labels(items, pattern = LABEL) {
  return Array.isArray(items) && items.length <= 240 && new Set(items).size === items.length
    && items.every(item => matches(item, pattern))
}

function ciRecord(value) {
  return record(value, ['sha', 'conclusion', 'runId']) && matches(value.sha, SHA)
    && ['success', 'failure', 'cancelled', 'skipped', 'pending'].includes(value.conclusion)
    && Number.isSafeInteger(value.runId) && value.runId > 0
}

function evidenceRecord(value) {
  return record(value, ['sha', 'reference']) && matches(value.sha, SHA)
    && matches(value.reference, LABEL)
}

function validHandoff(data) {
  return record(data, FIELDS)
    && data.schemaVersion === 'rescore.release-handoff/1'
    && matches(data.candidateSha, SHA)
    && ['synthetic', 'staging'].includes(data.environment)
    && labels(data.acceptedJrs, JR)
    && labels(data.contracts) && data.contracts.length > 0
    && labels(data.fixturePaths)
    && record(data.migrations, ['runtime', 'testOnlyThrough'])
    && labels(data.migrations.runtime, /^V[1-9][0-9]*$/)
    && data.migrations.runtime.length > 0
    && matches(data.migrations.testOnlyThrough, /^V[1-9][0-9]*$/)
    && labels(data.pendingDecisions)
    && matches(data.rollbackRef, LABEL)
    && matches(data.nextTask, LABEL)
    && record(data.ci, CI_JOBS, false) && Object.values(data.ci).every(ciRecord)
    && record(data.evidence, Object.keys(RELEASE_EVIDENCE), false)
    && Object.values(data.evidence).every(evidenceRecord)
}

export function assessRelease(data, expectedSha) {
  if (!matches(expectedSha, SHA) || !validHandoff(data)) {
    return { status: 'BLOCKED', reasons: ['INVALID_HANDOFF'] }
  }
  if (data.candidateSha !== expectedSha) {
    return { status: 'BLOCKED', reasons: ['CANDIDATE_SHA_MISMATCH'] }
  }

  const reasons = []
  if (data.environment !== 'staging') reasons.push('SYNTHETIC_EVIDENCE_ONLY')
  if (data.pendingDecisions.length > 0) reasons.push('UNRESOLVED_DECISIONS')

  for (const job of CI_JOBS) {
    const result = Object.hasOwn(data.ci, job) ? data.ci[job] : null
    if (result?.sha !== expectedSha || result.conclusion !== 'success') {
      reasons.push('CI_GATE_NOT_VERIFIED:' + job)
    }
  }

  for (const [gate, code] of Object.entries(RELEASE_EVIDENCE)) {
    if (!Object.hasOwn(data.evidence, gate) || data.evidence[gate].sha !== expectedSha) {
      reasons.push(code)
    }
  }

  return { status: reasons.length === 0 ? 'REVIEW_REQUIRED' : 'BLOCKED', reasons }
}
