export const STATUS = {
  LOST: { label: 'Lost', tone: 'danger' },
  FOUND: { label: 'Found', tone: 'success' },
  CLAIM_PENDING: { label: 'Claim pending', tone: 'warning' },
  APPROVED: { label: 'Claim approved', tone: 'info' },
  RETURNED: { label: 'Returned', tone: 'success' },
  CLOSED: { label: 'Closed', tone: 'neutral' },
}

export function formatDate(isoDate) {
  if (!isoDate) return ''
  // "2026-03-10" is a calendar date: parse it as local time, not UTC.
  const [year, month, day] = isoDate.split('-').map(Number)
  return new Date(year, month - 1, day).toLocaleDateString(undefined, {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  })
}
