import { useCallback, useEffect, useState } from 'react'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { AppShell } from './components/AppShell'
import { loadSession, revokeSession, type SessionResult, type Viewer } from './lib/auth'
import { WorkspaceProvider } from './lib/workspace'
import { EvidencePage } from './pages/EvidencePage'
import { FindingDetailPage } from './pages/FindingDetailPage'
import { FindingsPage } from './pages/FindingsPage'
import { ImportsPage } from './pages/ImportsPage'
import { Login } from './pages/Login'
import { Register } from './pages/Register'

type ClientState = SessionResult | { kind: 'loading' }

function EmptyPage({ title, description }: { title: string; description: string }) {
  return (
    <section className="panel">
      <p className="eyebrow">AUDIT WORKSPACE</p>
      <h1>{title}</h1>
      <p role="status" className="muted">{description}</p>
    </section>
  )
}

function PrivateRoutes({ session, retry, signOut }: {
  session: ClientState
  retry: () => void
  signOut: () => Promise<boolean>
}) {
  if (session.kind === 'loading') {
    return (
      <div className="entry">
        <main id="main" tabIndex={-1}>
          <p role="status">Checking your session…</p>
        </main>
      </div>
    )
  }
  if (session.kind === 'error') {
    return (
      <div className="entry">
        <main id="main" className="entry-panel" tabIndex={-1}>
          <h1>Session unavailable</h1>
          <p role="alert">Your session could not be checked. No evidence was loaded.</p>
          <button
            type="button"
            onClick={retry}
            className="mt-4 px-4 py-2 rounded-lg text-sm font-medium bg-primary text-white hover:bg-primary-hover transition-colors"
          >
            Try again
          </button>
        </main>
      </div>
    )
  }
  if (session.kind === 'unauthenticated') return <Navigate to="/login" replace />
  return (
    <WorkspaceProvider viewer={session.viewer}>
      <AppShell viewer={session.viewer} onSignOut={signOut} />
    </WorkspaceProvider>
  )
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

  const handleAuthenticated = useCallback((viewer: Viewer) => {
    setSession({ kind: 'authenticated', viewer })
  }, [])

  const signOut = useCallback(async (): Promise<boolean> => {
    if (session.kind !== 'authenticated') return false
    const result = await revokeSession(session.viewer)
    if (result) setSession({ kind: 'unauthenticated' })
    return result
  }, [session])

  return (
    <BrowserRouter>
      <a
        href="#main"
        className="skip-link entry-skip"
        onClick={event => {
          const main = document.getElementById('main')
          if (main) {
            event.preventDefault()
            main.focus()
          }
        }}
      >
        Skip to main content
      </a>
      <Routes>
        <Route
          path="/login"
          element={<Login session={session} retry={retry} onAuthenticated={handleAuthenticated} />}
        />
        <Route path="/register" element={<Register session={session} />} />
        <Route element={<PrivateRoutes session={session} retry={retry} signOut={signOut} />}>
          <Route path="/evidence" element={<EvidencePage />} />
          <Route path="/evidence/:sourceLogId" element={<EvidencePage />} />
          <Route path="/findings" element={<FindingsPage />} />
          <Route path="/findings/:findingId" element={<FindingDetailPage />} />
          <Route path="/reports" element={<EmptyPage title="Reports" description="No reviewed reports are available." />} />
          <Route path="/imports" element={<ImportsPage />} />
        </Route>
        <Route path="/" element={<Navigate to="/evidence" replace />} />
        <Route
          path="*"
          element={
            <main id="main" className="entry-panel" tabIndex={-1}>
              <h1>Page not found</h1>
              <p>This address has no content.</p>
            </main>
          }
        />
      </Routes>
    </BrowserRouter>
  )
}
