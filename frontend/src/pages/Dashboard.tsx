import { useState, useEffect, useRef } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import Markdown from 'react-markdown'
import { api } from '../api/client'
import type { Briefing } from '../types'

export default function Dashboard() {
  const queryClient = useQueryClient()
  const [lang, setLang] = useState<'cs' | 'en'>('cs')
  const [selectedId, setSelectedId] = useState<number | null>(null)
  const [generating, setGenerating] = useState(false)
  const [generatingError, setGeneratingError] = useState<string | null>(null)
  const pollingRef = useRef<ReturnType<typeof setInterval> | null>(null)
  const pollStartRef = useRef<number>(0)

  const { data: briefings, isError: briefingsError } = useQuery({
    queryKey: ['briefings'],
    queryFn: () => api.getBriefings(),
  })

  const { data: latest, isError: latestError } = useQuery({
    queryKey: ['briefing-latest'],
    queryFn: () => api.getLatestBriefing(),
    retry: false,
  })

  const { data: selected } = useQuery({
    queryKey: ['briefing', selectedId],
    queryFn: () => api.getBriefing(selectedId!),
    enabled: selectedId !== null,
  })

  // Poll for new briefing after generation starts
  useEffect(() => {
    if (generating) {
      const latestId = latest?.id
      pollStartRef.current = Date.now()
      pollingRef.current = setInterval(async () => {
        const elapsed = Date.now() - pollStartRef.current
        if (elapsed > 10 * 60 * 1000) {
          setGenerating(false)
          setGeneratingError('Generování trvá příliš dlouho. Zkontrolujte logy serveru.')
          return
        }
        try {
          const fresh = await api.getLatestBriefing()
          if (fresh.id !== latestId) {
            setGenerating(false)
            setGeneratingError(null)
            queryClient.invalidateQueries({ queryKey: ['briefings'] })
            queryClient.invalidateQueries({ queryKey: ['briefing-latest'] })
            setSelectedId(null)
          }
        } catch {
          // still waiting
        }
      }, 10_000)
    }
    return () => {
      if (pollingRef.current) clearInterval(pollingRef.current)
    }
  }, [generating, latest?.id, queryClient])

  const generate = useMutation({
    mutationFn: () => api.generateBriefing(),
    onSuccess: () => setGenerating(true),
  })

  const briefing = selectedId ? selected : latest
  const summary = briefing ? (lang === 'cs' ? briefing.summaryCz : briefing.summaryEn) : null

  return (
    <div className="flex gap-6">
      {/* Sidebar */}
      <aside className="w-64 shrink-0">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-lg font-semibold text-gray-900">Historie</h2>
          <button
            onClick={() => generate.mutate()}
            disabled={generate.isPending || generating}
            className="px-3 py-1.5 bg-blue-600 text-white text-sm rounded hover:bg-blue-700 disabled:opacity-50"
          >
            {generating ? 'Generuji...' : 'Nový briefing'}
          </button>
        </div>
        {generate.isError && (
          <p className="text-red-600 text-sm mb-2">
            {(generate.error as Error).message}
          </p>
        )}
        {generatingError && (
          <p className="text-red-600 text-sm mb-2">{generatingError}</p>
        )}
        {briefingsError && (
          <p className="text-red-600 text-sm mb-2">Nepodařilo se načíst briefingy.</p>
        )}
        <ul className="space-y-1">
          {briefings?.content.map((b: Briefing) => (
            <li key={b.id}>
              <button
                onClick={() => setSelectedId(b.id)}
                className={`w-full text-left px-3 py-2 rounded text-sm ${
                  (selectedId === b.id || (!selectedId && b.id === latest?.id))
                    ? 'bg-blue-50 text-blue-700 font-medium'
                    : 'text-gray-600 hover:bg-gray-100'
                }`}
              >
                {b.title}
              </button>
            </li>
          ))}
        </ul>
      </aside>

      {/* Main content */}
      <div className="flex-1 min-w-0">
        {generating && (
          <div className="bg-blue-50 border border-blue-200 text-blue-700 text-sm rounded p-3 mb-4">
            Briefing se generuje na pozadí. Trvá to obvykle 1-3 minuty...
          </div>
        )}
        {briefing ? (
          <>
            <div className="flex items-center justify-between mb-4">
              <h2 className="text-xl font-semibold text-gray-900">{briefing.title}</h2>
              <div className="flex gap-1 bg-gray-100 rounded p-0.5">
                <button
                  onClick={() => setLang('cs')}
                  className={`px-3 py-1 text-sm rounded ${lang === 'cs' ? 'bg-white shadow font-medium' : 'text-gray-600'}`}
                >
                  CZ
                </button>
                <button
                  onClick={() => setLang('en')}
                  className={`px-3 py-1 text-sm rounded ${lang === 'en' ? 'bg-white shadow font-medium' : 'text-gray-600'}`}
                >
                  EN
                </button>
              </div>
            </div>
            <div className="bg-white rounded-lg border border-gray-200 p-6 prose prose-sm max-w-none">
              {summary ? <Markdown>{summary}</Markdown> : <p className="text-gray-400">Briefing je prázdný.</p>}
            </div>
          </>
        ) : latestError ? (
          <div className="text-center text-gray-500 py-20">
            <p className="text-lg">Zatím žádný briefing</p>
            <p className="text-sm mt-2">Klikni na "Nový briefing" pro vygenerování prvního přehledu.</p>
          </div>
        ) : (
          <div className="text-center text-gray-400 py-20">Načítám...</div>
        )}
      </div>
    </div>
  )
}
