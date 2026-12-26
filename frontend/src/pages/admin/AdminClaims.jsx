import { useState } from 'react'
import { Link } from 'react-router-dom'
import { ClipboardList, Lock } from 'lucide-react'
import { api } from '../../lib/api'
import { loadAdminClaims } from '../../lib/adminData'
import { useFetch } from '../../lib/useFetch'
import { formatDate, formatInstant } from '../../lib/format'
import PageHeader from '../../components/ui/PageHeader'
import SegmentedControl from '../../components/ui/SegmentedControl'
import EmptyState from '../../components/ui/EmptyState'
import Alert from '../../components/ui/Alert'
import Button from '../../components/ui/Button'
import Skeleton from '../../components/ui/Skeleton'
import StatusBadge from '../../components/ui/StatusBadge'
import TextArea from '../../components/ui/TextArea'
import Modal from '../../components/ui/Modal'
import ConfirmDialog from '../../components/ui/ConfirmDialog'
import LoadFailed from '../../components/admin/LoadFailed'

const FILTERS = [
  { value: '', label: 'All' },
  { value: 'PENDING', label: 'Pending' },
  { value: 'APPROVED', label: 'Approved' },
  { value: 'REJECTED', label: 'Rejected' },
]

const REASON_MAX = 1000
const ROW = 'grid gap-x-4 gap-y-1 px-4 py-3 sm:grid-cols-[5rem_1fr_1fr_7rem_9rem] sm:items-center'

function ClaimDetails({ claim, item, onClose, onApprove, onReject }) {
  return (
    <Modal title={`Claim ${claim.code}`} onClose={onClose} wide>
      <div className="mb-4 flex flex-wrap items-center gap-3">
        <StatusBadge status={claim.status} kind="claim" />
        <span className="text-sm text-muted">Submitted {formatDate(claim.claimDate)}</span>
      </div>

      <dl className="space-y-4 text-sm">
        <div>
          <dt className="font-medium">Item</dt>
          <dd className="mt-0.5 text-muted">
            <Link to={`/items/${claim.itemCode}`} className="text-brand hover:underline">
              {item?.name ?? claim.itemCode}
            </Link>
            {item && <> ({claim.itemCode}, {item.category}, {item.location})</>}
          </dd>
        </div>
        <div>
          <dt className="font-medium">Claimant</dt>
          <dd className="mt-0.5 text-muted">{claim.claimantName}</dd>
        </div>
        <div>
          <dt className="font-medium">Contact</dt>
          <dd className="mt-0.5 flex items-center gap-1.5 text-muted">
            <Lock className="size-3.5 shrink-0" aria-hidden="true" />
            <span className="break-words">{claim.claimantContact}</span>
          </dd>
        </div>
        <div>
          <dt className="font-medium">Proof of ownership</dt>
          <dd className="mt-0.5 whitespace-pre-line break-words text-muted">{claim.proofDescription}</dd>
        </div>
      </dl>

      {claim.status === 'APPROVED' && (
        <p className="mt-4 rounded-lg bg-success-soft p-3 text-sm text-success">
          Approved on {formatInstant(claim.reviewedAt)}.
        </p>
      )}
      {claim.status === 'REJECTED' && (
        <div className="mt-4 rounded-lg bg-danger-soft p-3 text-sm text-danger">
          <p className="font-semibold">Rejected on {formatInstant(claim.reviewedAt)}</p>
          <p className="mt-1 whitespace-pre-line break-words">Reason: {claim.rejectionReason}</p>
        </div>
      )}

      {claim.status === 'PENDING' && (
        <div className="mt-6 flex flex-wrap justify-end gap-3">
          <Button variant="danger" onClick={onReject}>Reject…</Button>
          <Button onClick={onApprove}>Approve…</Button>
        </div>
      )}
    </Modal>
  )
}

