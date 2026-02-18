import type { Expense } from '../types'

interface Props {
  expenses: Expense[]
}

export function ExpenseList({ expenses }: Props) {
  return (
    <div className="card">
      <h2>All Expenses</h2>
      <p style={{ color: 'var(--text-muted)', marginBottom: '1rem' }}>
        {expenses.length} expense(s)
      </p>
      {expenses.length === 0 ? (
        <p style={{ color: 'var(--text-muted)' }}>No expenses yet</p>
      ) : (
        <ul style={{ listStyle: 'none' }}>
          {[...expenses].reverse().map((e) => (
            <li
              key={e.id}
              className={e.anomaly ? 'card anomaly-card' : 'card'}
              style={{ marginBottom: '0.5rem', padding: '0.75rem' }}
            >
              <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.5rem' }}>
                <span>
                  <strong>{e.vendorName}</strong>
                  {e.anomaly && <span style={{ marginLeft: '0.5rem', color: 'var(--danger)', fontSize: '0.8rem' }}>⚠ Anomaly</span>}
                </span>
                <span>₹{e.amount?.toFixed(2)}</span>
              </div>
              <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
                {e.date} • {e.category}
                {e.description && ` • ${e.description}`}
              </div>
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}
