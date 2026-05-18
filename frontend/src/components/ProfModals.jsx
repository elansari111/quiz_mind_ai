import { BookOpen, ClipboardList, Brain, Trash2 } from 'lucide-react'

/** Reusable icon-badge pill for modal headers */
function ModalIconHeader({ Icon, color, title, subtitle }) {
  return (
    <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 24 }}>
      <div style={{
        width: 40, height: 40, borderRadius: 10, background: color,
        display: 'flex', alignItems: 'center', justifyContent: 'center', flexShrink: 0,
      }}>
        <Icon size={18} />
      </div>
      <div>
        <h2 style={{ fontSize: 17, fontWeight: 700, lineHeight: 1.2 }}>{title}</h2>
        {subtitle && <p style={{ fontSize: 12, color: 'var(--text-muted)', marginTop: 2 }}>{subtitle}</p>}
      </div>
    </div>
  )
}

const overlay = {
  position: 'fixed', inset: 0,
  background: 'rgba(0,0,0,0.72)',
  backdropFilter: 'blur(6px)',
  WebkitBackdropFilter: 'blur(6px)',
  display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 999,
}

// ── Quiz Creation Modal ────────────────────────────────
export function QuizModal({ newQuiz, setNewQuiz, onSubmit, onClose }) {
  return (
    <div style={overlay} onClick={onClose}>
      <div className="modal-box" onClick={e => e.stopPropagation()}>
        <ModalIconHeader
          Icon={BookOpen} color="var(--primary-dim)"
          title="Nouveau Quiz" subtitle="Créer un quiz classique"
        />
        <form onSubmit={onSubmit}>
          <div className="form-group">
            <label className="form-label">Titre</label>
            <input type="text" className="form-input" required
              placeholder="Ex. Introduction à la POO"
              value={newQuiz.title}
              onChange={e => setNewQuiz(p => ({ ...p, title: e.target.value }))} />
          </div>
          <div className="form-group">
            <label className="form-label">Description</label>
            <textarea className="form-textarea" placeholder="Description optionnelle..."
              value={newQuiz.description}
              onChange={e => setNewQuiz(p => ({ ...p, description: e.target.value }))} />
          </div>
          <div className="form-group">
            <label className="form-label">Durée (minutes)</label>
            <input type="number" className="form-input" min={5}
              value={newQuiz.durationMinutes}
              onChange={e => setNewQuiz(p => ({ ...p, durationMinutes: +e.target.value }))} />
          </div>
          <div className="flex gap-2" style={{ marginTop: 20 }}>
            <button type="submit" className="btn btn-primary">Créer le quiz</button>
            <button type="button" className="btn btn-ghost" onClick={onClose}>Annuler</button>
          </div>
        </form>
      </div>
    </div>
  )
}

// ── Exam Creation Modal ────────────────────────────────
export function ExamModal({ newExam, setNewExam, onSubmit, onClose }) {
  return (
    <div style={overlay} onClick={onClose}>
      <div className="modal-box" style={{ maxWidth: 520 }} onClick={e => e.stopPropagation()}>
        <ModalIconHeader
          Icon={ClipboardList} color="var(--secondary-dim)"
          title="Nouvel Examen" subtitle="Créer un examen surveillé"
        />
        <form onSubmit={onSubmit}>
          <div className="form-group">
            <label className="form-label">Titre</label>
            <input type="text" className="form-input" required placeholder="Ex. Examen Final S2"
              value={newExam.title}
              onChange={e => setNewExam(p => ({ ...p, title: e.target.value }))} />
          </div>
          <div className="form-group">
            <label className="form-label">Description</label>
            <textarea className="form-textarea" placeholder="Description optionnelle..."
              value={newExam.description}
              onChange={e => setNewExam(p => ({ ...p, description: e.target.value }))} />
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
            <div className="form-group">
              <label className="form-label">Date début</label>
              <input type="datetime-local" className="form-input" required
                value={newExam.dateDebut}
                onChange={e => setNewExam(p => ({ ...p, dateDebut: e.target.value }))} />
            </div>
            <div className="form-group">
              <label className="form-label">Date fin</label>
              <input type="datetime-local" className="form-input" required
                value={newExam.dateFin}
                onChange={e => setNewExam(p => ({ ...p, dateFin: e.target.value }))} />
            </div>
          </div>
          <div className="form-group">
            <label className="form-label">Durée (minutes)</label>
            <input type="number" className="form-input" min={10}
              value={newExam.durationMinutes}
              onChange={e => setNewExam(p => ({ ...p, durationMinutes: +e.target.value }))} />
          </div>
          <div className="flex gap-2" style={{ marginTop: 20 }}>
            <button type="submit" className="btn btn-primary">Créer l'examen</button>
            <button type="button" className="btn btn-ghost" onClick={onClose}>Annuler</button>
          </div>
        </form>
      </div>
    </div>
  )
}

// ── Import AI → new Quiz Modal ─────────────────────────
export function ImportQuizModal({ aiResult, importTitle, setImportTitle, onSubmit, onClose, importing }) {
  return (
    <div style={overlay} onClick={onClose}>
      <div className="modal-box" onClick={e => e.stopPropagation()}>
        <ModalIconHeader
          Icon={Brain} color="var(--primary-dim)"
          title="Créer un quiz avec ces questions"
          subtitle={`${aiResult?.questions?.length ?? 0} question(s) à importer`}
        />
        <form onSubmit={onSubmit}>
          <div className="form-group">
            <label className="form-label">Titre du quiz</label>
            <input type="text" className="form-input" required placeholder="Ex. POO Java — Chapitre 1"
              value={importTitle} onChange={e => setImportTitle(e.target.value)} />
          </div>
          <div className="flex gap-2" style={{ marginTop: 20 }}>
            <button type="submit" className="btn btn-primary" disabled={importing}>
              {importing ? 'Création...' : 'Créer et importer'}
            </button>
            <button type="button" className="btn btn-ghost" onClick={onClose}>Annuler</button>
          </div>
        </form>
      </div>
    </div>
  )
}

