import { openSync, closeSync, readSync } from 'node:fs'
import { assessRelease } from '../tools/release-handoff.mjs'

const MAX_BYTES = 64 * 1024

function readHandoff(filename) {
  const file = openSync(filename, 'r')
  try {
    const data = Buffer.alloc(MAX_BYTES + 1)
    let offset = 0
    while (offset < data.length) {
      const count = readSync(file, data, offset, data.length - offset, null)
      if (count === 0) break
      offset += count
    }
    if (offset > MAX_BYTES) throw new Error('HANDOFF_TOO_LARGE')
    return JSON.parse(new TextDecoder('utf-8', { fatal: true }).decode(data.subarray(0, offset)))
  } finally {
    closeSync(file)
  }
}

let result
try {
  if (process.argv.length !== 4) throw new Error('INVALID_HANDOFF')
  result = assessRelease(readHandoff(process.argv[2]), process.argv[3])
} catch {
  result = { status: 'BLOCKED', reasons: ['INVALID_HANDOFF'] }
}
console.log(JSON.stringify(result))
process.exitCode = result.status === 'REVIEW_REQUIRED' ? 3 : 1
