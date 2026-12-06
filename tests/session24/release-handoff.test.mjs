import test from 'node:test'
import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import { assessRelease, CI_JOBS, RELEASE_EVIDENCE } from '../../tools/release-handoff.mjs'

const fixture = JSON.parse(readFileSync(
  new URL('../../contracts/fixtures/session-24/release-handoff-synthetic.json', import.meta.url),
  'utf8',
))
const sha = fixture.candidateSha
const otherSha = 'a'.repeat(40)

function stagingRecord() {
  return {
    ...structuredClone(fixture),
    environment: 'staging',
    pendingDecisions: [],
    ci: Object.fromEntries(CI_JOBS.map(job => [job, { sha, conclusion: 'success', runId: 123 }])),
    evidence: Object.fromEntries(Object.keys(RELEASE_EVIDENCE)
      .map(gate => [gate, { sha, reference: 'TEST-ATTESTATION-01' }])),
  }
}

test('the checked-in handoff returns the complete set of blocking reasons', () => {
  assert.deepEqual(assessRelease(fixture, sha), {
    status: 'BLOCKED',
    reasons: ['SYNTHETIC_EVIDENCE_ONLY', 'UNRESOLVED_DECISIONS',
      ...CI_JOBS.map(job => 'CI_GATE_NOT_VERIFIED:' + job),
      ...Object.values(RELEASE_EVIDENCE)],
  })
})

test('a structurally complete staging packet requires independent review', () => {
  assert.deepEqual(assessRelease(stagingRecord(), sha), {
    status: 'REVIEW_REQUIRED', reasons: [],
  })
})

test('a complete synthetic packet still blocks', () => {
  assert.deepEqual(assessRelease({ ...stagingRecord(), environment: 'synthetic' }, sha), {
    status: 'BLOCKED', reasons: ['SYNTHETIC_EVIDENCE_ONLY'],
  })
})

test('candidate and attestation SHA mismatches cannot inherit readiness', () => {
  assert.deepEqual(assessRelease(stagingRecord(), otherSha), {
    status: 'BLOCKED', reasons: ['CANDIDATE_SHA_MISMATCH'],
  })
  const record = stagingRecord()
  record.ci.backend.sha = otherSha
  record.evidence.researchArtifact.sha = otherSha
  assert.deepEqual(assessRelease(record, sha), {
    status: 'BLOCKED',
    reasons: ['CI_GATE_NOT_VERIFIED:backend', 'MISSING_AUTHENTIC_RESEARCH_ARTIFACT'],
  })
})

test('scanner failure and absent or skipped jobs fail closed', () => {
  const record = stagingRecord()
  record.ci.semgrep.conclusion = 'failure'
  record.ci['trivy-and-runtime'].conclusion = 'skipped'
  delete record.ci.frontend
  assert.deepEqual(assessRelease(record, sha), {
    status: 'BLOCKED', reasons: [
      'CI_GATE_NOT_VERIFIED:frontend', 'CI_GATE_NOT_VERIFIED:semgrep', 'CI_GATE_NOT_VERIFIED:trivy-and-runtime',
    ],
  })
})

test('missing producer, privacy or operational evidence each independently blocks', () => {
  for (const gate of ['researchArtifact', 'privacy', 'operations', 'privateHttps']) {
    const record = stagingRecord()
    delete record.evidence[gate]
    assert.deepEqual(assessRelease(record, sha), {
      status: 'BLOCKED', reasons: [RELEASE_EVIDENCE[gate]],
    })
  }
})

test('malformed references, unsigned extra fields and invalid JRs fail closed', () => {
  const malformed = [
    { ...fixture, acceptedJrs: ['JR-241'] },
    { ...fixture, candidateSha: sha + '\n' },
    { ...fixture, acceptedJrs: ['JR-231', 'JR-231'] },
    { ...fixture, secretToken: 'inert-unit-test-string' },
    { ...fixture, evidence: { privacy: { sha, reference: '../outside' } } },
    { ...fixture, ci: { backend: { sha, conclusion: 'success', runId: 0 } } },
  ]
  for (const value of malformed) {
    assert.deepEqual(assessRelease(value, sha), { status: 'BLOCKED', reasons: ['INVALID_HANDOFF'] })
  }
})
