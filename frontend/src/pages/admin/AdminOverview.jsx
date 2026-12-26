import { ClipboardCheck } from 'lucide-react'
import PageHeader from '../../components/ui/PageHeader'
import EmptyState from '../../components/ui/EmptyState'
import Button from '../../components/ui/Button'

const STATS = ['Open lost items', 'Open found items', 'Claims to review', 'Returned']

export default function AdminOverview() {
  return (
    <>
      <PageHeader title="Admin overview">
        Review claims and keep an eye on how many items are waiting.
      </PageHeader>

      <dl className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {STATS.map((label) => (
          <div key={label} className="rounded-xl border border-line bg-surface p-5 shadow-card">
            <dt className="text-sm text-muted">{label}</dt>
            <dd className="mt-2 font-display text-3xl font-bold" aria-label="Not loaded yet">–</dd>
          </div>
        ))}
      </dl>

      <section className="mt-8 rounded-xl border border-line bg-surface p-6 shadow-card">
        <h2 className="mb-4 text-lg font-semibold">Claims waiting for a decision</h2>
        <EmptyState icon={ClipboardCheck} title="Pending claims will be listed here"
                    action={<Button variant="secondary" to="/admin/claims">Open claim review</Button>}>
          Approve a claim when the proof matches, or reject it with a reason.
        </EmptyState>
      </section>
    </>
  )
}
