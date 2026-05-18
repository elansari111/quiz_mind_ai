import { BarChart3, Eye, ClipboardList, Brain, Trash2 } from 'lucide-react'

export default function ProfQuizzesTab({
  loading,
  quizzes = [],
  onResults,
  onView,
  onExport,
  onAI,
  onDelete,
}) {
  return (
    <div className="card">
      {loading ? (
        <div className="loading-screen" style={{ height: '200px' }}>
          <div className="spinner" />
        </div>
      ) : quizzes.length === 0 ? (
        <p className="text-center text-muted" style={{ padding: 40 }}>
          Aucun quiz. Créez-en un !
        </p>
      ) : (
        <div className="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>Titre</th>
                <th>Durée</th>
                <th>Questions</th>
                <th>Statut</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {quizzes.map(q => (
                <tr key={q.id}>
                  <td>
                    <strong>{q.title}</strong>
                    <br />
                    <span className="text-muted" style={{ fontSize: 12 }}>
                      {q.description}
                    </span>
                  </td>
                  <td>{q.durationMinutes} min</td>
                  <td>{q.totalQuestions}</td>
                  <td>
                    <span className={`badge ${q.isActive ? 'badge-green' : 'badge-red'}`}>
                      {q.isActive ? 'Actif' : 'Inactif'}
                    </span>
                  </td>
                  <td>
                    <div className="flex gap-2">
                      <button
                        className="btn btn-ghost btn-sm"
                        title="Résultats étudiants"
                        onClick={() => onResults(q)}
                      >
                        <BarChart3 size={14} />
                      </button>
                      <button
                        className="btn btn-ghost btn-sm"
                        title="Voir les questions"
                        onClick={() => onView(q)}
                      >
                        <Eye size={14} />
                      </button>
                      <button
                        className="btn btn-ghost btn-sm"
                        title="Exporter vers un examen"
                        onClick={() => onExport(q)}
                      >
                        <ClipboardList size={14} />
                      </button>
                      <button
                        className="btn btn-ghost btn-sm"
                        title="Générer / Compléter via IA"
                        onClick={() => onAI(q)}
                      >
                        <Brain size={14} /> IA
                      </button>
                      <button
                        className="btn btn-danger btn-sm"
                        title="Supprimer"
                        onClick={() => onDelete(q)}
                      >
                        <Trash2 size={14} />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
