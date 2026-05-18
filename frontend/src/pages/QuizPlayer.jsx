import { useEffect, useState, useRef, useCallback } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import toast from 'react-hot-toast'
import { Clock, Send, ArrowLeft, CheckCircle, XCircle } from 'lucide-react'
import { getQuizQuestions, submitQuiz, getQuizResult, reportQuizProgress } from '../api/api'
import { useCountdownTimer, formatCountdown } from '../utils/useCountdownTimer'
import { getStoredTabSession, setupQuizTabLock } from '../utils/quizTabLock'

const answersKey = (tentativeId) => `eval-quiz-answers-${tentativeId}`

function parseOptions(options) {
  if (!options) return []
  try {
    const parsed = JSON.parse(options)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return options.split('|').map((s) => s.trim()).filter(Boolean)
  }
}

export default function QuizPlayer() {
  const { tentativeId } = useParams()
  const navigate = useNavigate()

  const [meta, setMeta] = useState(null)
  const [questions, setQuestions] = useState([])
  const [answers, setAnswers] = useState({})
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [submitted, setSubmitted] = useState(false)
  const [result, setResult] = useState(null)
  const [tabBlocked, setTabBlocked] = useState(false)

  const submitRef = useRef(null)
  const progressTimer = useRef(null)
  const timerStorageKey = `eval-quiz-deadline-${tentativeId}`

  const persistAnswers = useCallback(
    (next) => {
      setAnswers(next)
      localStorage.setItem(answersKey(tentativeId), JSON.stringify(next))
    },
    [tentativeId],
  )

  const doSubmit = useCallback(
    async (isAuto = false) => {
      if (submitted || submitting || tabBlocked) return
      setSubmitting(true)
      try {
        const payload = Object.entries(answers).map(([questionId, reponse]) => ({
          questionId: Number(questionId),
          reponse: reponse ?? '',
        }))
        const data = await submitQuiz(tentativeId, payload)
        setResult(data)
        setSubmitted(true)
        localStorage.removeItem(answersKey(tentativeId))
        if (isAuto) toast.error('Temps écoulé — quiz soumis automatiquement')
        else toast.success('Quiz soumis avec succès')
      } catch (err) {
        const msg = err.response?.data?.message || 'Erreur lors de la soumission'
        toast.error(msg)
        if (err.response?.status === 400 && err.response?.data?.message?.includes('délai')) {
          setSubmitted(true)
          try {
            const res = await getQuizResult(tentativeId)
            setResult(res)
          } catch {
            /* ignore */
          }
        }
      } finally {
        setSubmitting(false)
      }
    },
    [answers, submitted, submitting, tabBlocked, tentativeId],
  )

  submitRef.current = doSubmit

  const getInitialSeconds = () => {
    if (!meta) return null
    if (meta.timeLeftSeconds !== undefined && meta.timeLeftSeconds !== null) {
      return meta.timeLeftSeconds
    }
    if (meta.deadline) {
      const parsedDeadline = Array.isArray(meta.deadline)
        ? new Date(meta.deadline[0], meta.deadline[1] - 1, meta.deadline[2], meta.deadline[3] || 0, meta.deadline[4] || 0, meta.deadline[5] || 0).getTime()
        : new Date(meta.deadline).getTime();
      return isNaN(parsedDeadline) ? 0 : Math.max(0, Math.floor((parsedDeadline - Date.now()) / 1000));
    }
    return meta.dureeMinutes ? meta.dureeMinutes * 60 : null
  }

  const initialSecs = getInitialSeconds()

  const { secondsLeft, syncFromServer } = useCountdownTimer(
    initialSecs != null ? timerStorageKey : null,
    initialSecs,
    () => submitRef.current?.(true),
  )

  useEffect(() => {
    if (meta?.deadline) {
      const parsedDeadline = Array.isArray(meta.deadline)
        ? new Date(meta.deadline[0], meta.deadline[1] - 1, meta.deadline[2], meta.deadline[3] || 0, meta.deadline[4] || 0, meta.deadline[5] || 0).getTime()
        : new Date(meta.deadline).getTime();
      const left = isNaN(parsedDeadline) ? 0 : Math.max(0, Math.floor((parsedDeadline - Date.now()) / 1000));
      syncFromServer(left)
    }
  }, [meta?.deadline, syncFromServer])

  useEffect(() => {
    if (!getStoredTabSession(tentativeId)) {
      setTabBlocked(true)
      toast.error('Session invalide. Recommencez le quiz depuis le tableau de bord.')
      setLoading(false)
      return undefined
    }

    const cleanupTabLock = setupQuizTabLock(tentativeId, () => {
      setTabBlocked(true)
      toast.error('Ce quiz est ouvert dans un autre onglet. Soumission désactivée.')
    })

    const load = async () => {
      setLoading(true)
      try {
        const data = await getQuizQuestions(tentativeId)
        if (data.statut === 'TERMINE' || data.statut === 'EXPIRE') {
          const res = await getQuizResult(tentativeId)
          setResult(res)
          setSubmitted(true)
          setMeta(data)
          setQuestions(data.questions ?? [])
          return
        }
        setMeta(data)
        setQuestions(data.questions ?? [])
        const stored = localStorage.getItem(answersKey(tentativeId))
        if (stored) setAnswers(JSON.parse(stored))

        let left = data.timeLeftSeconds !== undefined && data.timeLeftSeconds !== null 
          ? data.timeLeftSeconds 
          : 0;

        if (data.timeLeftSeconds === undefined || data.timeLeftSeconds === null) {
          const parsedDeadline = Array.isArray(data.deadline)
            ? new Date(data.deadline[0], data.deadline[1] - 1, data.deadline[2], data.deadline[3] || 0, data.deadline[4] || 0, data.deadline[5] || 0).getTime()
            : new Date(data.deadline).getTime();
          left = isNaN(parsedDeadline) ? 0 : Math.max(0, Math.floor((parsedDeadline - Date.now()) / 1000));
        }

        syncFromServer(left)
      } catch {
        toast.error('Impossible de charger le quiz')
        navigate('/student-dashboard')
      } finally {
        setLoading(false)
      }
    }
    load()
    return () => {
      cleanupTabLock()
      if (progressTimer.current) clearTimeout(progressTimer.current)
    }
  }, [tentativeId, navigate])

  const setAnswer = (questionId, value) => {
    if (submitted) return
    const next = { ...answers, [questionId]: value }
    persistAnswers(next)
    if (progressTimer.current) clearTimeout(progressTimer.current)
    progressTimer.current = setTimeout(() => {
      const count = Object.values(next).filter((v) => v != null && String(v).trim() !== '').length
      reportQuizProgress(tentativeId, count, questions.length).catch(() => {})
    }, 400)
  }

  if (loading) {
    return (
      <div className="loading-screen">
        <div className="spinner" />
      </div>
    )
  }

  return (
    <div style={{ minHeight: '100vh', padding: '24px 32px', maxWidth: 800, margin: '0 auto' }}>
      <button
        type="button"
        className="btn btn-ghost btn-sm"
        style={{ marginBottom: 16 }}
        onClick={() => navigate('/student-dashboard')}
      >
        <ArrowLeft size={16} /> Retour
      </button>

      <div className="card" style={{ marginBottom: 24 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 16 }}>
          <div>
            <h1 style={{ fontSize: 22, fontWeight: 700 }}>{meta?.titre}</h1>
            <p className="text-muted" style={{ fontSize: 13, marginTop: 4 }}>
              Tentative #{tentativeId}
            </p>
          </div>
          {!submitted && secondsLeft !== null && (
            <div
              className={`timer-badge ${secondsLeft < 60 ? 'danger' : ''}`}
              style={{
                display: 'flex',
                alignItems: 'center',
                gap: 8,
                padding: '8px 16px',
                borderRadius: 8,
                background: secondsLeft < 60 ? 'rgba(255,77,109,0.15)' : 'rgba(108,99,255,0.15)',
                color: secondsLeft < 60 ? 'var(--danger)' : 'var(--primary)',
                fontWeight: 700,
                fontSize: 18,
              }}
            >
              <Clock size={20} />
              {formatCountdown(secondsLeft)}
            </div>
          )}
        </div>
      </div>

      {submitted && result ? (
        <ResultPanel result={result} />
      ) : (
        <fieldset disabled={submitted || submitting || tabBlocked} style={{ border: 'none', padding: 0, margin: 0 }}>
          {questions.map((q, idx) => (
            <QuestionBlock
              key={q.id}
              index={idx + 1}
              question={q}
              value={answers[q.id] ?? ''}
              onChange={(val) => setAnswer(q.id, val)}
            />
          ))}
          <button
            type="button"
            className="btn btn-primary"
            style={{ marginTop: 24, width: '100%', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 8 }}
            disabled={submitting || submitted}
            onClick={() => doSubmit(false)}
          >
            <Send size={18} />
            {submitting ? 'Envoi…' : 'Terminer'}
          </button>
        </fieldset>
      )}
    </div>
  )
}

