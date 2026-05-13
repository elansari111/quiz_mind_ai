import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import api from '../api/axios'
import toast from 'react-hot-toast'
import { BookOpen, ClipboardList, Users, Plus, Trash2, Play, Square, LogOut, Brain, Upload } from 'lucide-react'

export default function DashboardProf() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [tab, setTab]         = useState('quizzes')
  const [quizzes, setQuizzes] = useState([])
  const [exams, setExams]     = useState([])
  const [loading, setLoading] = useState(true)

  // Modal création quiz
  const [showQuizModal, setShowQuizModal] = useState(false)
  const [newQuiz, setNewQuiz] = useState({ title: '', description: '', durationMinutes: 30 })

  // Modal création exam
  const [showExamModal, setShowExamModal] = useState(false)
  const [newExam, setNewExam] = useState({ title: '', description: '', dateDebut: '', dateFin: '', durationMinutes: 60 })

  // Modal génération IA
  const [showAIModal, setShowAIModal]   = useState(false)
  const [aiTarget, setAiTarget]         = useState(null)  // { type: 'quiz'|'exam', id }
  const [aiConfig, setAiConfig]         = useState({ text: '', nbQuestions: 5, type: 'QCM', difficulty: 'medium' })
  const [aiResult, setAiResult]         = useState(null)
  const [aiLoading, setAiLoading]       = useState(false)
  const [pdfFile, setPdfFile]           = useState(null)

  useEffect(() => { loadData() }, [])

  const loadData = async () => {
    setLoading(true)
    try {
      const [q, e] = await Promise.all([
        api.get('/quizzes/my').catch(() => ({ data: [] })),
        api.get('/exams/my').catch(() => ({ data: [] }))
      ])
      setQuizzes(q.data)
      setExams(e.data)
    } catch { toast.error('Erreur de chargement') }
    finally { setLoading(false) }
  }

  const createQuiz = async e => {
    e.preventDefault()
    try {
      await api.post('/quizzes', newQuiz)
      toast.success('Quiz créé !')
      setShowQuizModal(false)
      setNewQuiz({ title: '', description: '', durationMinutes: 30 })
      loadData()
    } catch { toast.error('Erreur création quiz') }
  }

  const createExam = async e => {
    e.preventDefault()
    try {
      await api.post('/exams', newExam)
      toast.success('Examen créé !')
      setShowExamModal(false)
      loadData()
    } catch { toast.error('Erreur création examen') }
  }

  const deleteQuiz = async id => {
    if (!confirm('Supprimer ce quiz ?')) return
    await api.delete(`/quizzes/${id}`)
    toast.success('Quiz supprimé')
    loadData()
  }

  const startExam = async id => {
    await api.post(`/exams/${id}/start`)
    toast.success('Examen démarré en temps réel !')
    loadData()
  }

  const finishExam = async id => {
    await api.post(`/exams/${id}/finish`)
    toast.success('Examen terminé')
    loadData()
  }

  const generateAI = async e => {
    e.preventDefault()
    setAiLoading(true)
    setAiResult(null)
    try {
      let res
      if (pdfFile) {
        const fd = new FormData()
        fd.append('file', pdfFile)
        fd.append('nbQuestions', aiConfig.nbQuestions)
        fd.append('type', aiConfig.type)
        fd.append('difficulty', aiConfig.difficulty)
        res = await api.post('/ai/generate/from-pdf', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
      } else {
        res = await api.post('/ai/generate/from-text', aiConfig)
      }
      setAiResult(res.data)
      toast.success('Questions générées par IA !')
    } catch { toast.error('Erreur génération IA') }
    finally { setAiLoading(false) }
  }

  const statusBadge = s => {
    const map = { DRAFT:'badge-yellow', SCHEDULED:'badge-purple', ACTIVE:'badge-green', FINISHED:'badge-red', CANCELLED:'badge-red' }
    return <span className={`badge ${map[s]||'badge-yellow'}`}>{s}</span>
  }

  return (
    <div className="app-layout">
      {/* ── Sidebar ── */}
      <aside className="sidebar">
        <div className="sidebar-logo">🧠 QuizMind AI</div>
        <nav className="sidebar-nav">
          <button className={`nav-item ${tab==='quizzes'?'active':''}`} onClick={() => setTab('quizzes')}>
            <BookOpen size={18} /> Quiz
          </button>
          <button className={`nav-item ${tab==='exams'?'active':''}`} onClick={() => setTab('exams')}>
            <ClipboardList size={18} /> Examens
          </button>
          <button className={`nav-item ${tab==='ai'?'active':''}`} onClick={() => setTab('ai')}>
            <Brain size={18} /> IA Générateur
          </button>
        </nav>
        <div style={{ padding: '0 12px' }}>
          <button className="nav-item" onClick={() => { logout(); navigate('/login') }}>
            <LogOut size={18} /> Déconnexion
          </button>
        </div>
      </aside>

      {/* ── Main ── */}
      <main className="main-content">
        {/* Header */}
        <div className="page-header">
          <div>
            <h1 className="page-title">
              {tab === 'quizzes' ? 'Mes Quiz' : tab === 'exams' ? 'Mes Examens' : 'Générateur IA'}
            </h1>
            <p className="page-subtitle">Bienvenue, Prof. {user?.firstName} {user?.lastName}</p>
          </div>
          {tab === 'quizzes' && (
            <button id="btn-create-quiz" className="btn btn-primary" onClick={() => setShowQuizModal(true)}>
              <Plus size={16} /> Nouveau Quiz
            </button>
          )}
          {tab === 'exams' && (
            <button id="btn-create-exam" className="btn btn-primary" onClick={() => setShowExamModal(true)}>
              <Plus size={16} /> Nouvel Examen
            </button>
          )}
        </div>

        {/* Stats */}
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3,1fr)', gap: 16, marginBottom: 28 }}>
          {[
            { icon: '📝', label: 'Quiz créés', value: quizzes.length, color: 'rgba(108,99,255,0.15)' },
            { icon: '📋', label: 'Examens', value: exams.length, color: 'rgba(0,212,170,0.15)' },
            { icon: '✅', label: 'Actifs', value: exams.filter(e => e.statut==='ACTIVE').length, color: 'rgba(255,184,48,0.15)' },
          ].map(s => (
            <div key={s.label} className="stat-card">
              <div className="stat-icon" style={{ background: s.color }}>{s.icon}</div>
              <div><div className="stat-value">{s.value}</div><div className="stat-label">{s.label}</div></div>
            </div>
          ))}
        </div>

        {/* ── Tab: Quiz ── */}
        {tab === 'quizzes' && (
          <div className="card">
            {loading ? <div className="loading-screen"><div className="spinner" /></div> :
            quizzes.length === 0
              ? <p className="text-center text-muted" style={{ padding: 40 }}>Aucun quiz. Créez-en un !</p>
              : <div className="table-wrapper">
                  <table>
                    <thead><tr>
                      <th>Titre</th><th>Durée</th><th>Questions</th><th>Statut</th><th>Actions</th>
                    </tr></thead>
                    <tbody>
                      {quizzes.map(q => (
                        <tr key={q.id}>
                          <td><strong>{q.title}</strong><br /><span className="text-muted" style={{fontSize:12}}>{q.description}</span></td>
                          <td>{q.durationMinutes} min</td>
                          <td>{q.totalQuestions}</td>
                          <td><span className={`badge ${q.isActive?'badge-green':'badge-red'}`}>{q.isActive?'Actif':'Inactif'}</span></td>
                          <td>
                            <div className="flex gap-2">
                              <button className="btn btn-ghost btn-sm" onClick={() => { setAiTarget({type:'quiz',id:q.id}); setTab('ai') }}>
                                <Brain size={14} /> IA
                              </button>
                              <button className="btn btn-danger btn-sm" onClick={() => deleteQuiz(q.id)}>
                                <Trash2 size={14} />
                              </button>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>}
          </div>
        )}

        {/* ── Tab: Examens ── */}
        {tab === 'exams' && (
          <div className="card">
            {loading ? <div style={{padding:40,textAlign:'center'}}><div className="spinner" style={{margin:'auto'}} /></div> :
            exams.length === 0
              ? <p className="text-center text-muted" style={{ padding: 40 }}>Aucun examen. Créez-en un !</p>
              : <div className="table-wrapper">
                  <table>
                    <thead><tr>
                      <th>Titre</th><th>Début</th><th>Fin</th><th>Durée</th><th>Statut</th><th>Actions</th>
                    </tr></thead>
                    <tbody>
                      {exams.map(ex => (
                        <tr key={ex.id}>
                          <td><strong>{ex.title}</strong></td>
                          <td style={{fontSize:12}}>{new Date(ex.dateDebut).toLocaleString('fr-FR')}</td>
                          <td style={{fontSize:12}}>{new Date(ex.dateFin).toLocaleString('fr-FR')}</td>
                          <td>{ex.durationMinutes} min</td>
                          <td>{statusBadge(ex.statut)}</td>
                          <td>
                            <div className="flex gap-2">
                              {ex.statut === 'DRAFT' || ex.statut === 'SCHEDULED' ? (
                                <button className="btn btn-secondary btn-sm" onClick={() => startExam(ex.id)}>
                                  <Play size={14} /> Démarrer
                                </button>
                              ) : ex.statut === 'ACTIVE' ? (
                                <button className="btn btn-danger btn-sm" onClick={() => finishExam(ex.id)}>
                                  <Square size={14} /> Terminer
                                </button>
                              ) : null}
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>}
          </div>
        )}

        {/* ── Tab: IA ── */}
        {tab === 'ai' && (
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 24 }}>
            <div className="card">
              <h2 style={{ fontSize: 18, fontWeight: 700, marginBottom: 20 }}>⚙️ Configuration</h2>
              <form onSubmit={generateAI}>
                <div className="form-group">
                  <label className="form-label">Type de questions</label>
                  <select className="form-select" value={aiConfig.type}
                    onChange={e => setAiConfig({ ...aiConfig, type: e.target.value })}>
                    <option value="QCM">QCM (Choix multiple)</option>
                    <option value="TRUE_FALSE">Vrai / Faux</option>
                    <option value="OPEN">Questions ouvertes</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Nombre de questions</label>
                  <input type="number" className="form-input" min={1} max={20}
                    value={aiConfig.nbQuestions}
                    onChange={e => setAiConfig({ ...aiConfig, nbQuestions: +e.target.value })} />
                </div>
                <div className="form-group">
                  <label className="form-label">Niveau</label>
                  <select className="form-select" value={aiConfig.difficulty}
                    onChange={e => setAiConfig({ ...aiConfig, difficulty: e.target.value })}>
                    <option value="easy">Facile</option>
                    <option value="medium">Intermédiaire</option>
                    <option value="hard">Difficile</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">📄 Uploader un PDF</label>
                  <input type="file" accept=".pdf" className="form-input" style={{ padding: 8 }}
                    onChange={e => setPdfFile(e.target.files[0])} />
                </div>
                {!pdfFile && (
                  <div className="form-group">
                    <label className="form-label">Ou coller du texte</label>
                    <textarea className="form-textarea" placeholder="Collez votre contenu ici..."
                      value={aiConfig.text}
                      onChange={e => setAiConfig({ ...aiConfig, text: e.target.value })} />
                  </div>
                )}
                <button id="btn-generate-ai" type="submit" className="btn btn-primary btn-full"
                  disabled={aiLoading || (!pdfFile && !aiConfig.text)}>
                  {aiLoading ? 'Génération en cours...' : <><Brain size={16} /> Générer avec GPT-4</>}
                </button>
              </form>
            </div>

            <div className="card">
              <h2 style={{ fontSize: 18, fontWeight: 700, marginBottom: 20 }}>📋 Questions générées</h2>
              {!aiResult && <p className="text-muted text-center" style={{ marginTop: 40 }}>
                Les questions générées apparaîtront ici...
              </p>}
              {aiLoading && <div className="text-center" style={{ marginTop: 40 }}>
                <div className="spinner" style={{ margin: 'auto' }} />
                <p className="text-muted" style={{ marginTop: 16 }}>GPT-4 génère vos questions...</p>
              </div>}
              {aiResult && (
                <div style={{ overflow: 'auto', maxHeight: 500 }}>
                  <pre style={{ fontSize: 12, color: 'var(--text-muted)', whiteSpace: 'pre-wrap', wordBreak: 'break-word' }}>
                    {typeof aiResult === 'string'
                      ? JSON.stringify(JSON.parse(aiResult), null, 2)
                      : JSON.stringify(aiResult, null, 2)}
                  </pre>
                </div>
              )}
            </div>
          </div>
        )}
      </main>

      {/* ── Modal Création Quiz ── */}
      {showQuizModal && (
        <div style={modalOverlay}>
          <div className="card" style={{ width: 480, maxWidth: '90vw' }}>
            <h2 style={{ fontSize: 18, fontWeight: 700, marginBottom: 20 }}>📝 Nouveau Quiz</h2>
            <form onSubmit={createQuiz}>
              <div className="form-group">
                <label className="form-label">Titre</label>
                <input type="text" className="form-input" required
                  value={newQuiz.title} onChange={e => setNewQuiz({ ...newQuiz, title: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Description</label>
                <textarea className="form-textarea"
                  value={newQuiz.description} onChange={e => setNewQuiz({ ...newQuiz, description: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Durée (minutes)</label>
                <input type="number" className="form-input" min={5}
                  value={newQuiz.durationMinutes} onChange={e => setNewQuiz({ ...newQuiz, durationMinutes: +e.target.value })} />
              </div>
              <div className="flex gap-2" style={{ marginTop: 16 }}>
                <button type="submit" className="btn btn-primary">Créer</button>
                <button type="button" className="btn btn-ghost" onClick={() => setShowQuizModal(false)}>Annuler</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* ── Modal Création Exam ── */}
      {showExamModal && (
        <div style={modalOverlay}>
          <div className="card" style={{ width: 520, maxWidth: '90vw' }}>
            <h2 style={{ fontSize: 18, fontWeight: 700, marginBottom: 20 }}>📋 Nouvel Examen</h2>
            <form onSubmit={createExam}>
              <div className="form-group">
                <label className="form-label">Titre</label>
                <input type="text" className="form-input" required
                  value={newExam.title} onChange={e => setNewExam({ ...newExam, title: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Description</label>
                <textarea className="form-textarea"
                  value={newExam.description} onChange={e => setNewExam({ ...newExam, description: e.target.value })} />
              </div>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
                <div className="form-group">
                  <label className="form-label">Date début</label>
                  <input type="datetime-local" className="form-input"
                    value={newExam.dateDebut} onChange={e => setNewExam({ ...newExam, dateDebut: e.target.value })} required />
                </div>
                <div className="form-group">
                  <label className="form-label">Date fin</label>
                  <input type="datetime-local" className="form-input"
                    value={newExam.dateFin} onChange={e => setNewExam({ ...newExam, dateFin: e.target.value })} required />
                </div>
              </div>
              <div className="form-group">
                <label className="form-label">Durée (minutes)</label>
                <input type="number" className="form-input" min={10}
                  value={newExam.durationMinutes} onChange={e => setNewExam({ ...newExam, durationMinutes: +e.target.value })} />
              </div>
              <div className="flex gap-2" style={{ marginTop: 16 }}>
                <button type="submit" className="btn btn-primary">Créer</button>
                <button type="button" className="btn btn-ghost" onClick={() => setShowExamModal(false)}>Annuler</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
}

const modalOverlay = {
  position:'fixed', inset:0, background:'rgba(0,0,0,0.7)',
  display:'flex', alignItems:'center', justifyContent:'center', zIndex:999
}
