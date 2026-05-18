import { Brain, ClipboardList, Eye, Trash2, Save, Plus } from 'lucide-react'
import QuestionsPreview from '../QuestionsPreview'

export default function ProfAITab({
  aiConfig,
  setAiConfig,
  aiResult,
  aiLoading,
  pdfFile,
  setPdfFile,
  quizzes = [],
  exams = [],
  importQuizId,
  setImportQuizId,
  importExamId,
  setImportExamId,
  importing,
  onGenerate,
  onReview,
  onClear,
  onImportToQuiz,
  onNewQuiz,
  onImportToExam,
  onNewExam,
}) {
  return (
    <>
      {/* ── AI Action Header Bar ── */}
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          background: 'var(--bg-card)',
          border: '1px solid var(--border)',
          borderRadius: 'var(--radius)',
          padding: '12px 16px',
          marginBottom: 20,
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
          <div
            style={{
              width: 36,
              height: 36,
              borderRadius: 10,
              background: 'var(--primary-dim)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
            }}
          >
            <Brain size={18} color="var(--primary-light)" />
          </div>
          <div>
            <p style={{ fontSize: 14, fontWeight: 600 }}>Génération par Intelligence Artificielle</p>
            <p style={{ fontSize: 12, color: 'var(--text-muted)' }}>
              Générez des questions depuis un PDF ou un texte
            </p>
          </div>
        </div>
        <div style={{ display: 'flex', gap: 8 }}>
          <button type="button" className="btn btn-ghost btn-sm" onClick={onReview}>
            <Eye size={13} /> Revoir
          </button>
          {aiResult && (
            <button
              type="button"
              className="btn btn-ghost btn-sm"
              style={{ color: 'var(--danger)' }}
              onClick={onClear}
            >
              <Trash2 size={13} /> Effacer
            </button>
          )}
        </div>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 24 }}>
        {/* ── Column: Config ── */}
        <div className="card">
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 20 }}>
            <div
              style={{
                width: 32,
                height: 32,
                borderRadius: 8,
                background: 'var(--bg-hover)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
              }}
            >
              <Brain size={16} color="var(--primary-light)" />
            </div>
            <h2 style={{ fontSize: 16, fontWeight: 700 }}>Configuration</h2>
          </div>

          <form onSubmit={onGenerate}>
            <div className="form-group">
              <label className="form-label">Type de questions</label>
              <select
                className="form-select"
                value={aiConfig.type}
                onChange={e => setAiConfig({ ...aiConfig, type: e.target.value })}
              >
                <option value="QCM">QCM (Choix multiple)</option>
                <option value="TRUE_FALSE">Vrai / Faux</option>
                <option value="OPEN">Questions ouvertes</option>
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Nombre de questions</label>
              <input
                type="number"
                className="form-input"
                min={1}
                max={20}
                value={aiConfig.nbQuestions}
                onChange={e => setAiConfig({ ...aiConfig, nbQuestions: +e.target.value })}
              />
            </div>
            <div className="form-group">
              <label className="form-label">Niveau</label>
              <select
                className="form-select"
                value={aiConfig.difficulty}
                onChange={e => setAiConfig({ ...aiConfig, difficulty: e.target.value })}
              >
                <option value="easy">Facile</option>
                <option value="medium">Intermédiaire</option>
                <option value="hard">Difficile</option>
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">📄 Uploader un PDF</label>
              <input
                type="file"
                accept=".pdf"
                className="form-input"
                style={{ padding: 8 }}
                onChange={e => setPdfFile(e.target.files[0])}
              />
            </div>
            {!pdfFile && (
              <div className="form-group">
                <label className="form-label">Ou coller du texte</label>
                <textarea
                  className="form-textarea"
                  placeholder="Collez votre contenu ici..."
                  value={aiConfig.text}
                  onChange={e => setAiConfig({ ...aiConfig, text: e.target.value })}
                />
              </div>
            )}
            <button
              id="btn-generate-ai"
              type="submit"
              className="btn btn-primary btn-full"
              disabled={aiLoading || (!pdfFile && !aiConfig.text)}
            >
              {aiLoading ? (
                'Génération en cours...'
              ) : (
                <>
                  <Brain size={16} /> Générer avec l'IA
                </>
              )}
            </button>
          </form>
        </div>

        {/* ── Column: Results ── */}
        <div className="card">
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 20 }}>
            <div
              style={{
                width: 32,
                height: 32,
                borderRadius: 8,
                background: 'var(--secondary-dim)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
              }}
            >
              <ClipboardList size={16} color="var(--secondary)" />
            </div>
            <h2 style={{ fontSize: 16, fontWeight: 700 }}>Questions générées</h2>
          </div>

          {!aiResult && !aiLoading && (
            <p className="text-muted text-center" style={{ marginTop: 40 }}>
              Les questions générées apparaîtront ici...
            </p>
          )}

          {aiLoading && (
            <div className="text-center" style={{ marginTop: 40 }}>
              <div className="spinner" style={{ margin: 'auto' }} />
              <p className="text-muted" style={{ marginTop: 16 }}>
                L'IA génère vos questions...
              </p>
            </div>
          )}

          {aiResult && !aiResult.error && aiResult.questions?.length > 0 && (
            <>
              <QuestionsPreview questions={aiResult.questions} maxHeight={360} />

              <div style={{ borderTop: '1px solid var(--border)', paddingTop: 16 }}>
                <p style={{ fontSize: 13, fontWeight: 600, marginBottom: 12 }}>
                  Enregistrer dans un quiz
                </p>
                {quizzes.length > 0 && (
                  <div className="form-group">
                    <label className="form-label">Quiz existant</label>
                    <select
                      className="form-select"
                      value={importQuizId}
                      onChange={e => setImportQuizId(e.target.value)}
                    >
                      <option value="">— Choisir un quiz —</option>
                      {quizzes.map(q => (
                        <option key={q.id} value={q.id}>
                          {q.title} ({q.totalQuestions ?? 0} q.)
                        </option>
                      ))}
                    </select>
                  </div>
                )}
                <div className="flex gap-2" style={{ flexWrap: 'wrap', marginTop: 12 }}>
                  <button
                    type="button"
                    className="btn btn-primary btn-sm"
                    disabled={importing || !importQuizId}
                    onClick={onImportToQuiz}
                  >
                    <Save size={14} /> {importing ? 'Import...' : 'Ajouter au quiz'}
                  </button>
                  <button
                    type="button"
                    className="btn btn-secondary btn-sm"
                    disabled={importing}
                    onClick={onNewQuiz}
                  >
                    <Plus size={14} /> Nouveau quiz
                  </button>
                </div>
              </div>

              <div style={{ borderTop: '1px solid var(--border)', paddingTop: 16, marginTop: 20 }}>
                <p style={{ fontSize: 13, fontWeight: 600, marginBottom: 12 }}>
                  Enregistrer dans un examen
                </p>
                {exams.length > 0 && (
                  <div className="form-group">
                    <label className="form-label">Examen existant</label>
                    <select
                      className="form-select"
                      value={importExamId}
                      onChange={e => setImportExamId(e.target.value)}
                    >
                      <option value="">— Choisir un examen —</option>
                      {exams.map(ex => (
                        <option key={ex.id} value={ex.id}>
                          {ex.title} ({ex.totalQuestions ?? 0} q.)
                        </option>
                      ))}
                    </select>
                  </div>
                )}
                <div className="flex gap-2" style={{ flexWrap: 'wrap', marginTop: 12 }}>
                  <button
                    type="button"
                    className="btn btn-primary btn-sm"
                    disabled={importing || !importExamId}
                    onClick={onImportToExam}
                  >
                    <Save size={14} /> {importing ? 'Import...' : "Ajouter à l'examen"}
                  </button>
                  <button
                    type="button"
                    className="btn btn-secondary btn-sm"
                    disabled={importing}
                    onClick={onNewExam}
                  >
                    <Plus size={14} /> Nouvel examen
                  </button>
                </div>
              </div>
            </>
          )}

          {aiResult && (aiResult.error || !aiResult.questions?.length) && (
            <pre
              style={{
                fontSize: 12,
                color: aiResult?.error ? 'var(--danger)' : 'var(--text-muted)',
                whiteSpace: 'pre-wrap',
                wordBreak: 'break-word',
              }}
            >
              {JSON.stringify(aiResult, null, 2)}
            </pre>
          )}
        </div>
      </div>
    </>
  )
}
