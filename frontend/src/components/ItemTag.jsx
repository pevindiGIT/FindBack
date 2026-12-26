import { Link } from 'react-router-dom'
import { CalendarDays, Lock, MapPin, Tag } from 'lucide-react'
import StatusBadge from './ui/StatusBadge'
import { formatDate } from '../lib/format'

// An item shown as a claim tag: punched hole, yellow code band, details below.
export default function ItemTag({ item, footer }) {
  const isLost = item.type === 'LOST'

  return (
    <article className="relative overflow-hidden rounded-xl border border-line bg-surface shadow-card transition-colors hover:border-brand">
      <header className="flex items-center gap-3 bg-tag px-4 py-2.5 text-tag-ink">
        <span className="size-3.5 rounded-full border-2 border-tag-ink/60 bg-bg" aria-hidden="true" />
        <span className="font-semibold tabular-nums tracking-wide">{item.code}</span>
        <span className="ml-auto text-sm font-semibold">{isLost ? 'Lost' : 'Found'}</span>
      </header>

      <div className="p-4">
        <h3 className="text-lg font-semibold">
          {/* The ::after layer makes the whole card clickable. */}
          <Link to={`/items/${item.code}`} className="after:absolute after:inset-0">
            {item.name}
          </Link>
        </h3>
        <p className="mt-1 line-clamp-2 text-sm text-muted">{item.description}</p>

        <dl className="mt-4 space-y-1.5 text-sm">
          <div className="flex items-center gap-2">
            <dt className="sr-only">Location</dt>
            <MapPin className="size-4 shrink-0 text-muted" aria-hidden="true" />
            <dd>{item.location}</dd>
          </div>
          <div className="flex items-center gap-2">
            <dt className="sr-only">Date</dt>
            <CalendarDays className="size-4 shrink-0 text-muted" aria-hidden="true" />
            <dd>{formatDate(item.eventDate)}</dd>
          </div>
          <div className="flex items-center gap-2">
            <dt className="sr-only">Category</dt>
            <Tag className="size-4 shrink-0 text-muted" aria-hidden="true" />
            <dd>{item.category}</dd>
          </div>
        </dl>

        {/* Only present on the owner's own items (GET /api/me/items). */}
        {item.contact && (
          <p className="mt-4 flex items-start gap-2 rounded-lg bg-surface-2 p-2.5 text-sm">
            <Lock className="mt-0.5 size-4 shrink-0 text-muted" aria-hidden="true" />
            <span className="min-w-0">
              <span className="block break-words">{item.contact}</span>
              <span className="text-muted">Private. Only you can see this.</span>
            </span>
          </p>
        )}

        <div className="mt-4">
          <StatusBadge status={item.status} />
        </div>

        {footer}
      </div>
    </article>
  )
}
