import { useState, useEffect, useCallback } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import toast from 'react-hot-toast'
import { parseAiResponse } from '../utils/parseAiResponse'
import { getExamAttempts } from '../api/examApi'
import {
  fetchMyQuizzes, fetchMyExams,
  createQuiz as apiCreateQuiz,
  createExam as apiCreateExam,
  deleteQuiz as apiDeleteQuiz,
  deleteExam as apiDeleteExam,
  openExamLobby, startExam as apiStartExam,
  finishExam as apiFinishExam,
  fetchQuizWithQuestions, fetchExamQuestions,
  fetchQuizSubmissions,
  importQuestionsToQuiz, importQuestionsToExam,
  importFromQuizToExam,
} from '../api/profApi'
import { generateFromText, generateFromPdf } from '../api/aiApi'

const AI_SESSION_KEY = 'quizmind_ai_last_generation'

export function useProfDashboard() {
  const { activeTab } = useParams()
  const navigate = useNavigate()

  // ── Navigation tabs ──────────────────────────────────
  const tab = activeTab || 'live'
  const setTab = useCallback((newTab) => {
    navigate(`/dashboard-prof/${newTab}`)
  }, [navigate])

  // ── Data ─────────────────────────────────────────────
  const [quizzes, setQuizzes] = useState([])
  const [exams,   setExams]   = useState([])
  const [loading, setLoading] = useState(true)

  // ── Modals visibility ─────────────────────────────────
  const [modals, setModals] = useState({
    quiz: false, exam: false, importQuiz: false,
    importExam: false, importFromQuiz: false, exportToExam: false,
  })
  const openModal  = (name) => setModals(p => ({ ...p, [name]: true  }))
  const closeModal = (name) => setModals(p => ({ ...p, [name]: false }))

  // ── Quiz form ─────────────────────────────────────────
  const [newQuiz, setNewQuiz] = useState({ title: '', description: '', durationMinutes: 30 })

  // ── Exam form ─────────────────────────────────────────
  const [newExam, setNewExam] = useState({
    title: '', description: '', dateDebut: '', dateFin: '', durationMinutes: 60,
  })

  // ── AI ────────────────────────────────────────────────
  const [aiTarget,  setAiTarget]  = useState(null)
  const [aiConfig,  setAiConfig]  = useState({ text: '', nbQuestions: 3, type: 'QCM', difficulty: 'medium' })
  const [aiResult,  setAiResult]  = useState(null)
  const [aiLoading, setAiLoading] = useState(false)
  const [pdfFile,   setPdfFile]   = useState(null)

  // ── Import selection ──────────────────────────────────
  const [importQuizId,       setImportQuizId]       = useState('')
  const [importTitle,        setImportTitle]        = useState('')
  const [importExamId,       setImportExamId]       = useState('')
  const [importExamTitle,    setImportExamTitle]    = useState('')
  const [selectedQuizId,     setSelectedQuizId]     = useState('')
  const [selectedExamId,     setSelectedExamId]     = useState(null)
  const [selectedQuizIdForExport, setSelectedQuizIdForExport] = useState(null)
  const [selectedExamIdForExport, setSelectedExamIdForExport] = useState('')
  const [importing,          setImporting]          = useState(false)
  const [deleteTarget,       setDeleteTarget]       = useState(null)
  const [deleting,           setDeleting]           = useState(false)

  // ── Detail / live monitor / results ───────────────────
  const [viewDetail,     setViewDetail]     = useState(null)
  const [liveExam,       setLiveExam]       = useState(null)
  const [resultsModal,   setResultsModal]   = useState(null)
  const [resultsLoading, setResultsLoading] = useState(false)

  // ── Sync aiTarget → import IDs ────────────────────────
  useEffect(() => {
    if (aiTarget?.type === 'quiz' && aiTarget.id) setImportQuizId(String(aiTarget.id))
    if (aiTarget?.type === 'exam' && aiTarget.id) setImportExamId(String(aiTarget.id))
  }, [aiTarget])

  // ── Restore last AI result from session ───────────────
  useEffect(() => {
    try {
      const saved = sessionStorage.getItem(AI_SESSION_KEY)
      if (saved && !aiResult) setAiResult(JSON.parse(saved))
    } catch { /* ignore */ }
  }, [])

  // ── Load data ─────────────────────────────────────────
  const loadData = useCallback(async () => {
    setLoading(true)
    try {
      const [q, e] = await Promise.all([fetchMyQuizzes(), fetchMyExams()])
      setQuizzes(q)
      setExams(e)
    } catch {
      toast.error('Erreur de chargement')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => { loadData() }, [loadData])

  // ── Quiz actions ──────────────────────────────────────
  const handleCreateQuiz = async (e) => {
    e.preventDefault()
    try {
      await apiCreateQuiz(newQuiz)
      toast.success('Quiz créé !')
      closeModal('quiz')
      setNewQuiz({ title: '', description: '', durationMinutes: 30 })
      loadData()
    } catch { toast.error('Erreur création quiz') }
  }

  const triggerDeleteQuiz = (quiz) => {
    setDeleteTarget({ type: 'quiz', id: quiz.id, title: quiz.title })
  }

  // ── Exam actions ──────────────────────────────────────
  const handleCreateExam = async (e) => {
    e.preventDefault()
    try {
      await apiCreateExam(newExam)
      toast.success('Examen créé !')
      closeModal('exam')
      loadData()
    } catch { toast.error('Erreur création examen') }
  }

  const triggerDeleteExam = (exam) => {
    setDeleteTarget({ type: 'exam', id: exam.id, title: exam.title })
  }

  const handleConfirmDelete = async () => {
    if (!deleteTarget) return
    setDeleting(true)
    try {
      if (deleteTarget.type === 'quiz') {
        await apiDeleteQuiz(deleteTarget.id)
        toast.success('Quiz supprimé')
      } else {
        await apiDeleteExam(deleteTarget.id)
        toast.success('Examen supprimé')
      }
      setDeleteTarget(null)
      loadData()
    } catch {
      toast.error(deleteTarget.type === 'quiz' ? 'Erreur suppression quiz' : "Erreur lors de la suppression de l'examen")
    } finally {
      setDeleting(false)
    }
  }

  const handleOpenLobby = async (id) => {
    try {
      await openExamLobby(id)
      toast.success("Salle d'attente ouverte !")
      loadData()
    } catch { toast.error("Erreur ouverture lobby") }
  }

  const handleStartExam = async (id) => {
    try {
      await apiStartExam(id)
      toast.success("L'examen est lancé ! 🚀")
      loadData()
    } catch { toast.error("Erreur lancement examen") }
  }

  const handleFinishExam = async (id) => {
    try {
      await apiFinishExam(id)
      toast.success('Examen terminé')
      loadData()
    } catch { toast.error("Erreur clôture examen") }
  }

  // ── View questions ────────────────────────────────────
  const handleViewQuestions = async (type, id, title) => {
    try {
      let questions = []
      if (type === 'quiz') {
        const data = await fetchQuizWithQuestions(id)
        questions = data.questions ?? []
      } else {
        questions = await fetchExamQuestions(id)
      }
      setViewDetail({ type, id, title, questions })
    } catch {
      toast.error('Impossible de charger les questions')
    }
  }

  // ── Results ───────────────────────────────────────────
  const handleOpenQuizResults = async (quiz) => {
    setResultsLoading(true)
    setResultsModal({ type: 'quiz', title: quiz.title, items: [] })
    try {
      const items = await fetchQuizSubmissions(quiz.id)
      setResultsModal({ type: 'quiz', title: quiz.title, items })
    } catch {
      toast.error('Impossible de charger les résultats')
      setResultsModal(null)
    } finally { setResultsLoading(false) }
  }

  const handleOpenExamResults = async (exam) => {
    setResultsLoading(true)
    setResultsModal({ type: 'exam', title: exam.title, items: [] })
    try {
      const items = await getExamAttempts(exam.id)
      setResultsModal({ type: 'exam', title: exam.title, items })
    } catch {
      toast.error('Impossible de charger les résultats')
      setResultsModal(null)
    } finally { setResultsLoading(false) }
  }

  // ── AI generation ─────────────────────────────────────
  const handleGenerateAI = async (e) => {
    e.preventDefault()
    setAiLoading(true)
    try {
      const raw = pdfFile
        ? await generateFromPdf(pdfFile, aiConfig)
        : await generateFromText(aiConfig)
      const parsed = parseAiResponse(raw)
      if (parsed?.error) { toast.error(typeof parsed.error === 'string' ? parsed.error : 'Erreur IA'); setAiResult(parsed); return }
      if (!parsed?.questions?.length) { toast.error('Aucune question reçue'); setAiResult({ error: 'Vide' }); return }
      const partial = parsed.questions.length < aiConfig.nbQuestions
      toast.success(partial ? `${parsed.questions.length}/${aiConfig.nbQuestions} questions (partiel)` : 'Questions générées !')
      setAiResult(parsed)
      sessionStorage.setItem(AI_SESSION_KEY, JSON.stringify(parsed))
    } catch (err) {
      const msg = err.response?.data?.error ?? err.response?.data ?? err.message
      toast.error(typeof msg === 'string' ? msg : 'Erreur génération IA')
    } finally { setAiLoading(false) }
  }

  const reviewLastGeneration = () => {
    if (aiResult?.questions?.length) { setTab('ai'); return }
    try {
      const saved = sessionStorage.getItem(AI_SESSION_KEY)
      if (saved) { setAiResult(JSON.parse(saved)); setTab('ai') }
      else toast.error('Aucune génération IA en mémoire')
    } catch { toast.error('Impossible de relire la dernière génération') }
  }

  const clearAiResult = () => {
    setAiResult(null)
    sessionStorage.removeItem(AI_SESSION_KEY)
  }

  // ── Import / Export questions ─────────────────────────
  const handleImportToExistingQuiz = async () => {
    if (!aiResult?.questions?.length) { toast.error('Aucune question'); return }
    const qId = importQuizId || aiTarget?.id
    if (!qId) { toast.error('Sélectionnez un quiz'); return }
    setImporting(true)
    try {
      await importQuestionsToQuiz(qId, aiResult.questions)
      toast.success('Questions ajoutées au quiz !')
      setTab('quizzes'); loadData()
    } catch (err) { toast.error(err.response?.data?.message ?? 'Erreur import') }
    finally { setImporting(false) }
  }

  const handleCreateQuizAndImport = async (e) => {
    e.preventDefault()
    if (!aiResult?.questions?.length) { toast.error('Aucune question'); return }
    const title = importTitle.trim() || `Quiz IA — ${new Date().toLocaleDateString('fr-FR')}`
    setImporting(true)
    try {
      const quiz = await apiCreateQuiz({ title, description: 'Questions IA', durationMinutes: 30 })
      await importQuestionsToQuiz(quiz.id, aiResult.questions)
      toast.success(`Quiz « ${title} » créé !`)
      closeModal('importQuiz'); setImportTitle(''); setTab('quizzes'); loadData()
    } catch (err) { toast.error(err.response?.data?.message ?? 'Erreur création') }
    finally { setImporting(false) }
  }

  const handleImportToExistingExam = async () => {
    if (!aiResult?.questions?.length) { toast.error('Aucune question'); return }
    const eId = importExamId || (aiTarget?.type === 'exam' ? aiTarget.id : null)
    if (!eId) { toast.error('Sélectionnez un examen'); return }
    setImporting(true)
    try {
      await importQuestionsToExam(eId, aiResult.questions)
      toast.success("Questions ajoutées à l'examen !")
      setTab('exams'); loadData()
    } catch (err) { toast.error(err.response?.data?.message ?? "Erreur import examen") }
    finally { setImporting(false) }
  }

  const handleCreateExamAndImport = async (e) => {
    e.preventDefault()
    if (!aiResult?.questions?.length) { toast.error('Aucune question'); return }
    const title = importExamTitle.trim() || `Examen IA — ${new Date().toLocaleDateString('fr-FR')}`
    const now = new Date()
    const end = new Date(now.getTime() + 7 * 24 * 60 * 60 * 1000)
    setImporting(true)
    try {
      const exam = await apiCreateExam({
        title, description: 'Questions IA',
        dateDebut: now.toISOString().slice(0, 16),
        dateFin: end.toISOString().slice(0, 16),
        durationMinutes: 60,
      })
      await importQuestionsToExam(exam.id, aiResult.questions)
      toast.success(`Examen « ${title} » créé !`)
      closeModal('importExam'); setImportExamTitle(''); setTab('exams'); loadData()
    } catch (err) { toast.error(err.response?.data?.message ?? 'Erreur création examen') }
    finally { setImporting(false) }
  }

  const handleImportFromQuiz = async () => {
    if (!selectedQuizId) { toast.error('Sélectionnez un quiz source'); return }
    setImporting(true)
    try {
      await importFromQuizToExam(selectedExamId, selectedQuizId)
      toast.success("Questions du quiz ajoutées à l'examen !")
      closeModal('importFromQuiz'); setSelectedQuizId(''); loadData()
    } catch (err) { toast.error(err.response?.data?.message ?? 'Erreur import') }
    finally { setImporting(false) }
  }

  const handleExportToExam = async () => {
    if (!selectedExamIdForExport) { toast.error('Sélectionnez un examen cible'); return }
    setImporting(true)
    try {
      await importFromQuizToExam(selectedExamIdForExport, selectedQuizIdForExport)
      toast.success("Quiz exporté vers l'examen !")
      closeModal('exportToExam'); setSelectedExamIdForExport(''); loadData()
    } catch (err) { toast.error(err.response?.data?.message ?? 'Erreur export') }
    finally { setImporting(false) }
  }

  return {
    // state
    tab, setTab, quizzes, exams, loading,
    modals, openModal, closeModal,
    newQuiz, setNewQuiz, newExam, setNewExam,
    aiTarget, setAiTarget, aiConfig, setAiConfig,
    aiResult, aiLoading, pdfFile, setPdfFile,
    importQuizId, setImportQuizId, importTitle, setImportTitle,
    importExamId, setImportExamId, importExamTitle, setImportExamTitle,
    selectedQuizId, setSelectedQuizId, selectedExamId, setSelectedExamId,
    selectedQuizIdForExport, setSelectedQuizIdForExport,
    selectedExamIdForExport, setSelectedExamIdForExport,
    importing, viewDetail, setViewDetail,
    liveExam, setLiveExam, resultsModal, setResultsModal, resultsLoading,
    deleteTarget, setDeleteTarget, deleting,
    // actions
    loadData,
    handleCreateQuiz, triggerDeleteQuiz,
    handleCreateExam, triggerDeleteExam, handleConfirmDelete,
    handleOpenLobby, handleStartExam, handleFinishExam,
    handleViewQuestions,
    handleOpenQuizResults, handleOpenExamResults,
    handleGenerateAI, reviewLastGeneration, clearAiResult,
    handleImportToExistingQuiz, handleCreateQuizAndImport,
    handleImportToExistingExam, handleCreateExamAndImport,
    handleImportFromQuiz, handleExportToExam,
  }
}
