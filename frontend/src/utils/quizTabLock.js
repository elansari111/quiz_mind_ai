const CHANNEL_NAME = 'eval-quiz-tab-lock'

export function createTabSessionId() {
  return crypto.randomUUID()
}

export function storeTabSession(tentativeId, sessionId) {
  const payload = { sessionId, startedAt: Date.now() }
  sessionStorage.setItem(`eval-tab-session-${tentativeId}`, sessionId)
  sessionStorage.setItem(`eval-tab-meta-${tentativeId}`, JSON.stringify(payload))
}

export function getStoredTabSession(tentativeId) {
  return sessionStorage.getItem(`eval-tab-session-${tentativeId}`)
}

export function claimTabSession(tentativeId, sessionId) {
  storeTabSession(tentativeId, sessionId)
  const channel = new BroadcastChannel(CHANNEL_NAME)
  channel.postMessage({ type: 'claim', tentativeId: String(tentativeId), sessionId })
  channel.close()
}

export function useQuizTabLock(tentativeId, onBlocked) {
  const sessionId = getStoredTabSession(tentativeId)

  if (!sessionId) {
    return { isOwner: false, sessionId: null, blocked: true }
  }

  let blocked = false

  const channel = new BroadcastChannel(CHANNEL_NAME)

  const handleMessage = (event) => {
    const { type, tentativeId: tid, sessionId: otherId } = event.data || {}
    if (String(tid) !== String(tentativeId)) return
    if (type === 'claim' && otherId !== sessionId) {
      blocked = true
      onBlocked?.()
    }
    if (type === 'heartbeat' && otherId !== sessionId) {
      blocked = true
      onBlocked?.()
    }
  }

  channel.addEventListener('message', handleMessage)

  const heartbeat = setInterval(() => {
    channel.postMessage({
      type: 'heartbeat',
      tentativeId: String(tentativeId),
      sessionId,
    })
  }, 3000)

  channel.postMessage({
    type: 'heartbeat',
    tentativeId: String(tentativeId),
    sessionId,
  })

  return () => {
    clearInterval(heartbeat)
    channel.removeEventListener('message', handleMessage)
    channel.close()
  }
}

/** Hook-friendly wrapper for React components. */
export function setupQuizTabLock(tentativeId, onBlocked) {
  const sessionId = getStoredTabSession(tentativeId)
  if (!sessionId) {
    onBlocked?.()
    return () => {}
  }

  const channel = new BroadcastChannel(CHANNEL_NAME)
  let blocked = false

  const handleMessage = (event) => {
    const { type, tentativeId: tid, sessionId: otherId } = event.data || {}
    if (String(tid) !== String(tentativeId)) return
    if ((type === 'claim' || type === 'heartbeat') && otherId !== sessionId && !blocked) {
      blocked = true
      onBlocked?.()
    }
  }

  channel.addEventListener('message', handleMessage)

  const heartbeat = setInterval(() => {
    if (!blocked) {
      channel.postMessage({ type: 'heartbeat', tentativeId: String(tentativeId), sessionId })
    }
  }, 3000)

  return () => {
    clearInterval(heartbeat)
    channel.removeEventListener('message', handleMessage)
    channel.close()
  }
}
