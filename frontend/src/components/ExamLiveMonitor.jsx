import { useCallback, useEffect, useRef, useState } from 'react'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import toast from 'react-hot-toast'
import { getExamAttempts, getExamLeaderboard, getExamStatistics } from '../api/examApi'
import LeaderboardTable from './LeaderboardTable'
import LiveActivityFeed from './LiveActivityFeed'

function nowLabel() {
  return new Date().toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
}

export default function ExamLiveMonitor({ exam, onClose }) {
  const [stats, setStats] = useState(null)
  const [leaderboard, setLeaderboard] = useState([])
  const [attempts, setAttempts] = useState([])
  const [activities, setActivities] = useState([])
  const stompRef = useRef(null)
  const activityId = useRef(0)

  const pushActivity = useCallback((message) => {
    activityId.current += 1
    setActivities((prev) => [
      { id: activityId.current, time: nowLabel(), message },
      ...prev,
    ])
  }, [])

  const refreshData = useCallback(async () => {
    if (!exam?.id) return
    try {
      const [s, lb, att] = await Promise.all([
        getExamStatistics(exam.id),
        getExamLeaderboard(exam.id),
        getExamAttempts(exam.id),
      ])
      setStats(s)
      setLeaderboard(lb)
      setAttempts(att)
    } catch (err) {
      const msg = err.response?.data?.message || 'Impossible de charger les résultats'
      if (!err._shown) {
        err._shown = true
        toast.error(msg)
      }
    }
  }, [exam?.id])

  useEffect(() => {
    refreshData()
    const poll = setInterval(refreshData, 15000)
    return () => clearInterval(poll)
  }, [refreshData])

  useEffect(() => {
    if (!exam?.id || exam.statut !== 'ACTIVE') return undefined

    const client = new Client({
      webSocketFactory: () => new SockJS('/ws'),
      reconnectDelay: 5000,
      onConnect: () => {
        client.subscribe(`/topic/exam/${exam.id}`, (msg) => {
          try {
            handleEvent(JSON.parse(msg.body))
          } catch {
            refreshData()
          }
        })
      },
    })
    client.activate()
    stompRef.current = client
    return () => client.deactivate()
  }, [exam?.id, exam?.statut, refreshData])

  const handleEvent = (data) => {
    const name = data.studentName || 'Un étudiant'
    switch (data.event) {
      case 'STUDENT_STARTED_EXAM':
        pushActivity(`${name} a commencé l'examen`)
        toast(`${name} a commencé`, { icon: '▶️' })
        break
      case 'ANSWER_SUBMITTED':
        pushActivity(
          `${name} — ${data.answeredQuestions ?? '?'}/${data.totalQuestions ?? '?'} réponses`,
        )
        break
      case 'STUDENT_CHEAT_ATTEMPT': {
        const type = data.cheatType || 'UNKNOWN'
        let desc = "infraction détectée"
        if (type === 'TAB_SWITCH' || type === 'WINDOW_BLUR') {
          desc = "a changé d'onglet / quitté la fenêtre"
        } else if (type === 'RIGHT_CLICK') {
          desc = "a tenté de faire un clic droit"
        } else if (type === 'F12_DEVTOOLS' || type === 'SHORTCUT_DEVTOOLS') {
          desc = "a tenté d'ouvrir l'inspecteur développeur (F12)"
        }
        
        pushActivity(`⚠️ TRICHE : ${name} ${desc}`)
        toast.error(`⚠️ ALERTE TRICHE : ${name} ${desc}`, {
          duration: 6000,
          style: {
            background: 'var(--danger)',
            color: '#fff',
            border: '2px solid rgba(255, 77, 109, 0.4)'
          }
        })
        break
      }
      case 'STUDENT_FINISHED_EXAM':
        pushActivity(`${name} a terminé — ${data.score ?? 0}/${data.maxScore ?? '?'} pts`)
        toast.success(`${name} a terminé`)
        break
      case 'LEADERBOARD_UPDATED':
        if (data.leaderboard) setLeaderboard(data.leaderboard)
        break
      default:
        break
    }
    refreshData()
  }

  if (!exam) return null

  return (
    <div className="card" style={{ marginTop: 16, padding: 20 }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <h3 style={{ fontSize: 16, fontWeight: 700, margin: 0 }}>
          Suivi en direct — {exam.title}
        </h3>
        {onClose && (
          <button type="button" className="btn btn-ghost btn-sm" onClick={onClose}>
            Fermer
          </button>
        )}
      </div>

      {stats && (
        <div className="card-grid" style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(140px, 1fr))', gap: 12, marginBottom: 20 }}>
          <Stat label="En cours" value={stats.activeStudentsCount} />
          <Stat label="Terminés" value={stats.finishedStudentsCount} />
          <Stat label="Moyenne %" value={`${(stats.averagePercentage ?? 0).toFixed(1)}%`} />
          <Stat label="Meilleur score" value={stats.highestScore ?? 0} />
        </div>
      )}

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 20 }}>
        <div>
          <h4 style={{ fontSize: 14, marginBottom: 10 }}>Classement</h4>
          <LeaderboardTable entries={leaderboard} />
        </div>
        <div>
          <h4 style={{ fontSize: 14, marginBottom: 10 }}>Activité live</h4>
          <LiveActivityFeed activities={activities} />
        </div>
      </div>

      {attempts.length > 0 && (
        <details style={{ marginTop: 16 }}>
          <summary style={{ cursor: 'pointer', fontWeight: 600 }}>Tentatives ({attempts.length})</summary>
          <ul style={{ marginTop: 8, fontSize: 13 }}>
            {attempts.map((a) => (
              <li key={a.submissionId} style={{ marginBottom: 4 }}>
                {a.studentName} — {a.status}
                {a.score != null ? ` — ${a.score}/${a.maxScore}` : ''}
              </li>
            ))}
          </ul>
        </details>
      )}
    </div>
  )
}

function Stat({ label, value }) {
  return (
    <div style={{ padding: 12, borderRadius: 8, border: '1px solid var(--border)', textAlign: 'center' }}>
      <div style={{ fontSize: 22, fontWeight: 800 }}>{value}</div>
      <div className="text-muted" style={{ fontSize: 12 }}>{label}</div>
    </div>
  )
}
