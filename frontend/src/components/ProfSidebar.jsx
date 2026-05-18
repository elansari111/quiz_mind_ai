import { BookOpen, ClipboardList, Brain, Radio, LogOut } from 'lucide-react'

const NAV_ITEMS = [
  { id: 'live',    label: 'Suivi live',       Icon: Radio,         liveIndicator: true },
  { id: 'quizzes', label: 'Quiz classiques',  Icon: BookOpen },
  { id: 'exams',   label: 'Examens',          Icon: ClipboardList, badgeKey: 'activeExams' },
  { id: 'ai',      label: 'IA Générateur',    Icon: Brain },
]

export default function ProfSidebar({ user, tab, setTab, exams, logout, navigate }) {
  const activeExams = exams.filter(e => e.statut === 'ACTIVE' || e.statut === 'LOBBY').length

  const closeMobileSidebar = () => {
    const el = document.getElementById('sidebar-toggle')
    if (el) el.checked = false
  }

  return (
    <aside className="sidebar">
      <div className="sidebar-logo">🧠 QuizMind AI</div>

      <nav className="sidebar-nav">
        {NAV_ITEMS.map(({ id, label, Icon, liveIndicator, badgeKey }) => (
          <button
            key={id}
            className={`nav-item ${tab === id ? 'active' : ''}`}
            onClick={() => { setTab(id); closeMobileSidebar(); }}
          >
            <Icon size={16} />
            {label}

            {liveIndicator && (
              <span style={{
                marginLeft: 'auto', width: 8, height: 8, borderRadius: '50%',
                background: 'var(--secondary)', boxShadow: '0 0 6px var(--secondary)',
                display: 'inline-block', animation: 'pulse-opacity 1.8s ease-in-out infinite',
              }} />
            )}

            {badgeKey === 'activeExams' && activeExams > 0 && (
              <span style={{
                marginLeft: 'auto', background: 'var(--danger)', color: '#fff',
                borderRadius: 99, fontSize: 10, padding: '1px 6px', fontWeight: 700,
              }}>
                {activeExams}
              </span>
            )}
          </button>
        ))}
      </nav>

      {/* User footer */}
      <div style={{ borderTop: '1px solid var(--border)', padding: '14px 10px' }}>
        <div style={{
          display: 'flex', alignItems: 'center', gap: 10, padding: '8px 10px',
          borderRadius: 'var(--radius)', background: 'var(--bg-hover)', marginBottom: 6,
        }}>
          <div style={{
            width: 32, height: 32, borderRadius: '50%', background: 'var(--primary-dim)',
            display: 'flex', alignItems: 'center', justifyContent: 'center', flexShrink: 0,
          }}>
            <span style={{ fontSize: 12, fontWeight: 700, color: 'var(--primary-light)' }}>
              {user?.firstName?.[0]}{user?.lastName?.[0]}
            </span>
          </div>
          <div style={{ overflow: 'hidden', flex: 1 }}>
            <p style={{
              fontSize: 12, fontWeight: 600, color: 'var(--text)', lineHeight: 1.3,
              overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap',
            }}>
              {user?.firstName} {user?.lastName}
            </p>
            <p style={{ fontSize: 11, color: 'var(--text-muted)' }}>Professeur</p>
          </div>
        </div>

        <button
          className="nav-item"
          style={{ color: 'var(--text-muted)' }}
          onClick={() => { closeMobileSidebar(); logout(); navigate('/login'); }}
        >
          <LogOut size={15} /> Déconnexion
        </button>
      </div>
    </aside>
  )
}
