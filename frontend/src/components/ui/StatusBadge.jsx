import { CLAIM_STATUS, STATUS } from '../../lib/format'

const tones = {
  danger: 'bg-danger-soft text-danger',
  success: 'bg-success-soft text-success',
  warning: 'bg-warning-soft text-warning',
  info: 'bg-info-soft text-info',
  neutral: 'bg-surface-2 text-muted',
}

// The dot and the text carry the meaning; colour only reinforces it.
export default function StatusBadge({ status, kind = 'item' }) {
  const labels = kind === 'claim' ? CLAIM_STATUS : STATUS
  const { label, tone } = labels[status] || { label: status, tone: 'neutral' }

  return (
    <span className={`inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-xs font-medium ${tones[tone]}`}>
      <span className="size-1.5 rounded-full bg-current" aria-hidden="true" />
      {label}
    </span>
  )
}
