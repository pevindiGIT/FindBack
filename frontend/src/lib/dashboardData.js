import { api } from './api'

// The user's claims, plus itemsByCode: the item each one is about, keyed by code.
// A claim only carries the item code, so the items come from the public
// GET /api/items/{code}, which never contains contact details.
// If one item cannot be loaded, its claim is still shown, by code.
export async function loadClaimsWithItems(signal) {
  const claims = await api.me.claims(signal)
  const codes = [...new Set(claims.map((claim) => claim.itemCode))]

  const results = await Promise.allSettled(codes.map((code) => api.items.get(code, signal)))

  const itemsByCode = {}
  results.forEach((result, index) => {
    if (result.status === 'fulfilled') itemsByCode[codes[index]] = result.value
  })

  return { claims, itemsByCode }
}

// Everything the overview needs, loaded together.
// myItems = the user's own items; itemsByCode = the items their claims are about.
export async function loadOverview(signal) {
  const [myItems, claimData] = await Promise.all([
    api.me.items(signal),
    loadClaimsWithItems(signal),
  ])

  return { myItems, ...claimData }
}
