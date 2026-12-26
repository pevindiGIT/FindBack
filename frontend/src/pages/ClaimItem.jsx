import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { ArrowLeft, CalendarDays, Lock, MapPin, PackageX, RefreshCw, ShieldAlert, Tag } from 'lucide-react'
import { api } from '../lib/api'
import { LIMITS, ineligibleReason, validate } from '../lib/claimForm'
import { formatDate } from '../lib/format'
import { useFetch } from '../lib/useFetch'
import { useAuth } from '../context/AuthContext'
import StatusBadge from '../components/ui/StatusBadge'
import TextField from '../components/ui/TextField'
import TextArea from '../components/ui/TextArea'
import EmptyState from '../components/ui/EmptyState'
import Skeleton from '../components/ui/Skeleton'
import Alert from '../components/ui/Alert'
import Button from '../components/ui/Button'

// The item being claimed, so the claimant can check it is the right one.
function ItemSummary({ item }) {
  return (
    <aside className="h-fit rounded-xl border border-line bg-surface p-5 shadow-card">
      <div className="flex flex-wrap items-center gap-2">
        <span className="rounded-md bg-tag px-2.5 py-1 text-sm font-semibold tabular-nums text-tag-ink">
          {item.code}
        </span>
        <StatusBadge status={item.status} />
      </div>
      <h2 className="mt-3 text-xl font-semibold">{item.name}</h2>
      <p className="mt-1 line-clamp-3 text-sm text-muted">{item.description}</p>
      <dl className="mt-4 space-y-2 text-sm">
        <div className="flex items-center gap-2"><dt className="sr-only">Category</dt>
          <Tag className="size-4 shrink-0 text-muted" aria-hidden="true" /><dd>{item.category}</dd></div>
        <div className="flex items-center gap-2"><dt className="sr-only">Found at</dt>
          <MapPin className="size-4 shrink-0 text-muted" aria-hidden="true" /><dd>{item.location}</dd></div>
        <div className="flex items-center gap-2"><dt className="sr-only">Date found</dt>
          <CalendarDays className="size-4 shrink-0 text-muted" aria-hidden="true" /><dd>{formatDate(item.eventDate)}</dd></div>
      </dl>
      <Link to={`/items/${item.code}`} className="mt-4 inline-block text-sm font-medium text-brand hover:underline">
        View full details
      </Link>
    </aside>
  )
}

function ClaimForm({ item, formError, onConflict, onClearConflict }) {
  const { user } = useAuth()
  const navigate = useNavigate()

  const [values, setValues] = useState({
    claimantName: user?.fullName ?? '',
    claimantContact: user?.email ?? '',
    proofDescription: '',
  })
  const [errors, setErrors] = useState({})
  const [message, setMessage] = useState(null)
  const [busy, setBusy] = useState(false)

  const update = (field) => (event) => {
    setValues({ ...values, [field]: event.target.value })
    if (errors[field]) setErrors({ ...errors, [field]: undefined })
  }

  const focusFirstError = (form, problems) => {
    const first = Object.keys(problems).find((field) => problems[field])
    form.elements[first]?.focus()
  }

  const submit = async (event) => {
    event.preventDefault()
    if (busy) return   // a second click while sending does nothing
    const form = event.currentTarget
    setMessage(null)
    onClearConflict()

    const problems = validate(values)
    setErrors(problems)
    if (Object.keys(problems).length > 0) {
      focusFirstError(form, problems)
      return
    }

    setBusy(true)
    try {
      const claim = await api.claims.submit({
        itemCode: item.code,
        claimantName: values.claimantName.trim(),
        claimantContact: values.claimantContact.trim(),
        proofDescription: values.proofDescription.trim(),
      })

      // My claims loads fresh from the server, so the new claim is listed there.
      navigate('/dashboard/claims', { state: { claimed: claim } })
    } catch (error) {
      setBusy(false)

      if (error.status === 401) return   // the session ended: the guard sends the user to sign in
      if (error.status === 404 || error.status === 409) {
        // The item changed or vanished: reload it so the page shows why.
        onConflict(error)
        return
      }

      const fieldErrors = error.fieldErrors || {}
      setErrors(fieldErrors)
      setMessage(Object.keys(fieldErrors).length
        ? 'Some details need fixing. Check the fields marked below.'
        : error.message)
      focusFirstError(form, fieldErrors)
    }
  }

  return (
    <form onSubmit={submit} noValidate
          className="space-y-5 rounded-xl border border-line bg-surface p-5 shadow-card sm:p-7">
      {(message || formError) && (
        <Alert title="The claim was not submitted">{message || formError}</Alert>
      )}

      <TextArea label="How can you show this item is yours?" name="proofDescription" required
                maxLength={LIMITS.proofDescription} rows={6}
                hint="Describe something only the owner would know: marks, contents, where and when you lost it."
                counter={`${values.proofDescription.length} / ${LIMITS.proofDescription}`}
                value={values.proofDescription} onChange={update('proofDescription')}
                error={errors.proofDescription} />

      <TextField label="Your name" name="claimantName" required autoComplete="name"
                 maxLength={LIMITS.claimantName}
                 value={values.claimantName} onChange={update('claimantName')} error={errors.claimantName} />

      <div>
        <TextField label="Your contact details" name="claimantContact" required
                   autoComplete="email" maxLength={LIMITS.claimantContact}
                   value={values.claimantContact} onChange={update('claimantContact')}
                   error={errors.claimantContact} />
        {!errors.claimantContact && (
          <p className="mt-1.5 flex items-start gap-1.5 text-sm text-muted">
            <Lock className="mt-0.5 size-3.5 shrink-0" aria-hidden="true" />
            Private. Only you and the administrators who review claims can see it.
          </p>
        )}
      </div>

      <div className="flex flex-wrap gap-3 pt-1">
        <Button type="submit" size="lg" disabled={busy}>
          {busy ? 'Submitting…' : 'Submit claim'}
        </Button>
        <Button variant="ghost" size="lg" to={`/items/${item.code}`} disabled={busy}>Cancel</Button>
      </div>
    </form>
  )
}

