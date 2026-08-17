import { useState } from 'react'
import { applyToJob, screenshotUrl } from '../api/applications'
import StatusBadge from './StatusBadge'
import JobDetailModal from './JobDetailModal'

export default function JobCard({ job, onStatusChange }) {
  const [applying, setApplying] = useState(false)
  const [showDetail, setShowDetail] = useState(false)

  const handleApply = async (e) => {
    if (e) e.stopPropagation()
    setApplying(true)
    try {
      const updated = await applyToJob(job.id)
      onStatusChange(updated)
    } catch (err) {
      console.error('Apply failed:', err)
    } finally {
      setApplying(false)
    }
  }

  const isProcessing = ['PROCESSING', 'FORM_FILLED', 'READY_FOR_SUBMISSION'].includes(job.status)
  const hasScreenshot = !!job.screenshotPath  // show screenshot regardless of status
  const isFailed = job.status === 'FAILED'
  const isCompleted = job.status === 'SCREENSHOT_CAPTURED'

  return (
    <>
      {/* Card — clicking anywhere opens the detail modal */}
      <div
        onClick={() => setShowDetail(true)}
        className="bg-white rounded-xl border border-gray-200 shadow-sm hover:shadow-md hover:border-blue-200 transition-all cursor-pointer flex flex-col"
      >
        <div className="p-5 flex-1">
          {/* Title + badge */}
          <div className="flex items-start justify-between gap-2 mb-3">
            <h3 className="font-semibold text-gray-900 text-sm leading-snug line-clamp-2 flex-1">
              {job.jobTitle}
            </h3>
            <StatusBadge status={job.status} />
          </div>

          {/* Company + location */}
          <div className="flex flex-wrap gap-x-2 gap-y-0.5 text-xs text-gray-500 mb-3">
            <span className="font-medium text-gray-700">{job.company}</span>
            {job.location && <span>· {job.location}</span>}
          </div>

          {/* Short description */}
          {job.jobDescription && (
            <p className="text-xs text-gray-500 line-clamp-2 mb-3 leading-relaxed">
              {job.jobDescription}
            </p>
          )}

          {/* Failure reason (truncated) */}
          {isFailed && job.failureReason && (
            <div className="mt-1 p-2 bg-red-50 border border-red-100 rounded text-xs text-red-500 line-clamp-1">
              {job.failureReason}
            </div>
          )}
        </div>

        {/* Screenshot thumbnail */}
        {hasScreenshot && (
          <div className="mx-4 mb-3 rounded-lg overflow-hidden border border-gray-100 h-20">
            <img
              src={screenshotUrl(job.id)}
              alt="Screenshot"
              className="w-full h-full object-cover object-top"
            />
          </div>
        )}

        {/* Action buttons — stop propagation so clicks don't open modal */}
        <div className="px-4 pb-4 flex gap-2" onClick={e => e.stopPropagation()}>
          <a
            href={job.jobUrl}
            target="_blank"
            rel="noopener noreferrer"
            className="flex-1 text-center text-xs px-3 py-1.5 border border-gray-200 rounded-lg text-gray-600 hover:bg-gray-50 transition"
          >
            View Job
          </a>

          {!isCompleted && (
            <button
              onClick={handleApply}
              disabled={applying || isProcessing}
              className="flex-1 text-xs px-3 py-1.5 bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed transition"
            >
              {applying || isProcessing ? 'Applying...' : isFailed ? 'Retry' : 'Apply'}
            </button>
          )}
        </div>
      </div>

      {/* Detail modal */}
      {showDetail && (
        <JobDetailModal
          job={job}
          onClose={() => setShowDetail(false)}
          onApply={handleApply}
          applying={applying}
        />
      )}
    </>
  )
}
