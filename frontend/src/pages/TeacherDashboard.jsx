import { useCallback, useEffect, useRef, useState } from 'react'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import toast from 'react-hot-toast'
import { BookOpen, ChevronDown, ChevronRight, LogOut, Users, X } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { getTeacherQuizBoard, getTentativeDetail } from '../api/teacherApi'

const STATUT_STYLES = {
  PAS_COMMENCE: { color: 'var(--text-muted)' },
  EN_COURS: { color: 'var(--warning)' },
  TERMINE: { color: 'var(--secondary)' },
  EXPIRE: { color: 'var(--danger)' },
}

function formatDate(d) {
  if (!d) return '—'
  return new Date(d).toLocaleString('fr-FR', { dateStyle: 'short', timeStyle: 'short' })
}

export default function TeacherDashboard() {
  const { user, logout } = useAuth()
  const [board, setBoard] = useState(null)
  const [loading, setLoading] = useState(true)
  const [expanded, setExpanded] = useState({})
  const [detail, setDetail] = useState(null)
  const [detailLoading, setDetailLoading] = useState(false)
  const stompRef = useRef(null)

  const computeStats = () => {
    if (!board || !board.quizzes) return { totalQuizzes: 0, activeQuizzes: 0, activeStudents: 0, finishedStudents: 0 }
    
    let totalQuizzes = board.quizzes.length
    let activeQuizzes = board.quizzes.filter(q => q.actif).length
    let activeStudents = 0
    let finishedStudents = 0
    
    board.quizzes.forEach(q => {
      if (q.etudiants) {
        q.etudiants.forEach(e => {
          if (e.statutCode === 'EN_COURS') {
            activeStudents++
          } else if (e.statutCode === 'TERMINE' || e.statutCode === 'EXPIRE') {
            finishedStudents++
          }
        })
      }
    })
    
    return { totalQuizzes, activeQuizzes, activeStudents, finishedStudents }
  }

  const stats = computeStats()

  const loadBoard = useCallback(async () => {
    setLoading(true)
    try {
      const data = await getTeacherQuizBoard()
      setBoard(data)
    } catch (err) {
      toast.error(err.response?.data?.message || 'Erreur de chargement')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadBoard()
  }, [loadBoard])

  useEffect(() => {
    if (!board?.profId) return undefined

    const client = new Client({
      webSocketFactory: () => new SockJS('/ws'),
      reconnectDelay: 5000,
      onConnect: () => {
        client.subscribe(`/topic/teacher/${board.profId}`, (msg) => {
          try {
            handleWsEvent(JSON.parse(msg.body))
          } catch {
            loadBoard()
          }
        })
      },
    })
    client.activate()
    stompRef.current = client
    return () => client.deactivate()
  }, [board?.profId, loadBoard])

  const handleWsEvent = (payload) => {
    const { event, studentName, quizId, score, totalPoints } = payload

    if (event === 'studentStartedQuiz') {
      toast(`${studentName} a commencé le quiz`, { icon: '▶️' })
      patchStudent(quizId, studentName, { statutCode: 'EN_COURS', statutLabel: 'En cours' })
    } else if (event === 'studentFinishedQuiz') {
      toast.success(`${studentName} a terminé — score : ${score ?? 0}/${totalPoints ?? '?'}`)
      patchStudent(quizId, studentName, {
        statutCode: 'TERMINE',
        statutLabel: 'Terminé',
        score,
        dateFin: payload.finishedAt,
      })
    } else if (event === 'studentDuplicateTab') {
      toast.error(`${studentName} : multi-onglet détecté`)
    } else {
      loadBoard()
    }
  }

  const patchStudent = (quizId, studentName, patch) => {
    setBoard((prev) => {
      if (!prev) return prev
      return {
        ...prev,
        quizzes: prev.quizzes.map((q) =>
          Number(q.id) !== Number(quizId)
            ? q
            : {
                ...q,
                etudiants: q.etudiants.map((e) =>
                  e.etudiantNom === studentName ? { ...e, ...patch } : e,
                ),
              },
        ),
      }
    })
  }

  const toggleQuiz = (quizId) => {
    setExpanded((prev) => ({ ...prev, [quizId]: !prev[quizId] }))
  }

  const openDetail = async (tentativeId) => {
    if (!tentativeId) return
    setDetailLoading(true)
    setDetail(null)
    try {
      setDetail(await getTentativeDetail(tentativeId))
    } catch {
      toast.error('Impossible de charger le détail')
    } finally {
      setDetailLoading(false)
    }
  }

  return (
    <div className="app-layout">
      <aside className="sidebar">
        <div className="sidebar-logo">🧠 QuizMind AI</div>
        <nav className="sidebar-nav">
          <button type="button" className="nav-item active">
            <BookOpen size={18} /> Tableau prof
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
        <div style={{ marginBottom: 24 }}>
          <h1 style={{ fontSize: 28, fontWeight: 700 }}>Tableau de bord professeur</h1>
          <p className="text-muted" style={{ marginTop: 4 }}>
            Suivi en temps réel (WebSocket) + état initial au chargement
          </p>
        </div>

        {loading ? (
          <div className="loading-screen">
            <div className="spinner" />
          </div>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
            {/* Live Stat Cards Grid */}
            <div className="card-grid" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: 20 }}>
              <div className="stat-card" style={{ background: 'linear-gradient(135deg, rgba(108, 99, 255, 0.05), rgba(108, 99, 255, 0.15))', border: '1px solid rgba(108, 99, 255, 0.25)', backdropFilter: 'blur(10px)', transition: 'all 0.3s ease' }}>
                <div className="stat-icon" style={{ background: 'rgba(108, 99, 255, 0.15)', color: 'var(--primary)' }}>📚</div>
                <div>
                  <div className="stat-value">{stats.totalQuizzes}</div>
                  <div className="stat-label">Quiz créés</div>
                </div>
              </div>
              
              <div className="stat-card" style={{ background: 'linear-gradient(135deg, rgba(0, 212, 170, 0.05), rgba(0, 212, 170, 0.15))', border: '1px solid rgba(0, 212, 170, 0.25)', backdropFilter: 'blur(10px)', transition: 'all 0.3s ease' }}>
                <div className="stat-icon" style={{ background: 'rgba(0, 212, 170, 0.15)', color: 'var(--secondary)' }}>🟢</div>
                <div>
                  <div className="stat-value">{stats.activeQuizzes}</div>
                  <div className="stat-label">Quiz actifs</div>
                </div>
              </div>
              
              <div className="stat-card" style={{ 
                background: stats.activeStudents > 0 ? 'linear-gradient(135deg, rgba(255, 184, 48, 0.1), rgba(255, 184, 48, 0.2))' : 'linear-gradient(135deg, rgba(139, 147, 184, 0.05), rgba(139, 147, 184, 0.15))', 
                border: stats.activeStudents > 0 ? '1px solid rgba(255, 184, 48, 0.4)' : '1px solid var(--border)', 
                backdropFilter: 'blur(10px)',
                transition: 'all 0.5s ease',
                boxShadow: stats.activeStudents > 0 ? '0 0 20px rgba(255, 184, 48, 0.15)' : 'none'
              }}>
                <div className="stat-icon" style={{ background: stats.activeStudents > 0 ? 'rgba(255, 184, 48, 0.15)' : 'rgba(139, 147, 184, 0.15)', color: 'var(--warning)' }}>⚡</div>
                <div>
                  <div className="stat-value" style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                    {stats.activeStudents}
                    {stats.activeStudents > 0 && <span style={{ width: 8, height: 8, borderRadius: '50%', background: 'var(--warning)', display: 'inline-block', animation: 'pulse 1.2s infinite' }} />}
                  </div>
                  <div className="stat-label">Étudiants en direct</div>
                </div>
              </div>
              
              <div className="stat-card" style={{ background: 'linear-gradient(135deg, rgba(255, 77, 109, 0.05), rgba(255, 77, 109, 0.15))', border: '1px solid rgba(255, 77, 109, 0.25)', backdropFilter: 'blur(10px)', transition: 'all 0.3s ease' }}>
                <div className="stat-icon" style={{ background: 'rgba(255, 77, 109, 0.15)', color: 'var(--danger)' }}>🎓</div>
                <div>
                  <div className="stat-value">{stats.finishedStudents}</div>
                  <div className="stat-label">Tentatives terminées</div>
                </div>
              </div>
            </div>

            <div style={{ height: 1, background: 'var(--border)', margin: '8px 0' }} />

            {(board?.quizzes ?? []).map((quiz) => (
              <div key={quiz.id} className="card">
                <button
                  type="button"
                  onClick={() => toggleQuiz(quiz.id)}
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: 12,
                    width: '100%',
                    background: 'none',
                    border: 'none',
                    color: 'var(--text)',
                    cursor: 'pointer',
                    textAlign: 'left',
                    padding: 0,
                  }}
                >
                  {expanded[quiz.id] ? <ChevronDown size={20} /> : <ChevronRight size={20} />}
                  <div style={{ flex: 1 }}>
                    <h3 style={{ fontSize: 18, fontWeight: 600 }}>{quiz.titre}</h3>
                    <p className="text-muted" style={{ fontSize: 13, marginTop: 4 }}>
                      {quiz.dureeMinutes} min · {quiz.actif ? 'Actif' : 'Inactif'}
                    </p>
                  </div>
                </button>

                {expanded[quiz.id] && (
                  <div style={{ marginTop: 20, overflowX: 'auto' }}>
                    <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 14 }}>
                      <thead>
                        <tr style={{ borderBottom: '1px solid var(--border)', color: 'var(--text-muted)' }}>
                          <th style={{ textAlign: 'left', padding: '8px 12px' }}>Étudiant</th>
                          <th style={{ textAlign: 'left', padding: '8px 12px' }}>Statut</th>
                          <th style={{ textAlign: 'left', padding: '8px 12px' }}>Score</th>
                          <th style={{ textAlign: 'left', padding: '8px 12px' }}>Début</th>
                          <th style={{ textAlign: 'left', padding: '8px 12px' }}>Fin</th>
                        </tr>
                      </thead>
                      <tbody>
                        {quiz.etudiants?.map((row) => {
                          const color = STATUT_STYLES[row.statutCode]?.color || STATUT_STYLES.PAS_COMMENCE.color
                          return (
                            <tr
                              key={row.etudiantId}
                              style={{
                                borderBottom: '1px solid var(--border)',
                                cursor: row.tentativeId ? 'pointer' : 'default',
                              }}
                              onClick={() => row.tentativeId && openDetail(row.tentativeId)}
                            >
                              <td style={{ padding: '10px 12px' }}>
                                <Users size={14} style={{ marginRight: 6, verticalAlign: 'middle' }} />
                                {row.etudiantNom}
                              </td>
                              <td style={{ padding: '10px 12px', color }}>{row.statutLabel}</td>
                              <td style={{ padding: '10px 12px' }}>
                                {row.score != null ? `${row.score} pts` : '—'}
                              </td>
                              <td style={{ padding: '10px 12px' }}>{formatDate(row.dateDebut)}</td>
                              <td style={{ padding: '10px 12px' }}>{formatDate(row.dateFin)}</td>
                            </tr>
                          )
                        })}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            ))}
          </div>
        )}
      </main>

      {(detail || detailLoading) && (
        <DetailModal detail={detail} loading={detailLoading} onClose={() => setDetail(null)} />
      )}
    </div>
  )
}

