import { useState, useEffect } from 'react'
import { getDashboard } from '../api'

const MONTHS = ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec']

export function Dashboard() {
  const now = new Date()
  const [year, setYear] = useState(now.getFullYear())
  const [month, setMonth] = useState(now.getMonth() + 1)
  const [data, setData] = useState<Awaited<ReturnType<typeof getDashboard>> | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getDashboard(year, month).then(setData).finally(() => setLoading(false))
  }, [year, month])

  if (loading || !data) return <p>Loading dashboard...</p>

  const categoryEntries = Object.entries(data.monthlyTotalsByCategory)
  const total = categoryEntries.reduce((s, [, v]) => s + v, 0)

  return (
    <div>
      <div style={{ display: 'flex', gap: '1rem', marginBottom: '1.5rem', flexWrap: 'wrap', alignItems: 'center' }}>
        <select value={month} onChange={(e) => setMonth(Number(e.target.value))}>
          {MONTHS.map((m, i) => (
            <option key={m} value={i + 1}>{m}</option>
          ))}
        </select>
        <select value={year} onChange={(e) => setYear(Number(e.target.value))}>
          {[now.getFullYear(), now.getFullYear() - 1, now.getFullYear() - 2].map((y) => (
            <option key={y} value={y}>{y}</option>
          ))}
        </select>
      </div>

      <div className="card">
        <h2>Monthly Totals by Category</h2>
        <p style={{ color: 'var(--text-muted)', marginBottom: '1rem' }}>
          {MONTHS[month - 1]} {year} • Total: ₹{total.toFixed(2)}
        </p>
        <ul style={{ listStyle: 'none' }}>
          {categoryEntries.length === 0 ? (
            <li style={{ color: 'var(--text-muted)' }}>No expenses this month</li>
          ) : (
            categoryEntries.map(([cat, amt]) => (
              <li key={cat} style={{ display: 'flex', justifyContent: 'space-between', padding: '0.5rem 0', borderBottom: '1px solid var(--bg-card)' }}>
                <span>{cat}</span>
                <span>₹{amt.toFixed(2)}</span>
              </li>
            ))
          )}
        </ul>
      </div>

      <div className="card">
        <h2>Top 5 Vendors by Spend</h2>
        <ul style={{ listStyle: 'none' }}>
          {data.topVendors.length === 0 ? (
            <li style={{ color: 'var(--text-muted)' }}>No vendor data</li>
          ) : (
            data.topVendors.map((v) => (
              <li key={v.vendorName} style={{ display: 'flex', justifyContent: 'space-between', padding: '0.5rem 0', borderBottom: '1px solid var(--bg-card)' }}>
                <span>{v.vendorName}</span>
                <span>₹{v.totalSpend.toFixed(2)}</span>
              </li>
            ))
          )}
        </ul>
      </div>

      <div className="card">
        <h2>Anomalies ({data.anomalies.length})</h2>
        <p style={{ color: 'var(--text-muted)', fontSize: '0.85rem', marginBottom: '1rem' }}>
          Expenses &gt; 3× the average for their category
        </p>
        {data.anomalies.length === 0 ? (
          <p style={{ color: 'var(--text-muted)' }}>No anomalies detected</p>
        ) : (
          <ul style={{ listStyle: 'none' }}>
            {data.anomalies.map((a) => (
              <li key={a.id} className="card anomaly-card" style={{ marginBottom: '0.5rem' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.5rem' }}>
                  <strong>{a.vendorName}</strong>
                  <span style={{ color: 'var(--danger)' }}>₹{a.amount?.toFixed(2)}</span>
                </div>
                <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
                  {a.date} • {a.category}
                  {a.description && ` • ${a.description}`}
                </div>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  )
}
