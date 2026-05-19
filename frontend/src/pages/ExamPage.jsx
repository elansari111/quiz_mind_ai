import { useEffect, useState, useRef, useCallback } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import api from '../api/axios'
import { startExamSession, getActiveExamSubmission, reportExamProgress } from '../api/examApi'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import toast from 'react-hot-toast'
import { Clock, Send, AlertTriangle } from 'lucide-react'
import { useCountdownTimer, formatCountdown } from '../utils/useCountdownTimer'
import LeaderboardTable from '../components/LeaderboardTable'

export default function ExamPage() {
  const { id } = useParams()
  const { user } = useAuth()
  const navigate = useNavigate()
  const isQuiz = window.location.pathname.startsWith('/quiz')

  const [exam, setExam]         = useState(null)
  const [questions, setQuestions] = useState([])
  const [answers, setAnswers]   = useState({})
  const [submitted, setSubmitted] = useState(false)
  const [result, setResult]     = useState(null)
  const [loading, setLoading]   = useState(true)
  const [examEnded, setExamEnded] = useState(false)
  const [submissionId, setSubmissionId] = useState(null)
  const [leaderboard, setLeaderboard] = useState([])
  const [violationCount, setViolationCount] = useState(0)

  const stompRef    = useRef(null)
  const submitRef   = useRef(null)
  const progressTimer = useRef(null)
  const sessionInitiated = useRef(false)

  const timerKey = isQuiz ? `quiz-timer-${id}` : `exam-timer-${id}`
  const durationSecs = exam?.durationMinutes ? exam.durationMinutes * 60 : null
  const clearTimerRef = useRef(() => {})

  const { secondsLeft, syncFromServer, clearTimer } = useCountdownTimer(
    durationSecs != null ? timerKey : null,
    durationSecs,
    () => {
      toast.error('⏰ Temps écoulé ! Soumission automatique.')
      submitRef.current?.()
    },
  )
  clearTimerRef.current = clearTimer

  const handleSubmit = useCallback(async () => {
    if (submitted) return
    setSubmitted(true)
    clearTimerRef.current()

    try {
      const submissionData = {
        answers: Object.entries(answers).map(([qId, aId]) => ({
          questionId: parseInt(qId, 10),
          selectedAnswerId: (typeof aId === 'number' || (typeof aId === 'string' && !isNaN(aId))) ? parseInt(aId, 10) : null,
          textAnswer: (typeof aId === 'string' && isNaN(aId)) ? aId : null,
        })),
      }
      if (isQuiz) {
        submissionData.quizId = parseInt(id, 10)
      } else {
        submissionData.examId = parseInt(id, 10)
      }

      const res = await api.post('/submissions', submissionData)
      setResult(res.data)

      if (!isQuiz) {
        stompRef.current?.publish({
          destination: `/app/exam/${id}/submit`,
          body: JSON.stringify({ studentName: `${user?.firstName} ${user?.lastName}` }),
        })
      }
    } catch (err) {
      toast.error(err.response?.data?.message || 'Erreur lors de la soumission')
      setSubmitted(false)
    }
  }, [submitted, answers, isQuiz, id, user])

  submitRef.current = handleSubmit

  useEffect(() => {
    loadData()
    if (!isQuiz) connectWebSocket()
    return () => {
      stompRef.current?.deactivate()
      clearProgressTimer()
    }
  }, [id])

  const clearProgressTimer = () => {
    if (progressTimer.current) clearTimeout(progressTimer.current)
  }

  const loadData = async () => {
    try {
      if (isQuiz) {
        const res = await api.get(`/quizzes/${id}`)
        setExam(res.data)
        setQuestions(res.data.questions ?? [])
      } else {
        const res = await api.get(`/exams/${id}`)
        setExam(res.data)
        const qRes = await api.get(`/exams/${id}/questions`).catch(() => ({ data: [] }))
        setQuestions(qRes.data)
        if ((res.data.statut === 'ACTIVE' || res.data.statut === 'LOBBY') && !sessionInitiated.current) {
          sessionInitiated.current = true
          let active = await getActiveExamSubmission(id)
          if (!active) {
            active = await startExamSession(id)
          }
          setSubmissionId(active.id)
          if (res.data.statut === 'ACTIVE' && active.remainingTimeSeconds != null) {
            syncFromServer(active.remainingTimeSeconds)
          }
        }
      }
    } catch { 
      toast.error(isQuiz ? 'Quiz introuvable' : 'Examen introuvable') 
      sessionInitiated.current = false
    }
    finally { setLoading(false) }
  }

  const connectWebSocket = () => {
    const client = new Client({
      webSocketFactory: () => new SockJS('/ws'),
      reconnectDelay: 5000,
      onConnect: () => {
        // S'abonner aux événements de cet examen
        client.subscribe(`/topic/exam/${id}`, msg => {
          const data = JSON.parse(msg.body)
          switch (data.event) {
            case 'EXAM_LAUNCHED':
              toast.success('🚀 L\'épreuve commence maintenant ! Bonne chance !')
              loadData()
              break
            case 'TIMER_TICK':
              syncFromServer(data.secondsLeft)
              break
            case 'TIME_UP':
              submitRef.current?.()
              break
            case 'EXAM_FINISHED':
              toast.error('🏁 L\'examen a été terminé par le professeur.')
              setExamEnded(true)
              submitRef.current?.()
              break
            case 'LEADERBOARD_UPDATED':
              if (data.leaderboard) setLeaderboard(data.leaderboard)
              break
          }
        })

        // Notifier que l'étudiant a rejoint
        client.publish({
          destination: `/app/exam/${id}/join`,
          body: JSON.stringify({ studentName: `${user?.firstName} ${user?.lastName}` })
        })
      }
    })
    client.activate()
    stompRef.current = client
  }

  const triggerCheatWarning = (type) => {
    setViolationCount(prev => {
      const next = prev + 1
      
      let FrenchMsg = "⚠️ Action non autorisée ! Tentative d'infraction enregistrée."
      if (type === 'TAB_SWITCH' || type === 'WINDOW_BLUR') {
        FrenchMsg = "⚠️ Sortie de page non autorisée ! Votre professeur a été averti."
      } else if (type === 'RIGHT_CLICK') {
        FrenchMsg = "⚠️ Le clic droit est désactivé pendant l'épreuve."
      } else if (type === 'F12_DEVTOOLS' || type === 'SHORTCUT_DEVTOOLS') {
        FrenchMsg = "⚠️ L'ouverture de la console développeur est interdite."
      }
      toast.error(FrenchMsg, { duration: 4000 })

      if (stompRef.current?.connected) {
        stompRef.current.publish({
          destination: `/topic/exam/${id}`,
          body: JSON.stringify({
            event: 'STUDENT_CHEAT_ATTEMPT',
            studentName: `${user?.firstName} ${user?.lastName}`,
            cheatType: type,
            timestamp: new Date().toISOString()
          })
        })
      }
      return next
    })
  }

  useEffect(() => {
    if (isQuiz || !exam || exam.statut !== 'ACTIVE' || submitted) return undefined

    const handleVisibilityChange = () => {
      if (document.hidden) {
        triggerCheatWarning('TAB_SWITCH')
      }
    }

    const handleWindowBlur = () => {
      triggerCheatWarning('WINDOW_BLUR')
    }

    const handleContextMenu = (e) => {
      e.preventDefault()
      triggerCheatWarning('RIGHT_CLICK')
    }

    const handleKeyDown = (e) => {
      if (e.key === 'F12') {
        e.preventDefault()
        triggerCheatWarning('F12_DEVTOOLS')
        return
      }
      if (e.ctrlKey && (e.shiftKey && ['i', 'I', 'j', 'J', 'c', 'C'].includes(e.key)) || (e.ctrlKey && ['u', 'U'].includes(e.key))) {
        e.preventDefault()
        triggerCheatWarning('SHORTCUT_DEVTOOLS')
      }
    }

    document.addEventListener('visibilitychange', handleVisibilityChange)
    window.addEventListener('blur', handleWindowBlur)
    window.addEventListener('contextmenu', handleContextMenu)
    window.addEventListener('keydown', handleKeyDown)

    return () => {
      document.removeEventListener('visibilitychange', handleVisibilityChange)
      window.removeEventListener('blur', handleWindowBlur)
      window.removeEventListener('contextmenu', handleContextMenu)
      window.removeEventListener('keydown', handleKeyDown)
    }
  }, [exam?.statut, submitted, isQuiz, id, user])

  const handleAnswer = (questionId, answerId) => {
    if (submitted) return
    setAnswers((prev) => {
      const next = { ...prev, [questionId]: answerId }
      if (!isQuiz && submissionId) {
        clearProgressTimer()
        progressTimer.current = setTimeout(() => {
          const count = Object.keys(next).length
          reportExamProgress(submissionId, count, questions.length).catch(() => {})
        }, 400)
      }
      return next
    })
  }

  const isWarning = secondsLeft !== null && secondsLeft < 300

  if (loading) return <div className="loading-screen"><div className="spinner" /></div>

  if (!exam) return (
    <div className="loading-screen">
      <div className="card text-center">
        <AlertTriangle size={48} color="var(--danger)" style={{ margin: 'auto' }} />
        <p style={{ marginTop: 16 }}>{isQuiz ? 'Quiz' : 'Examen'} introuvable ou non actif.</p>
        <button className="btn btn-ghost" style={{ marginTop: 16 }} onClick={() => navigate('/dashboard-etudiant')}>
          Retour
        </button>
      </div>
    </div>
  )

  // ── Résultat ──
  if (result) return (
    <div className="auth-container">
      <div className="card" style={{ maxWidth: 520, width: '100%', textAlign: 'center' }}>
        <div style={{ fontSize: 64, marginBottom: 16 }}>
          {(result.percentageScore || 0) >= 50 ? '🎉' : '😔'}
        </div>
        <h1 style={{ fontSize: 28, fontWeight: 800, marginBottom: 8 }}>
          {(result.percentageScore || 0) >= 50 ? 'Félicitations !' : 'Dommage...'}
        </h1>
        <p className="text-muted" style={{ marginBottom: 28 }}>
          {isQuiz ? 'Quiz' : 'Examen'} terminé — {exam.title}
        </p>
        <div style={{
          background: 'var(--bg)', borderRadius: 12, padding: 24, marginBottom: 24,
          border: `2px solid ${(result.percentageScore||0)>=50?'var(--secondary)':'var(--danger)'}`
        }}>
          <div style={{ fontSize: 52, fontWeight: 800, color: (result.percentageScore||0)>=50?'var(--secondary)':'var(--danger)' }}>
            {(result.percentageScore || 0).toFixed(1)}%
          </div>
          <div className="text-muted" style={{ marginTop: 4 }}>
            {result.totalScore} / {result.maxScore} points
          </div>
        </div>
        {result.feedbackIA && (
          <div style={{ background:'var(--bg)', borderRadius:8, padding:16, textAlign:'left', marginBottom:20 }}>
            <p style={{ fontWeight:600, marginBottom:8 }}>💡 Feedback IA :</p>
            <p style={{ fontSize:14, color:'var(--text-muted)' }}>{result.feedbackIA}</p>
          </div>
        )}
        {leaderboard.length > 0 && (
          <div style={{ marginBottom: 24, textAlign: 'left' }}>
            <h3 style={{ fontSize: 16, marginBottom: 12 }}>Classement</h3>
            <LeaderboardTable entries={leaderboard} highlightStudentId={user?.id} />
          </div>
        )}
        <button className="btn btn-primary btn-full"
          onClick={() => navigate('/dashboard-etudiant')}>
          Retour au tableau de bord
        </button>
      </div>
    </div>
  )

  // ── Exam terminé par le prof ──
  if (examEnded && submitted) return (
    <div className="loading-screen">
      <div className="card text-center" style={{ maxWidth: 400 }}>
        <p style={{ fontSize: 48 }}>🏁</p>
        <h2 style={{ marginTop: 16 }}>Examen terminé</h2>
        <p className="text-muted" style={{ marginTop: 8 }}>Votre réponse a été soumise automatiquement.</p>
      </div>
    </div>
  )

  // ── Salle d'attente (Lobby) ──
  if (exam && exam.statut === 'LOBBY') {
    return (
      <div style={{ minHeight: '100vh', background: 'var(--bg)', display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '24px' }}>
        <div className="card text-center" style={{ maxWidth: 500, width: '100%', padding: '40px 32px', boxShadow: 'var(--shadow)', border: '1px solid var(--border)', background: 'var(--bg-card)' }}>
          <div style={{ display: 'inline-flex', alignItems: 'center', justifyContent: 'center', width: 80, height: 80, borderRadius: '50%', background: 'rgba(108,99,255,0.15)', marginBottom: 24 }}>
            <Clock size={40} style={{ color: 'var(--primary)', animation: 'pulse 1.5s infinite' }} />
          </div>
          <h1 style={{ fontSize: 24, fontWeight: 800, marginBottom: 12 }}>Salle d'attente</h1>
          <h2 style={{ fontSize: 18, color: 'var(--primary)', fontWeight: 600, marginBottom: 16 }}>{exam.title}</h2>
          
          <div style={{ background: 'var(--bg)', borderRadius: 12, padding: 20, marginBottom: 24, border: '1px solid var(--border)' }}>
            <div className="spinner" style={{ margin: '0 auto 16px auto', borderTopColor: 'var(--primary)' }} />
            <p style={{ fontSize: 14, color: 'var(--text-muted)', lineHeight: 1.6 }}>
              Vous êtes bien connecté !<br />
              Veuillez patienter pendant que le professeur attend que tous les étudiants rejoignent la session.
            </p>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 8, fontSize: 13, color: 'var(--text-muted)' }}>
            <span style={{ display: 'inline-block', width: 8, height: 8, borderRadius: '50%', background: 'var(--secondary)' }} />
            Statut : Connecté & Prêt
          </div>
        </div>
      </div>
    )
  }

  // ── Page exam ──
  return (
    <div style={{ minHeight: '100vh', background: 'var(--bg)', padding: '24px' }}>
      {/* Header sticky */}
      <div style={{
        position: 'sticky', top: 16, zIndex: 100, display: 'flex',
        justifyContent: 'space-between', alignItems: 'center',
        background: 'var(--bg-card)', border: '1px solid var(--border)',
        borderRadius: 12, padding: '16px 24px', marginBottom: 32,
        boxShadow: 'var(--shadow)'
      }}>
        <div>
          <h2 style={{ fontWeight: 700, fontSize: 18 }}>{exam.title}</h2>
          <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginTop: 4 }}>
            <p className="text-muted" style={{ fontSize: 13 }}>
              {questions.length} question{questions.length !== 1 ? 's' : ''} •
              {' '}{Object.keys(answers).length} réponse{Object.keys(answers).length !== 1?'s':''} saisies
            </p>
            {violationCount > 0 && (
              <span className="badge badge-danger" style={{ background: 'rgba(255, 77, 109, 0.15)', color: 'var(--danger)', fontSize: 11, border: '1px solid rgba(255, 77, 109, 0.3)' }}>
                ⚠️ {violationCount} infraction{violationCount > 1 ? 's' : ''}
              </span>
            )}
          </div>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: 16 }}>
          <div className={`timer-box ${isWarning ? 'timer-warning' : ''}`}>
            <Clock size={20} style={{ verticalAlign: 'middle', marginRight: 8 }} />
            {formatCountdown(secondsLeft)}
          </div>
          <button id="btn-submit-exam" className="btn btn-primary"
            onClick={handleSubmit} disabled={submitted}>
            <Send size={16} /> Soumettre
          </button>
        </div>
      </div>

      {/* Questions */}
      <div style={{ maxWidth: 760, margin: '0 auto' }}>
        {questions.length === 0 ? (
          <div className="card text-center" style={{ padding: 60 }}>
            <p className="text-muted">Cet {isQuiz ? 'quiz' : 'examen'} n'a pas encore de questions configurées.</p>
          </div>
        ) : questions.map((q, idx) => (
          <div key={q.id} className="question-card">
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 16 }}>
              <span style={{ fontWeight: 700, fontSize: 15 }}>
                Question {idx + 1}
              </span>
              <span className="badge badge-purple">{q.points} pt{q.points > 1 ? 's' : ''}</span>
            </div>
            <p style={{ marginBottom: 20, fontSize: 16, lineHeight: 1.7 }}>{q.questionText}</p>

            {/* Options de réponse */}
            {q.answers?.map(ans => (
              <div key={ans.id}
                className={`answer-option ${answers[q.id] === ans.id ? 'selected' : ''}`}
                onClick={() => handleAnswer(q.id, ans.id)}>
                <div style={{
                  width: 20, height: 20, borderRadius: '50%',
                  border: `2px solid ${answers[q.id] === ans.id ? 'var(--primary)' : 'var(--border)'}`,
                  background: answers[q.id] === ans.id ? 'var(--primary)' : 'transparent',
                  flexShrink: 0
                }} />
                <span style={{ fontSize: 14 }}>{ans.text}</span>
              </div>
            ))}

            {/* Question ouverte */}
            {q.questionType === 'SHORT_ANSWER' || q.questionType === 'ESSAY' ? (
              <textarea className="form-textarea"
                placeholder="Écrivez votre réponse..."
                value={answers[q.id] || ''}
                onChange={e => setAnswers(prev => ({ ...prev, [q.id]: e.target.value }))}
                disabled={submitted}
              />
            ) : null}
          </div>
        ))}

        {questions.length > 0 && (
          <div style={{ textAlign: 'center', marginTop: 32 }}>
            <button id="btn-submit-final" className="btn btn-primary"
              onClick={handleSubmit} disabled={submitted}
              style={{ padding: '14px 48px', fontSize: 16 }}>
              <Send size={18} /> Soumettre l'{isQuiz ? 'quiz' : 'examen'}
            </button>
          </div>
        )}
      </div>
    </div>
  )
}