function ResultPanel({ result }) {
  const navigate = useNavigate()
  return (
    <div className="card">
      <h2 style={{ fontSize: 20, marginBottom: 16 }}>Résultat</h2>
      <p style={{ fontSize: 28, fontWeight: 800, color: 'var(--secondary)' }}>
        {result.score} / {result.totalPoints} points
      </p>
      <p className="text-muted" style={{ marginTop: 8 }}>
        Statut : {result.statut}
      </p>
      {result.rank != null && result.rank > 0 && (
        <p style={{ marginTop: 12, fontSize: 18, fontWeight: 700, color: 'var(--primary)' }}>
          Classement : {result.rank}
          {result.leaderboardSize ? ` / ${result.leaderboardSize}` : ''}
        </p>
      )}
      {result.feedback?.length > 0 && (
        <div style={{ marginTop: 24 }}>
          <h3 style={{ fontSize: 16, marginBottom: 12 }}>Détail par question</h3>
          {result.feedback.map((f) => (
            <div
              key={f.questionId}
              style={{
                padding: 12,
                marginBottom: 8,
                borderRadius: 8,
                border: '1px solid var(--border)',
                background: f.correct ? 'rgba(0,212,170,0.08)' : 'rgba(255,77,109,0.08)',
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 6 }}>
                {f.correct ? (
                  <CheckCircle size={16} color="var(--secondary)" />
                ) : (
                  <XCircle size={16} color="var(--danger)" />
                )}
                <strong style={{ fontSize: 14 }}>
                  {f.pointsObtenus}/{f.pointsMax} pts
                </strong>
              </div>
              <p style={{ fontSize: 14 }}>{f.texte}</p>
              <p className="text-muted" style={{ fontSize: 12, marginTop: 4 }}>
                Votre réponse : {f.reponseSoumise || '—'}
              </p>
              {!f.correct && (
                <p className="text-muted" style={{ fontSize: 12 }}>
                  Réponse attendue : {f.reponseCorrecte}
                </p>
              )}
            </div>
          ))}
        </div>
      )}
      <button
        type="button"
        className="btn btn-primary"
        style={{ marginTop: 24 }}
        onClick={() => navigate('/student-dashboard')}
      >
        Retour au tableau de bord
      </button>
    </div>
  )
}

