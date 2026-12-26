import { useEffect, useState } from 'react'
import { PackageSearch, RefreshCw } from 'lucide-react'
import { api } from '../lib/api'
import ItemTag from './ItemTag'
import ItemTagSkeleton from './ItemTagSkeleton'
import SegmentedControl from './ui/SegmentedControl'
import EmptyState from './ui/EmptyState'
import Alert from './ui/Alert'
import Button from './ui/Button'

const TYPES = [
  { value: '', label: 'All' },
  { value: 'LOST', label: 'Lost' },
  { value: 'FOUND', label: 'Found' },
]

// Public item browser: GET /api/items?type=&q=
export default function BrowseItems({ query, onClearQuery }) {
  const [type, setType] = useState('')
  const [state, setState] = useState({ loading: true, items: [], error: null })
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    setState((current) => ({ ...current, loading: true, error: null }))

    api.items
      .list({ type, q: query }, controller.signal)
      .then((items) => setState({ loading: false, items, error: null }))
      .catch((error) => {
        if (error.name !== 'AbortError') {
          setState({ loading: false, items: [], error: error.message })
        }
      })

    return () => controller.abort()
  }, [type, query, attempt])

  const { loading, items, error } = state

  return (
    <div>
      <div className="mb-6 flex flex-wrap items-center justify-between gap-4">
        <SegmentedControl label="Item type" options={TYPES} value={type} onChange={setType} />

        <p className="text-sm text-muted" aria-live="polite">
          {!loading && !error && (
            <>
              {items.length} {items.length === 1 ? 'item' : 'items'}
              {query && (
                <>
                  {' '}for “{query}”{' '}
                  <button type="button" onClick={onClearQuery}
                          className="cursor-pointer font-medium text-brand underline">
                    Clear search
                  </button>
                </>
              )}
            </>
          )}
        </p>
      </div>

      {error && (
        <Alert title="Items could not be loaded"
               action={
                 <Button variant="secondary" size="sm" onClick={() => setAttempt(attempt + 1)}>
                   <RefreshCw className="size-4" aria-hidden="true" /> Try again
                 </Button>
               }>
          {error}
        </Alert>
      )}

      {loading && (
        <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3" role="status" aria-label="Loading items">
          {Array.from({ length: 6 }, (_, i) => <ItemTagSkeleton key={i} />)}
        </div>
      )}

      {!loading && !error && items.length === 0 && (
        <EmptyState icon={PackageSearch}
                    title={query ? 'No items match your search' : 'No items reported yet'}
                    action={<Button to="/dashboard/report">Report an item</Button>}>
          {query
            ? 'Try a different word, or report the item so it can be matched when it turns up.'
            : 'Be the first to report a lost or found item.'}
        </EmptyState>
      )}

      {!loading && !error && items.length > 0 && (
        <ul className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
          {items.map((item) => (
            <li key={item.code}><ItemTag item={item} /></li>
          ))}
        </ul>
      )}
    </div>
  )
}
