import { useState, type FormEvent } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { loginAccount, type SessionResult, type Viewer } from '../lib/auth'
import { useTheme } from '../lib/theme'

const inputClass =
  'bg-bg-canvas border border-border-default rounded-lg px-3.5 py-2.5 w-full text-sm text-text-strong placeholder:text-text-faint focus:outline-none focus:ring-2 focus:ring-primary focus:border-primary transition-colors'

export function Login({
  session,
  retry,
  onAuthenticated,
}: {
  session: SessionResult | { kind: 'loading' }
  retry: () => void
  onAuthenticated?: (viewer: Viewer) => void
}) {
  const { theme, toggleTheme } = useTheme()
  const navigate = useNavigate()
  const location = useLocation()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [formError, setFormError] = useState('')

  const registrationMessage = (location.state as { registrationMessage?: string } | null)
    ?.registrationMessage

  if (session.kind === 'authenticated') return <Navigate to="/evidence" replace />

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (submitting) return
    setFormError('')
    setSubmitting(true)
    try {
      const viewer = await loginAccount({ email, password })
      onAuthenticated?.(viewer)
      navigate('/evidence', { replace: true })
    } catch (err) {
      setFormError(err instanceof Error ? err.message : 'Sign-in failed. Please try again.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-bg-app p-4 relative">
      <button
        type="button"
        onClick={toggleTheme}
        aria-label={theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme'}
        title={theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme'}
        className="absolute top-4 right-4 w-10 h-10 rounded-full bg-bg-card border border-border-default flex items-center justify-center text-text-muted hover:text-text-strong hover:bg-bg-inset transition-colors"
      >
        {theme === 'dark' ? (
          <svg className="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" aria-hidden="true">
            <circle cx="12" cy="12" r="4" />
            <path strokeLinecap="round" d="M12 2v2m0 16v2M4.93 4.93l1.41 1.41m11.32 11.32l1.41 1.41M2 12h2m16 0h2M4.93 19.07l1.41-1.41m11.32-11.32l1.41-1.41" />
          </svg>
        ) : (
          <svg className="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" aria-hidden="true">
            <path strokeLinecap="round" strokeLinejoin="round" d="M21 12.79A9 9 0 1111.21 3a7 7 0 009.79 9.79z" />
          </svg>
        )}
      </button>

      <main id="main" tabIndex={-1} className="w-full max-w-md">
        <div className="flex flex-col items-center mb-6 text-center">
          <div className="w-14 h-14 rounded-2xl bg-primary flex items-center justify-center shadow-lg mb-4" aria-hidden="true">
            <svg className="w-7 h-7 text-white" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
              <path strokeLinecap="round" strokeLinejoin="round" d="M12 3l7 4v5c0 5-3.5 8.5-7 9-3.5-.5-7-4-7-9V7l7-4z" />
              <path strokeLinecap="round" strokeLinejoin="round" d="M9.5 12.5l1.75 1.75L15 10.5" />
            </svg>
          </div>
          <p className="eyebrow">RESCORE · AUDITOR</p>
          <h1 className="text-2xl font-bold text-text-strong mt-1">
            Audit evidence with a clear chain of custody
          </h1>
          <p className="text-text-muted text-sm mt-1">
            Sign in to review Research evidence, author findings, and export remediation tasks.
          </p>
        </div>

        <div className="bg-bg-card rounded-xl shadow-sm border border-border-default p-6 md:p-8">
          {session.kind === 'loading' ? (
            <p role="status" aria-live="polite" className="text-sm text-text-muted text-center py-4">
              Checking your session…
            </p>
          ) : session.kind === 'error' ? (
            <div role="alert" className="notice error flex flex-col gap-3">
              <p className="text-sm font-medium m-0">
                We cannot verify your session right now. No evidence was loaded.
              </p>
              <button
                type="button"
                onClick={retry}
                className="self-start px-3.5 py-2 rounded-lg text-sm font-medium bg-bg-canvas border border-danger text-danger hover:bg-danger hover:text-white transition-colors"
              >
                Try again
              </button>
            </div>
          ) : (
            <>
              {registrationMessage && (
                <p role="status" className="bg-success-soft text-success rounded-lg p-3 text-sm mb-4 font-medium">
                  {registrationMessage}
                </p>
              )}

              <form onSubmit={handleSubmit} className="flex flex-col gap-4">
                <label className="flex flex-col gap-1.5">
                  <span className="text-sm font-medium text-text-strong">Email</span>
                  <input
                    type="email"
                    autoComplete="email"
                    value={email}
                    onChange={e => setEmail(e.target.value)}
                    required
                    placeholder="auditor@example.com"
                    className={inputClass}
                  />
                </label>

                <label className="flex flex-col gap-1.5">
                  <span className="text-sm font-medium text-text-strong">Password</span>
                  <input
                    type="password"
                    autoComplete="current-password"
                    value={password}
                    onChange={e => setPassword(e.target.value)}
                    required
                    placeholder="••••••••"
                    className={inputClass}
                  />
                </label>

                {formError && (
                  <div role="alert" className="bg-danger-soft border border-danger/30 text-danger rounded-lg p-3 text-sm font-medium">
                    {formError}
                  </div>
                )}

                <button
                  type="submit"
                  disabled={submitting}
                  className="bg-primary text-white rounded-lg px-4 py-2.5 text-sm font-medium hover:bg-primary-hover disabled:opacity-50 transition-colors mt-1"
                >
                  {submitting ? 'Signing in…' : 'Sign in'}
                </button>
              </form>
            </>
          )}
        </div>

        <p className="text-text-muted text-sm mt-6 text-center">
          No account yet?{' '}
          <Link to="/register" className="text-primary font-medium hover:underline">
            Create an auditor workspace
          </Link>
        </p>
      </main>
    </div>
  )
}
