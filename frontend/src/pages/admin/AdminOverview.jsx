import { Link } from 'react-router-dom'
import { ClipboardCheck } from 'lucide-react'
import { loadAdminOverview } from '../../lib/adminData'
import { useFetch } from '../../lib/useFetch'
import { formatDate } from '../../lib/format'
import PageHeader from '../../components/ui/PageHeader'
import EmptyState from '../../components/ui/EmptyState'
import Button from '../../components/ui/Button'
import Skeleton from '../../components/ui/Skeleton'
import StatTile from '../../components/ui/StatTile'
import LoadFailed from '../../components/admin/LoadFailed'

const count = (list, test) => list.filter(test).length

export default function AdminOverview() {
  const { loading, data, error, status, retry } = useFetch(loadAdminOverview)

  const items = data?.items ?? []
  const claims = data?.claims ?? []
  const pending = claims.filter((claim) => claim.status === 'PENDING')

  return (
    <>
      <PageHeader title="Admin overview">
        Review claims and keep an eye on how many items are waiting.
      </PageHeader>

      {error ? (
        <LoadFailed error={error} status={status} onRetry={retry} />
      ) : (
        <>
          <dl className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            <StatTile label="Total items" loading={loading} value={items.length} />
            <StatTile label="Lost items" loading={loading}
                      value={count(items, (item) => item.type === 'LOST')} />
            <StatTile label="Found items" loading={loading}
                      value={count(items, (item) => item.type === 'FOUND')} />
            <StatTile label="Pending claims" loading={loading} value={pending.length} />
            <StatTile label="Approved claims" loading={loading}
                      value={count(claims, (claim) => claim.status === 'APPROVED')} />
            <StatTile label="Returned items" loading={loading}
                      value={count(items, (item) => item.status === 'RETURNED')} />
          </dl>

          <section className="mt-8 rounded-xl border border-line bg-surface p-6 shadow-card">
            <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
              <h2 className="text-lg font-semibold">Claims waiting for a decision</h2>
              {pending.length > 0 && (
                <Button variant="secondary" size="sm" to="/admin/claims">Open claim review</Button>
              )}
            </div>

            {loading ? (
              <Skeleton className="h-16 w-full" />
            ) : pending.length === 0 ? (
              <EmptyState icon={ClipboardCheck} title="No claims are waiting">
                New claims show up here as soon as someone submits proof of ownership.
              </EmptyState>
            ) : (
              <ul className="divide-y divide-line">
                {pending.slice(0, 5).map((claim) => (
                  <li key={claim.code} className="flex flex-wrap items-center gap-x-4 gap-y-1 py-3 text-sm">
                    <span className="rounded-md bg-tag px-2 py-0.5 font-semibold tabular-nums text-tag-ink">
                      {claim.code}
                    </span>
                    <Link to={`/items/${claim.itemCode}`} className="font-medium text-brand hover:underline">
                      {data.itemsByCode[claim.itemCode]?.name ?? claim.itemCode}
                    </Link>
                    <span className="text-muted">by {claim.claimantName}</span>
                    <span className="ml-auto text-muted">{formatDate(claim.claimDate)}</span>
                  </li>
                ))}
              </ul>
            )}
          </section>
        </>
      )}
    </>
  )
}
