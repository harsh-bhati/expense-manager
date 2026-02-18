import type { Expense, DashboardResponse } from './types';

const API_BASE = '/api/expenses';

export async function getExpenses(): Promise<Expense[]> {
  const res = await fetch(API_BASE);
  if (!res.ok) throw new Error('Failed to fetch expenses');
  return res.json();
}

export async function addExpense(expense: Omit<Expense, 'id'>): Promise<Expense> {
  const res = await fetch(API_BASE, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(expense),
  });
  if (!res.ok) throw new Error('Failed to add expense');
  return res.json();
}

export async function uploadCsv(file: File): Promise<Expense[]> {
  const formData = new FormData();
  formData.append('file', file);
  const res = await fetch(`${API_BASE}/upload`, {
    method: 'POST',
    body: formData,
  });
  if (!res.ok) throw new Error('Failed to upload CSV');
  return res.json();
}

export async function getDashboard(year: number, month: number): Promise<DashboardResponse> {
  const res = await fetch(`${API_BASE}/dashboard?year=${year}&month=${month}`);
  if (!res.ok) throw new Error('Failed to fetch dashboard');
  return res.json();
}