// ── Import AI → new Exam Modal ─────────────────────────
export function ImportExamModal({ aiResult, importExamTitle, setImportExamTitle, onSubmit, onClose, importing }) {
  return (
    <div style={overlay} onClick={onClose}>
      <div className="modal-box" onClick={e => e.stopPropagation()}>
        <ModalIconHeader
          Icon={ClipboardList} color="var(--secondary-dim)"
          title="Créer un examen avec ces questions"
          subtitle={`${aiResult?.questions?.length ?? 0} question(s) à importer`}
        />
        <form onSubmit={onSubmit}>
          <div className="form-group">
            <label className="form-label">Titre de l'examen</label>
            <input type="text" className="form-input" required placeholder="Ex. Examen Final POO"
              value={importExamTitle} onChange={e => setImportExamTitle(e.target.value)} />
          </div>
          <div className="flex gap-2" style={{ marginTop: 20 }}>
            <button type="submit" className="btn btn-primary" disabled={importing}>
              {importing ? 'Création...' : 'Créer et importer'}
            </button>
            <button type="button" className="btn btn-ghost" onClick={onClose}>Annuler</button>
          </div>
        </form>
      </div>
    </div>
  )
}

// ── Import Quiz → Exam Modal ───────────────────────────
export function ImportFromQuizModal({ quizzes, selectedQuizId, setSelectedQuizId, onImport, onClose, importing }) {
  return (
    <div style={overlay} onClick={onClose}>
      <div className="modal-box" style={{ maxWidth: 440 }} onClick={e => e.stopPropagation()}>
        <ModalIconHeader
          Icon={BookOpen} color="var(--primary-dim)"
          title="Importer depuis un quiz" subtitle="Copier les questions d'un quiz vers cet examen"
        />
        <div className="form-group">
          <label className="form-label">Quiz source</label>
          <select className="form-select" value={selectedQuizId} onChange={e => setSelectedQuizId(e.target.value)}>
            <option value="">— Sélectionner un quiz —</option>
            {quizzes.map(q => (
              <option key={q.id} value={q.id}>{q.title} ({q.totalQuestions} questions)</option>
            ))}
          </select>
        </div>
        <div className="flex gap-2" style={{ marginTop: 20 }}>
          <button className="btn btn-primary" onClick={onImport} disabled={importing || !selectedQuizId}>
            {importing ? 'Importation...' : 'Importer'}
          </button>
          <button className="btn btn-ghost" onClick={onClose}>Annuler</button>
        </div>
      </div>
    </div>
  )
}

// ── Export Quiz → Exam Modal ───────────────────────────
export function ExportToExamModal({ exams, selectedExamIdForExport, setSelectedExamIdForExport, onExport, onClose, importing }) {
  const draftExams = exams.filter(ex => ex.statut === 'DRAFT' || ex.statut === 'SCHEDULED')
  return (
    <div style={overlay} onClick={onClose}>
      <div className="modal-box" style={{ maxWidth: 440 }} onClick={e => e.stopPropagation()}>
        <ModalIconHeader
          Icon={ClipboardList} color="var(--secondary-dim)"
          title="Exporter vers un examen" subtitle="Copier ce quiz vers un examen brouillon"
        />
        <div className="form-group">
          <label className="form-label">Examen cible</label>
          <select className="form-select" value={selectedExamIdForExport} onChange={e => setSelectedExamIdForExport(e.target.value)}>
            <option value="">— Sélectionner un examen —</option>
            {draftExams.map(ex => (
              <option key={ex.id} value={ex.id}>{ex.title} ({ex.totalQuestions} questions)</option>
            ))}
          </select>
        </div>
        <div className="flex gap-2" style={{ marginTop: 20 }}>
          <button className="btn btn-primary" onClick={onExport} disabled={importing || !selectedExamIdForExport}>
            {importing ? 'Exportation...' : 'Exporter'}
          </button>
          <button className="btn btn-ghost" onClick={onClose}>Annuler</button>
        </div>
      </div>
    </div>
  )
}

// ── Delete Confirmation Modal ─────────────────────────
export function DeleteConfirmModal({ title, type, onConfirm, onClose, deleting }) {
  const isExam = type === 'exam'
  return (
    <div style={overlay} onClick={onClose}>
      <div className="modal-box" style={{ maxWidth: 440 }} onClick={e => e.stopPropagation()}>
        <ModalIconHeader
          Icon={Trash2} color="rgba(255, 77, 109, 0.15)"
          title={isExam ? "Supprimer l'examen" : "Supprimer le quiz"}
          subtitle="Cette action est définitive."
        />
        <div style={{ marginBottom: 20, fontSize: 14, color: 'var(--text-muted)', lineHeight: '1.6' }}>
          Êtes-vous sûr de vouloir supprimer {isExam ? "l'examen" : "le quiz"} <strong style={{ color: 'var(--text)' }}>{title}</strong> ?
          Toutes les questions et données associées seront supprimées définitivement.
        </div>
        <div className="flex gap-2" style={{ marginTop: 20 }}>
          <button className="btn btn-danger" onClick={onConfirm} disabled={deleting}>
            {deleting ? 'Suppression en cours...' : 'Confirmer la suppression'}
          </button>
          <button className="btn btn-ghost" onClick={onClose} disabled={deleting}>
            Annuler
          </button>
        </div>
      </div>
    </div>
  )
}
