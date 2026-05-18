export default function ResultsModal({ modal, loading, onClose }) {
  const items = modal?.items ?? []
  const isQuiz = modal?.type === 'quiz'

  const overlayStyle = {
    position: 'fixed',
    inset: 0,
    background: 'rgba(0,0,0,0.72)',
    backdropFilter: 'blur(6px)',
    WebkitBackdropFilter: 'blur(6px)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    zIndex: 999,
  }

  return (
    <div style={overlayStyle} onClick={onClose}>
      <div
        className="modal-box"
        style={{ width: 640, maxWidth: '95vw', maxHeight: '85vh', overflow: 'auto' }}
        onClick={(e) => e.stopPropagation()}
      >
        <h2 style={{ fontSize: 18, fontWeight: 700, marginBottom: 16 }}>
          Résultats — {modal?.title}
        </h2>
        {loading ? (
          <div className="loading-screen" style={{ height: 100 }}>
            <div className="spinner" />
          </div>
        ) : items.length === 0 ? (
          <p className="text-muted text-center" style={{ padding: '20px 0' }}>
            Aucune soumission pour le moment.
          </p>
        ) : (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Étudiant</th>
                  <th>Statut</th>
                  <th>Score</th>
                  <th>Début</th>
                  <th>Fin</th>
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
                    <tr key={row.id || row.submissionId}>
                      <td><strong>{name || '—'}</strong></td>
                      <td>
                        <span className={`badge ${
                          (row.status || row.statut) === 'FINISHED' || (row.status || row.statut) === 'COMPLETED'
                            ? 'badge-green'
                            : 'badge-yellow'
                        }`}>
                          {row.status || row.statut}
                        </span>
                      </td>
                      <td>
                        <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                          <span style={{ fontWeight: 600 }}>{scoreNum} / {maxScoreNum}</span>
                          <span style={{
                            fontSize: 11,
                            padding: '2px 6px',
                            borderRadius: 4,
                            fontWeight: 'bold',
                            backgroundColor: pctVal >= 75
                              ? 'rgba(16, 185, 129, 0.15)'
                              : pctVal >= 50
                                ? 'rgba(245, 158, 11, 0.15)'
                                : 'rgba(239, 68, 68, 0.15)',
                            color: pctVal >= 75 ? '#10b981' : pctVal >= 50 ? '#f59e0b' : '#ef4444'
                          }}>
                            {pctVal.toFixed(0)}%
                          </span>
                        </div>
                      </td>
                      <td style={{ fontSize: 12 }}>
                        {row.startedAt ? new Date(row.startedAt).toLocaleString('fr-FR') : '—'}
                      </td>
                      <td style={{ fontSize: 12 }}>
                        {(row.submittedAt || row.completedAt)
                          ? new Date(row.submittedAt || row.completedAt).toLocaleString('fr-FR')
                          : '—'}
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        )}
        <div style={{ marginTop: 20, display: 'flex', justifyContent: 'flex-end' }}>
          <button type="button" className="btn btn-ghost" onClick={onClose}>
            Fermer
          </button>
        </div>
      </div>
    </div>
  )
}
