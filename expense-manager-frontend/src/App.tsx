import { useState, useEffect } from 'react'
import { AddExpenseForm } from './components/AddExpenseForm'
import { CsvUpload } from './components/CsvUpload'
import { Dashboard } from './components/Dashboard'
import { ExpenseList } from './components/ExpenseList'
import { getExpenses } from './api'
import type { Expense } from './types'

function App() {
  const [expenses, setExpenses] = useState<Expense[]>([])
  const [loading, setLoading] = useState(true)
  const [activeTab, setActiveTab] = useState<'dashboard' | 'add' | 'upload' | 'list'>('dashboard')

  const loadExpenses = async () => {
    try {
      const data = await getExpenses()
      setExpenses(data)
    } catch (e) {
      console.error(e)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadExpenses()
  }, [])

  const onExpenseAdded = () => {
    loadExpenses()
  }

  return (
    <div className="container">
      <header style={{ marginBottom: '2rem', borderBottom: '1px solid var(--bg-card)', paddingBottom: '1rem' }}>
        <h1>Expense Manager</h1>
        <nav style={{ display: 'flex', gap: '1rem', marginTop: '0.5rem' }}>
          {(['dashboard', 'add', 'upload', 'list'] as const).map((tab) => (
            <button
              key={tab}
              onClick={() => setActiveTab(tab)}
              style={{
                background: activeTab === tab ? 'var(--accent)' : 'transparent',
                color: activeTab === tab ? 'white' : 'var(--text-muted)',
              }}
            >
              {tab.charAt(0).toUpperCase() + tab.slice(1)}
            </button>
          ))}
        </nav>
      </header>

      {loading ? (
        <p>Loading...</p>
      ) : (
        <>
          {activeTab === 'dashboard' && <Dashboard />}
          {activeTab === 'add' && <AddExpenseForm onSuccess={onExpenseAdded} />}
          {activeTab === 'upload' && <CsvUpload onSuccess={onExpenseAdded} />}
          {activeTab === 'list' && <ExpenseList expenses={expenses} />}
        </>
      )}
    </div>
  )
}

export default App
