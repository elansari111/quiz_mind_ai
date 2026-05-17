import { useEvalNotifications } from '../hooks/useEvalNotifications'

/** Active les toasts WebSocket étudiant sur toutes les pages authentifiées. */
export default function EvalNotificationsBridge() {
  useEvalNotifications()
  return null
}
