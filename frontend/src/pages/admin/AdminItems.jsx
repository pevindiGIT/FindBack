import { useState } from 'react'
import { Link } from 'react-router-dom'
import { PackageSearch, Search } from 'lucide-react'
import { api } from '../../lib/api'
import { useFetch } from '../../lib/useFetch'
import { useDebounced } from '../../lib/hooks'
import { formatDate } from '../../lib/format'
import PageHeader from '../../components/ui/PageHeader'
import SegmentedControl from '../../components/ui/SegmentedControl'
import EmptyState from '../../components/ui/EmptyState'
import Alert from '../../components/ui/Alert'
import Button from '../../components/ui/Button'
import Skeleton from '../../components/ui/Skeleton'
import StatusBadge from '../../components/ui/StatusBadge'
import ConfirmDialog from '../../components/ui/ConfirmDialog'
import LoadFailed from '../../components/admin/LoadFailed'

const FILTERS = [
  { value: '', label: 'All' },
  { value: 'LOST', label: 'Lost' },
  { value: 'FOUND', label: 'Found' },
  { value: 'CLAIM_PENDING', label: 'Claim pending' },
  { value: 'APPROVED', label: 'Approved' },
  { value: 'RETURNED', label: 'Returned' },
  { value: 'CLOSED', label: 'Closed' },
]

const ROW = 'grid gap-x-4 gap-y-1 px-4 py-3 sm:grid-cols-[4.5rem_1fr_7rem_9.5rem_9rem] sm:items-center'

// Same rules as the backend: return needs APPROVED, close needs LOST or FOUND.
function actionFor(item) {
  if (item.status === 'APPROVED') return 'return'
  if (item.status === 'LOST' || item.status === 'FOUND') return 'close'
  return null
}

const COPY = {
  return: {
    label: 'Mark returned', confirm: 'Mark as returned', busy: 'Saving…', done: 'marked as returned',
    text: 'The owner has the item back. This ends the process for this item.',
  },
  close: {
    label: 'Close', confirm: 'Close item', busy: 'Closing…', done: 'closed',
    text: 'A closed item no longer appears in matches and cannot be claimed. This cannot be undone.',
  },
}

export default function AdminItems() {
  const [filter, setFilter] = useState('')
  const [search, setSearch] = useState('')
  const q = useDebounced(search.trim())
  const [target, setTarget] = useState(null)   // { item, kind }
  const [busy, setBusy] = useState(false)
  const [actionError, setActionError] = useState('')
  const [notice, setNotice] = useState('')

  const { loading, data: items, error, status, retry } = useFetch(
    (signal) => api.items.list({ status: filter, q }, signal), [filter, q])

  async function confirm() {
    const { item, kind } = target
    setBusy(true)
    setActionError('')
    try {
      if (kind === 'return') await api.admin.returnItem(item.code)
      else await api.admin.closeItem(item.code)
      setNotice(`${item.code} was ${COPY[kind].done}.`)
      setTarget(null)
      retry()
    } catch (err) {
      setActionError(err.message)
      if (err.status === 409) retry()   // someone else changed it: show the new status
    } finally {
      setBusy(false)
    }
  }

  const list = items ?? []

  return (
    <>
      <PageHeader title="All items">
        Every reported item. Mark an approved item as returned, or close one that is no longer needed.
      </PageHeader>

      {notice && <div className="mb-6"><Alert tone="success">{notice}</Alert></div>}

      <div className="mb-6 space-y-4">
        <div className="relative max-w-md">
          <Search className="pointer-events-none absolute left-3.5 top-1/2 size-4 -translate-y-1/2 text-muted"
                  aria-hidden="true" />
          <input type="search" value={search} onChange={(event) => setSearch(event.target.value)}
                 aria-label="Search items" placeholder="Search name, location or description"
                 className="h-11 w-full rounded-lg border border-line bg-surface pl-10 pr-3 text-ink placeholder:text-muted hover:border-muted" />
        </div>
        <div className="overflow-x-auto pb-1">
          <SegmentedControl label="Item status" options={FILTERS} value={filter} onChange={setFilter} />
        </div>
      </div>

      {error ? (
        <LoadFailed error={error} status={status} onRetry={retry} />
      ) : loading && !items ? (
        <div className="space-y-2" role="status" aria-label="Loading items">
          {[0, 1, 2, 3].map((n) => <Skeleton key={n} className="h-14 w-full" />)}
        </div>
      ) : list.length === 0 ? (
        <EmptyState icon={PackageSearch} title="No items found">
          {filter || q ? 'Nothing matches this search. Clear it or pick another status.' : 'Nobody has reported an item yet.'}
        </EmptyState>
      ) : (
        <div className={`overflow-hidden rounded-xl border border-line bg-surface shadow-card ${loading ? 'opacity-60' : ''}`}
             aria-busy={loading}>
          <div className={`${ROW} hidden border-b border-line bg-surface-2 text-xs font-medium text-muted sm:grid`}>
            <span>Code</span><span>Item</span><span>Type</span><span>Status</span><span className="text-right">Action</span>
          </div>
          <ul className="divide-y divide-line">
            {list.map((item) => {
              const kind = actionFor(item)
              return (
                <li key={item.code} className={`${ROW} text-sm`}>
                  <span className="font-semibold tabular-nums">{item.code}</span>
                  <span className="min-w-0">
                    <Link to={`/items/${item.code}`} className="break-words font-medium text-brand hover:underline">
                      {item.name}
                    </Link>
                    <span className="block break-words text-muted">
                      {item.category}, {item.location}, {formatDate(item.eventDate)}
                    </span>
                  </span>
                  <span className="text-muted">{item.type === 'LOST' ? 'Lost report' : 'Found report'}</span>
                  <span><StatusBadge status={item.status} /></span>
                  <span className="sm:text-right">
                    {kind ? (
                      <Button variant={kind === 'close' ? 'danger' : 'secondary'} size="sm"
                              onClick={() => { setTarget({ item, kind }); setActionError(''); setNotice('') }}>
                        {COPY[kind].label}
                      </Button>
                    ) : (
                      <span className="text-muted">No action</span>
                    )}
                  </span>
                </li>
              )
            })}
          </ul>
        </div>
      )}

      {target && (
        <ConfirmDialog title={`${COPY[target.kind].label} ${target.item.code}?`}
                       confirmLabel={COPY[target.kind].confirm} busyLabel={COPY[target.kind].busy}
                       danger={target.kind === 'close'} busy={busy} error={actionError}
                       onConfirm={confirm} onCancel={() => !busy && setTarget(null)}>
          <p><strong className="text-ink">{target.item.name}</strong> ({target.item.code}), currently{' '}
            {target.item.status.toLowerCase().replace('_', ' ')}.</p>
          <p>{COPY[target.kind].text}</p>
        </ConfirmDialog>
      )}
    </>
  )
}
