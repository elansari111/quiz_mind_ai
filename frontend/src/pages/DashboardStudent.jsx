import { useEffect, useState, useRef } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import api from '../api/axios'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import toast from 'react-hot-toast'
import { BookOpen, ClipboardList, Trophy, Clock, LogOut, CheckCircle, XCircle, Play, Menu } from 'lucide-react'

export default function DashboardStudent() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const { activeTab } = useParams()
  const tab             = activeTab || 'quizzes'
  const setTab = (newTab) => navigate(`/dashboard-etudiant/${newTab}`)
  const [quizzes, setQuizzes]     = useState([])
  const [exams, setExams]         = useState([])
  const [history, setHistory]     = useState([])
  const [loading, setLoading]     = useState(true)
  const [activeExam, setActiveExam] = useState(null)  // examen en cours via WS
  const stompRef = useRef(null)

  useEffect(() => { loadData(); connectWebSocket() }, [])

  const loadData = async () => {
    setLoading(true)
    try {
      const [q, e, h] = await Promise.all([
        api.get('/quizzes').catch(() => ({ data: [] })),
        api.get('/exams/status/ACTIVE').catch(() => ({ data: [] })),
        api.get('/submissions/my').catch(() => ({ data: [] }))
      ])
      setQuizzes(q.data)
      setExams(e.data)
      setHistory(h.data)
    } catch { toast.error('Erreur de chargement') }
    finally { setLoading(false) }
  }

  // Connexion WebSocket pour recevoir les événements d'examen en temps réel
  const connectWebSocket = () => {
    const client = new Client({
      webSocketFactory: () => new SockJS('/ws'),
      reconnectDelay: 5000,
      onConnect: () => {
        // S'abonner aux notifications globales
        client.subscribe('/topic/notifications', msg => {
          const data = JSON.parse(msg.body)
          if (data.event === 'EXAM_STARTED') {
            toast.success(`📋 Examen démarré : ${data.title}`)
            loadData()
          }
        })
      }
    })
    client.activate()
    stompRef.current = client
    return () => client.deactivate()
  }

  const startQuiz = quizId => navigate(`/quiz/${quizId}`)
  const joinExam  = examId  => navigate(`/exam/${examId}`)

  const scoreColor = pct => {
    if (pct >= 75) return 'var(--secondary)'
    if (pct >= 50) return 'var(--warning)'
    return 'var(--danger)'
  }

  const closeMobileSidebar = () => {
    const el = document.getElementById('sidebar-toggle')
    if (el) el.checked = false
  }

  return (
    <div className="app-layout">
      <input type="checkbox" id="sidebar-toggle" className="sidebar-toggle-checkbox" />
      <label htmlFor="sidebar-toggle" className="sidebar-backdrop"></label>
      {/* ── Sidebar ── */}
      <aside className="sidebar">
        <div className="sidebar-logo">🧠 QuizMind AI</div>
        <nav className="sidebar-nav">
          <button type="button" className="nav-item" onClick={() => { navigate('/student-dashboard'); closeMobileSidebar() }}>
            <Play size={18} style={{ color: 'var(--primary)' }} /> Quiz éval (Live)
          </button>

          <hr style={{ border: 'none', borderTop: '1px solid var(--border)', margin: '12px 12px' }} />

          <button className={`nav-item ${tab==='quizzes'?'active':''}`} onClick={() => { setTab('quizzes'); closeMobileSidebar() }}>
            <BookOpen size={18} /> Quiz disponibles
          </button>
          <button className={`nav-item ${tab==='exams'?'active':''}`} onClick={() => { setTab('exams'); closeMobileSidebar() }}>
            <ClipboardList size={18} />
            Examens en cours
            {exams.length > 0 && (
              <span style={{ marginLeft: 'auto', background: 'var(--danger)', color: '#fff',
                borderRadius: 99, fontSize: 11, padding: '1px 7px', fontWeight: 700 }}>
                {exams.length}
              </span>
            )}
          </button>
          <button className={`nav-item ${tab==='history'?'active':''}`} onClick={() => { setTab('history'); closeMobileSidebar() }}>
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

      {/* ── Main ── */}
      <main className="main-content">
        <header className="mobile-header">
          <label htmlFor="sidebar-toggle" className="menu-btn">
            <Menu size={20} />
          </label>
          <span className="mobile-logo">🧠 QuizMind AI</span>
          <div style={{ width: 24 }} />
        </header>

        <div className="page-header">
          <div>
            <h1 className="page-title">
              {tab === 'quizzes' ? 'Quiz disponibles' : tab === 'exams' ? 'Examens en cours' : 'Mon historique'}
            </h1>
            <p className="page-subtitle">Bienvenue, {user?.firstName} {user?.lastName}</p>
          </div>
        </div>

        {/* Stats */}
        <div className="stats-grid">
          {[
            { icon: <BookOpen size={20} style={{ color: 'var(--primary)' }} />, label: 'Quiz passés', value: history.filter(s => s.quizId).length, color: 'rgba(108,99,255,0.15)' },
            { icon: <ClipboardList size={20} style={{ color: 'var(--secondary)' }} />, label: 'Examens passés', value: history.filter(s => s.examId).length, color: 'rgba(0,212,170,0.15)' },
            { icon: <Trophy size={20} style={{ color: 'var(--warning)' }} />, label: 'Meilleur score', value: history.length > 0
                ? Math.max(...history.map(s => s.percentageScore || 0)).toFixed(0) + '%' : '–',
              color: 'rgba(255,184,48,0.15)' },
          ].map(s => (
            <div key={s.label} className="stat-card">
              <div className="stat-icon" style={{ background: s.color, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>{s.icon}</div>
              <div><div className="stat-value">{s.value}</div><div className="stat-label">{s.label}</div></div>
            </div>
          ))}
        </div>

        {/* ── Tab: Quiz ── */}
        {tab === 'quizzes' && (
          loading ? <QuizSkeletonGrid /> :
          quizzes.length === 0 ? <p className="text-muted">Aucun quiz disponible</p> :
          <div className="card-grid">
            {quizzes.map(q => (
              <div key={q.id} className="card" style={{ display:'flex', flexDirection:'column', justifyContent:'space-between' }}>
                <div>
                  <QuizCardIcon />
                  <h3 style={{ fontSize: 18, fontWeight: 600 }}>{q.title}</h3>
                  {q.description && (
                    <p className="text-muted" style={{ fontSize: 13, marginTop: 8 }}>
                      {q.description}
                    </p>
                  )}
                  <div style={{ display: 'flex', gap: 16, marginTop: 12, fontSize: 13, color: 'var(--text-muted)' }}>
                    <span style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
                      <Clock size={14} /> {q.durationMinutes} min
                    </span>
                    <span style={{ marginLeft: 'auto' }}>
                      {q.totalQuestions} questions
                    </span>
                  </div>
                </div>
                <button id={`btn-quiz-${q.id}`} className="btn btn-primary btn-full"
                  style={{
                    marginTop: 16,
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    gap: 8,
                  }}
                  onClick={() => startQuiz(q.id)}>
                  <Play size={16} />
                  Commencer
                </button>
              </div>
            ))}
          </div>
        )}

        {/* ── Tab: Examens ── */}
        {tab === 'exams' && (
          loading ? <QuizSkeletonGrid /> :
          exams.length === 0 ? (
              <div className="card text-center" style={{ padding: 60 }}>
                <div style={{ display: 'flex', justifyContent: 'center', marginBottom: 16 }}>
                  <Clock size={48} style={{ color: 'var(--text-muted)', animation: 'pulse 1.5s infinite' }} />
                </div>
                <p className="text-muted">Aucun examen en cours pour le moment.</p>
                <p className="text-muted" style={{ fontSize: 13, marginTop: 8 }}>
                  Vous serez notifié automatiquement quand votre professeur lance un examen.
                </p>
              </div>
            ) : (
              <div className="card-grid">
                {exams.map(ex => (
                  <div key={ex.id} className="card" style={{ borderColor: 'var(--danger)', display:'flex', flexDirection:'column', gap:12 }}>
                    <div>
                      <span className="badge badge-green" style={{ marginBottom: 8 }}>🔴 EN COURS</span>
                      <h3 style={{ fontWeight: 700, marginBottom: 6 }}>{ex.title}</h3>
                      <p className="text-muted" style={{ fontSize: 13 }}>{ex.description}</p>
                    </div>
                    <div style={{ fontSize: 13, color: 'var(--text-muted)' }}>
                      <Clock size={14} style={{ verticalAlign: 'middle' }} /> {ex.durationMinutes} minutes
                    </div>
                    <button id={`btn-exam-${ex.id}`} className="btn btn-danger btn-full"
                      onClick={() => joinExam(ex.id)}>
                      Rejoindre l'examen →
                    </button>
                  </div>
                ))}
              </div>
            )
        )}

        {/* ── Tab: Historique ── */}
        {tab === 'history' && (
          <div className="card">
            {history.length === 0 ? (
              <p className="text-center text-muted" style={{ padding: 40 }}>
                Vous n'avez encore passé aucun quiz ou examen.
              </p>
            ) : (
              <div className="table-wrapper">
                <table>
                  <thead><tr>
                    <th>Type</th><th>Titre</th><th>Score</th><th>Date</th><th>Statut</th>
                  </tr></thead>
                  <tbody>
                    {history.map(s => (
                      <tr key={s.id}>
                        <td>{s.examId ? '📋 Examen' : '📝 Quiz'}</td>
                        <td><strong>{s.quizTitle || s.examTitle || '–'}</strong></td>
                        <td>
                          <span style={{ color: scoreColor(s.percentageScore || 0), fontWeight: 700 }}>
                            {s.totalScore}/{s.maxScore}
                            {' '}({(s.percentageScore || 0).toFixed(1)}%)
                          </span>
                        </td>
                        <td style={{ fontSize: 12, color: 'var(--text-muted)' }}>
                          {s.submittedAt ? new Date(s.submittedAt).toLocaleString('fr-FR') : '–'}
                        </td>
                        <td>
                          {(s.percentageScore || 0) >= 50
                            ? <span className="flex items-center gap-2" style={{ color: 'var(--secondary)' }}><CheckCircle size={14} /> Réussi</span>
                            : <span className="flex items-center gap-2" style={{ color: 'var(--danger)' }}><XCircle size={14} /> Échoué</span>}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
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
