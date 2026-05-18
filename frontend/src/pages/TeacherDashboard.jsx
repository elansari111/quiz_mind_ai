import { useCallback, useEffect, useRef, useState } from 'react'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import toast from 'react-hot-toast'
import { BookOpen, ChevronDown, ChevronRight, LogOut, Plus, Users, X, PlayCircle, Zap, Award } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { getTeacherQuizBoard, getTentativeDetail, getQuizLeaderboard, getQuizStatistics, createEvalQuiz } from '../api/teacherApi'
import LeaderboardTable from '../components/LeaderboardTable'
import LiveActivityFeed from '../components/LiveActivityFeed'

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

export default function TeacherDashboard({ embedded = false }) {
  const { user, logout } = useAuth()
  const [board, setBoard] = useState(null)
  const [loading, setLoading] = useState(true)
  const [expanded, setExpanded] = useState({})
  const [showCreateQuiz, setShowCreateQuiz] = useState(false)
  const [newQuiz, setNewQuiz] = useState({ titre: '', description: '', dureeMinutes: 30 })
  const [creating, setCreating] = useState(false)
  const [detail, setDetail] = useState(null)
  const [detailLoading, setDetailLoading] = useState(false)
  const [quizStats, setQuizStats] = useState({})
  const [quizLeaderboards, setQuizLeaderboards] = useState({})
  const [activities, setActivities] = useState([])
  const stompRef = useRef(null)
  const activityId = useRef(0)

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
      const msg = err.response?.data?.message || err.message || 'Erreur de chargement'
      toast.error(msg)
      if (msg.includes('évaluation') || msg.includes('eval')) {
        toast('Utilisez le compte prof@quizmind.com pour le module quiz eval.', { duration: 6000 })
      }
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

  const pushActivity = (message) => {
    activityId.current += 1
    setActivities((prev) => [
      { id: activityId.current, time: new Date().toLocaleTimeString('fr-FR'), message },
      ...prev,
    ])
  }

  const loadQuizMonitoring = async (quizId) => {
    try {
      const [stats, lb] = await Promise.all([
        getQuizStatistics(quizId),
        getQuizLeaderboard(quizId),
      ])
      setQuizStats((prev) => ({ ...prev, [quizId]: stats }))
      setQuizLeaderboards((prev) => ({ ...prev, [quizId]: lb }))
    } catch (err) {
      const msg = err.response?.data?.message || 'Impossible de charger le classement'
      toast.error(msg)
    }
  }

  const handleWsEvent = (payload) => {
    const {
      event,
      studentName,
      quizId,
      tentativeId,
      score,
      totalPoints,
      answeredCount,
      totalQuestions,
      leaderboard,
    } = payload

    if (event === 'studentStartedQuiz') {
      toast(`${studentName} a commencé le quiz`, { icon: '▶️' })
      pushActivity(`${studentName} a commencé le quiz`)
      patchStudent(quizId, {
        statutCode: 'EN_COURS',
        statutLabel: 'En cours',
        tentativeId,
        etudiantNom: studentName,
      }, tentativeId, studentName)
      loadBoard()
    } else if (event === 'studentFinishedQuiz') {
      toast.success(`${studentName} a terminé — score : ${score ?? 0}/${totalPoints ?? '?'}`)
      pushActivity(`${studentName} a terminé — ${score ?? 0}/${totalPoints ?? '?'} pts`)
      patchStudent(quizId, {
        statutCode: 'TERMINE',
        statutLabel: 'Terminé',
        score,
        dateFin: payload.finishedAt,
        tentativeId,
        etudiantNom: studentName,
      }, tentativeId, studentName)
      loadBoard()
    } else if (event === 'studentProgress') {
      pushActivity(`${studentName} — ${answeredCount ?? '?'}/${totalQuestions ?? '?'} réponses`)
      patchStudent(quizId, { statutCode: 'EN_COURS', statutLabel: 'En cours' }, tentativeId, studentName)
    } else if (event === 'leaderboardUpdated' && leaderboard) {
      setQuizLeaderboards((prev) => ({ ...prev, [quizId]: leaderboard }))
    } else if (event === 'studentDuplicateTab') {
      toast.error(`${studentName} : multi-onglet détecté`)
      pushActivity(`${studentName} : multi-onglet détecté`)
    } else {
      loadBoard()
    }
    if (quizId) loadQuizMonitoring(quizId)
  }

  const patchStudent = (quizId, patch, tentativeId, studentName) => {
    setBoard((prev) => {
      if (!prev) return prev
      return {
        ...prev,
        quizzes: prev.quizzes.map((q) =>
          Number(q.id) !== Number(quizId)
            ? q
            : {
                ...q,
                etudiants: q.etudiants.map((e) => {
                  const match =
                    (tentativeId != null && e.tentativeId === tentativeId)
                    || (studentName && e.etudiantNom === studentName)
                  return match ? { ...e, ...patch } : e
                }),
              },
        ),
      }
    })
  }

  const toggleQuiz = (quizId) => {
    setExpanded((prev) => {
      const next = !prev[quizId]
      if (next) loadQuizMonitoring(quizId)
      return { ...prev, [quizId]: next }
    })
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

  const handleCreateQuiz = async (e) => {
    e.preventDefault()
    if (!newQuiz.titre.trim()) {
      toast.error('Titre requis')
      return
    }
    setCreating(true)
    try {
      await createEvalQuiz({
        titre: newQuiz.titre.trim(),
        description: newQuiz.description.trim(),
        dureeMinutes: Number(newQuiz.dureeMinutes) || 30,
        dateDebut: new Date().toISOString(),
        questions: [],
      })
      toast.success('Quiz créé — visible sur /student-dashboard')
      setShowCreateQuiz(false)
      setNewQuiz({ titre: '', description: '', dureeMinutes: 30 })
      loadBoard()
    } catch (err) {
      toast.error(err.response?.data?.message || 'Erreur création quiz')
    } finally {
      setCreating(false)
    }
  }

  const createQuizCard = (
    <div className="card" style={{ marginBottom: 16, border: '1px solid rgba(108,99,255,0.35)' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 12, flexWrap: 'wrap' }}>
        <div>
          <h3 style={{ fontSize: 15, fontWeight: 600 }}>Quiz évaluation (étudiants)</h3>
          <p className="text-muted" style={{ fontSize: 13, marginTop: 6 }}>
            Visible sur <strong>/student-dashboard</strong>. Démo : prof@quizmind.com / etudiant1@quizmind.com — password
          </p>
        </div>
        <button type="button" className="btn btn-primary btn-sm" onClick={() => setShowCreateQuiz((v) => !v)}>
          <Plus size={14} /> {showCreateQuiz ? 'Annuler' : 'Nouveau quiz eval'}
        </button>
      </div>
      {showCreateQuiz && (
        <form onSubmit={handleCreateQuiz} style={{ marginTop: 16, display: 'grid', gap: 12, maxWidth: 480 }}>
          <input className="form-input" placeholder="Titre" value={newQuiz.titre}
            onChange={(e) => setNewQuiz({ ...newQuiz, titre: e.target.value })} required />
          <textarea className="form-input" placeholder="Description" rows={2} value={newQuiz.description}
            onChange={(e) => setNewQuiz({ ...newQuiz, description: e.target.value })} />
          <input className="form-input" type="number" min={1} placeholder="Durée (min)"
            value={newQuiz.dureeMinutes}
            onChange={(e) => setNewQuiz({ ...newQuiz, dureeMinutes: e.target.value })} />
          <button type="submit" className="btn btn-primary" disabled={creating}>
            {creating ? 'Création…' : 'Créer le quiz'}
          </button>
        </form>
      )}
    </div>
  )

  if (embedded) {
    return (
      <>
        {createQuizCard}
        {loading ? (
          <div className="loading-screen"><div className="spinner" /></div>
        ) : !board?.quizzes?.length ? (
          <div className="card">
            <p className="text-muted" style={{ padding: 24, textAlign: 'center' }}>
              Aucun quiz eval. Créez-en un ou utilisez le compte démo prof@quizmind.com.
            </p>
          </div>
        ) : (
          <QuizBoardPanel
            board={board}
            stats={stats}
            activities={activities}
            expanded={expanded}
            quizStats={quizStats}
            quizLeaderboards={quizLeaderboards}
            toggleQuiz={toggleQuiz}
            openDetail={openDetail}
          />
        )}
        {(detail || detailLoading) && (
          <DetailModal detail={detail} loading={detailLoading} onClose={() => setDetail(null)} />
        )}
      </>
    )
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
            Suivi en temps réel (WebSocket) + scores et classement
          </p>
        </div>

        {createQuizCard}

        {loading ? (
          <div className="loading-screen">
            <div className="spinner" />
          </div>
        ) : !board?.quizzes?.length ? (
          <div className="card">
            <p className="text-muted" style={{ padding: 24, textAlign: 'center' }}>
              Aucun quiz eval. Créez-en un ou utilisez le compte démo prof@quizmind.com.
            </p>
          </div>
        ) : (
          <QuizBoardPanel
            board={board}
            stats={stats}
            activities={activities}
            expanded={expanded}
            quizStats={quizStats}
            quizLeaderboards={quizLeaderboards}
            toggleQuiz={toggleQuiz}
            openDetail={openDetail}
          />
        )}
      </main>

      {(detail || detailLoading) && (
        <DetailModal detail={detail} loading={detailLoading} onClose={() => setDetail(null)} />
      )}
    </div>
  )
}

function QuizBoardPanel({
  board,
  stats,
  activities,
  expanded,
  quizStats,
  quizLeaderboards,
  toggleQuiz,
  openDetail,
}) {
  return (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
            <div className="card-grid" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: 20 }}>
              <div className="stat-card" style={{ background: 'linear-gradient(135deg, rgba(108, 99, 255, 0.05), rgba(108, 99, 255, 0.15))', border: '1px solid rgba(108, 99, 255, 0.25)', backdropFilter: 'blur(10px)', transition: 'all 0.3s ease' }}>
                <div className="stat-icon" style={{ background: 'rgba(108, 99, 255, 0.15)', color: 'var(--primary)', display: 'flex', alignItems: 'center', justifyContent: 'center' }}><BookOpen size={20} /></div>
                <div>
                  <div className="stat-value">{stats.totalQuizzes}</div>
                  <div className="stat-label">Quiz créés</div>
                </div>
              </div>
              
              <div className="stat-card" style={{ background: 'linear-gradient(135deg, rgba(0, 212, 170, 0.05), rgba(0, 212, 170, 0.15))', border: '1px solid rgba(0, 212, 170, 0.25)', backdropFilter: 'blur(10px)', transition: 'all 0.3s ease' }}>
                <div className="stat-icon" style={{ background: 'rgba(0, 212, 170, 0.15)', color: 'var(--secondary)', display: 'flex', alignItems: 'center', justifyContent: 'center' }}><PlayCircle size={20} /></div>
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
                <div className="stat-icon" style={{ background: stats.activeStudents > 0 ? 'rgba(255, 184, 48, 0.15)' : 'rgba(139, 147, 184, 0.15)', color: 'var(--warning)', display: 'flex', alignItems: 'center', justifyContent: 'center' }}><Zap size={20} /></div>
                <div>
                  <div className="stat-value" style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                    {stats.activeStudents}
                    {stats.activeStudents > 0 && <span style={{ width: 8, height: 8, borderRadius: '50%', background: 'var(--warning)', display: 'inline-block', animation: 'pulse 1.2s infinite' }} />}
                  </div>
                  <div className="stat-label">Étudiants en direct</div>
                </div>
              </div>
              
              <div className="stat-card" style={{ background: 'linear-gradient(135deg, rgba(255, 77, 109, 0.05), rgba(255, 77, 109, 0.15))', border: '1px solid rgba(255, 77, 109, 0.25)', backdropFilter: 'blur(10px)', transition: 'all 0.3s ease' }}>
                <div className="stat-icon" style={{ background: 'rgba(255, 77, 109, 0.15)', color: 'var(--danger)', display: 'flex', alignItems: 'center', justifyContent: 'center' }}><Award size={20} /></div>
                <div>
                  <div className="stat-value">{stats.finishedStudents}</div>
                  <div className="stat-label">Tentatives terminées</div>
                </div>
              </div>
            </div>

            <div style={{ height: 1, background: 'var(--border)', margin: '8px 0' }} />

            <div className="card" style={{ marginBottom: 16 }}>
              <h3 style={{ fontSize: 15, fontWeight: 600, marginBottom: 12 }}>Activité en direct</h3>
              <LiveActivityFeed activities={activities} />
            </div>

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
                  <div style={{ marginTop: 20 }}>
                    {quizStats[quiz.id] && (
                      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(120px, 1fr))', gap: 10, marginBottom: 16 }}>
                        <MiniStat label="En cours" value={quizStats[quiz.id].activeStudentsCount} />
                        <MiniStat label="Terminés" value={quizStats[quiz.id].finishedStudentsCount} />
                        <MiniStat label="Moyenne %" value={`${(quizStats[quiz.id].averagePercentage ?? 0).toFixed(1)}%`} />
                        <MiniStat label="Meilleur" value={quizStats[quiz.id].highestScore ?? 0} />
                      </div>
                    )}
                    {quizLeaderboards[quiz.id]?.length > 0 && (
                      <div style={{ marginBottom: 16 }}>
                        <h4 style={{ fontSize: 14, marginBottom: 8 }}>Classement</h4>
                        <LeaderboardTable entries={quizLeaderboards[quiz.id]} />
                      </div>
                    )}
                    <div style={{ overflowX: 'auto' }}>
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
                  </div>
                )}
              </div>
            ))}
          </div>
  )
}

function MiniStat({ label, value }) {
  return (
    <div style={{ padding: 10, borderRadius: 8, border: '1px solid var(--border)', textAlign: 'center' }}>
      <div style={{ fontSize: 18, fontWeight: 700 }}>{value}</div>
      <div className="text-muted" style={{ fontSize: 11 }}>{label}</div>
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
