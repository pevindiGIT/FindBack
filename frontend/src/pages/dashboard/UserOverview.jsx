import { ClipboardList, Package, PlusCircle } from 'lucide-react'
import PageHeader from '../../components/ui/PageHeader'
import EmptyState from '../../components/ui/EmptyState'
import Button from '../../components/ui/Button'
import { useAuth } from '../../context/AuthContext'

function Panel({ title, children }) {
  return (
    <section className="rounded-xl border border-line bg-surface p-6 shadow-card">
      <h2 className="mb-4 text-lg font-semibold">{title}</h2>
      {children}
    </section>
  )
}

export default function UserOverview() {
  const { user } = useAuth()
  const firstName = user?.fullName?.split(' ')[0]

  return (
    <>
      <PageHeader
        title={`Hello, ${firstName}`}
        action={
          <div className="flex flex-wrap gap-3">
            <Button variant="tag" to="/dashboard/report">
              <PlusCircle className="size-4" aria-hidden="true" /> Report an item
            </Button>
          </div>
        }
      >
        Track what you have reported and the claims you have made.
      </PageHeader>

      <div className="grid gap-6 md:grid-cols-2">
        <Panel title="My items">
          <EmptyState icon={Package} title="Your items will be listed here">
            Items you report appear with their status and any matches.
          </EmptyState>
        </Panel>
        <Panel title="My claims">
          <EmptyState icon={ClipboardList} title="Your claims will be listed here">
            You will see each claim's status and, if one is declined, the reason.
          </EmptyState>
        </Panel>
      </div>
    </>
  )
}
