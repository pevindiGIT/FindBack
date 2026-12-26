import { api } from './api'

// Admin pages show an item's name next to its claim. A claim only has the
// item code, so the public item list (no contact details) fills the names in.
function byCode(items) {
  return Object.fromEntries(items.map((item) => [item.code, item]))
}

// status: 'PENDING' | 'APPROVED' | 'REJECTED' | '' for all.
export async function loadAdminClaims(status, signal) {
  const [claims, items] = await Promise.all([
    api.admin.claims(status, signal),
    api.items.list({}, signal),
  ])
  return { claims, itemsByCode: byCode(items) }
}

// Everything the overview counts, from the existing list endpoints.
export async function loadAdminOverview(signal) {
  const [claims, items] = await Promise.all([api.admin.claims('', signal), api.items.list({}, signal)])
  return { claims, items, itemsByCode: byCode(items) }
}