function QuestionBlock({ index, question, value, onChange }) {
  const options = parseOptions(question.options)
  const type = question.type

  return (
    <div className="card" style={{ marginBottom: 16 }}>
      <p style={{ fontSize: 12, color: 'var(--text-muted)', marginBottom: 8 }}>
        Question {index} · {question.points} pt(s)
      </p>
      <p style={{ fontWeight: 600, marginBottom: 16 }}>{question.texte}</p>

      {type === 'OUVERTE' ? (
        <textarea
          className="form-input"
          rows={3}
          value={value}
          placeholder="Votre réponse…"
          onChange={(e) => onChange(e.target.value)}
          style={{ width: '100%', resize: 'vertical' }}
        />
      ) : type === 'CHOIX_MULTIPLE' ? (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
          {options.map((opt) => {
            const selected = (value || '').split(/[,|]/).map((s) => s.trim()).filter(Boolean)
            const checked = selected.includes(opt)
            return (
              <label
                key={opt}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: 10,
                  padding: '10px 14px',
                  borderRadius: 8,
                  border: `1px solid ${checked ? 'var(--primary)' : 'var(--border)'}`,
                  cursor: 'pointer',
                }}
              >
                <input
                  type="checkbox"
                  checked={checked}
                  onChange={() => {
                    const next = checked
                      ? selected.filter((s) => s !== opt)
                      : [...selected, opt]
                    onChange(next.join('|'))
                  }}
                />
                {opt}
              </label>
            )
          })}
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
          {(options.length > 0 ? options : ['Vrai', 'Faux']).map((opt) => (
            <label
              key={opt}
              style={{
                display: 'flex',
                alignItems: 'center',
                gap: 10,
                padding: '10px 14px',
                borderRadius: 8,
                border: `1px solid ${value === opt ? 'var(--primary)' : 'var(--border)'}`,
                background: value === opt ? 'rgba(108,99,255,0.1)' : 'transparent',
                cursor: 'pointer',
              }}
            >
              <input
                type="radio"
                name={`q-${question.id}`}
                checked={value === opt}
                onChange={() => onChange(opt)}
              />
              {opt}
            </label>
          ))}
        </div>
      )}
    </div>
  )
}
