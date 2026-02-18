import { useState, useRef } from 'react'
import { uploadCsv } from '../api'

interface Props {
  onSuccess: () => void
}

export function CsvUpload({ onSuccess }: Props) {
  const [file, setFile] = useState<File | null>(null)
  const [uploading, setUploading] = useState(false)
  const [result, setResult] = useState<{ count: number } | null>(null)
  const [error, setError] = useState('')
  const inputRef = useRef<HTMLInputElement>(null)

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const f = e.target.files?.[0]
    setFile(f || null)
    setResult(null)
    setError('')
  }

  const handleUpload = async () => {
    if (!file) {
      setError('Select a CSV file first')
      return
    }
    setUploading(true)
    setError('')
    setResult(null)
    try {
      const saved = await uploadCsv(file)
      setResult({ count: saved.length })
      setFile(null)
      if (inputRef.current) inputRef.current.value = ''
      onSuccess()
    } catch (err) {
      setError('Upload failed. Ensure CSV has columns: date, amount, vendor (or Vendor Name), description')
    } finally {
      setUploading(false)
    }
  }

  return (
    <div className="card">
      <h2>Upload CSV</h2>
      <p style={{ color: 'var(--text-muted)', fontSize: '0.85rem', marginBottom: '1rem' }}>
        CSV should have columns: date, amount, vendor (or vendorName), description
      </p>
      <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxWidth: 400 }}>
        <input
          ref={inputRef}
          type="file"
          accept=".csv"
          onChange={handleFileChange}
        />
        {file && <p style={{ fontSize: '0.9rem' }}>Selected: {file.name}</p>}
        {error && <p style={{ color: 'var(--danger)' }}>{error}</p>}
        {result && <p style={{ color: 'var(--success)' }}>Imported {result.count} expenses</p>}
        <button
          className="btn-primary"
          onClick={handleUpload}
          disabled={!file || uploading}
        >
          {uploading ? 'Uploading...' : 'Upload CSV'}
        </button>
      </div>
    </div>
  )
}
