import { useEffect, useState } from 'react'
import { RefreshCw, Sparkles } from 'lucide-react'
import { api } from '../lib/api'
import ItemTag from './ItemTag'
import ItemTagSkeleton from './ItemTagSkeleton'
import EmptyState from './ui/EmptyState'
import Alert from './ui/Alert'
import Button from './ui/Button'

// How closely two reports match, as a labelled bar (the number is the meaning).
function Score({ score }) {
  return (
    <div className="mt-4 border-t border-line pt-3">
      <p className="flex items-baseline justify-between text-sm">
        <span className="font-medium">{score}% match</span>
        <span className="text-muted">category, place, date, name</span>
      </p>
      <div className="mt-2 h-1.5 overflow-hidden rounded-full bg-surface-2" aria-hidden="true">
        <div className="h-full rounded-full bg-tag" style={{ width: `${score}%` }} />
      </div>
    </div>
  )
}

// GET /api/items/{code}/matches. Each result pairs a lost and a found item;
// the one to show is the opposite of the item being viewed.
export default function MatchSuggestions({ item }) {
  const [state, setState] = useState({ loading: true, matches: [], error: null })
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    setState({ loading: true, matches: [], error: null })

    api.items
      .matches(item.code, controller.signal)
      .then((matches) => setState({ loading: false, matches, error: null }))
      .catch((error) => {
        if (error.name !== 'AbortError') {
          setState({ loading: false, matches: [], error: error.message })
        }
      })

    return () => controller.abort()
  }, [item.code, attempt])

  const { loading, matches, error } = state
  const isLost = item.type === 'LOST'

  return (
    <section aria-labelledby="matches-heading" className="mt-12">
      <h2 id="matches-heading" className="text-2xl font-bold">
        {isLost ? 'Found items that may be yours' : 'Lost items that may belong to this'}
      </h2>
      <p className="mt-2 max-w-2xl text-muted">
        Open reports are compared by category, place, date and name. Check each one yourself;
        a match is a suggestion, not a confirmation.
      </p>

      <div className="mt-6">
        {error && (
          <Alert title="Matches could not be loaded"
                 action={
                   <Button variant="secondary" size="sm" onClick={() => setAttempt(attempt + 1)}>
                     <RefreshCw className="size-4" aria-hidden="true" /> Try again
                   </Button>
                 }>
            {error}
          </Alert>
        )}

        {loading && (
          <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3" role="status" aria-label="Loading matches">
            {Array.from({ length: 3 }, (_, i) => <ItemTagSkeleton key={i} />)}
          </div>
        )}

        {!loading && !error && matches.length === 0 && (
          <EmptyState icon={Sparkles} title="No matches yet">
            Nothing reported so far is similar enough. New reports are compared as they arrive,
            so check back later.
          </EmptyState>
        )}

        {!loading && !error && matches.length > 0 && (
          <ul className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
            {matches.map((match) => {
              const other = isLost ? match.foundItem : match.lostItem
              return (
                <li key={other.code}>
                  <ItemTag item={other} footer={<Score score={match.score} />} />
                </li>
              )
            })}
          </ul>
        )}
      </div>
    </section>
  )
}
