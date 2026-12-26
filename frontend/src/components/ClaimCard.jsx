import { Link } from 'react-router-dom'
import { CalendarDays, Lock } from 'lucide-react'
import StatusBadge from './ui/StatusBadge'
import { formatDate, formatInstant } from '../lib/format'

// What happened to the claim, in words the claimant can act on.
function Decision({ claim }) {
  if (claim.status === 'PENDING') {
    return (
      <p className="rounded-lg bg-warning-soft p-3 text-sm text-warning">
        Waiting for an administrator to review your proof.
      </p>
    )
  }

  if (claim.status === 'APPROVED') {
    return (
      <p className="rounded-lg bg-success-soft p-3 text-sm text-success">
        Approved on {formatInstant(claim.reviewedAt)}.
      </p>
    )
  }

  return (
    <div className="rounded-lg bg-danger-soft p-3 text-sm text-danger">
      <p className="font-semibold">Rejected on {formatInstant(claim.reviewedAt)}</p>
      <p className="mt-1 whitespace-pre-line">Reason: {claim.rejectionReason}</p>
    </div>
  )
}

// One of the user's own claims (GET /api/me/claims).
// `item` may be missing if it could not be loaded: the code is shown then.
export default function ClaimCard({ claim, item }) {
  return (
    <article className="rounded-xl border border-line bg-surface p-5 shadow-card sm:p-6">
      <header className="flex flex-wrap items-center gap-3">
        <span className="rounded-md bg-tag px-2.5 py-1 text-sm font-semibold tabular-nums text-tag-ink">
          {claim.code}
        </span>
        <StatusBadge status={claim.status} kind="claim" />
        <span className="ml-auto flex items-center gap-1.5 text-sm text-muted">
          <CalendarDays className="size-4" aria-hidden="true" />
          Submitted {formatDate(claim.claimDate)}
        </span>
      </header>

      <h3 className="mt-4 text-lg font-semibold">
        Claim on{' '}
        <Link to={`/items/${claim.itemCode}`} className="text-brand underline-offset-2 hover:underline">
          {item ? item.name : claim.itemCode}
        </Link>
      </h3>
      {item && (
        <p className="mt-0.5 text-sm text-muted">
          {claim.itemCode}, {item.category}, {item.location}
        </p>
      )}

      <dl className="mt-4 space-y-3 text-sm">
        <div>
          <dt className="font-medium">Your proof</dt>
          <dd className="mt-0.5 whitespace-pre-line text-muted">{claim.proofDescription}</dd>
        </div>
        <div>
          <dt className="font-medium">Contact you gave</dt>
          <dd className="mt-0.5 flex items-center gap-1.5 text-muted">
            <Lock className="size-3.5 shrink-0" aria-hidden="true" />
            <span className="break-words">{claim.claimantContact}</span>
          </dd>
        </div>
      </dl>

      <div className="mt-4">
        <Decision claim={claim} />
      </div>
    </article>
  )
}