function ClaimPage({ code }) {
  const { loading, data: item, error, status, retry } = useFetch((signal) => api.items.get(code, signal))
  const [conflict, setConflict] = useState(null)

  // 400 (malformed code) and 404 both mean there is no such item.
  const notFound = status === 404 || status === 400
  const reason = item ? ineligibleReason(item) : null

  const onConflict = (apiError) => {
    setConflict(apiError.message)
    retry()
  }

  return (
    <div className="mx-auto max-w-5xl px-4 py-10 sm:px-6">
      <Link to={`/items/${code}`} className="mb-6 inline-flex items-center gap-2 text-sm font-medium text-muted hover:text-ink">
        <ArrowLeft className="size-4" aria-hidden="true" /> Back to the item
      </Link>

      <h1 className="text-3xl font-bold">Claim this item</h1>

      {loading && !item && (
        <div className="mt-8 grid gap-8 lg:grid-cols-[1fr_20rem]" role="status" aria-label="Loading item">
          <Skeleton className="h-96 rounded-xl" />
          <Skeleton className="h-56 rounded-xl" />
        </div>
      )}

      {notFound && (
        <div className="mt-8">
          <EmptyState icon={PackageX} title="This item does not exist"
                      action={<Button to="/#browse">Browse items</Button>}>
            The code may be mistyped, or the item was never reported.
          </EmptyState>
        </div>
      )}

      {error && !notFound && (
        <div className="mt-8">
          <Alert title="The item could not be loaded"
                 action={
                   <Button variant="secondary" size="sm" onClick={retry}>
                     <RefreshCw className="size-4" aria-hidden="true" /> Try again
                   </Button>
                 }>
            {error}
          </Alert>
        </div>
      )}

      {item && (
        <div className="mt-8 grid gap-8 lg:grid-cols-[1fr_20rem]">
          <div>
            {reason ? (
              <EmptyState icon={ShieldAlert} title="This item cannot be claimed"
                          action={
                            item.type === 'LOST'
                              ? <Button variant="tag" to="/dashboard/report?type=FOUND">Report a found item</Button>
                              : <Button variant="secondary" to="/#browse">Browse items</Button>
                          }>
                {conflict && <span className="mb-2 block font-medium text-ink">{conflict}</span>}
                {reason}
              </EmptyState>
            ) : (
              <>
                <p className="mb-6 max-w-prose text-muted">
                  An administrator reviews every claim. If your proof matches, the item is
                  approved for return to you.
                </p>
                <ClaimForm item={item} formError={conflict} onConflict={onConflict}
                           onClearConflict={() => setConflict(null)} />
              </>
            )}
          </div>

          <ItemSummary item={item} />
        </div>
      )}
    </div>
  )
}

// Keyed by code so a different item always starts with a fresh page and form.
export default function ClaimItem() {
  const { code } = useParams()
  return <ClaimPage key={code} code={code} />
}