export default function AdminClaims() {
  const [filter, setFilter] = useState('')
  const [selected, setSelected] = useState(null)   // claim code being viewed
  const [action, setAction] = useState(null)       // 'approve' | 'reject'
  const [reason, setReason] = useState('')
  const [reasonError, setReasonError] = useState('')
  const [busy, setBusy] = useState(false)
  const [actionError, setActionError] = useState('')
  const [notice, setNotice] = useState('')

  const { loading, data, error, status, retry } = useFetch((signal) => loadAdminClaims(filter, signal), [filter])
  const claims = data?.claims ?? []
  const claim = claims.find((c) => c.code === selected)

  function changeFilter(value) {
    setFilter(value)
    setSelected(null)
  }

  function openAction(kind) {
    setAction(kind)
    setReason('')
    setReasonError('')
    setActionError('')
  }

  function closeAction() {
    if (!busy) setAction(null)
  }

  async function submitAction() {
    if (action === 'reject' && !reason.trim()) {
      setReasonError('Enter a reason. The claimant will see it.')
      return
    }

    setBusy(true)
    setActionError('')
    try {
      if (action === 'approve') await api.admin.approve(claim.code)
      else await api.admin.reject(claim.code, reason.trim())
      setNotice(`Claim ${claim.code} was ${action === 'approve' ? 'approved' : 'rejected'}.`)
      setAction(null)
      setSelected(null)
      retry()
    } catch (err) {
      // 403 own claim, 409 already decided, 400 bad reason: the server says why.
      setActionError(err.message)
      if (err.status === 409) retry()
    } finally {
      setBusy(false)
    }
  }

  return (
    <>
      <PageHeader title="Claim review">
        Approve a claim when the proof matches, or reject it with a reason the claimant can read.
      </PageHeader>

      {notice && <div className="mb-6"><Alert tone="success">{notice}</Alert></div>}

      <div className="mb-6">
        <SegmentedControl label="Claim status" options={FILTERS} value={filter} onChange={changeFilter} />
      </div>

      {error ? (
        <LoadFailed error={error} status={status} onRetry={retry} />
      ) : loading ? (
        <div className="space-y-2" role="status" aria-label="Loading claims">
          {[0, 1, 2].map((n) => <Skeleton key={n} className="h-14 w-full" />)}
        </div>
      ) : claims.length === 0 ? (
        <EmptyState icon={ClipboardList} title="No claims here">
          {filter ? 'No claims have this status. Try another filter.' : 'Nobody has submitted a claim yet.'}
        </EmptyState>
      ) : (
        <div className="overflow-hidden rounded-xl border border-line bg-surface shadow-card">
          <div className={`${ROW} hidden border-b border-line bg-surface-2 text-xs font-medium text-muted sm:grid`}>
            <span>Claim</span><span>Item</span><span>Claimant</span><span>Submitted</span><span>Status</span>
          </div>
          <ul className="divide-y divide-line">
            {claims.map((c) => (
              <li key={c.code}>
                <button type="button" onClick={() => { setSelected(c.code); setNotice('') }}
                        className={`${ROW} w-full cursor-pointer text-left text-sm hover:bg-surface-2`}>
                  <span className="font-semibold tabular-nums">{c.code}</span>
                  <span className="min-w-0 break-words">
                    {data.itemsByCode[c.itemCode]?.name ?? c.itemCode}
                    <span className="text-muted"> ({c.itemCode})</span>
                  </span>
                  <span className="min-w-0 break-words">{c.claimantName}</span>
                  <span className="text-muted">{formatDate(c.claimDate)}</span>
                  <span><StatusBadge status={c.status} kind="claim" /></span>
                </button>
              </li>
            ))}
          </ul>
        </div>
      )}

      {claim && !action && (
        <ClaimDetails claim={claim} item={data.itemsByCode[claim.itemCode]}
                      onClose={() => setSelected(null)}
                      onApprove={() => openAction('approve')}
                      onReject={() => openAction('reject')} />
      )}

      {claim && action === 'approve' && (
        <ConfirmDialog title={`Approve claim ${claim.code}?`} confirmLabel="Approve claim"
                       busy={busy} busyLabel="Approving…" error={actionError}
                       onConfirm={submitAction} onCancel={closeAction}>
          <p>
            {claim.claimantName} will be treated as the owner of {data.itemsByCode[claim.itemCode]?.name ?? claim.itemCode}.
            The item changes to “Claim approved”.
          </p>
        </ConfirmDialog>
      )}

      {claim && action === 'reject' && (
        <ConfirmDialog title={`Reject claim ${claim.code}?`} confirmLabel="Reject claim" danger
                       busy={busy} busyLabel="Rejecting…" error={actionError}
                       onConfirm={submitAction} onCancel={closeAction}>
          <p>The item becomes available for claims again. The claimant sees your reason.</p>
          <TextArea label="Reason for rejection" value={reason} error={reasonError}
                    maxLength={REASON_MAX} counter={`${reason.length}/${REASON_MAX}`}
                    onChange={(event) => { setReason(event.target.value); setReasonError('') }} />
        </ConfirmDialog>
      )}
    </>
  )
}