function DetailModal({ detail, loading, onClose }) {
  return (
    <div
      style={{
        position: 'fixed',
        inset: 0,
        background: 'rgba(0,0,0,0.6)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        zIndex: 200,
        padding: 24,
      }}
      onClick={onClose}
    >
      <div
        className="card"
        style={{ maxWidth: 560, width: '100%', maxHeight: '80vh', overflow: 'auto' }}
        onClick={(e) => e.stopPropagation()}
      >
        <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 16 }}>
          <h2 style={{ fontSize: 20 }}>Détail de la tentative</h2>
          <button type="button" className="btn btn-ghost btn-sm" onClick={onClose}>
            <X size={18} />
          </button>
        </div>

        {loading ? (
          <div className="loading-screen">
            <div className="spinner" />
          </div>
        ) : detail ? (
          <>
            <p>
              <strong>{detail.etudiantNom}</strong> — {detail.quizTitre}
            </p>
            <p className="text-muted" style={{ marginTop: 8, fontSize: 13 }}>
              Score : {detail.score ?? 0} / {detail.totalPoints} · {detail.statut}
            </p>
            <div style={{ marginTop: 20 }}>
              {detail.reponses?.map((r) => (
                <div
                  key={r.questionId}
                  style={{
                    padding: 12,
                    marginBottom: 8,
                    borderRadius: 8,
                    border: '1px solid var(--border)',
                    background: r.correct ? 'rgba(0,212,170,0.08)' : 'rgba(255,77,109,0.06)',
                  }}
                >
                  <p style={{ fontWeight: 600, fontSize: 14 }}>{r.texte}</p>
                  <p style={{ fontSize: 13, marginTop: 6 }}>Réponse : {r.reponseSoumise || '—'}</p>
                  <p className="text-muted" style={{ fontSize: 12 }}>
                    {r.pointsObtenus}/{r.pointsMax} pts
                    {!r.correct && ` · attendu : ${r.reponseCorrecte}`}
                  </p>
                </div>
              ))}
            </div>
          </>
        ) : null}
      </div>
    </div>
  )
}
