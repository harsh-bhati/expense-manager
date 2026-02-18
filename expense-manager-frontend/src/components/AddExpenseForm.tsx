import { useState } from 'react'
import { addExpense } from '../api'

interface Props {
  onSuccess: () => void
}

export function AddExpenseForm({ onSuccess }: Props) {
  const [date, setDate] = useState(new Date().toISOString().slice(0, 10))
  const [amount, setAmount] = useState('')
  const [vendorName, setVendorName] = useState('')
  const [description, setDescription] = useState('')
  const [error, setError] = useState('')

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setError('')
    const amt = parseFloat(amount)
    if (isNaN(amt) || amt <= 0) {
      setError('Enter a valid amount')
      return
    }
    if (!vendorName.trim()) {
      setError('Vendor name is required')
      return
    }
    try {
      await addExpense({
        date,
        amount: amt,
        vendorName: vendorName.trim(),
        description: description.trim(),
        category: '', // Backend auto-assigns from vendor
        anomaly: false,
      })
      setAmount('')
      setVendorName('')
      setDescription('')
      setDate(new Date().toISOString().slice(0, 10))
      onSuccess()
    } catch (err) {
      setError('Failed to add expense')
    }
  }

  return (
    <div className="card">
      <h2>Add Expense</h2>
      <p style={{ color: 'var(--text-muted)', fontSize: '0.85rem', marginBottom: '1rem' }}>
        Category is auto-assigned from vendor name (e.g., Swiggy → Food)
      </p>
      <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: 400 }}>
        <div>
          <label style={{ display: 'block', marginBottom: 0.25, fontSize: '0.85rem' }}>Date</label>
          <input type="date" value={date} onChange={(e) => setDate(e.target.value)} required />
        </div>
        <div>
          <label style={{ display: 'block', marginBottom: 0.25, fontSize: '0.85rem' }}>Amount</label>
          <input
            type="number"
            step="0.01"
            min="0"
            placeholder="0.00"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            required
          />
        </div>
        <div>
          <label style={{ display: 'block', marginBottom: 0.25, fontSize: '0.85rem' }}>Vendor Name</label>
          <input
            type="text"
            placeholder="e.g. Swiggy, Amazon"
            value={vendorName}
            onChange={(e) => setVendorName(e.target.value)}
            required
          />
        </div>
        <div>
          <label style={{ display: 'block', marginBottom: 0.25, fontSize: '0.85rem' }}>Description</label>
          <textarea
            placeholder="Optional"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            rows={2}
            style={{ width: '100%' }}
          />
        </div>
        {error && <p style={{ color: 'var(--danger)' }}>{error}</p>}
        <button type="submit" className="btn-primary">Add Expense</button>
      </form>
    </div>
  )
}
