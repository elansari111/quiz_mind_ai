import { BookOpen, ClipboardList, Activity } from 'lucide-react'

export default function ProfStatCards({ quizzes = [], exams = [] }) {
  const activeExamsCount = exams.filter(e => e.statut === 'ACTIVE' || e.statut === 'LOBBY').length

  const stats = [
    {
      icon: <BookOpen size={22} />,
      label: 'Quiz créés',
      value: quizzes.length,
      color: 'rgba(108,99,255,0.15)',
      accent: 'var(--primary-light)',
    },
    {
      icon: <ClipboardList size={22} />,
      label: 'Examens total',
      value: exams.length,
      color: 'rgba(0,212,170,0.15)',
      accent: 'var(--secondary)',
    },
    {
      icon: <Activity size={22} />,
      label: 'Sessions actives',
      value: activeExamsCount,
      color: 'rgba(245,158,11,0.15)',
      accent: 'var(--warning)',
    },
  ]

  return (
    <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 16, marginBottom: 32 }}>
      {stats.map(s => (
        <div key={s.label} className="stat-card">
          <div className="stat-icon" style={{ background: s.color }}>
            <span style={{ color: s.accent, display: 'flex' }}>{s.icon}</span>
          </div>
          <div>
            <div className="stat-value" style={{ color: s.accent }}>{s.value}</div>
            <div className="stat-label">{s.label}</div>
          </div>
        </div>
      ))}
    </div>
  )
}
