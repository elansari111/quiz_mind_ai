import { useEffect, useState, useRef, useCallback } from 'react'
import { useNavigate } from 'react-router-dom'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import toast from 'react-hot-toast'
import { BookOpen, Clock, LogOut, Play, ClipboardList, Trophy, Menu } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { getAvailableQuizzes, startQuiz } from '../api/api'
import api from '../api/axios'

export default function StudentDashboard() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [quizzes, setQuizzes] = useState([])
  const [evalStudentId, setEvalStudentId] = useState(null)
  const [loading, setLoading] = useState(true)
  const [startingId, setStartingId] = useState(null)
  const [examsCount, setExamsCount] = useState(0)
  const stompRef = useRef(null)

  const loadQuizzes = useCallback(async () => {
    setLoading(true)
    try {
      const data = await getAvailableQuizzes()
      setEvalStudentId(data.studentId)
      setQuizzes(data.quizzes ?? [])
      
      // Load active exams count for matching sidebar
      const examsRes = await api.get('/exams/status/ACTIVE').catch(() => ({ data: [] }))
      setExamsCount(examsRes.data?.length || 0)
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

  const closeMobileSidebar = () => {
    const el = document.getElementById('sidebar-toggle')
    if (el) el.checked = false
  }

  return (
    <div className="app-layout">
      <input type="checkbox" id="sidebar-toggle" className="sidebar-toggle-checkbox" />
      <label htmlFor="sidebar-toggle" className="sidebar-backdrop"></label>
      <aside className="sidebar">
        <div className="sidebar-logo">🧠 QuizMind AI</div>
        <nav className="sidebar-nav">
          <button type="button" className="nav-item active">
            <Play size={18} /> Quiz éval (Live)
          </button>

          <hr style={{ border: 'none', borderTop: '1px solid var(--border)', margin: '12px 12px' }} />

          <button className="nav-item" onClick={() => { navigate('/dashboard-etudiant/quizzes'); closeMobileSidebar() }}>
            <BookOpen size={18} /> Quiz disponibles
          </button>
          <button className="nav-item" onClick={() => { navigate('/dashboard-etudiant/exams'); closeMobileSidebar() }}>
            <ClipboardList size={18} />
            Examens en cours
            {examsCount > 0 && (
              <span style={{ marginLeft: 'auto', background: 'var(--danger)', color: '#fff',
                borderRadius: 99, fontSize: 11, padding: '1px 7px', fontWeight: 700 }}>
                {examsCount}
              </span>
            )}
          </button>
          <button className="nav-item" onClick={() => { navigate('/dashboard-etudiant/history'); closeMobileSidebar() }}>
            <Trophy size={18} /> Mon historique
          </button>
        </nav>
        <div style={{ padding: '16px 24px', borderTop: '1px solid var(--border)' }}>
          <p style={{ fontSize: 12, color: 'var(--text-muted)', marginBottom: 8 }}>
            {user?.firstName} {user?.lastName}
          </p>
          <button type="button" className="btn btn-ghost btn-sm" onClick={() => { logout(); navigate('/login') }} style={{ width: '100%', justifyContent: 'flex-start', paddingLeft: 0 }}>
            <LogOut size={14} style={{ marginRight: 6 }} /> Déconnexion
          </button>
        </div>
      </aside>

      <main className="main-content">
        <header className="mobile-header">
          <label htmlFor="sidebar-toggle" className="menu-btn">
            <Menu size={20} />
          </label>
          <span className="mobile-logo">🧠 QuizMind AI</span>
          <div style={{ width: 24 }} />
        </header>
        <div className="page-header" style={{ marginBottom: 24 }}>
          <div>
            <h1 style={{ fontSize: 28, fontWeight: 700 }}>Quiz disponibles</h1>
            <p className="text-muted" style={{ marginTop: 4 }}>
              Bonjour {user?.firstName} — actualisation en temps réel
            </p>
          </div>
          </div>

        {loading ? (
          <QuizSkeletonGrid />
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

function QuizSkeletonGrid() {
  return (
    <div className="card-grid">
      {[1, 2, 3].map(i => (
        <div key={i} className="skeleton-card">
          <div className="skeleton skeleton-circle" />
          <div className="skeleton skeleton-title" style={{ marginTop: 8 }} />
          <div className="skeleton skeleton-text" style={{ width: '80%', marginTop: 4 }} />
          <div className="skeleton skeleton-text" style={{ width: '50%' }} />
          <div className="skeleton" style={{ height: 38, borderRadius: 8, marginTop: 16 }} />
        </div>
      ))}
    </div>
  )
}
