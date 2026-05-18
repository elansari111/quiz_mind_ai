import { BarChart3, Eye, BookOpen, Brain, Trash2, Users, Play, Square } from 'lucide-react'

export default function ProfExamsTab({
  loading,
  exams = [],
  onResults,
  onView,
  onImport,
  onAI,
  onDelete,
  onOpenLobby,
  onStart,
  onFollow,
  onFinish,
}) {
  const statusBadge = (s) => {
    const map = {
      DRAFT: 'badge-yellow',
      SCHEDULED: 'badge-purple',
      LOBBY: 'badge-blue',
      ACTIVE: 'badge-green',
      FINISHED: 'badge-red',
      CANCELLED: 'badge-red',
    }
    const labelMap = {
      DRAFT: 'Brouillon',
      SCHEDULED: 'Programmé',
      LOBBY: 'Salle d\'attente',
      ACTIVE: 'En cours',
      FINISHED: 'Terminé',
      CANCELLED: 'Annulé',
    }
    return <span className={`badge ${map[s] || 'badge-yellow'}`}>{labelMap[s] || s}</span>
  }

  return (
    <div className="card">
      {loading ? (
        <div className="loading-screen" style={{ height: '200px' }}>
          <div className="spinner" />
        </div>
      ) : exams.length === 0 ? (
        <p className="text-center text-muted" style={{ padding: 40 }}>
          Aucun examen. Créez-en un !
        </p>
      ) : (
        <div className="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>Titre</th>
                <th>Début</th>
                <th>Fin</th>
                <th>Durée</th>
                <th>Questions</th>
                <th>Statut</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {exams.map(ex => (
                <tr key={ex.id}>
                  <td>
                    <strong>{ex.title}</strong>
                  </td>
                  <td style={{ fontSize: 12 }}>
                    {new Date(ex.dateDebut).toLocaleString('fr-FR')}
                  </td>
                  <td style={{ fontSize: 12 }}>
                    {new Date(ex.dateFin).toLocaleString('fr-FR')}
                  </td>
                  <td>{ex.durationMinutes} min</td>
                  <td>{ex.totalQuestions ?? 0}</td>
                  <td>{statusBadge(ex.statut)}</td>
                  <td>
                    <div className="flex gap-2">
                      <button
                        className="btn btn-ghost btn-sm"
                        title="Résultats étudiants"
                        onClick={() => onResults(ex)}
                      >
                        <BarChart3 size={14} />
                      </button>
                      <button
                        className="btn btn-ghost btn-sm"
                        title="Voir les questions"
                        onClick={() => onView(ex)}
                      >
                        <Eye size={14} />
                      </button>
                      <button
                        className="btn btn-ghost btn-sm"
                        title="Importer d'un quiz"
                        onClick={() => onImport(ex)}
                      >
                        <BookOpen size={14} />
                      </button>
                      <button
                        className="btn btn-ghost btn-sm"
                        title="Générer / Compléter via IA"
                        onClick={() => onAI(ex)}
                      >
                        <Brain size={14} /> IA
                      </button>
                      <button
                        className="btn btn-ghost btn-sm"
                        title="Supprimer l'examen"
                        style={{ color: 'var(--danger)' }}
                        onClick={() => onDelete(ex)}
                      >
                        <Trash2 size={14} />
                      </button>

                      {ex.statut === 'DRAFT' || ex.statut === 'SCHEDULED' ? (
                        <button
                          className="btn btn-secondary btn-sm"
                          onClick={() => onOpenLobby(ex)}
                        >
                          <Users size={14} /> Ouvrir le lobby
                        </button>
                      ) : ex.statut === 'LOBBY' ? (
                        <>
                          <button
                            className="btn btn-primary btn-sm"
                            onClick={() => onStart(ex)}
                          >
                            <Play size={14} /> Lancer 🚀
                          </button>
                          <button
                            className="btn btn-secondary btn-sm"
                            onClick={() => onFollow(ex)}
                          >
                            <Users size={14} /> Suivre
                          </button>
                        </>
                      ) : ex.statut === 'ACTIVE' ? (
                        <>
                          <button
                            className="btn btn-secondary btn-sm"
                            onClick={() => onFollow(ex)}
                          >
                            <Users size={14} /> Suivre
                          </button>
                          <button
                            className="btn btn-danger btn-sm"
                            onClick={() => onFinish(ex)}
                          >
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
        </div>
      )}
    </div>
  )
}
