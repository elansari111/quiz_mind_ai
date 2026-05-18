import { useEffect, useState } from 'react'
import { useNavigate, useLocation } from 'react-router-dom'
import TeacherDashboard from './TeacherDashboard'
import { useAuth } from '../context/AuthContext'
import api from '../api/axios'
import { parseAiResponse } from '../utils/parseAiResponse'
import toast from 'react-hot-toast'
import { BookOpen, ClipboardList, Plus, Trash2, Play, Square, LogOut, Brain, Save, Eye, Users, BarChart3, Radio, Activity } from 'lucide-react'
import { getExamAttempts } from '../api/examApi'
import QuestionsPreview from '../components/QuestionsPreview'
import ExamLiveMonitor from '../components/ExamLiveMonitor'

const AI_RESULT_STORAGE_KEY = 'quizmind_ai_last_generation'

export default function DashboardProf() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const initialTab = location.state?.tab === 'live' ? 'live' : 'live'
  const [tab, setTab]         = useState(initialTab)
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
  const [aiConfig, setAiConfig]         = useState({ text: '', nbQuestions: 3, type: 'QCM', difficulty: 'medium' })
  const [aiResult, setAiResult]         = useState(null)
  const [aiLoading, setAiLoading]       = useState(false)
  const [pdfFile, setPdfFile]           = useState(null)
  const [importQuizId, setImportQuizId] = useState('')
  const [importTitle, setImportTitle]   = useState('')
  const [importing, setImporting]       = useState(false)
  const [showImportModal, setShowImportModal] = useState(false)
  const [importExamId, setImportExamId] = useState('')
  const [importExamTitle, setImportExamTitle] = useState('')
  const [showImportExamModal, setShowImportExamModal] = useState(false)
  const [viewDetail, setViewDetail] = useState(null)
  const [liveExam, setLiveExam] = useState(null)
  const [resultsModal, setResultsModal] = useState(null)
  const [resultsLoading, setResultsLoading] = useState(false)

  // Modals pour associations Quiz <-> Exam
  const [showImportFromQuizModal, setShowImportFromQuizModal] = useState(false)
  const [selectedExamId, setSelectedExamId] = useState(null)
  const [selectedQuizId, setSelectedQuizId] = useState('')

  const [showExportToExamModal, setShowExportToExamModal] = useState(false)
  const [selectedQuizIdForExport, setSelectedQuizIdForExport] = useState(null)
  const [selectedExamIdForExport, setSelectedExamIdForExport] = useState('')

  useEffect(() => { loadData() }, [])

  useEffect(() => {
    if (location.state?.tab) setTab(location.state.tab)
  }, [location.state?.tab])

  useEffect(() => {
    if (aiTarget?.type === 'quiz' && aiTarget.id) {
      setImportQuizId(String(aiTarget.id))
    }
    if (aiTarget?.type === 'exam' && aiTarget.id) {
      setImportExamId(String(aiTarget.id))
    }
  }, [aiTarget])

  useEffect(() => {
    try {
      const saved = sessionStorage.getItem(AI_RESULT_STORAGE_KEY)
      if (saved && !aiResult) setAiResult(JSON.parse(saved))
    } catch { /* ignore */ }
  }, [])

  const openQuizResults = async (quiz) => {
    setResultsLoading(true)
    setResultsModal({ type: 'quiz', title: quiz.title, items: [] })
    try {
      const { data } = await api.get(`/submissions/quiz/${quiz.id}`)
      setResultsModal({ type: 'quiz', title: quiz.title, items: data })
    } catch {
      toast.error('Impossible de charger les résultats du quiz')
      setResultsModal(null)
    } finally {
      setResultsLoading(false)
    }
  }

  const openExamResults = async (exam) => {
    setResultsLoading(true)
    setResultsModal({ type: 'exam', title: exam.title, items: [] })
    try {
      const data = await getExamAttempts(exam.id)
      setResultsModal({ type: 'exam', title: exam.title, items: data })
    } catch {
      toast.error('Impossible de charger les résultats de l\'examen')
      setResultsModal(null)
    } finally {
      setResultsLoading(false)
    }
  }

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

  const deleteExam = async id => {
    if (!confirm('Supprimer cet examen ?')) return
    try {
      await api.delete(`/exams/${id}`)
      toast.success('Examen supprimé')
      loadData()
    } catch {
      toast.error('Erreur lors de la suppression de l\'examen')
    }
  }

  const openLobby = async id => {
    try {
      await api.post(`/exams/${id}/open-lobby`)
      toast.success('Salle d\'attente ouverte aux étudiants !')
      loadData()
    } catch {
      toast.error('Erreur lors de l\'ouverture de la salle d\'attente')
    }
  }

  const startExam = async id => {
    await api.post(`/exams/${id}/start`)
    toast.success('L\'examen est maintenant officiellement lancé ! 🚀')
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
      const parsed = parseAiResponse(res.data)
      if (parsed?.error) {
        toast.error(typeof parsed.error === 'string' ? parsed.error : 'Erreur IA')
        setAiResult(parsed)
        return
      }
      if (!parsed?.questions?.length) {
        toast.error('Aucune question reçue')
        setAiResult({ error: 'Aucune question dans la réponse' })
        return
      }
      const partial = parsed.questions.length < aiConfig.nbQuestions
      toast.success(
        partial
          ? `${parsed.questions.length}/${aiConfig.nbQuestions} questions (réponse partielle)`
          : 'Questions générées par IA !'
      )
      setAiResult(parsed)
      sessionStorage.setItem(AI_RESULT_STORAGE_KEY, JSON.stringify(parsed))
    } catch (err) {
      const msg = err.response?.data?.error
        ?? (typeof err.response?.data === 'string' ? err.response.data : null)
        ?? err.message
      toast.error(msg || 'Erreur génération IA')
    }
    finally { setAiLoading(false) }
  }

  const importQuestionsPayload = () => ({
    questions: aiResult?.questions ?? []
  })

  const importToExistingQuiz = async () => {
    if (!aiResult?.questions?.length) {
      toast.error('Aucune question à importer')
      return
    }
    const quizId = importQuizId || aiTarget?.id
    if (!quizId) {
      toast.error('Sélectionnez un quiz cible')
      return
    }
    setImporting(true)
    try {
      await api.post(`/quizzes/${quizId}/questions/import`, importQuestionsPayload())
      toast.success('Questions ajoutées au quiz !')
      setTab('quizzes')
      loadData()
    } catch (err) {
      toast.error(err.response?.data?.message ?? err.response?.data?.error ?? 'Erreur import')
    } finally { setImporting(false) }
  }

  const createQuizAndImport = async e => {
    e.preventDefault()
    if (!aiResult?.questions?.length) {
      toast.error('Aucune question à importer')
      return
    }
    const title = importTitle.trim() || `Quiz IA — ${new Date().toLocaleDateString('fr-FR')}`
    setImporting(true)
    try {
      const { data: quiz } = await api.post('/quizzes', {
        title,
        description: 'Questions générées par QuizMind AI',
        durationMinutes: 30
      })
      await api.post(`/quizzes/${quiz.id}/questions/import`, importQuestionsPayload())
      toast.success(`Quiz « ${title} » créé avec ${aiResult.questions.length} questions !`)
      setShowImportModal(false)
      setImportTitle('')
      setTab('quizzes')
      loadData()
    } catch (err) {
      toast.error(err.response?.data?.message ?? err.response?.data?.error ?? 'Erreur création')
    } finally { setImporting(false) }
  }

  const importToExistingExam = async () => {
    if (!aiResult?.questions?.length) {
      toast.error('Aucune question à importer')
      return
    }
    const examId = importExamId || (aiTarget?.type === 'exam' ? aiTarget.id : null)
    if (!examId) {
      toast.error('Sélectionnez un examen cible')
      return
    }
    setImporting(true)
    try {
      await api.post(`/exams/${examId}/questions/import`, importQuestionsPayload())
      toast.success('Questions ajoutées à l\'examen !')
      setTab('exams')
      loadData()
    } catch (err) {
      toast.error(err.response?.data?.message ?? err.response?.data?.error ?? 'Erreur import examen')
    } finally { setImporting(false) }
  }

  const createExamAndImport = async e => {
    e.preventDefault()
    if (!aiResult?.questions?.length) {
      toast.error('Aucune question à importer')
      return
    }
    const title = importExamTitle.trim() || `Examen IA — ${new Date().toLocaleDateString('fr-FR')}`
    const now = new Date()
    const end = new Date(now.getTime() + 7 * 24 * 60 * 60 * 1000)
    setImporting(true)
    try {
      const { data: exam } = await api.post('/exams', {
        title,
        description: 'Questions générées par QuizMind AI',
        dateDebut: now.toISOString().slice(0, 16),
        dateFin: end.toISOString().slice(0, 16),
        durationMinutes: 60
      })
      await api.post(`/exams/${exam.id}/questions/import`, importQuestionsPayload())
      toast.success(`Examen « ${title} » créé avec ${aiResult.questions.length} questions !`)
      setShowImportExamModal(false)
      setImportExamTitle('')
      setTab('exams')
      loadData()
    } catch (err) {
      toast.error(err.response?.data?.message ?? err.response?.data?.error ?? 'Erreur création examen')
    } finally { setImporting(false) }
  }

  const importFromQuiz = async () => {
    if (!selectedQuizId) {
      toast.error('Sélectionnez un quiz source')
      return
    }
    setImporting(true)
    try {
      await api.post(`/exams/${selectedExamId}/questions/import-quiz/${selectedQuizId}`)
      toast.success('Questions du quiz ajoutées à l\'examen !')
      setShowImportFromQuizModal(false)
      setSelectedQuizId('')
      loadData()
    } catch (err) {
      toast.error(err.response?.data?.message ?? 'Erreur lors de l\'import depuis le quiz')
    } finally { setImporting(false) }
  }

  const exportToExam = async () => {
    if (!selectedExamIdForExport) {
      toast.error('Sélectionnez un examen cible')
      return
    }
    setImporting(true)
    try {
      await api.post(`/exams/${selectedExamIdForExport}/questions/import-quiz/${selectedQuizIdForExport}`)
      toast.success('Quiz exporté vers l\'examen !')
      setShowExportToExamModal(false)
      setSelectedExamIdForExport('')
      loadData()
    } catch (err) {
      toast.error(err.response?.data?.message ?? 'Erreur lors de l\'export')
    } finally { setImporting(false) }
  }

  const openViewQuestions = async (type, id, title) => {
    try {
      let questions = []
      if (type === 'quiz') {
        const { data } = await api.get(`/quizzes/${id}`)
        questions = data.questions ?? []
      } else {
        const { data } = await api.get(`/exams/${id}/questions`)
        questions = data ?? []
      }
      setViewDetail({ type, id, title, questions })
    } catch {
      toast.error('Impossible de charger les questions')
    }
  }

  const reviewLastGeneration = () => {
    if (aiResult?.questions?.length) {
      setTab('ai')
      return
    }
    try {
      const saved = sessionStorage.getItem(AI_RESULT_STORAGE_KEY)
      if (saved) {
        setAiResult(JSON.parse(saved))
        setTab('ai')
      } else {
        toast.error('Aucune génération IA en mémoire')
      }
    } catch {
      toast.error('Impossible de relire la dernière génération')
    }
  }

  const statusBadge = s => {
    const map = { DRAFT:'badge-yellow', SCHEDULED:'badge-purple', LOBBY:'badge-blue', ACTIVE:'badge-green', FINISHED:'badge-red', CANCELLED:'badge-red' }
    const labelMap = { DRAFT:'Brouillon', SCHEDULED:'Programmé', LOBBY:'Salle d\'attente', ACTIVE:'En cours', FINISHED:'Terminé', CANCELLED:'Annulé' }
    return <span className={`badge ${map[s]||'badge-yellow'}`}>{labelMap[s]||s}</span>
  }

  return (
    <div className="app-layout">
      {/* ── Sidebar ── */}
      <aside className="sidebar">
        <div className="sidebar-logo">🧠 QuizMind AI</div>
        <nav className="sidebar-nav">
          <button className={`nav-item ${tab==='live'?'active':''}`} onClick={() => setTab('live')}>
            <Radio size={16} /> Suivi live
            <span style={{ marginLeft:'auto', width:8, height:8, borderRadius:'50%',
              background: 'var(--secondary)', boxShadow:'0 0 6px var(--secondary)', display:'inline-block',
              animation:'pulse-opacity 1.8s ease-in-out infinite' }} />
          </button>
          <button className={`nav-item ${tab==='quizzes'?'active':''}`} onClick={() => setTab('quizzes')}>
            <BookOpen size={16} /> Quiz classiques
          </button>
          <button className={`nav-item ${tab==='exams'?'active':''}`} onClick={() => setTab('exams')}>
            <ClipboardList size={16} /> Examens
            {exams.filter(e => e.statut==='ACTIVE'||e.statut==='LOBBY').length > 0 && (
              <span style={{ marginLeft:'auto', background:'var(--danger)', color:'#fff',
                borderRadius:99, fontSize:10, padding:'1px 6px', fontWeight:700 }}>
                {exams.filter(e => e.statut==='ACTIVE'||e.statut==='LOBBY').length}
              </span>
            )}
          </button>
          <button className={`nav-item ${tab==='ai'?'active':''}`} onClick={() => setTab('ai')}>
            <Brain size={16} /> IA Générateur
          </button>
        </nav>
        <div style={{ borderTop:'1px solid var(--border)', padding:'14px 10px' }}>
          <div style={{ display:'flex', alignItems:'center', gap:10, padding:'8px 10px',
            borderRadius:'var(--radius)', background:'var(--bg-hover)', marginBottom:6 }}>
            <div style={{ width:32, height:32, borderRadius:'50%', background:'var(--primary-dim)',
              display:'flex', alignItems:'center', justifyContent:'center', flexShrink:0 }}>
              <span style={{ fontSize:13, fontWeight:700, color:'var(--primary-light)' }}>
                {user?.firstName?.[0]}{user?.lastName?.[0]}
              </span>
            </div>
            <div style={{ overflow:'hidden' }}>
              <p style={{ fontSize:12, fontWeight:600, color:'var(--text)', lineHeight:1.2,
                overflow:'hidden', textOverflow:'ellipsis', whiteSpace:'nowrap' }}>
                {user?.firstName} {user?.lastName}
              </p>
              <p style={{ fontSize:11, color:'var(--text-muted)' }}>Professeur</p>
            </div>
          </div>
          <button className="nav-item" style={{ color:'var(--text-muted)' }}
            onClick={() => { logout(); navigate('/login') }}>
            <LogOut size={15} /> Déconnexion
          </button>
        </div>
      </aside>

      {/* ── Main ── */}
      <main className="main-content">
        {/* Header */}
        <div className="page-header">
          <div>
            <h1 className="page-title">
              {tab === 'live' ? 'Suivi en direct & classement'
                : tab === 'quizzes' ? 'Mes Quiz'
                : tab === 'exams' ? 'Mes Examens'
                : 'Générateur IA'}
            </h1>
            <p className="page-subtitle">
              {tab === 'live'
                ? 'Timer, scores, classement WebSocket — étudiants : /student-dashboard'
                : `Bienvenue, Prof. ${user?.firstName} ${user?.lastName}`}
            </p>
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

        {tab === 'live' && <TeacherDashboard embedded />}

        {tab !== 'live' && (
        <div style={{ display:'grid', gridTemplateColumns:'repeat(3,1fr)', gap:16, marginBottom:32 }}>
          {[
            { icon:<BookOpen size={22}/>, label:'Quiz créés', value:quizzes.length,
              color:'rgba(108,99,255,0.15)', accent:'var(--primary-light)' },
            { icon:<ClipboardList size={22}/>, label:'Examens total', value:exams.length,
              color:'rgba(0,212,170,0.15)', accent:'var(--secondary)' },
            { icon:<Activity size={22}/>, label:'Sessions actives',
              value:exams.filter(e=>e.statut==='ACTIVE'||e.statut==='LOBBY').length,
              color:'rgba(245,158,11,0.15)', accent:'var(--warning)' },
          ].map(s => (
            <div key={s.label} className="stat-card">
              <div className="stat-icon" style={{ background:s.color }}>
                <span style={{ color:s.accent, display:'flex' }}>{s.icon}</span>
              </div>
              <div>
                <div className="stat-value" style={{ color:s.accent }}>{s.value}</div>
                <div className="stat-label">{s.label}</div>
              </div>
            </div>
          ))}
        </div>
        )}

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
                              <button className="btn btn-ghost btn-sm" title="Résultats étudiants"
                                onClick={() => openQuizResults(q)}>
                                <BarChart3 size={14} />
                              </button>
                              <button className="btn btn-ghost btn-sm" title="Voir les questions"
                                onClick={() => openViewQuestions('quiz', q.id, q.title)}>
                                <Eye size={14} />
                              </button>
                              <button className="btn btn-ghost btn-sm" title="Exporter vers un examen"
                                onClick={() => { setSelectedQuizIdForExport(q.id); setShowExportToExamModal(true) }}>
                                <ClipboardList size={14} />
                              </button>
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
                      <th>Titre</th><th>Début</th><th>Fin</th><th>Durée</th><th>Questions</th><th>Statut</th><th>Actions</th>
                    </tr></thead>
                    <tbody>
                      {exams.map(ex => (
                        <tr key={ex.id}>
                          <td><strong>{ex.title}</strong></td>
                          <td style={{fontSize:12}}>{new Date(ex.dateDebut).toLocaleString('fr-FR')}</td>
                          <td style={{fontSize:12}}>{new Date(ex.dateFin).toLocaleString('fr-FR')}</td>
                          <td>{ex.durationMinutes} min</td>
                          <td>{ex.totalQuestions ?? 0}</td>
                          <td>{statusBadge(ex.statut)}</td>
                          <td>
                            <div className="flex gap-2">
                              <button className="btn btn-ghost btn-sm" title="Résultats étudiants"
                                onClick={() => openExamResults(ex)}>
                                <BarChart3 size={14} />
                              </button>
                              <button className="btn btn-ghost btn-sm" title="Voir les questions"
                                onClick={() => openViewQuestions('exam', ex.id, ex.title)}>
                                <Eye size={14} />
                              </button>
                              <button className="btn btn-ghost btn-sm" title="Importer d'un quiz"
                                onClick={() => { setSelectedExamId(ex.id); setShowImportFromQuizModal(true) }}>
                                <BookOpen size={14} />
                              </button>
                              <button className="btn btn-ghost btn-sm" onClick={() => { setAiTarget({type:'exam',id:ex.id}); setTab('ai') }}>
                                <Brain size={14} /> IA
                              </button>
                              <button className="btn btn-ghost btn-sm" title="Supprimer l'examen" style={{ color: 'var(--danger)' }}
                                onClick={() => deleteExam(ex.id)}>
                                <Trash2 size={14} />
                              </button>
                              {ex.statut === 'DRAFT' || ex.statut === 'SCHEDULED' ? (
                                <button className="btn btn-secondary btn-sm" onClick={() => openLobby(ex.id)}>
                                  <Users size={14} /> Ouvrir le lobby
                                </button>
                              ) : ex.statut === 'LOBBY' ? (
                                <>
                                  <button className="btn btn-primary btn-sm" onClick={() => startExam(ex.id)}>
                                    <Play size={14} /> Lancer 🚀
                                  </button>
                                  <button className="btn btn-secondary btn-sm" onClick={() => setLiveExam(ex)}>
                                    <Users size={14} /> Suivre
                                  </button>
                                </>
                              ) : ex.statut === 'ACTIVE' ? (
                                <>
                                  <button className="btn btn-secondary btn-sm" onClick={() => setLiveExam(ex)}>
                                    <Users size={14} /> Suivre
                                  </button>
                                  <button className="btn btn-danger btn-sm" onClick={() => finishExam(ex.id)}>
                                    <Square size={14} /> Terminer
                                  </button>
                                </>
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

        {liveExam && (
          <ExamLiveMonitor
            exam={liveExam}
            onClose={() => setLiveExam(null)}
          />
        )}

        {resultsModal && (
          <ResultsModal
            modal={resultsModal}
            loading={resultsLoading}
            onClose={() => setResultsModal(null)}
          />
        )}

        {/* ── Tab: IA ── */}
        {tab === 'ai' && (
          <div style={{ display:'flex', alignItems:'center', justifyContent:'space-between',
            background:'var(--bg-card)', border:'1px solid var(--border)', borderRadius:'var(--radius)',
            padding:'12px 16px', marginBottom:20 }}>
            <div style={{ display:'flex', alignItems:'center', gap:10 }}>
              <div style={{ width:36, height:36, borderRadius:10, background:'var(--primary-dim)',
                display:'flex', alignItems:'center', justifyContent:'center' }}>
                <Brain size={18} color="var(--primary-light)" />
              </div>
              <div>
                <p style={{ fontSize:14, fontWeight:600 }}>Génération par Intelligence Artificielle</p>
                <p style={{ fontSize:12, color:'var(--text-muted)' }}>Générez des questions depuis un PDF ou un texte</p>
              </div>
            </div>
            <div style={{ display:'flex', gap:8 }}>
              <button type="button" className="btn btn-ghost btn-sm" onClick={reviewLastGeneration}>
                <Eye size={13} /> Revoir
              </button>
              {aiResult && (
                <button type="button" className="btn btn-ghost btn-sm" style={{ color:'var(--danger)' }}
                  onClick={() => { setAiResult(null); sessionStorage.removeItem(AI_RESULT_STORAGE_KEY) }}>
                  <Trash2 size={13} /> Effacer
                </button>
              )}
            </div>
          </div>
        )}
        {tab === 'ai' && (
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 24 }}>
            <div className="card">
              <div style={{ display:'flex', alignItems:'center', gap:10, marginBottom:20 }}>
                <div style={{ width:32,height:32,borderRadius:8,background:'var(--bg-hover)',
                  display:'flex',alignItems:'center',justifyContent:'center' }}>
                  <Brain size={16} color="var(--primary-light)" />
                </div>
                <h2 style={{ fontSize:16, fontWeight:700 }}>Configuration</h2>
              </div>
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
                  {aiLoading ? 'Génération en cours...' : <><Brain size={16} /> Générer avec l'IA</>}
                </button>
              </form>
            </div>

            <div className="card">
              <div style={{ display:'flex', alignItems:'center', gap:10, marginBottom:20 }}>
                <div style={{ width:32,height:32,borderRadius:8,background:'var(--secondary-dim)',
                  display:'flex',alignItems:'center',justifyContent:'center' }}>
                  <ClipboardList size={16} color="var(--secondary)" />
                </div>
                <h2 style={{ fontSize:16, fontWeight:700 }}>Questions générées</h2>
              </div>
              {!aiResult && <p className="text-muted text-center" style={{ marginTop: 40 }}>
                Les questions générées apparaîtront ici...
              </p>}
              {aiLoading && <div className="text-center" style={{ marginTop: 40 }}>
                <div className="spinner" style={{ margin: 'auto' }} />
                <p className="text-muted" style={{ marginTop: 16 }}>L'IA génère vos questions...</p>
              </div>}
              {aiResult && !aiResult.error && aiResult.questions?.length > 0 && (
                <>
                  <QuestionsPreview questions={aiResult.questions} maxHeight={360} />
                  <div style={{ borderTop: '1px solid var(--border)', paddingTop: 16 }}>
                    <p style={{ fontSize: 13, fontWeight: 600, marginBottom: 12 }}>Enregistrer dans un quiz</p>
                    {quizzes.length > 0 && (
                      <div className="form-group">
                        <label className="form-label">Quiz existant</label>
                        <select className="form-select" value={importQuizId}
                          onChange={e => setImportQuizId(e.target.value)}>
                          <option value="">— Choisir un quiz —</option>
                          {quizzes.map(q => (
                            <option key={q.id} value={q.id}>{q.title} ({q.totalQuestions ?? 0} q.)</option>
                          ))}
                        </select>
                      </div>
                    )}
                    <div className="flex gap-2" style={{ flexWrap: 'wrap', marginTop: 12 }}>
                      <button type="button" className="btn btn-primary btn-sm"
                        disabled={importing || !importQuizId}
                        onClick={importToExistingQuiz}>
                        <Save size={14} /> {importing ? 'Import...' : 'Ajouter au quiz'}
                      </button>
                      <button type="button" className="btn btn-secondary btn-sm"
                        disabled={importing}
                        onClick={() => { setImportTitle(''); setShowImportModal(true) }}>
                        <Plus size={14} /> Nouveau quiz
                      </button>
                    </div>
                  </div>
                  <div style={{ borderTop: '1px solid var(--border)', paddingTop: 16, marginTop: 20 }}>
                    <p style={{ fontSize: 13, fontWeight: 600, marginBottom: 12 }}>Enregistrer dans un examen</p>
                    {exams.length > 0 && (
                      <div className="form-group">
                        <label className="form-label">Examen existant</label>
                        <select className="form-select" value={importExamId}
                          onChange={e => setImportExamId(e.target.value)}>
                          <option value="">— Choisir un examen —</option>
                          {exams.map(ex => (
                            <option key={ex.id} value={ex.id}>{ex.title} ({ex.totalQuestions ?? 0} q.)</option>
                          ))}
                        </select>
                      </div>
                    )}
                    <div className="flex gap-2" style={{ flexWrap: 'wrap', marginTop: 12 }}>
                      <button type="button" className="btn btn-primary btn-sm"
                        disabled={importing || !importExamId}
                        onClick={importToExistingExam}>
                        <Save size={14} /> {importing ? 'Import...' : "Ajouter à l'examen"}
                      </button>
                      <button type="button" className="btn btn-secondary btn-sm"
                        disabled={importing}
                        onClick={() => { setImportExamTitle(''); setShowImportExamModal(true) }}>
                        <Plus size={14} /> Nouvel examen
                      </button>
                    </div>
                  </div>
                </>
              )}
              {aiResult && (aiResult.error || !aiResult.questions?.length) && (
                <pre style={{ fontSize: 12, color: aiResult?.error ? 'var(--danger)' : 'var(--text-muted)', whiteSpace: 'pre-wrap', wordBreak: 'break-word' }}>
                  {JSON.stringify(aiResult, null, 2)}
                </pre>
              )}
            </div>
          </div>
        )}
      </main>

      {/* ── Modal Création Quiz ── */}
      {showQuizModal && (
        <div style={modalOverlay} onClick={() => setShowQuizModal(false)}>
          <div className="modal-box" onClick={e => e.stopPropagation()}>
            <div style={{ display:'flex', alignItems:'center', gap:10, marginBottom:24 }}>
              <div style={{ width:36,height:36,borderRadius:10,background:'var(--primary-dim)',
                display:'flex',alignItems:'center',justifyContent:'center' }}>
                <BookOpen size={18} color="var(--primary-light)" />
              </div>
              <div>
                <h2 style={{ fontSize:17, fontWeight:700, lineHeight:1.2 }}>Nouveau Quiz</h2>
                <p style={{ fontSize:12, color:'var(--text-muted)' }}>Créer un quiz classique</p>
              </div>
            </div>
            <form onSubmit={createQuiz}>
              <div className="form-group">
                <label className="form-label">Titre</label>
                <input type="text" className="form-input" required placeholder="Ex. Introduction à la POO"
                  value={newQuiz.title} onChange={e => setNewQuiz({ ...newQuiz, title: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Description</label>
                <textarea className="form-textarea" placeholder="Description optionnelle..."
                  value={newQuiz.description} onChange={e => setNewQuiz({ ...newQuiz, description: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Durée (minutes)</label>
                <input type="number" className="form-input" min={5}
                  value={newQuiz.durationMinutes} onChange={e => setNewQuiz({ ...newQuiz, durationMinutes: +e.target.value })} />
              </div>
              <div className="flex gap-2" style={{ marginTop:20 }}>
                <button type="submit" className="btn btn-primary"><Plus size={15}/> Créer le quiz</button>
                <button type="button" className="btn btn-ghost" onClick={() => setShowQuizModal(false)}>Annuler</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* ── Modal Création Exam ── */}
      {showExamModal && (
        <div style={modalOverlay} onClick={() => setShowExamModal(false)}>
          <div className="modal-box" style={{ maxWidth:520 }} onClick={e => e.stopPropagation()}>
            <div style={{ display:'flex', alignItems:'center', gap:10, marginBottom:24 }}>
              <div style={{ width:36,height:36,borderRadius:10,background:'var(--secondary-dim)',
                display:'flex',alignItems:'center',justifyContent:'center' }}>
                <ClipboardList size={18} color="var(--secondary)" />
              </div>
              <div>
                <h2 style={{ fontSize:17, fontWeight:700, lineHeight:1.2 }}>Nouvel Examen</h2>
                <p style={{ fontSize:12, color:'var(--text-muted)' }}>Créer un examen surveillé</p>
              </div>
            </div>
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
              <div style={{ display:'grid', gridTemplateColumns:'1fr 1fr', gap:12 }}>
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
              <div className="flex gap-2" style={{ marginTop:20 }}>
                <button type="submit" className="btn btn-primary"><Plus size={15}/> Créer l'examen</button>
                <button type="button" className="btn btn-ghost" onClick={() => setShowExamModal(false)}>Annuler</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {showImportExamModal && (
        <div style={modalOverlay} onClick={() => setShowImportExamModal(false)}>
          <div className="modal-box" onClick={e => e.stopPropagation()}>
            <h2 style={{ fontSize:17, fontWeight:700, marginBottom:20 }}>Créer un examen avec ces questions</h2>
            <form onSubmit={createExamAndImport}>
              <div className="form-group">
                <label className="form-label">Titre de l'examen</label>
                <input type="text" className="form-input" required placeholder="Ex. POO — Examen final"
                  value={importExamTitle} onChange={e => setImportExamTitle(e.target.value)} />
              </div>
              <p className="text-muted" style={{ fontSize: 13, marginBottom: 16 }}>
                {aiResult?.questions?.length ?? 0} question(s) seront importées.
              </p>
              <div className="flex gap-2">
                <button type="submit" className="btn btn-primary" disabled={importing}>
                  {importing ? 'Création...' : 'Créer et importer'}
                </button>
                <button type="button" className="btn btn-ghost" onClick={() => setShowImportExamModal(false)}>Annuler</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {viewDetail && (
        <div style={modalOverlay}>
          <div className="card" style={{ width: 640, maxWidth: '95vw', maxHeight: '90vh', overflow: 'auto' }}>
            <h2 style={{ fontSize: 18, fontWeight: 700, marginBottom: 8 }}>
              Questions — {viewDetail.title}
            </h2>
            <p className="text-muted" style={{ fontSize: 13, marginBottom: 16 }}>
              {viewDetail.type === 'exam' ? 'Examen' : 'Quiz'} · {viewDetail.questions?.length ?? 0} question(s)
            </p>
            <QuestionsPreview questions={viewDetail.questions} maxHeight={480} />
            <div className="flex gap-2" style={{ marginTop: 20 }}>
              <button type="button" className="btn btn-ghost" onClick={() => setViewDetail(null)}>Fermer</button>
              <button type="button" className="btn btn-secondary btn-sm"
                onClick={() => { setAiTarget({ type: viewDetail.type, id: viewDetail.id }); setTab('ai'); setViewDetail(null) }}>
                <Brain size={14} /> Générer plus via IA
              </button>
            </div>
          </div>
        </div>
      )}

      {/* ── Modal Import IA → Quiz ── */}
      {showImportModal && (
        <div style={modalOverlay} onClick={() => setShowImportModal(false)}>
          <div className="modal-box" onClick={e => e.stopPropagation()}>
            <h2 style={{ fontSize:17, fontWeight:700, marginBottom:20 }}>Créer un quiz avec ces questions</h2>
            <form onSubmit={createQuizAndImport}>
              <div className="form-group">
                <label className="form-label">Titre du quiz</label>
                <input type="text" className="form-input" required placeholder="Ex. POO Java — Chapitre 1"
                  value={importTitle} onChange={e => setImportTitle(e.target.value)} />
              </div>
              <p className="text-muted" style={{ fontSize: 13, marginBottom: 16 }}>
                {aiResult?.questions?.length ?? 0} question(s) seront importées.
              </p>
              <div className="flex gap-2">
                <button type="submit" className="btn btn-primary" disabled={importing}>
                  {importing ? 'Création...' : 'Créer et importer'}
                </button>
                <button type="button" className="btn btn-ghost" onClick={() => setShowImportModal(false)}>Annuler</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* ── Modal Import depuis Quiz → Exam ── */}
      {showImportFromQuizModal && (
        <div style={modalOverlay} onClick={() => setShowImportFromQuizModal(false)}>
          <div className="modal-box" style={{ maxWidth:440 }} onClick={e => e.stopPropagation()}>
            <h2 style={{ fontSize:17, fontWeight:700, marginBottom:20 }}>Importer depuis un quiz</h2>
            <div className="form-group">
              <label className="form-label">Choisir le quiz source</label>
              <select className="form-select" value={selectedQuizId} onChange={e => setSelectedQuizId(e.target.value)}>
                <option value="">— Sélectionner un quiz —</option>
                {quizzes.map(q => (
                  <option key={q.id} value={q.id}>{q.title} ({q.totalQuestions} questions)</option>
                ))}
              </select>
            </div>
            <div className="flex gap-2" style={{ marginTop: 16 }}>
              <button className="btn btn-primary" onClick={importFromQuiz} disabled={importing || !selectedQuizId}>
                {importing ? 'Importation...' : 'Importer'}
              </button>
              <button className="btn btn-ghost" onClick={() => setShowImportFromQuizModal(false)}>Annuler</button>
            </div>
          </div>
        </div>
      )}

      {/* ── Modal Export depuis Quiz → Exam ── */}
      {showExportToExamModal && (
        <div style={modalOverlay} onClick={() => setShowExportToExamModal(false)}>
          <div className="modal-box" style={{ maxWidth:440 }} onClick={e => e.stopPropagation()}>
            <h2 style={{ fontSize:17, fontWeight:700, marginBottom:20 }}>Exporter vers un examen</h2>
            <div className="form-group">
              <label className="form-label">Choisir l'examen cible</label>
              <select className="form-select" value={selectedExamIdForExport} onChange={e => setSelectedExamIdForExport(e.target.value)}>
                <option value="">— Sélectionner un examen —</option>
                {exams.filter(ex => ex.statut === 'DRAFT' || ex.statut === 'SCHEDULED').map(ex => (
                  <option key={ex.id} value={ex.id}>{ex.title} ({ex.totalQuestions} questions existantes)</option>
                ))}
              </select>
            </div>
            <div className="flex gap-2" style={{ marginTop: 16 }}>
              <button className="btn btn-primary" onClick={exportToExam} disabled={importing || !selectedExamIdForExport}>
                {importing ? 'Exportation...' : 'Exporter'}
              </button>
              <button className="btn btn-ghost" onClick={() => setShowExportToExamModal(false)}>Annuler</button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

function ResultsModal({ modal, loading, onClose }) {
  const items = modal?.items ?? []
  const isQuiz = modal?.type === 'quiz'

  return (
    <div style={modalOverlay} onClick={onClose}>
      <div
        className="card"
        style={{ width: 640, maxWidth: '95vw', maxHeight: '85vh', overflow: 'auto' }}
        onClick={(e) => e.stopPropagation()}
      >
        <h2 style={{ fontSize: 18, fontWeight: 700, marginBottom: 16 }}>
          Résultats — {modal?.title}
        </h2>
        {loading ? (
          <div className="loading-screen"><div className="spinner" /></div>
        ) : items.length === 0 ? (
          <p className="text-muted">Aucune soumission pour le moment.</p>
        ) : (
          <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 14 }}>
            <thead>
              <tr style={{ borderBottom: '1px solid var(--border)', textAlign: 'left' }}>
                <th style={{ padding: 8 }}>Étudiant</th>
                <th style={{ padding: 8 }}>Statut</th>
                <th style={{ padding: 8 }}>Score</th>
                <th style={{ padding: 8 }}>Début</th>
                <th style={{ padding: 8 }}>Fin</th>
              </tr>
            </thead>
            <tbody>
              {items.map((row) => {
                const name = isQuiz
                  ? `${row.studentFirstName || ''} ${row.studentLastName || ''}`.trim()
                  : row.studentName
                const scoreNum = isQuiz ? (row.totalScore ?? 0) : (row.score ?? 0)
                const maxScoreNum = row.maxScore ?? 0
                const pctVal = isQuiz
                  ? (row.percentageScore ?? 0)
                  : (row.percentage ?? (maxScoreNum > 0 ? (scoreNum / maxScoreNum) * 100 : 0))

                return (
                  <tr key={row.id || row.submissionId} style={{ borderBottom: '1px solid var(--border)' }}>
                    <td style={{ padding: 10 }}>{name || '—'}</td>
                    <td style={{ padding: 10 }}>{row.status || row.statut}</td>
                    <td style={{ padding: 10 }}>
                      <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                        <span style={{ fontWeight: 600 }}>{scoreNum} / {maxScoreNum}</span>
                        <span style={{
                          fontSize: 11,
                          padding: '2px 6px',
                          borderRadius: 4,
                          fontWeight: 'bold',
                          backgroundColor: pctVal >= 75 ? 'rgba(16, 185, 129, 0.15)' : pctVal >= 50 ? 'rgba(245, 158, 11, 0.15)' : 'rgba(239, 68, 68, 0.15)',
                          color: pctVal >= 75 ? '#10b981' : pctVal >= 50 ? '#f59e0b' : '#ef4444'
                        }}>
                          {pctVal.toFixed(0)}%
                        </span>
                      </div>
                    </td>
                    <td style={{ padding: 10, fontSize: 12 }}>
                      {row.startedAt ? new Date(row.startedAt).toLocaleString('fr-FR') : '—'}
                    </td>
                    <td style={{ padding: 10, fontSize: 12 }}>
                      {(row.submittedAt || row.completedAt)
                        ? new Date(row.submittedAt || row.completedAt).toLocaleString('fr-FR')
                        : '—'}
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        )}
        <button type="button" className="btn btn-ghost" style={{ marginTop: 16 }} onClick={onClose}>
          Fermer
        </button>
      </div>
    </div>
  )
}

const modalOverlay = {
  position:'fixed', inset:0,
  background:'rgba(0,0,0,0.72)',
  backdropFilter:'blur(6px)',
  WebkitBackdropFilter:'blur(6px)',
  display:'flex', alignItems:'center', justifyContent:'center', zIndex:999
}
