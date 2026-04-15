export interface NewsSource {
  id: number
  name: string
  url: string
  country: string
  region: string
  language: string
  enabled: boolean
  lastFetchedAt: string | null
}

export interface Article {
  id: number
  source: NewsSource | null
  title: string
  link: string
  description: string | null
  publishedAt: string | null
  fetchedAt: string
}

export interface Briefing {
  id: number
  title: string
  summaryCz: string
  summaryEn: string
  region: string | null
  createdAt: string
  articles: Article[]
}

export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
}
