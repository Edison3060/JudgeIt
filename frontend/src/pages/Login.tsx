import { Navigate } from 'react-router-dom'
import type { SessionResult } from '../lib/auth'

export function Login({ session, retry }: {
  session: SessionResult | { kind: 'loading' }
  retry: () => void
}) {
  if (session.kind === 'authenticated') return <Navigate to="/evidence" replace />

  return (
    <div className="entry">
      <main id="main" className="entry-panel" tabIndex={-1}>
        <p className="eyebrow">JUDGEIT · AUDITOR</p>
        <h1>Audit evidence with a clear chain of custody</h1>
        {session.kind === 'loading' ? (
          <p role="status" aria-live="polite">Checking your session…</p>
        ) : session.kind === 'error' ? (
          <div role="alert" className="notice error">
            <p>We cannot verify your session right now. No evidence was loaded.</p>
            <button type="button" onClick={retry}>Try again</button>
          </div>
        ) : (
          <div role="status" className="notice">
            <p>Sign-in is not enabled yet. An administrator must configure secure authentication.</p>
          </div>
        )}
        <p className="muted">This preview does not accept passwords or grant access to findings.</p>
      </main>
    </div>
  )
}
