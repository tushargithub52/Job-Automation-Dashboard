const STATUS_STYLES = {
  NOT_STARTED:         'bg-gray-100 text-gray-600',
  PROCESSING:          'bg-blue-100 text-blue-700 animate-pulse',
  FORM_FILLED:         'bg-yellow-100 text-yellow-700',
  READY_FOR_SUBMISSION:'bg-orange-100 text-orange-700',
  SCREENSHOT_CAPTURED: 'bg-green-100 text-green-700',
  FAILED:              'bg-red-100 text-red-700',
}

const STATUS_LABELS = {
  NOT_STARTED:          'Not Started',
  PROCESSING:           'Processing',
  FORM_FILLED:          'Form Filled',
  READY_FOR_SUBMISSION: 'Ready for Submission',
  SCREENSHOT_CAPTURED:  'Screenshot Captured',
  FAILED:               'Failed',
}

export default function StatusBadge({ status }) {
  const style = STATUS_STYLES[status] || 'bg-gray-100 text-gray-600'
  const label = STATUS_LABELS[status] || status

  return (
    <span className={`inline-block px-2 py-0.5 rounded-full text-xs font-medium ${style}`}>
      {label}
    </span>
  )
}
