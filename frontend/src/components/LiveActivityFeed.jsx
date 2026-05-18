export default function LiveActivityFeed({ activities = [], maxItems = 12 }) {
  const items = activities.slice(0, maxItems)

  if (!items.length) {
    return <p className="text-muted" style={{ fontSize: 13 }}>Aucune activité récente.</p>
  }

  return (
    <ul style={{ listStyle: 'none', padding: 0, margin: 0, display: 'flex', flexDirection: 'column', gap: 8 }}>
      {items.map((a) => (
        <li
          key={a.id}
          style={{
            padding: '10px 12px',
            borderRadius: 8,
            border: '1px solid var(--border)',
            fontSize: 13,
            background: 'var(--bg)',
          }}
        >
          <span style={{ opacity: 0.7, fontSize: 11, display: 'block', marginBottom: 4 }}>
            {a.time}
          </span>
          {a.message}
        </li>
      ))}
    </ul>
  )
}
