import { useEffect, useRef, useState } from 'react'

const DURATION_MS = 350

function prefersInstant(): boolean {
  if (typeof window === 'undefined' || typeof requestAnimationFrame !== 'function') return true
  if (typeof navigator !== 'undefined' && /jsdom/i.test(navigator.userAgent)) return true
  return window.matchMedia?.('(prefers-reduced-motion: reduce)').matches ?? false
}

export function AnimatedNumber({ value, className }: { value: number; className?: string }) {
  const [display, setDisplay] = useState(value)
  const currentRef = useRef(value)

  useEffect(() => {
    const from = currentRef.current
    if (from === value || prefersInstant()) {
      currentRef.current = value
      setDisplay(value)
      return
    }
    const start = performance.now()
    let rafId = 0
    const step = (now: number) => {
      const t = Math.min(1, (now - start) / DURATION_MS)
      const eased = 1 - Math.pow(1 - t, 3)
      const next = Math.round(from + (value - from) * eased)
      currentRef.current = next
      setDisplay(next)
      if (t < 1) rafId = requestAnimationFrame(step)
    }
    rafId = requestAnimationFrame(step)
    return () => cancelAnimationFrame(rafId)
  }, [value])

  return <span className={className ? `tabular-nums ${className}` : 'tabular-nums'}>{display}</span>
}
