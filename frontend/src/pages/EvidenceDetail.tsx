export interface SourceEvidence {
  readonly sourceLogId: string
  readonly title: string | null
  readonly target: string | null
  readonly description: string | null
  readonly result: string | null
  readonly codeBlock: string | null
  readonly codeLanguage: string | null
  readonly createdAt: string
  readonly reviewState: string
  readonly attachmentFilenames: readonly string[]
}

export function EvidenceDetail({ evidence }: { evidence: SourceEvidence }) {
  return <article className="panel break-words">
    <h1>{evidence.title ?? 'Untitled source log'}</h1>
    <dl>
      <dt>Source log ID</dt><dd><code>{evidence.sourceLogId}</code></dd>
      <dt>Source timestamp</dt><dd>{evidence.createdAt}</dd>
      <dt>Source review state</dt><dd>{evidence.reviewState}</dd>
      <dt>Target</dt><dd>{evidence.target ?? 'No target supplied'}</dd>
    </dl>
    {evidence.description !== null && <>
      <h2>Description</h2>
      <div className="whitespace-pre-wrap">{evidence.description}</div>
    </>}
    {evidence.result !== null && <>
      <h2>Result</h2>
      <div className="whitespace-pre-wrap">{evidence.result}</div>
    </>}
    {evidence.codeBlock !== null && <>
      <h2>Source code</h2>
      {evidence.codeLanguage !== null && <p>{evidence.codeLanguage}</p>}
      <pre className="whitespace-pre-wrap"><code>{evidence.codeBlock}</code></pre>
    </>}
    <h2>Attachments</h2>
    {evidence.attachmentFilenames.length === 0
      ? <p>No attachment references supplied.</p>
      : <>
        <p>Attachment metadata only. File contents are unavailable.</p>
        <ul>{evidence.attachmentFilenames.map((name, index) => <li key={index}>{name}</li>)}</ul>
      </>}
  </article>
}
