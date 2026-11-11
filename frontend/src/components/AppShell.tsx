import { useEffect, useRef, useState } from 'react'
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import type { Viewer } from '../lib/auth'

export function AppShell({ viewer, onSignOut }: {
  viewer: Viewer
  onSignOut: () => Promise<boolean>
}) {
  const main = useRef<HTMLElement>(null)
  const location = useLocation()
  const navigate = useNavigate()
  const [signingOut, setSigningOut] = useState(false)
  const [logoutError, setLogoutError] = useState(false)

  useEffect(() => {
    main.current?.focus()
  }, [location.pathname])

  async function signOut() {
    if (signingOut) return
    setSigningOut(true)
    setLogoutError(false)
    const done = await onSignOut()
    setSigningOut(false)
    if (done) navigate('/login', { replace: true })
    else setLogoutError(true)
  }

  return (
    <div className="workspace">
      <a href="#main" className="skip-link">Skip to main content</a>
      <header className="topbar">
        <div>
          <span className="wordmark">JudgeIt</span>
          <span className="subtitle">Auditor workspace</span>
        </div>
        <div className="account">
          <span aria-label="Signed in auditor">{viewer.displayName}</span>
          <button type="button" onClick={() => void signOut()} disabled={signingOut}>
            {signingOut ? 'Signing out…' : 'Sign out'}
          </button>
        </div>
      </header>
      <div className="app-layout">
        <nav className="navigation" aria-label="Primary navigation">
          <NavLink to="/evidence">Evidence queue</NavLink>
          <NavLink to="/findings">Findings</NavLink>
          <NavLink to="/reports">Reports</NavLink>
        </nav>
        <main id="main" tabIndex={-1} ref={main}>
          {logoutError && <p className="notice error" role="alert">Sign-out could not be confirmed. Your session may still be active.</p>}
          <Outlet />
        </main>
      </div>
    </div>
  )
}
