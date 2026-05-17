import { useEffect, useRef } from 'react'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import toast from 'react-hot-toast'
import { useAuth } from '../context/AuthContext'
import api from '../api/axios'

/**
 * Notifications globales eval (nouveau quiz étudiant) via react-hot-toast.
 */
export function useEvalNotifications() {
  const { user } = useAuth()
  const stompRef = useRef(null)
  const evalStudentIdRef = useRef(null)

  useEffect(() => {
    if (!user?.roles?.includes('ROLE_ETUDIANT')) return undefined

    let cancelled = false

    const connect = async () => {
      try {
        const { data } = await api.get('/student/quizzes')
        if (cancelled) return
        evalStudentIdRef.current = data.studentId

        const client = new Client({
          webSocketFactory: () => new SockJS('/ws'),
          reconnectDelay: 5000,
          onConnect: () => {
            client.subscribe(`/topic/student/${data.studentId}`, (msg) => {
              try {
                const payload = JSON.parse(msg.body)
                if (payload.event === 'newQuizAvailable') {
                  toast.success(`Nouveau quiz : ${payload.titre || 'disponible'}`, {
                    duration: 6000,
                    id: `new-quiz-${payload.quizId}`,
                  })
                }
              } catch {
                /* ignore */
              }
            })
          },
        })
        client.activate()
        stompRef.current = client
      } catch {
        /* eval user may not exist yet */
      }
    }

    connect()

    return () => {
      cancelled = true
      stompRef.current?.deactivate()
    }
  }, [user])
}
