import { useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useProfDashboard } from '../hooks/useProfDashboard'
import ProfSidebar from '../components/ProfSidebar'
import {
  QuizModal, ExamModal,
  ImportQuizModal, ImportExamModal,
  ImportFromQuizModal, ExportToExamModal,
  DeleteConfirmModal,
} from '../components/ProfModals'
import TeacherDashboard from './TeacherDashboard'
import QuestionsPreview from '../components/QuestionsPreview'
import ExamLiveMonitor from '../components/ExamLiveMonitor'
import ResultsModal from '../components/ResultsModal'
import ProfQuizzesTab from '../components/prof/ProfQuizzesTab'
import ProfExamsTab from '../components/prof/ProfExamsTab'
import ProfAITab from '../components/prof/ProfAITab'
import ProfStatCards from '../components/prof/ProfStatCards'
import { BookOpen, ClipboardList, Brain, Plus, Menu } from 'lucide-react'

const PAGE_TITLES = {
  live:    { title: 'Suivi en direct & classement', subtitle: 'Timer · Scores · WebSocket en temps réel' },
  quizzes: { title: 'Mes Quiz',        subtitle: 'Gérez vos quiz classiques' },
  exams:   { title: 'Mes Examens',     subtitle: 'Gérez et surveillez vos examens' },
  ai:      { title: 'Générateur IA',   subtitle: 'Créez des questions avec l\'intelligence artificielle' },
}

