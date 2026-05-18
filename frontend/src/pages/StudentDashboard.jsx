import { useEffect, useState, useRef, useCallback } from 'react'
import { useNavigate } from 'react-router-dom'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import toast from 'react-hot-toast'
import { BookOpen, Clock, LogOut, Play, ClipboardList } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { getAvailableQuizzes, startQuiz } from '../api/api'

export default function StudentDashboard() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [quizzes, setQuizzes] = useState([])
  const [evalStudentId, setEvalStudentId] = useState(null)
  const [loading, setLoading] = useState(true)
  const [startingId, setStartingId] = useState(null)
  const stompRef = useRef(null)

  const loadQuizzes = useCallback(async () => {
    setLoading(true)
    try {
      const data = await getAvailableQuizzes()
      setEvalStudentId(data.studentId)
      setQuizzes(data.quizzes ?? [])
    } catch (err) {
      const msg = err.response?.data?.message || 'Impossible de charger les quiz'
      toast.error(msg)
      setQuizzes([])
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadQuizzes()
  }, [loadQuizzes])

  useEffect(() => {
    if (!evalStudentId) return undefined

    const client = new Client({
      webSocketFactory: () => new SockJS('/ws'),
      reconnectDelay: 5000,
      onConnect: () => {
        client.subscribe(`/topic/student/${evalStudentId}`, (msg) => {
          try {
            const payload = JSON.parse(msg.body)
            if (payload.event === 'newQuizAvailable') {
              toast.success(`Nouveau quiz : ${payload.titre || 'disponible'}`)
              loadQuizzes()
            }
          } catch {
            loadQuizzes()
          }
        })
      },
    })
    client.activate()
    stompRef.current = client

    return () => {
      client.deactivate()
    }
  }, [evalStudentId, loadQuizzes])

  const handleStart = async (quizId) => {
    setStartingId(quizId)
    try {
      const { tentativeId } = await startQuiz(quizId)
      navigate(`/quiz/play/${tentativeId}`)
    } catch (err) {
      toast.error(err.response?.data?.message || 'Impossible de démarrer le quiz')
    } finally {
      setStartingId(null)
    }
  }

  return (
    <div className="app-layout">
      <aside className="sidebar">
        <div className="sidebar-logo">🧠 QuizMind AI</div>
        <nav className="sidebar-nav">
          <button type="button" className="nav-item active">
            <BookOpen size={18} /> Quiz eval (Live)
          </button>
          <button type="button" className="nav-item" onClick={() => navigate('/dashboard-etudiant')}>
            <ClipboardList size={18} style={{ color: 'var(--primary)' }} /> Examens classiques
          </button>
        </nav>
        <div style={{ padding: '16px 24px', borderTop: '1px solid var(--border)' }}>
          <p style={{ fontSize: 12, color: 'var(--text-muted)', marginBottom: 8 }}>
            {user?.firstName} {user?.lastName}
          </p>
          <button type="button" className="btn btn-ghost btn-sm" onClick={logout}>
            <LogOut size={14} /> Déconnexion
          </button>
        </div>
      </aside>

      <main className="main-content">
        <div className="page-header" style={{ marginBottom: 24 }}>
          <div>
            <h1 style={{ fontSize: 28, fontWeight: 700 }}>Quiz disponibles</h1>
            <p className="text-muted" style={{ marginTop: 4 }}>
              Bonjour {user?.firstName} — actualisation en temps réel
            </p>
          </div>
          </div>

        {loading ? (
          <div className="loading-screen">
            <div className="spinner" />
          </div>
        ) : quizzes.length === 0 ? (
          <div className="card" style={{ textAlign: 'center', padding: 48 }}>
            <BookOpen size={40} style={{ color: 'var(--text-muted)', marginBottom: 16 }} />
            <p className="text-muted">Aucun quiz disponible pour le moment.</p>
          </div>
        ) : (
          <div className="card-grid">
            {quizzes.map((quiz) => (
              <div key={quiz.id} className="card">
                <QuizCardIcon />
                <h3 style={{ fontSize: 18, fontWeight: 600 }}>{quiz.titre}</h3>
                {quiz.description && (
                  <p className="text-muted" style={{ fontSize: 13, marginTop: 8 }}>
                    {quiz.description}
                  </p>
                )}
                <QuizMeta quiz={quiz} />
                <button
                  type="button"
                  className="btn btn-primary"
                  style={{
                    marginTop: 16,
                    width: '100%',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    gap: 8,
                  }}
                  disabled={startingId === quiz.id || quiz.actif === false}
                  onClick={() => handleStart(quiz.id)}
                >
                  <Play size={16} />
                  {startingId === quiz.id ? 'Démarrage…' : 'Commencer'}
                </button>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  )
}

function QuizCardIcon() {
  return (
    <div
      style={{
        width: 48,
        height: 48,
        borderRadius: 12,
        background: 'rgba(108,99,255,0.15)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        marginBottom: 12,
      }}
    >
      <BookOpen size={24} color="var(--primary)" />
    </div>
  )
}

function QuizMeta({ quiz }) {
  return (
    <div
      style={{
        display: 'flex',
        gap: 16,
        marginTop: 12,
        fontSize: 13,
        color: 'var(--text-muted)',
      }}
    >
      <span style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
        <Clock size={14} /> {quiz.dureeMinutes} min
      </span>
      {quiz.actif === false && <span style={{ color: 'var(--warning)' }}>Fenêtre fermée</span>}
    </div>
  )
}
