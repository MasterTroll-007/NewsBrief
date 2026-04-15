import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { api } from '../api/client'
import type { NewsSource } from '../types'

export default function Sources() {
  const queryClient = useQueryClient()
  const [showForm, setShowForm] = useState(false)
  const [form, setForm] = useState({ name: '', url: '', country: '', region: 'europe', language: 'en' })
  const [error, setError] = useState<string | null>(null)

  const { data: sources, isError: sourcesError } = useQuery({
    queryKey: ['sources'],
    queryFn: () => api.getSources(),
  })

  const toggleSource = useMutation({
    mutationFn: (source: NewsSource) =>
      api.updateSource(source.id, { ...source, enabled: !source.enabled }),
    onMutate: () => setError(null),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['sources'] }),
    onError: (e: Error) => setError(`Chyba přepnutí: ${e.message}`),
  })

  const deleteSource = useMutation({
    mutationFn: (id: number) => api.deleteSource(id),
    onMutate: () => setError(null),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['sources'] }),
    onError: (e: Error) => setError(`Chyba mazání: ${e.message}`),
  })

  const addSource = useMutation({
    mutationFn: () => api.createSource({ ...form, enabled: true }),
    onMutate: () => setError(null),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['sources'] })
      setForm({ name: '', url: '', country: '', region: 'europe', language: 'en' })
      setShowForm(false)
      setError(null)
    },
    onError: (e: Error) => setError(`Chyba přidání: ${e.message}`),
  })

  const handleDelete = (id: number, name: string) => {
    if (window.confirm(`Opravdu smazat zdroj "${name}"?`)) {
      deleteSource.mutate(id)
    }
  }

  return (
    <div>
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-xl font-semibold text-gray-900">Zpravodajské zdroje</h2>
        <button
          onClick={() => setShowForm(!showForm)}
          className="px-3 py-1.5 bg-blue-600 text-white text-sm rounded hover:bg-blue-700"
        >
          {showForm ? 'Zrušit' : 'Přidat zdroj'}
        </button>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 text-sm rounded p-3 mb-4">
          {error}
          <button onClick={() => setError(null)} className="ml-2 underline">Zavřít</button>
        </div>
      )}

      {sourcesError && (
        <p className="text-red-600 text-sm mb-4">Nepodařilo se načíst zdroje.</p>
      )}

      {showForm && (
        <div className="bg-white rounded-lg border border-gray-200 p-4 mb-4">
          <div className="grid grid-cols-2 gap-3">
            <input
              placeholder="Název (např. BBC World)"
              value={form.name}
              onChange={e => setForm({ ...form, name: e.target.value })}
              className="border border-gray-300 rounded px-3 py-2 text-sm"
            />
            <input
              placeholder="RSS URL"
              value={form.url}
              onChange={e => setForm({ ...form, url: e.target.value })}
              className="border border-gray-300 rounded px-3 py-2 text-sm"
            />
            <input
              placeholder="Země (CZ, GB, DE...)"
              value={form.country}
              onChange={e => setForm({ ...form, country: e.target.value })}
              className="border border-gray-300 rounded px-3 py-2 text-sm"
            />
            <select
              value={form.region}
              onChange={e => setForm({ ...form, region: e.target.value })}
              className="border border-gray-300 rounded px-3 py-2 text-sm"
            >
              <option value="czech">Czech</option>
              <option value="europe">Europe</option>
              <option value="world">World</option>
            </select>
            <select
              value={form.language}
              onChange={e => setForm({ ...form, language: e.target.value })}
              className="border border-gray-300 rounded px-3 py-2 text-sm"
            >
              <option value="cs">Čeština</option>
              <option value="en">English</option>
              <option value="de">Deutsch</option>
            </select>
            <button
              onClick={() => addSource.mutate()}
              disabled={!form.name || !form.url}
              className="bg-green-600 text-white text-sm rounded hover:bg-green-700 disabled:opacity-50"
            >
              Uložit
            </button>
          </div>
        </div>
      )}

      <div className="bg-white rounded-lg border border-gray-200 overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-gray-50 border-b border-gray-200">
            <tr>
              <th className="text-left px-4 py-3 font-medium text-gray-600">Název</th>
              <th className="text-left px-4 py-3 font-medium text-gray-600">Země</th>
              <th className="text-left px-4 py-3 font-medium text-gray-600">Region</th>
              <th className="text-left px-4 py-3 font-medium text-gray-600">Jazyk</th>
              <th className="text-center px-4 py-3 font-medium text-gray-600">Aktivní</th>
              <th className="text-right px-4 py-3 font-medium text-gray-600">Akce</th>
            </tr>
          </thead>
          <tbody>
            {sources?.map((source: NewsSource) => (
              <tr key={source.id} className="border-b border-gray-100 last:border-0">
                <td className="px-4 py-3">
                  <div className="font-medium text-gray-900">{source.name}</div>
                  <div className="text-xs text-gray-400 truncate max-w-xs">{source.url}</div>
                </td>
                <td className="px-4 py-3 text-gray-600">{source.country}</td>
                <td className="px-4 py-3 text-gray-600">{source.region}</td>
                <td className="px-4 py-3 text-gray-600">{source.language}</td>
                <td className="px-4 py-3 text-center">
                  <button
                    onClick={() => toggleSource.mutate(source)}
                    className={`w-10 h-5 rounded-full relative transition-colors ${source.enabled ? 'bg-green-500' : 'bg-gray-300'}`}
                  >
                    <span
                      className={`absolute top-0.5 w-4 h-4 bg-white rounded-full shadow transition-transform ${source.enabled ? 'left-5' : 'left-0.5'}`}
                    />
                  </button>
                </td>
                <td className="px-4 py-3 text-right">
                  <button
                    onClick={() => handleDelete(source.id, source.name)}
                    className="text-red-500 hover:text-red-700 text-sm"
                  >
                    Smazat
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
