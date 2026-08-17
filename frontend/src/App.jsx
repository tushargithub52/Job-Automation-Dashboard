import { useState, useEffect, useCallback } from 'react'
import { fetchJobs, triggerScrape } from './api/jobs'
import { applyToAll, fetchStatus } from './api/applications'
import JobCard from './components/JobCard'

const POLL_INTERVAL_MS = 4000

const STATUS_OPTIONS = [
  { value: '', label: 'All Jobs' },
  { value: 'NOT_STARTED', label: 'Not Started' },
  { value: 'PROCESSING', label: 'Processing' },
  { value: 'FORM_FILLED', label: 'Form Filled' },
  { value: 'READY_FOR_SUBMISSION', label: 'Ready for Submission' },
  { value: 'SCREENSHOT_CAPTURED', label: 'Completed' },
  { value: 'FAILED', label: 'Failed' },
]

export default function App() {
  const [jobs, setJobs] = useState([])
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [loading, setLoading] = useState(true)
  const [scraping, setScraping] = useState(false)
  const [applyingAll, setApplyingAll] = useState(false)
  const [scrapeMsg, setScrapeMsg] = useState('')
  const [applyAllMsg, setApplyAllMsg] = useState('')

  // ----- Load all jobs from backend -----
  const loadJobs = useCallback(async (q = '') => {
    try {
      const data = await fetchJobs(q)
      setJobs(data)
    } catch (err) {
      console.error('Failed to load jobs:', err)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadJobs()
  }, [loadJobs])

  // ----- Poll status for in-progress jobs -----
  useEffect(() => {
    const inProgress = jobs.filter(j =>
      ['PROCESSING', 'FORM_FILLED', 'READY_FOR_SUBMISSION'].includes(j.status)
    )
    if (inProgress.length === 0) return

    const interval = setInterval(async () => {
      const updates = await Promise.allSettled(
        inProgress.map(j => fetchStatus(j.id))
      )
      updates.forEach(result => {
        if (result.status === 'fulfilled') {
          const s = result.value
          setJobs(prev =>
            prev.map(j =>
              j.id === s.jobId
                ? { ...j, status: s.status, screenshotPath: s.screenshotPath, failureReason: s.failureReason }
                : j
            )
          )
        }
      })
    }, POLL_INTERVAL_MS)

    return () => clearInterval(interval)
  }, [jobs])

  // ----- Client-side filtering -----
  // Search is server-side (hits /api/jobs?search=...)
  // Status filter is client-side on the already-loaded list
  const filteredJobs = jobs.filter(job => {
    if (!statusFilter) return true
    return job.status === statusFilter
  })

  // ----- Handlers -----
  const handleSearchChange = (e) => {
    const q = e.target.value
    setSearch(q)
    loadJobs(q)
  }

  const handleScrape = async () => {
    setScraping(true)
    setScrapeMsg('')
    try {
      const result = await triggerScrape()
      setScrapeMsg(result.message)
      await loadJobs(search)
    } catch {
      setScrapeMsg('Scrape failed — is the backend running?')
    } finally {
      setScraping(false)
    }
  }

  const handleApplyAll = async () => {
    setApplyingAll(true)
    setApplyAllMsg('')
    try {
      const result = await applyToAll()
      setApplyAllMsg(result.message)
      await loadJobs(search)
    } catch {
      setApplyAllMsg('Apply All failed.')
    } finally {
      setApplyingAll(false)
    }
  }

  const handleStatusChange = (updatedJob) => {
    setJobs(prev => prev.map(j => j.id === updatedJob.id ? updatedJob : j))
  }

  // ----- Stats (always from full list, not filtered) -----
  const stats = {
    total: jobs.length,
    completed: jobs.filter(j => j.status === 'SCREENSHOT_CAPTURED').length,
    processing: jobs.filter(j => ['PROCESSING', 'FORM_FILLED', 'READY_FOR_SUBMISSION'].includes(j.status)).length,
    failed: jobs.filter(j => j.status === 'FAILED').length,
    pending: jobs.filter(j => j.status === 'NOT_STARTED').length,
  }

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Sticky header */}
      <header className="bg-white border-b border-gray-200 sticky top-0 z-10">
        <div className="max-w-7xl mx-auto px-6 py-4 flex items-center justify-between gap-4 flex-wrap">
          <div>
            <h1 className="text-xl font-bold text-gray-900">Job Application Dashboard</h1>
            <p className="text-xs text-gray-500 mt-0.5">Automated via Greenhouse · Canonical</p>
          </div>
          <div className="flex gap-2 flex-wrap">
            <button
              onClick={handleScrape}
              disabled={scraping}
              className="text-sm px-4 py-2 border border-gray-300 rounded-lg text-gray-700 hover:bg-gray-50 disabled:opacity-50 transition"
            >
              {scraping ? 'Scraping...' : '↻ Scrape Jobs'}
            </button>
            <button
              onClick={handleApplyAll}
              disabled={applyingAll || stats.pending === 0}
              className="text-sm px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-50 transition"
            >
              {applyingAll ? 'Applying...' : `Apply to All (${stats.pending} pending)`}
            </button>
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-6 py-6">

        {/* Notifications */}
        {scrapeMsg && (
          <div className="mb-4 p-3 bg-blue-50 border border-blue-200 rounded-lg text-sm text-blue-700 flex justify-between items-center">
            <span>{scrapeMsg}</span>
            <button onClick={() => setScrapeMsg('')} className="text-blue-400 hover:text-blue-600 ml-4">✕</button>
          </div>
        )}
        {applyAllMsg && (
          <div className="mb-4 p-3 bg-green-50 border border-green-200 rounded-lg text-sm text-green-700 flex justify-between items-center">
            <span>{applyAllMsg}</span>
            <button onClick={() => setApplyAllMsg('')} className="text-green-400 hover:text-green-600 ml-4">✕</button>
          </div>
        )}

        {/* Stats bar */}
        {jobs.length > 0 && (
          <div className="grid grid-cols-2 sm:grid-cols-5 gap-3 mb-6">
            {[
              { label: 'Total', value: stats.total, color: 'text-gray-700', filter: '' },
              { label: 'Completed', value: stats.completed, color: 'text-green-600', filter: 'SCREENSHOT_CAPTURED' },
              { label: 'Processing', value: stats.processing, color: 'text-blue-600', filter: 'PROCESSING' },
              { label: 'Failed', value: stats.failed, color: 'text-red-600', filter: 'FAILED' },
              { label: 'Pending', value: stats.pending, color: 'text-gray-500', filter: 'NOT_STARTED' },
            ].map(stat => (
              <button
                key={stat.label}
                onClick={() => setStatusFilter(statusFilter === stat.filter ? '' : stat.filter)}
                className={`bg-white rounded-lg border p-3 text-center transition hover:shadow-sm
                  ${statusFilter === stat.filter ? 'border-blue-400 ring-1 ring-blue-300' : 'border-gray-200'}`}
              >
                <div className={`text-2xl font-bold ${stat.color}`}>{stat.value}</div>
                <div className="text-xs text-gray-500 mt-0.5">{stat.label}</div>
              </button>
            ))}
          </div>
        )}

        {/* Search + filter bar */}
        <div className="flex flex-col sm:flex-row gap-3 mb-6">
          <input
            type="text"
            value={search}
            onChange={handleSearchChange}
            placeholder="Search by job title..."
            className="flex-1 border border-gray-300 rounded-lg px-4 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
          />
          <select
            value={statusFilter}
            onChange={e => setStatusFilter(e.target.value)}
            className="border border-gray-300 rounded-lg px-3 py-2 text-sm text-gray-700 focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white"
          >
            {STATUS_OPTIONS.map(opt => (
              <option key={opt.value} value={opt.value}>{opt.label}</option>
            ))}
          </select>
          {statusFilter && (
            <button
              onClick={() => setStatusFilter('')}
              className="text-sm text-gray-500 hover:text-gray-700 px-2"
            >
              Clear filter
            </button>
          )}
        </div>

        {/* Results count */}
        {!loading && jobs.length > 0 && (
          <p className="text-xs text-gray-400 mb-4">
            Showing {filteredJobs.length} of {jobs.length} jobs
            {statusFilter && ` · filtered by "${STATUS_OPTIONS.find(o => o.value === statusFilter)?.label}"`}
          </p>
        )}

        {/* Job grid */}
        {loading ? (
          <div className="text-center py-20 text-gray-400 text-sm">Loading jobs...</div>
        ) : filteredJobs.length === 0 && jobs.length === 0 ? (
          <div className="text-center py-20">
            <p className="text-gray-500 mb-1 text-sm">No jobs found in the database.</p>
            <p className="text-gray-400 text-xs mb-5">Click "Scrape Jobs" to fetch jobs from Greenhouse.</p>
            <button
              onClick={handleScrape}
              disabled={scraping}
              className="text-sm px-5 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-50 transition"
            >
              {scraping ? 'Scraping...' : 'Scrape Jobs Now'}
            </button>
          </div>
        ) : filteredJobs.length === 0 ? (
          <div className="text-center py-20 text-gray-400 text-sm">
            No jobs match the current filter.
            <button onClick={() => setStatusFilter('')} className="ml-2 text-blue-500 hover:underline">
              Clear filter
            </button>
          </div>
        ) : (
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
            {filteredJobs.map(job => (
              <JobCard
                key={job.id}
                job={job}
                onStatusChange={handleStatusChange}
              />
            ))}
          </div>
        )}
      </main>
    </div>
  )
}
