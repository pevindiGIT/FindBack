import { useEffect, useState } from 'react'
import { useLocation } from 'react-router-dom'
import { Package, PlusCircle, RefreshCw } from 'lucide-react'
import { api } from '../../lib/api'
import PageHeader from '../../components/ui/PageHeader'
import EmptyState from '../../components/ui/EmptyState'
import Alert from '../../components/ui/Alert'
import Button from '../../components/ui/Button'
import ItemTag from '../../components/ItemTag'
import ItemTagSkeleton from '../../components/ItemTagSkeleton'

// GET /api/me/items: the signed-in user's own items, with their private contact.
export default function MyItems() {
  const location = useLocation()
  const justReported = location.state?.reported

  const [state, setState] = useState({ loading: true, items: [], error: null })
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    setState((current) => ({ ...current, loading: true, error: null }))

    api.me
      .items(controller.signal)
      .then((items) => setState({ loading: false, items, error: null }))
      .catch((error) => {
        if (error.name !== 'AbortError') setState({ loading: false, items: [], error: error.message })
      })

    return () => controller.abort()
  }, [attempt])

  const { loading, items, error } = state

  return (
    <>
      <PageHeader
        title="My items"
        action={
          <Button variant="tag" to="/dashboard/report">
            <PlusCircle className="size-4" aria-hidden="true" /> Report an item
          </Button>
        }
      >
        Everything you have reported, with its status.
      </PageHeader>

      {justReported && (
        <div className="mb-6">
          <Alert tone="success" title={`${justReported.code} was reported`}>
            Your {justReported.type === 'LOST' ? 'lost' : 'found'} item “{justReported.name}” is
            now listed. We will compare it with other reports.
          </Alert>
        </div>
      )}

      {error && (
        <Alert title="Your items could not be loaded"
               action={
                 <Button variant="secondary" size="sm" onClick={() => setAttempt(attempt + 1)}>
                   <RefreshCw className="size-4" aria-hidden="true" /> Try again
                 </Button>
               }>
          {error}
        </Alert>
      )}

      {loading && (
        <div className="grid gap-5 sm:grid-cols-2" role="status" aria-label="Loading your items">
          {Array.from({ length: 2 }, (_, i) => <ItemTagSkeleton key={i} />)}
        </div>
      )}

      {!loading && !error && items.length === 0 && (
        <EmptyState icon={Package} title="You have not reported anything yet"
                    action={<Button to="/dashboard/report">Report an item</Button>}>
          Items you report will appear here.
        </EmptyState>
      )}

      {!loading && !error && items.length > 0 && (
        <ul className="grid gap-5 sm:grid-cols-2">
          {items.map((item) => (
            <li key={item.code}><ItemTag item={item} /></li>
          ))}
        </ul>
      )}
    </>
  )
}
