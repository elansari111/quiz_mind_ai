import { useEffect, useRef, useState, useCallback } from 'react'

/**
 * Countdown synchronisé avec persistance sessionStorage.
 * @param {string} storageKey - clé unique (ex. exam-timer-12)
 * @param {number|null} initialSeconds - durée initiale si aucune persistance
 * @param {() => void} onExpire - appelé une fois à 0
 */
export function useCountdownTimer(storageKey, initialSeconds, onExpire) {
  const [secondsLeft, setSecondsLeft] = useState(null)
  const expiredRef = useRef(false)
  const onExpireRef = useRef(onExpire)
  onExpireRef.current = onExpire

  const persist = useCallback((secs) => {
    if (!storageKey) return
    sessionStorage.setItem(storageKey, JSON.stringify({
      endsAt: Date.now() + secs * 1000,
    }))
  }, [storageKey])

  useEffect(() => {
    if (initialSeconds == null) return undefined

    let endsAt
    try {
      const raw = storageKey ? sessionStorage.getItem(storageKey) : null
      if (raw) {
        const parsed = JSON.parse(raw)
        endsAt = parsed.endsAt
      }
    } catch { /* ignore */ }

    if (!endsAt) {
      endsAt = Date.now() + initialSeconds * 1000
      persist(initialSeconds)
    }

    const tick = () => {
      const left = Math.max(0, Math.floor((endsAt - Date.now()) / 1000))
      setSecondsLeft(left)
      if (left <= 0 && !expiredRef.current) {
        expiredRef.current = true
        onExpireRef.current?.()
      }
    }

    tick()
    const id = setInterval(tick, 1000)
    return () => clearInterval(id)
  }, [storageKey, initialSeconds, persist])

  const syncFromServer = useCallback((serverSeconds) => {
    if (serverSeconds == null) return
    const secs = Math.max(0, serverSeconds)
    persist(secs)
    setSecondsLeft(secs)
  }, [persist])

  const clearTimer = useCallback(() => {
    if (storageKey) sessionStorage.removeItem(storageKey)
  }, [storageKey])

  return { secondsLeft, syncFromServer, clearTimer }
}

export function formatCountdown(secs) {
  if (secs == null) return '--:--'
  const m = Math.floor(secs / 60).toString().padStart(2, '0')
  const s = (secs % 60).toString().padStart(2, '0')
  return `${m}:${s}`
}
