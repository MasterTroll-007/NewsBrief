import { BrowserRouter, Routes, Route, NavLink } from 'react-router-dom'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import Dashboard from './pages/Dashboard'
import Sources from './pages/Sources'

const queryClient = new QueryClient()

const navLinkClass = ({ isActive }: { isActive: boolean }) =>
  `px-3 py-1 rounded text-sm font-medium ${isActive ? 'bg-blue-100 text-blue-700' : 'text-gray-600 hover:text-gray-900'}`

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <div className="min-h-screen bg-gray-50">
          <nav className="bg-white border-b border-gray-200 px-6 py-3">
            <div className="max-w-6xl mx-auto flex items-center gap-8">
              <h1 className="text-xl font-bold text-gray-900">NewsBrief</h1>
              <div className="flex gap-4">
                <NavLink to="/" end className={navLinkClass}>Dashboard</NavLink>
                <NavLink to="/sources" className={navLinkClass}>Zdroje</NavLink>
              </div>
            </div>
          </nav>
          <main className="max-w-6xl mx-auto p-6">
            <Routes>
              <Route path="/" element={<Dashboard />} />
              <Route path="/sources" element={<Sources />} />
            </Routes>
          </main>
        </div>
      </BrowserRouter>
    </QueryClientProvider>
  )
}

export default App
