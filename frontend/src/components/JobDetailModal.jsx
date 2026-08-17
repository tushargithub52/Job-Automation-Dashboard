import { screenshotUrl } from '../api/applications'
import StatusBadge from './StatusBadge'

export default function JobDetailModal({ job, onClose, onApply, applying }) {
  const hasScreenshot = !!job.screenshotPath  // show screenshot regardless of status
  const isFailed = job.status === 'FAILED'
  const isCompleted = job.status === 'SCREENSHOT_CAPTURED'
  const isProcessing = ['PROCESSING', 'FORM_FILLED', 'READY_FOR_SUBMISSION'].includes(job.status)

  return (
    <div
      className="fixed inset-0 bg-black/60 flex items-center justify-center z-50 p-4"
      onClick={onClose}
    >
      <div
        className="bg-white rounded-2xl shadow-2xl w-full max-w-2xl max-h-[90vh] flex flex-col"
        onClick={e => e.stopPropagation()}
      >
        {/* Modal header */}
        <div className="flex items-start justify-between gap-4 px-6 pt-6 pb-4 border-b border-gray-100">
          <div className="flex-1 min-w-0">
            <h2 className="text-lg font-bold text-gray-900 leading-snug">{job.jobTitle}</h2>
            <div className="flex flex-wrap items-center gap-x-3 gap-y-1 mt-1">
              <span className="text-sm font-medium text-blue-600">{job.company}</span>
              {job.location && (
                <span className="text-sm text-gray-500">📍 {job.location}</span>
              )}
            </div>
          </div>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600 text-2xl leading-none flex-shrink-0"
          >
            ×
          </button>
        </div>

        {/* Scrollable body */}
        <div className="overflow-y-auto flex-1 px-6 py-4 space-y-5">

          {/* Status */}
          <div className="flex items-center gap-2">
            <span className="text-sm text-gray-500">Status:</span>
            <StatusBadge status={job.status} />
          </div>

          {/* Failure reason */}
          {isFailed && job.failureReason && (
            <div className="p-3 bg-red-50 border border-red-200 rounded-lg">
              <p className="text-xs font-semibold text-red-600 mb-1">Failure Reason</p>
              <p className="text-sm text-red-700">{job.failureReason}</p>
            </div>
          )}

          {/* Description */}
          {job.jobDescription && (
            <div>
              <h3 className="text-sm font-semibold text-gray-700 mb-1">About this role</h3>
              <p className="text-sm text-gray-600 leading-relaxed">{job.jobDescription}</p>
            </div>
          )}

          {/* Metadata grid */}
          <div className="grid grid-cols-2 gap-3">
            {[
              { label: 'Company', value: job.company },
              { label: 'Location', value: job.location || '—' },
              { label: 'Source', value: job.source },
              { label: 'Job ID', value: job.greenhouseJobId },
            ].map(item => (
              <div key={item.label} className="bg-gray-50 rounded-lg p-3">
                <p className="text-xs text-gray-400 mb-0.5">{item.label}</p>
                <p className="text-sm font-medium text-gray-700 truncate">{item.value}</p>
              </div>
            ))}
          </div>

          {/* URLs */}
          <div className="space-y-2">
            <div>
              <p className="text-xs text-gray-400 mb-0.5">Job URL</p>
              <a
                href={job.jobUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="text-sm text-blue-600 hover:underline break-all"
              >
                {job.jobUrl}
              </a>
            </div>
            <div>
              <p className="text-xs text-gray-400 mb-0.5">Application URL</p>
              <a
                href={job.applicationUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="text-sm text-blue-600 hover:underline break-all"
              >
                {job.applicationUrl}
              </a>
            </div>
          </div>

          {/* Screenshot */}
          {hasScreenshot && (
            <div>
              <h3 className="text-sm font-semibold text-gray-700 mb-2">
                Application Screenshot
              </h3>
              <img
                src={screenshotUrl(job.id)}
                alt="Application screenshot"
                className="w-full rounded-lg border border-gray-200"
              />
            </div>
          )}
        </div>

        {/* Footer actions */}
        <div className="px-6 py-4 border-t border-gray-100 flex gap-3">
          <a
            href={job.jobUrl}
            target="_blank"
            rel="noopener noreferrer"
            className="flex-1 text-center text-sm px-4 py-2 border border-gray-300 rounded-lg text-gray-700 hover:bg-gray-50 transition"
          >
            View Job ↗
          </a>

          {!isCompleted && (
            <button
              onClick={onApply}
              disabled={applying || isProcessing}
              className="flex-1 text-sm px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed transition"
            >
              {applying || isProcessing
                ? 'Applying...'
                : isFailed
                ? 'Retry Application'
                : 'Apply Now'}
            </button>
          )}
        </div>
      </div>
    </div>
  )
}
