import { screenshotUrl } from '../api/applications'

export default function ScreenshotModal({ jobId, jobTitle, onClose }) {
  return (
    <div
      className="fixed inset-0 bg-black/60 flex items-center justify-center z-50 p-4"
      onClick={onClose}
    >
      <div
        className="bg-white rounded-xl shadow-2xl max-w-4xl w-full max-h-[90vh] overflow-auto"
        onClick={e => e.stopPropagation()}
      >
        <div className="flex items-center justify-between px-5 py-4 border-b">
          <h2 className="font-semibold text-gray-800 text-sm truncate pr-4">{jobTitle}</h2>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600 text-xl leading-none"
          >
            ✕
          </button>
        </div>
        <div className="p-4">
          <img
            src={screenshotUrl(jobId)}
            alt={`Screenshot for ${jobTitle}`}
            className="w-full rounded border"
          />
        </div>
      </div>
    </div>
  )
}
