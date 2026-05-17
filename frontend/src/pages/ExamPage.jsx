import { useEffect, useState, useRef } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import api from '../api/axios'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import toast from 'react-hot-toast'
import { Clock, Send, AlertTriangle } from 'lucide-react'

export default function ExamPage() {
  const { id } = useParams()
  const { user } = useAuth()
  const navigate = useNavigate()
  const isQuiz = window.location.pathname.startsWith('/quiz')

  const [exam, setExam]         = useState(null)
  const [questions, setQuestions] = useState([])
  const [answers, setAnswers]   = useState({})   // { questionId: answerId }
  const [timeLeft, setTimeLeft] = useState(null)
  const [submitted, setSubmitted] = useState(false)
  const [result, setResult]     = useState(null)
  const [loading, setLoading]   = useState(true)
  const [examEnded, setExamEnded] = useState(false)

  const stompRef    = useRef(null)
  const timerRef    = useRef(null)

  useEffect(() => {
    loadData()
    if (!isQuiz) connectWebSocket()
    return () => {
      stompRef.current?.deactivate()
      clearInterval(timerRef.current)
    }
  }, [id])

  const loadData = async () => {
    try {
      if (isQuiz) {
        const res = await api.get(`/quizzes/${id}`)
        setExam(res.data)
        setQuestions(res.data.questions ?? [])
        setTimeLeft(res.data.durationMinutes * 60)
      } else {
        const res = await api.get(`/exams/${id}`)
        setExam(res.data)
        setTimeLeft(res.data.durationMinutes * 60)
        // Charger les questions
        const qRes = await api.get(`/exams/${id}/questions`).catch(() => ({ data: [] }))
        setQuestions(qRes.data)
      }
    } catch { toast.error(isQuiz ? 'Quiz introuvable' : 'Examen introuvable') }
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
            case 'TIMER_TICK':
              setTimeLeft(data.secondsLeft)
              break
            case 'TIME_UP':
              toast.error('⏰ Temps écoulé ! Soumission automatique.')
              handleSubmit()
              break
            case 'EXAM_FINISHED':
              toast.error('🏁 L\'examen a été terminé par le professeur.')
              setExamEnded(true)
              handleSubmit()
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

  const handleAnswer = (questionId, answerId) => {
    if (submitted) return
    setAnswers(prev => ({ ...prev, [questionId]: answerId }))
  }

  const handleSubmit = async () => {
    if (submitted) return
    setSubmitted(true)
    clearInterval(timerRef.current)

    try {
      const submissionData = {
        answers: Object.entries(answers).map(([qId, aId]) => ({
          questionId: parseInt(qId),
          selectedAnswerId: (typeof aId === 'number' || (typeof aId === 'string' && !isNaN(aId))) ? parseInt(aId) : null,
          textAnswer: (typeof aId === 'string' && isNaN(aId)) ? aId : null
        }))
      }
      if (isQuiz) {
        submissionData.quizId = parseInt(id)
      } else {
        submissionData.examId = parseInt(id)
      }

      const res = await api.post('/submissions', submissionData)
      setResult(res.data)

      if (!isQuiz) {
        // Notifier le serveur via WS
        stompRef.current?.publish({
          destination: `/app/exam/${id}/submit`,
          body: JSON.stringify({ studentName: `${user?.firstName} ${user?.lastName}` })
        })
      }
    } catch (err) {
      toast.error('Erreur lors de la soumission')
      setSubmitted(false)
    }
  }

  // Format du timer
  const formatTime = secs => {
    if (secs === null) return '--:--'
    const m = Math.floor(secs / 60).toString().padStart(2, '0')
    const s = (secs % 60).toString().padStart(2, '0')
    return `${m}:${s}`
  }

  const isWarning = timeLeft !== null && timeLeft < 300 // < 5 min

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
          <p className="text-muted" style={{ fontSize: 13 }}>
            {questions.length} question{questions.length !== 1 ? 's' : ''} •
            {' '}{Object.keys(answers).length} réponse{Object.keys(answers).length !== 1?'s':''} saisies
          </p>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: 16 }}>
          <div className={`timer-box ${isWarning ? 'timer-warning' : ''}`}>
            <Clock size={20} style={{ verticalAlign: 'middle', marginRight: 8 }} />
            {formatTime(timeLeft)}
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
