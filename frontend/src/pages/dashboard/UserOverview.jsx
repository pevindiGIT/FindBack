import { Link } from 'react-router-dom'
import { ClipboardList, Package, PlusCircle, RefreshCw } from 'lucide-react'
import { loadOverview } from '../../lib/dashboardData'
import { useFetch } from '../../lib/useFetch'
import { formatDate } from '../../lib/format'
import { useAuth } from '../../context/AuthContext'
import PageHeader from '../../components/ui/PageHeader'
import EmptyState from '../../components/ui/EmptyState'
import StatTile from '../../components/ui/StatTile'
import StatusBadge from '../../components/ui/StatusBadge'
import Alert from '../../components/ui/Alert'
import Button from '../../components/ui/Button'
import Skeleton from '../../components/ui/Skeleton'

const RECENT = 4

function Panel({ title, to, linkLabel, children }) {
  return (
    <section className="rounded-xl border border-line bg-surface p-5 shadow-card sm:p-6">
      <div className="mb-4 flex items-center justify-between gap-4">
        <h2 className="text-lg font-semibold">{title}</h2>
        <Link to={to} className="text-sm font-medium text-brand hover:underline">{linkLabel}</Link>
      </div>
      {children}
    </section>
  )
}

function RowSkeleton() {
  return (
    <div className="space-y-3" role="status" aria-label="Loading">
      {Array.from({ length: 3 }, (_, i) => <Skeleton key={i} className="h-14" />)}
    </div>
  )
}

// A compact line: title and small facts on the left, status on the right.
function Row({ to, title, facts, badge }) {
  return (
    <li className="flex items-center justify-between gap-3 py-3">
      <div className="min-w-0">
        <Link to={to} className="block truncate font-medium hover:text-brand">{title}</Link>
        <p className="mt-0.5 flex flex-wrap gap-x-3 text-sm text-muted">
          {facts.map((fact) => <span key={fact}>{fact}</span>)}
        </p>
      </div>
      <div className="shrink-0">{badge}</div>
    </li>
  )
}

export default function UserOverview() {
  const { user } = useAuth()
  const firstName = user?.fullName?.split(' ')[0]
  const { loading, data, error, retry } = useFetch(loadOverview)

  // Every number is counted from what the server returned.
  const items = data?.myItems ?? []
  const claims = data?.claims ?? []
  const count = (list, test) => list.filter(test).length

  return (
    <>
      <PageHeader
        title={`Hello, ${firstName}`}
        action={
          <Button variant="tag" to="/dashboard/report">
            <PlusCircle className="size-4" aria-hidden="true" /> Report an item
          </Button>
        }
      >
        Track what you have reported and the claims you have made.
      </PageHeader>

      {error && (
        <div className="mb-6">
          <Alert title="Your dashboard could not be loaded"
                 action={
                   <Button variant="secondary" size="sm" onClick={retry}>
                     <RefreshCw className="size-4" aria-hidden="true" /> Try again
                   </Button>
                 }>
            {error}
          </Alert>
        </div>
      )}

      {!error && (
        <dl className="mb-8 grid grid-cols-2 gap-4 lg:grid-cols-4">
          <StatTile label="Items reported" loading={loading} value={items.length} />
          <StatTile label="Lost" loading={loading} value={count(items, (i) => i.type === 'LOST')} />
          <StatTile label="Found" loading={loading} value={count(items, (i) => i.type === 'FOUND')} />
          <StatTile label="Active claims" loading={loading}
                    value={count(claims, (c) => c.status === 'PENDING')}
                    hint="Waiting for review" />
        </dl>
      )}

      {!error && (
        <div className="grid gap-6 lg:grid-cols-2">
          <Panel title="Recent items" to="/dashboard/items" linkLabel="View all">
            {loading && <RowSkeleton />}

            {!loading && items.length === 0 && (
              <EmptyState icon={Package} title="You have not reported anything yet"
                          action={<Button size="sm" to="/dashboard/report">Report an item</Button>}>
                Items you report will appear here.
              </EmptyState>
            )}

            {!loading && items.length > 0 && (
              <ul className="divide-y divide-line">
                {items.slice(0, RECENT).map((item) => (
                  <Row key={item.code}
                       to={`/items/${item.code}`}
                       title={item.name}
                       facts={[item.code, item.type === 'LOST' ? 'Lost' : 'Found', formatDate(item.eventDate)]}
                       badge={<StatusBadge status={item.status} />} />
                ))}
              </ul>
            )}
          </Panel>

          <Panel title="Recent claims" to="/dashboard/claims" linkLabel="View all">
            {loading && <RowSkeleton />}

            {!loading && claims.length === 0 && (
              <EmptyState icon={ClipboardList} title="You have not made a claim yet"
                          action={<Button size="sm" variant="secondary" to="/#browse">Browse found items</Button>}>
                Claims you make will appear here with their status.
              </EmptyState>
            )}

            {!loading && claims.length > 0 && (
              <ul className="divide-y divide-line">
                {claims.slice(0, RECENT).map((claim) => (
                  <Row key={claim.code}
                       to="/dashboard/claims"
                       title={data.itemsByCode[claim.itemCode]?.name ?? claim.itemCode}
                       facts={[claim.code, `Submitted ${formatDate(claim.claimDate)}`]}
                       badge={<StatusBadge status={claim.status} kind="claim" />} />
                ))}
              </ul>
            )}
          </Panel>
        </div>
      )}
    </>
  )
}
