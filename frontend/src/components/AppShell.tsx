import { useEffect, useLayoutEffect, useRef, useState, type FormEvent } from 'react'
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import type { Viewer } from '../lib/auth'
import { useTheme } from '../lib/theme'
import { useWorkspace } from '../lib/workspace'
import { ThemeIcon } from './ThemeIcon'

const SUITE_LINKS = [
  { name: 'Research', subtitle: 'Logging', href: 'https://research.weilong.dev', current: false },
  { name: 'Rescore', subtitle: 'Findings', href: 'https://rescore.weilong.dev', current: true },
  { name: 'Resolve', subtitle: 'Remediation', href: 'https://resolve.weilong.dev', current: false },
  { name: 'Result', subtitle: 'Executive', href: 'https://result.weilong.dev', current: false },
] as const

function pageLabel(pathname: string): string {
  if (pathname.startsWith('/findings')) return 'Findings'
  if (pathname.startsWith('/reports')) return 'Reports'
  if (pathname.startsWith('/imports')) return 'Imports'
  if (pathname.startsWith('/exports')) return 'Resolve Exports'
  return 'Evidence Queue'
}

export function AppShell({ viewer, onSignOut }: {
  viewer: Viewer
  onSignOut: () => Promise<boolean>
}) {
  const main = useRef<HTMLElement>(null)
  const navRef = useRef<HTMLElement>(null)
  const location = useLocation()
  const navigate = useNavigate()
  const { theme, toggleTheme } = useTheme()
  const workspaceCtx = useWorkspace()
  const [signingOut, setSigningOut] = useState(false)
  const [logoutError, setLogoutError] = useState(false)
  const [navIndicator, setNavIndicator] = useState({ top: 0, height: 0, ready: false })

  const [createMode, setCreateMode] = useState<'none' | 'client' | 'engagement'>('none')
  const [lastCreateMode, setLastCreateMode] = useState<'client' | 'engagement'>('engagement')
  const [newName, setNewName] = useState('')
  const [targetClientId, setTargetClientId] = useState('')
  const [createError, setCreateError] = useState('')
  const [creating, setCreating] = useState(false)

  useEffect(() => {
    main.current?.focus()
  }, [location.pathname])

  useLayoutEffect(() => {
    const nav = navRef.current
    if (!nav) return

    const update = () => {
      const activeEl = nav.querySelector<HTMLElement>('a[aria-current="page"]')
      if (activeEl && activeEl.offsetHeight > 0) {
        setNavIndicator({
          top: activeEl.offsetTop,
          height: activeEl.offsetHeight,
          ready: true,
        })
      } else {
        setNavIndicator(prev => (prev.ready ? { ...prev, ready: false } : prev))
      }
    }

    update()
    window.addEventListener('resize', update)
    return () => window.removeEventListener('resize', update)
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

  function openCreate(mode: 'client' | 'engagement') {
    setCreateError('')
    setNewName('')
    if (mode === 'engagement') {
      const defaultClient =
        workspaceCtx?.activeClient?.clientId
        ?? workspaceCtx?.workspace?.clients[0]?.clientId
        ?? ''
      setTargetClientId(defaultClient)
    }
    setLastCreateMode(mode)
    setCreateMode(mode)
  }

  async function handleCreateSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!workspaceCtx || creating) return
    const trimmed = newName.trim()
    if (!trimmed) {
      setCreateError('Please enter a name.')
      return
    }
    setCreating(true)
    setCreateError('')
    try {
      if (createMode === 'client') {
        await workspaceCtx.addClient(trimmed)
      } else if (createMode === 'engagement') {
        if (!targetClientId) {
          setCreateError('Select a client first.')
          setCreating(false)
          return
        }
        await workspaceCtx.addEngagement({ clientId: targetClientId, name: trimmed })
      }
      setCreateMode('none')
      setNewName('')
    } catch (err) {
      setCreateError(err instanceof Error ? err.message : 'Unable to save changes.')
    } finally {
      setCreating(false)
    }
  }

  const navClass = ({ isActive }: { isActive: boolean }) =>
    `relative z-10 flex items-center gap-2.5 px-3 py-2 rounded-lg text-sm font-medium transition-colors whitespace-nowrap ${
      isActive
        ? `active text-white ${navIndicator.ready ? 'bg-primary md:bg-transparent shadow-sm md:shadow-none' : 'bg-primary shadow-sm'}`
        : 'text-white/75 hover:bg-white/10 hover:text-white'
    }`

  const initial = (viewer.displayName.trim().charAt(0) || 'A').toUpperCase()
  const clients = workspaceCtx?.workspace?.clients ?? []
  const hasRealWorkspace = Boolean(workspaceCtx?.workspace)

  return (
    <div className="min-h-screen flex flex-col md:flex-row bg-bg-app text-text">
      <aside className="w-full md:w-64 md:sticky md:top-0 md:h-screen shrink-0 bg-bg-header text-white flex flex-col border-b md:border-b-0 md:border-r border-white/10">
        <div className="flex items-center justify-between gap-3 px-4 md:px-5 py-3.5 md:h-16 border-b border-white/10 min-w-0">
          <div className="flex items-center gap-3 min-w-0">
            <div className="w-9 h-9 rounded-lg bg-primary text-white flex items-center justify-center shrink-0 shadow-sm" aria-hidden="true">
              <svg className="w-5 h-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                <path d="M12 3l7 3v5c0 5-3 8-7 10-4-2-7-5-7-10V6l7-3z" />
                <path d="M9 12l2 2 4-4" />
              </svg>
            </div>
            <div className="min-w-0">
              <div className="font-semibold text-base leading-none tracking-tight text-white truncate">Rescore</div>
              <div className="text-[10px] text-white/55 uppercase tracking-wider mt-1 truncate">
                {workspaceCtx?.workspace?.organizationName ?? 'Auditor workspace'}
              </div>
            </div>
          </div>

          <button
            type="button"
            onClick={toggleTheme}
            aria-label={theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme'}
            title={theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme'}
            className="w-8 h-8 rounded-lg border border-white/15 bg-white/5 hover:bg-white/15 text-white/80 hover:text-white flex items-center justify-center shrink-0 transition-colors"
          >
            <ThemeIcon theme={theme} />
          </button>
        </div>

        <nav
          ref={navRef}
          aria-label="Primary navigation"
          className="relative px-3 py-3 md:py-4 flex flex-wrap md:flex-col gap-1 md:flex-1 md:overflow-y-auto"
        >
          {navIndicator.ready && (
            <span
              aria-hidden="true"
              className="hidden md:block pointer-events-none absolute left-3 right-3 top-0 z-0 rounded-lg bg-primary shadow-sm"
              style={{
                transform: `translateY(${navIndicator.top}px)`,
                height: `${navIndicator.height}px`,
                transition: 'transform 200ms cubic-bezier(0.2, 0, 0, 1), height 200ms cubic-bezier(0.2, 0, 0, 1)',
              }}
            />
          )}
          <p className="hidden md:block px-3 text-[10px] uppercase tracking-wider text-white/45 mb-1">
            Audit Workflow
          </p>
          <NavLink to="/evidence" className={navClass}>Evidence Queue</NavLink>
          <NavLink to="/findings" className={navClass}>Findings</NavLink>
          <NavLink to="/reports" className={navClass}>Reports</NavLink>
          <NavLink to="/imports" className={navClass}>Imports</NavLink>
          <NavLink to="/exports" className={navClass}>Resolve Exports</NavLink>
        </nav>

        <div className="hidden md:block px-3 py-3 border-t border-white/10">
          <p className="px-3 text-[10px] uppercase tracking-wider text-white/45 mb-1.5">
            RES Suite
          </p>
          <div className="grid grid-cols-2 gap-1.5">
            {SUITE_LINKS.map(app => (
              app.current ? (
                <span
                  key={app.name}
                  aria-current="location"
                  className="px-2.5 py-1.5 rounded-md text-xs font-semibold bg-primary/20 text-white border border-primary/40 truncate"
                >
                  {app.name}
                </span>
              ) : (
                <a
                  key={app.name}
                  href={app.href}
                  rel="noopener noreferrer"
                  className="px-2.5 py-1.5 rounded-md text-xs text-white/70 hover:text-white hover:bg-white/10 border border-white/10 transition-colors truncate"
                >
                  {app.name}
                </a>
              )
            ))}
          </div>
        </div>

        <div className="px-3 py-3 border-t border-white/10 flex flex-wrap md:flex-col items-center md:items-stretch justify-between gap-2 min-w-0">
          <div className="flex items-center gap-2.5 px-2 py-1 min-w-0 max-w-full">
            <div className="w-7 h-7 rounded-full bg-primary flex items-center justify-center text-xs font-semibold text-white shrink-0" aria-hidden="true">
              {initial}
            </div>
            <span
              aria-label="Signed in auditor"
              className="text-sm text-white/85 truncate min-w-0"
              title={viewer.displayName}
            >
              {viewer.displayName}
            </span>
          </div>
          <button
            type="button"
            onClick={() => void signOut()}
            disabled={signingOut}
            className="px-3 py-2 rounded-lg text-sm font-medium text-white/80 hover:bg-danger hover:text-white border border-white/15 md:border-transparent transition-colors disabled:opacity-50 text-left flex items-center justify-center md:justify-start gap-2 shrink-0"
          >
            <svg className="w-4 h-4 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
              <polyline points="16 17 21 12 16 7" />
              <line x1="21" y1="12" x2="9" y2="12" />
            </svg>
            <span>{signingOut ? 'Signing out…' : 'Sign out'}</span>
          </button>
        </div>
      </aside>

      <div className="flex-1 flex flex-col min-w-0">
        <header className="sticky top-0 z-20 bg-bg-canvas border-b border-border-subtle h-16 px-4 md:px-6 flex items-center justify-between gap-3">
          <div className="flex items-center gap-3 min-w-0">
            <span className="text-lg font-semibold text-text-strong truncate">
              {pageLabel(location.pathname)}
            </span>
          </div>

          {hasRealWorkspace && workspaceCtx && (
            <div className="flex flex-wrap items-center gap-2 min-w-0">
              <label className="flex items-center gap-2 text-xs text-text-muted min-w-0">
                <span className="sr-only">Active engagement</span>
                <select
                  aria-label="Active engagement"
                  value={workspaceCtx.activeEngagement?.engagementId ?? ''}
                  onChange={e => workspaceCtx.selectEngagement(e.target.value)}
                  className="bg-bg-card border border-border-default rounded-lg px-2.5 py-1.5 text-xs font-medium text-text-strong max-w-[14rem] sm:max-w-xs truncate"
                >
                  {clients.map(client => (
                    <optgroup key={client.clientId} label={client.name}>
                      {client.engagements.map(eng => (
                        <option key={eng.engagementId} value={eng.engagementId}>
                          {eng.name} ({eng.sourceLogCount} logs · {eng.findingCount} findings)
                        </option>
                      ))}
                    </optgroup>
                  ))}
                </select>
              </label>
              <button
                type="button"
                onClick={() => openCreate('engagement')}
                className="px-2.5 py-1.5 rounded-lg text-xs font-medium border border-border-default bg-bg-card text-text-strong hover:bg-bg-inset transition-colors"
              >
                + Engagement
              </button>
              <button
                type="button"
                onClick={() => openCreate('client')}
                className="px-2.5 py-1.5 rounded-lg text-xs font-medium border border-border-default bg-bg-card text-text-muted hover:text-text-strong hover:bg-bg-inset transition-colors"
              >
                + Client
              </button>
            </div>
          )}
        </header>

        {hasRealWorkspace && (
          <div
            className={`res-expand ${createMode === 'none' ? 'pointer-events-none' : ''}`}
            data-open={createMode !== 'none' ? 'true' : 'false'}
            aria-hidden={createMode === 'none'}
          >
            <div>
              <div className="bg-bg-card border-b border-border-subtle px-4 md:px-6 py-3">
                <form onSubmit={handleCreateSubmit} className="max-w-3xl flex flex-wrap items-end gap-3">
                  {(createMode === 'engagement' || (createMode === 'none' && lastCreateMode === 'engagement')) && (
                    <label className="flex flex-col gap-1 text-xs font-medium text-text-strong">
                      Client
                      <select
                        value={targetClientId}
                        onChange={e => setTargetClientId(e.target.value)}
                        tabIndex={createMode === 'none' ? -1 : undefined}
                        className="bg-bg-canvas border border-border-default rounded-lg px-2.5 py-1.5 text-sm text-text-strong"
                      >
                        {clients.map(client => (
                          <option key={client.clientId} value={client.clientId}>
                            {client.name}
                          </option>
                        ))}
                      </select>
                    </label>
                  )}
                  <label className="flex flex-col gap-1 text-xs font-medium text-text-strong flex-1 min-w-[12rem]">
                    {(createMode === 'none' ? lastCreateMode : createMode) === 'client' ? 'New client name' : 'New engagement name'}
                    <input
                      type="text"
                      value={newName}
                      onChange={e => setNewName(e.target.value)}
                      required
                      maxLength={160}
                      tabIndex={createMode === 'none' ? -1 : undefined}
                      placeholder={(createMode === 'none' ? lastCreateMode : createMode) === 'client' ? 'e.g. Contoso Ltd' : 'e.g. Q4 External Pentest'}
                      className="bg-bg-canvas border border-border-default rounded-lg px-3 py-1.5 text-sm text-text-strong"
                    />
                  </label>
                  <div className="flex items-center gap-2">
                    <button
                      type="submit"
                      disabled={creating}
                      tabIndex={createMode === 'none' ? -1 : undefined}
                      className="px-3.5 py-1.5 rounded-lg text-sm font-medium bg-primary text-white hover:bg-primary-hover disabled:opacity-50 transition-colors"
                    >
                      {creating ? 'Saving…' : 'Create'}
                    </button>
                    <button
                      type="button"
                      onClick={() => setCreateMode('none')}
                      tabIndex={createMode === 'none' ? -1 : undefined}
                      className="px-3 py-1.5 rounded-lg text-sm font-medium border border-border-default bg-bg-canvas text-text-muted hover:text-text-strong transition-colors"
                    >
                      Cancel
                    </button>
                  </div>
                  {createError && (
                    <p role="alert" className="w-full text-xs text-danger font-medium m-0">
                      {createError}
                    </p>
                  )}
                </form>
              </div>
            </div>
          </div>
        )}

        <main id="main" tabIndex={-1} ref={main} className="flex-1 p-4 md:p-6 lg:p-8 min-w-0">
          {logoutError && (
            <p className="notice error mb-4" role="alert">
              Sign-out could not be confirmed. Your session may still be active.
            </p>
          )}
          {workspaceCtx?.error && (
            <div className="notice error mb-4 flex flex-wrap items-center justify-between gap-2" role="alert">
              <span>{workspaceCtx.error}</span>
              <button
                type="button"
                onClick={() => void workspaceCtx.refreshWorkspace()}
                className="px-2.5 py-1 rounded-md text-xs font-medium border border-current/25 hover:bg-black/5 dark:hover:bg-white/10 transition-colors"
              >
                Retry
              </button>
            </div>
          )}
          <div className="max-w-6xl mx-auto min-w-0">
            <Outlet />
          </div>
        </main>
      </div>
    </div>
  )
}
