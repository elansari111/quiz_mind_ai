import { CheckCircle2 } from 'lucide-react'

/** Aperçu des questions (format IA ou API). */
export default function QuestionsPreview({ questions, showCorrect = true, maxHeight = 400 }) {
  if (!questions?.length) {
    return <p className="text-muted text-center" style={{ padding: 24 }}>Aucune question</p>
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 12, maxHeight, overflow: 'auto' }}>
      {questions.map((q, idx) => (
        <div key={q.id ?? idx} style={{
          padding: 14, borderRadius: 10, border: '1px solid var(--border)',
          background: 'var(--bg-hover)'
        }}>
          <p style={{ fontSize: 11, color: 'var(--secondary)', fontWeight: 600, marginBottom: 6 }}>
            Q{idx + 1} · {(q.type || q.questionType || 'QCM').toString().replace(/_/g, ' ')}
            {q.points != null ? ` · ${q.points} pt` : ''}
          </p>
          <p style={{ fontSize: 14, fontWeight: 600, marginBottom: 8 }}>{q.questionText}</p>
          {(q.answers || []).map((a, i) => {
            const label = a.text ?? a.answerText
            const correct = showCorrect && a.isCorrect
            return (
              <p key={a.id ?? i} style={{
                fontSize: 13, padding: '4px 0', marginBottom: 2,
                color: correct ? 'var(--secondary)' : 'var(--text-muted)',
                display: 'flex', alignItems: 'center', gap: 6
              }}>
                {correct ? <CheckCircle2 size={14} /> : <span style={{ width: 14 }} />}
                {label}
              </p>
            )
          })}
          {(q.explanation || q.explicationIA) && showCorrect && (
            <p style={{ fontSize: 12, color: 'var(--text-muted)', marginTop: 8, fontStyle: 'italic' }}>
              {q.explanation || q.explicationIA}
            </p>
          )}
        </div>
      ))}
    </div>
  )
}