export default function DashboardProf() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const d = useProfDashboard()

  const { title, subtitle } = PAGE_TITLES[d.tab] ?? {}

  return (
    <div className="app-layout">
      <input type="checkbox" id="sidebar-toggle" className="sidebar-toggle-checkbox" />
      <label htmlFor="sidebar-toggle" className="sidebar-backdrop"></label>
      <ProfSidebar
        user={user} tab={d.tab} setTab={d.setTab}
        exams={d.exams} logout={logout} navigate={navigate}
      />

      <main className="main-content">
        <header className="mobile-header">
          <label htmlFor="sidebar-toggle" className="menu-btn">
            <Menu size={20} />
          </label>
          <span className="mobile-logo">🧠 QuizMind AI</span>
          <div style={{ width: 24 }} />
        </header>
        {/* ── Page Header ── */}
        <div className="page-header">
          <div>
            <h1 className="page-title">{title}</h1>
            <p className="page-subtitle">{subtitle}</p>
          </div>
          {d.tab === 'quizzes' && (
            <button id="btn-create-quiz" className="btn btn-primary" onClick={() => d.openModal('quiz')}>
              <Plus size={15} /> Nouveau Quiz
            </button>
          )}
          {d.tab === 'exams' && (
            <button id="btn-create-exam" className="btn btn-primary" onClick={() => d.openModal('exam')}>
              <Plus size={15} /> Nouvel Examen
            </button>
          )}
        </div>

        {/* ── Stat Cards ── */}
        {d.tab !== 'live' && <ProfStatCards quizzes={d.quizzes} exams={d.exams} />}

        {/* ── Tab: Live ── */}
        {d.tab === 'live' && <TeacherDashboard embedded />}

        {/* ── Tab: Quiz ── */}
        {d.tab === 'quizzes' && (
          <ProfQuizzesTab
            loading={d.loading} quizzes={d.quizzes}
            onResults={d.handleOpenQuizResults}
            onView={(q) => d.handleViewQuestions('quiz', q.id, q.title)}
            onExport={(q) => { d.setSelectedQuizIdForExport(q.id); d.openModal('exportToExam') }}
            onAI={(q) => { d.setAiTarget({ type: 'quiz', id: q.id }); d.setTab('ai') }}
            onDelete={(q) => d.triggerDeleteQuiz(q)}
          />
        )}

        {/* ── Tab: Exam ── */}
        {d.tab === 'exams' && (
          <ProfExamsTab
            loading={d.loading} exams={d.exams}
            onResults={d.handleOpenExamResults}
            onView={(ex) => d.handleViewQuestions('exam', ex.id, ex.title)}
            onImport={(ex) => { d.setSelectedExamId(ex.id); d.openModal('importFromQuiz') }}
            onAI={(ex) => { d.setAiTarget({ type: 'exam', id: ex.id }); d.setTab('ai') }}
            onDelete={(ex) => d.triggerDeleteExam(ex)}
            onOpenLobby={(ex) => d.handleOpenLobby(ex.id)}
            onStart={(ex) => d.handleStartExam(ex.id)}
            onFollow={(ex) => d.setLiveExam(ex)}
            onFinish={(ex) => d.handleFinishExam(ex.id)}
          />
        )}

        {/* ── Tab: AI ── */}
        {d.tab === 'ai' && (
          <ProfAITab
            aiConfig={d.aiConfig} setAiConfig={d.setAiConfig}
            aiResult={d.aiResult} aiLoading={d.aiLoading}
            pdfFile={d.pdfFile} setPdfFile={d.setPdfFile}
            quizzes={d.quizzes} exams={d.exams}
            importQuizId={d.importQuizId} setImportQuizId={d.setImportQuizId}
            importExamId={d.importExamId} setImportExamId={d.setImportExamId}
            importing={d.importing}
            onGenerate={d.handleGenerateAI}
            onReview={d.reviewLastGeneration}
            onClear={d.clearAiResult}
            onImportToQuiz={d.handleImportToExistingQuiz}
            onNewQuiz={() => { d.setImportTitle(''); d.openModal('importQuiz') }}
            onImportToExam={d.handleImportToExistingExam}
            onNewExam={() => { d.setImportExamTitle(''); d.openModal('importExam') }}
          />
        )}

        {/* ── Live Monitor ── */}
        {d.liveExam && (
          <ExamLiveMonitor exam={d.liveExam} onClose={() => d.setLiveExam(null)} />
        )}

        {/* ── Results Modal ── */}
        {d.resultsModal && (
          <ResultsModal
            modal={d.resultsModal} loading={d.resultsLoading}
            onClose={() => d.setResultsModal(null)}
          />
        )}

        {/* ── View Questions Modal ── */}
        {d.viewDetail && (
          <div style={overlayStyle} onClick={() => d.setViewDetail(null)}>
            <div className="modal-box" style={{ maxWidth: 640 }} onClick={e => e.stopPropagation()}>
              <h2 style={{ fontSize: 17, fontWeight: 700, marginBottom: 4 }}>
                Questions — {d.viewDetail.title}
              </h2>
              <p className="text-muted" style={{ fontSize: 13, marginBottom: 16 }}>
                {d.viewDetail.type === 'exam' ? 'Examen' : 'Quiz'} · {d.viewDetail.questions?.length ?? 0} question(s)
              </p>
              <QuestionsPreview questions={d.viewDetail.questions} maxHeight={480} />
              <div className="flex gap-2" style={{ marginTop: 20 }}>
                <button className="btn btn-ghost" onClick={() => d.setViewDetail(null)}>Fermer</button>
                <button className="btn btn-secondary btn-sm"
                  onClick={() => { d.setAiTarget({ type: d.viewDetail.type, id: d.viewDetail.id }); d.setTab('ai'); d.setViewDetail(null) }}>
                  <Brain size={14} /> Générer plus via IA
                </button>
              </div>
            </div>
          </div>
        )}
      </main>

      {/* ── Modals ── */}
      {d.modals.quiz && (
        <QuizModal
          newQuiz={d.newQuiz} setNewQuiz={d.setNewQuiz}
          onSubmit={d.handleCreateQuiz} onClose={() => d.closeModal('quiz')}
        />
      )}
      {d.modals.exam && (
        <ExamModal
          newExam={d.newExam} setNewExam={d.setNewExam}
          onSubmit={d.handleCreateExam} onClose={() => d.closeModal('exam')}
        />
      )}
      {d.modals.importQuiz && (
        <ImportQuizModal
          aiResult={d.aiResult} importTitle={d.importTitle} setImportTitle={d.setImportTitle}
          onSubmit={d.handleCreateQuizAndImport} onClose={() => d.closeModal('importQuiz')} importing={d.importing}
        />
      )}
      {d.modals.importExam && (
        <ImportExamModal
          aiResult={d.aiResult} importExamTitle={d.importExamTitle} setImportExamTitle={d.setImportExamTitle}
          onSubmit={d.handleCreateExamAndImport} onClose={() => d.closeModal('importExam')} importing={d.importing}
        />
      )}
      {d.modals.importFromQuiz && (
        <ImportFromQuizModal
          quizzes={d.quizzes} selectedQuizId={d.selectedQuizId} setSelectedQuizId={d.setSelectedQuizId}
          onImport={d.handleImportFromQuiz} onClose={() => d.closeModal('importFromQuiz')} importing={d.importing}
        />
      )}
      {d.modals.exportToExam && (
        <ExportToExamModal
          exams={d.exams} selectedExamIdForExport={d.selectedExamIdForExport}
          setSelectedExamIdForExport={d.setSelectedExamIdForExport}
          onExport={d.handleExportToExam} onClose={() => d.closeModal('exportToExam')} importing={d.importing}
        />
      )}

      {d.deleteTarget && (
        <DeleteConfirmModal
          title={d.deleteTarget.title}
          type={d.deleteTarget.type}
          deleting={d.deleting}
          onConfirm={d.handleConfirmDelete}
          onClose={() => d.setDeleteTarget(null)}
        />
      )}
    </div>
  )
}

const overlayStyle = {
  position: 'fixed', inset: 0,
  background: 'rgba(0,0,0,0.72)',
  backdropFilter: 'blur(6px)',
  WebkitBackdropFilter: 'blur(6px)',
  display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 999,
}
