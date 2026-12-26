import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ArrowLeft, CalendarDays, Clock, MapPin, PackageX, RefreshCw, Tag } from 'lucide-react'
import { api } from '../lib/api'
import { formatDate, formatInstant } from '../lib/format'
import StatusBadge from '../components/ui/StatusBadge'
import Skeleton from '../components/ui/Skeleton'
import EmptyState from '../components/ui/EmptyState'
import Alert from '../components/ui/Alert'
import Button from '../components/ui/Button'
import MatchSuggestions from '../components/MatchSuggestions'

function Fact({ icon: Icon, label, children }) {
  return (
    <div className="flex items-start gap-3">
      <Icon className="mt-0.5 size-5 shrink-0 text-muted" aria-hidden="true" />
      <div>
        <dt className="text-sm text-muted">{label}</dt>
        <dd className="font-medium">{children}</dd>
      </div>
    </div>
  )
}

// What the visitor can do next. The claim page asks anonymous visitors to sign in first.
function NextStep({ item }) {
  if (item.type === 'LOST' && item.status === 'LOST') {
    return (
      <>
        <h2 className="text-lg font-semibold">Did you find this?</h2>
        <p className="mt-1.5 text-sm text-muted">
          Report it as found so the owner can be matched with it.
        </p>
        <Button variant="tag" to="/dashboard/report?type=FOUND" className="mt-4 w-full">
          Report a found item
        </Button>
      </>
    )
  }

  if (item.type === 'FOUND' && item.status === 'FOUND') {
    return (
      <>
        <h2 className="text-lg font-semibold">Is this yours?</h2>
        <p className="mt-1.5 text-sm text-muted">
          Describe something only the owner would know. An administrator checks it before the
          item is returned.
        </p>
        <Button className="mt-4 w-full" to={`/items/${item.code}/claim`}>Claim this item</Button>
      </>
    )
  }

  return (
    <>
      <h2 className="text-lg font-semibold">Not open for claims</h2>
      <p className="mt-1.5 text-sm text-muted">
        This item is {item.status.toLowerCase().replace('_', ' ')}, so it cannot be claimed or
        matched now.
      </p>
    </>
  )
}

function DetailsSkeleton() {
  return (
    <div role="status" aria-label="Loading item" className="space-y-4">
      <Skeleton className="h-6 w-32" />
      <Skeleton className="h-10 w-2/3" />
      <Skeleton className="h-6 w-24 rounded-full" />
      <Skeleton className="mt-6 h-40 w-full" />
    </div>
  )
}

// GET /api/items/{code}. The response has no contact details, by design.
export default function ItemDetails() {
  const { code } = useParams()
  const [state, setState] = useState({ loading: true, item: null, error: null })
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    setState({ loading: true, item: null, error: null })

    api.items
      .get(code, controller.signal)
      .then((item) => setState({ loading: false, item, error: null }))
      .catch((error) => {
        if (error.name !== 'AbortError') setState({ loading: false, item: null, error })
      })

    return () => controller.abort()
  }, [code, attempt])

  const { loading, item, error } = state
  // 400 (malformed code) and 404 both mean there is no such item.
  const notFound = error && (error.status === 404 || error.status === 400)

  return (
    <div className="mx-auto max-w-6xl px-4 py-10 sm:px-6">
      <Link to="/#browse" className="mb-6 inline-flex items-center gap-2 text-sm font-medium text-muted hover:text-ink">
        <ArrowLeft className="size-4" aria-hidden="true" /> All items
      </Link>

      {loading && <DetailsSkeleton />}

      {notFound && (
        <EmptyState icon={PackageX} title="This item does not exist"
                    action={<Button to="/#browse">Browse items</Button>}>
          The code may be mistyped, or the item was never reported.
        </EmptyState>
      )}

      {error && !notFound && (
        <Alert title="The item could not be loaded"
               action={
                 <Button variant="secondary" size="sm" onClick={() => setAttempt(attempt + 1)}>
                   <RefreshCw className="size-4" aria-hidden="true" /> Try again
                 </Button>
               }>
          {error.message}
        </Alert>
      )}

      {item && (
        <>
          <div className="grid gap-8 lg:grid-cols-[1fr_20rem]">
            <article>
              <div className="flex flex-wrap items-center gap-3">
                <span className="rounded-md bg-tag px-3 py-1 font-semibold tabular-nums text-tag-ink">
                  {item.code}
                </span>
                <span className="font-medium text-muted">
                  {item.type === 'LOST' ? 'Lost item' : 'Found item'}
                </span>
                <StatusBadge status={item.status} />
              </div>

              <h1 className="mt-4 text-4xl font-bold">{item.name}</h1>

              <dl className="mt-8 grid gap-5 sm:grid-cols-2">
                <Fact icon={Tag} label="Category">{item.category}</Fact>
                <Fact icon={MapPin} label={item.type === 'LOST' ? 'Last seen' : 'Found at'}>
                  {item.location}
                </Fact>
                <Fact icon={CalendarDays} label={item.type === 'LOST' ? 'Date lost' : 'Date found'}>
                  {formatDate(item.eventDate)}
                </Fact>
                <Fact icon={Clock} label="Reported on">{formatInstant(item.createdAt)}</Fact>
              </dl>

              <h2 className="mt-8 text-lg font-semibold">Description</h2>
              <p className="mt-2 max-w-prose whitespace-pre-line">{item.description}</p>
            </article>

            <aside className="h-fit rounded-xl border border-line bg-surface p-5 shadow-card">
              <NextStep item={item} />
              <p className="mt-4 border-t border-line pt-4 text-xs text-muted">
                The reporter's contact details are private and are never shown here.
              </p>
            </aside>
          </div>

          {/* Only open items are matched; the API returns nothing for the rest. */}
          {(item.status === 'LOST' || item.status === 'FOUND') && <MatchSuggestions item={item} />}
        </>
      )}
    </div>
  )
}
