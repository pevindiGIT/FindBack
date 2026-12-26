export const STATUS = {
  LOST: { label: 'Lost', tone: 'danger' },
  FOUND: { label: 'Found', tone: 'success' },
  CLAIM_PENDING: { label: 'Claim pending', tone: 'warning' },
  APPROVED: { label: 'Claim approved', tone: 'info' },
  RETURNED: { label: 'Returned', tone: 'success' },
  CLOSED: { label: 'Closed', tone: 'neutral' },
}

// "2026-03-10T09:30:00Z" -> a calendar date in the user's timezone.
// Claims have their own statuses: they are not the item statuses.
export const CLAIM_STATUS = {
  PENDING: { label: 'Pending review', tone: 'warning' },
  APPROVED: { label: 'Approved', tone: 'success' },
  REJECTED: { label: 'Rejected', tone: 'danger' },
}

export function formatInstant(instant) {
  if (!instant) return ''
  return new Date(instant).toLocaleDateString(undefined, {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  })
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
