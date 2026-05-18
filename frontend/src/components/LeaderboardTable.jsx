export default function LeaderboardTable({ entries = [], highlightStudentId = null }) {
  if (!entries.length) {
    return <p className="text-muted" style={{ fontSize: 14 }}>Aucun résultat pour le moment.</p>
  }

  return (
    <div className="leaderboard-table" style={{ overflowX: 'auto' }}>
      <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 14 }}>
        <thead>
          <tr style={{ borderBottom: '1px solid var(--border)', textAlign: 'left' }}>
            <th style={{ padding: '8px 12px' }}>#</th>
            <th style={{ padding: '8px 12px' }}>Étudiant</th>
            <th style={{ padding: '8px 12px' }}>Score</th>
            <th style={{ padding: '8px 12px' }}>%</th>
            <th style={{ padding: '8px 12px' }}>Durée</th>
            <th style={{ padding: '8px 12px' }}>Statut</th>
          </tr>
        </thead>
        <tbody>
          {entries.map((e) => {
            const highlighted = highlightStudentId && Number(e.studentId) === Number(highlightStudentId)
            return (
              <tr
                key={`${e.studentId}-${e.tentativeId || e.submissionId || e.rank}`}
                className="leaderboard-row"
                style={{
                  borderBottom: '1px solid var(--border)',
                  background: highlighted ? 'rgba(108,99,255,0.08)' : 'transparent',
                }}
              >
                <td style={{ padding: '10px 12px', fontWeight: 700 }}>{e.rank}</td>
                <td style={{ padding: '10px 12px' }}>{e.studentName || e.etudiantNom}</td>
                <td style={{ padding: '10px 12px' }}>
                  {e.score ?? 0}
                  {e.maxScore != null ? ` / ${e.maxScore}` : e.totalPoints != null ? ` / ${e.totalPoints}` : ''}
                </td>
                <td style={{ padding: '10px 12px' }}>
                  {(e.percentage ?? 0).toFixed?.(1) ?? e.percentage}%
                </td>
                <td style={{ padding: '10px 12px' }}>
                  {e.completionDurationSeconds != null
                    ? `${Math.floor(e.completionDurationSeconds / 60)}m ${e.completionDurationSeconds % 60}s`
                    : '—'}
                </td>
                <td style={{ padding: '10px 12px' }}>{e.status || e.statut || '—'}</td>
              </tr>
            )
          })}
        </tbody>
      </table>
    </div>
  )
}
