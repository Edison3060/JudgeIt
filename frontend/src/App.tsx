import { useCallback, useEffect, useState } from 'react'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { AppShell } from './components/AppShell'
import { loadSession, revokeSession, type SessionResult } from './lib/auth'
import { Login } from './pages/Login'

type ClientState = SessionResult | { kind: 'loading' }

function EmptyPage({ title, description }: { title: string; description: string }) {
  return <section className="panel">
    <p className="eyebrow">AUDIT WORKSPACE</p>
    <h1>{title}</h1>
    <p role="status" className="muted">{description}</p>
  </section>
}

function PrivateRoutes({ session, retry, signOut }: {
  session: ClientState
  retry: () => void
  signOut: () => Promise<boolean>
}) {
  if (session.kind === 'loading') {
    return <div className="entry"><main id="main" tabIndex={-1}>
      <p role="status">Checking your session…</p>
    </main></div>
  }
  if (session.kind === 'error') {
    return <div className="entry"><main id="main" className="entry-panel" tabIndex={-1}>
      <h1>Session unavailable</h1>
      <p role="alert">Your session could not be checked. No evidence was loaded.</p>
      <button type="button" onClick={retry}>Try again</button>
    </main></div>
  }
  if (session.kind === 'unauthenticated') return <Navigate to="/login" replace />
  return <AppShell viewer={session.viewer} onSignOut={signOut} />
}

export function App() {
  const [session, setSession] = useState<ClientState>({ kind: 'loading' })
  const [attempt, setAttempt] = useState(0)
  const retry = useCallback(() => {
    setSession({ kind: 'loading' })
    setAttempt(value => value + 1)
  }, [])

  useEffect(() => {
    const abort = new AbortController()
    void loadSession(abort.signal).then(result => {
      if (!abort.signal.aborted) setSession(result)
    }).catch(() => {
      if (!abort.signal.aborted) setSession({ kind: 'error' })
    })
    return () => abort.abort()
  }, [attempt])

  const signOut = useCallback(async (): Promise<boolean> => {
    if (session.kind !== 'authenticated') return false
    const result = await revokeSession(session.viewer)
    if (result) setSession({ kind: 'unauthenticated' })
    return result
  }, [session])

  return <BrowserRouter>
    <a href="#main" className="skip-link entry-skip" onClick={event => {
      const main = document.getElementById('main')
      if (main) {
        event.preventDefault()
        main.focus()
      }
    }}>Skip to main content</a>
    <Routes>
      <Route path="/login" element={<Login session={session} retry={retry} />} />
      <Route element={<PrivateRoutes session={session} retry={retry} signOut={signOut} />}>
        <Route path="/evidence" element={<EmptyPage title="Evidence queue" description="No evidence loaded. An authorized import workflow is not available yet." />} />
        <Route path="/findings" element={<EmptyPage title="Findings" description="No findings have been loaded." />} />
        <Route path="/reports" element={<EmptyPage title="Reports" description="No reviewed reports are available." />} />
      </Route>
      <Route path="/" element={<Navigate to="/evidence" replace />} />
      <Route path="*" element={<main id="main" className="entry-panel" tabIndex={-1}><h1>Page not found</h1><p>This address has no content.</p></main>} />
    </Routes>
  </BrowserRouter>
}
