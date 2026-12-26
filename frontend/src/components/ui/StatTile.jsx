import Skeleton from './Skeleton'

// A number with a label. While loading it shows a placeholder, never a fake value.
export default function StatTile({ label, value, loading, hint }) {
  return (
    <div className="rounded-xl border border-line bg-surface p-5 shadow-card">
      <dt className="text-sm text-muted">{label}</dt>
      <dd className="mt-2">
        {loading ? (
          <Skeleton className="h-9 w-12" />
        ) : (
          <span className="font-display text-3xl font-bold tabular-nums">{value}</span>
        )}
      </dd>
      {hint && <p className="mt-1 text-xs text-muted">{hint}</p>}
    </div>
  )
}
