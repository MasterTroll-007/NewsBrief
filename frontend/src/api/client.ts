import type { Briefing, NewsSource, Article, PageResponse } from '../types'

const API_BASE_PATH = '/api'

async function fetchJson<T>(url: string, init?: RequestInit): Promise<T> {
  const headers: Record<string, string> = {}
  if (init?.body) headers['Content-Type'] = 'application/json'

  const res = await fetch(`${API_BASE_PATH}${url}`, { ...init, headers })
  if (!res.ok) {
    let message = `HTTP ${res.status}: ${res.statusText}`
    try {
      const body = await res.json()
      if (body.message) message = body.message
    } catch {
      // response body is not JSON
    }
    throw new Error(message)
  }
  if (res.status === 204) return undefined as T
  return res.json()
}

export const api = {
  getBriefings: (page = 0) =>
    fetchJson<PageResponse<Briefing>>(`/briefings?page=${page}&size=10`),

  getLatestBriefing: () =>
    fetchJson<Briefing>('/briefings/latest'),

  getBriefing: (id: number) =>
    fetchJson<Briefing>(`/briefings/${id}`),

  generateBriefing: () =>
    fetchJson<{ message: string }>('/briefings/generate', { method: 'POST' }),

  getSources: () =>
    fetchJson<NewsSource[]>('/sources'),

  createSource: (source: Partial<NewsSource>) =>
    fetchJson<NewsSource>('/sources', {
      method: 'POST',
      body: JSON.stringify(source),
    }),

  updateSource: (id: number, source: Partial<NewsSource>) =>
    fetchJson<NewsSource>(`/sources/${id}`, {
      method: 'PUT',
      body: JSON.stringify(source),
    }),

  deleteSource: (id: number) =>
    fetchJson<void>(`/sources/${id}`, { method: 'DELETE' }),

  getArticles: () =>
    fetchJson<Article[]>('/articles'),
}
