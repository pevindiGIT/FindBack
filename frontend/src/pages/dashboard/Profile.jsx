import { useState } from 'react'
import { RefreshCw } from 'lucide-react'
import { api } from '../../lib/api'
import { useAuth } from '../../context/AuthContext'
import { useFetch } from '../../lib/useFetch'
import { formatInstant } from '../../lib/format'
import { LIMITS, validatePassword, validateProfile } from '../../lib/profileForm'
import PageHeader from '../../components/ui/PageHeader'
import TextField from '../../components/ui/TextField'
import Button from '../../components/ui/Button'
import Alert from '../../components/ui/Alert'
import Skeleton from '../../components/ui/Skeleton'

const CARD = 'rounded-xl border border-line bg-surface p-5 shadow-card sm:p-6'

function ProfileForm({ profile }) {
  const { updateUser } = useAuth()
  const [saved, setSaved] = useState(profile)
  const [fullName, setFullName] = useState(profile.fullName)
  const [contact, setContact] = useState(profile.contact ?? '')
  const [errors, setErrors] = useState({})
  const [formError, setFormError] = useState('')
  const [done, setDone] = useState(false)
  const [busy, setBusy] = useState(false)

  const changed = fullName.trim() !== saved.fullName || contact.trim() !== (saved.contact ?? '')

  async function submit(event) {
    event.preventDefault()
    if (busy) return

    const found = validateProfile({ fullName, contact })
    setErrors(found)
    setFormError('')
    setDone(false)
    if (Object.keys(found).length) return

    setBusy(true)
    try {
      const updated = await api.me.updateProfile(fullName.trim(), contact.trim())
      setSaved(updated)
      setFullName(updated.fullName)
      setContact(updated.contact ?? '')
      updateUser(updated)   // the header and dashboard greeting use this
      setDone(true)
    } catch (error) {
      if (error.status === 400 && Object.keys(error.fieldErrors).length) setErrors(error.fieldErrors)
      else setFormError(error.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <form onSubmit={submit} noValidate className={CARD}>
      <h2 className="text-lg font-semibold">Your details</h2>
      <div className="mt-4 space-y-4">
        {done && <Alert tone="success">Your profile was saved.</Alert>}
        {formError && <Alert>{formError}</Alert>}
        <TextField label="Full name" value={fullName} error={errors.fullName} autoComplete="name"
                   maxLength={LIMITS.name} onChange={(e) => setFullName(e.target.value)} />
        <TextField label="Contact (optional)" value={contact} error={errors.contact}
                   maxLength={LIMITS.contact} autoComplete="tel"
                   hint="A phone number or another way to reach you. It is private: only you can see it here."
                   onChange={(e) => setContact(e.target.value)} />
        <TextField label="Email" value={saved.email} readOnly
                   hint="Your email is your sign-in name and can't be changed here." />
      </div>
      <div className="mt-6 flex justify-end">
        <Button type="submit" disabled={busy || !changed}>{busy ? 'Saving…' : 'Save changes'}</Button>
      </div>
    </form>
  )
}

function PasswordForm() {
  const empty = { current: '', next: '', confirm: '' }
  const [values, setValues] = useState(empty)
  const [errors, setErrors] = useState({})
  const [formError, setFormError] = useState('')
  const [done, setDone] = useState(false)
  const [busy, setBusy] = useState(false)

  const set = (key) => (event) => setValues((v) => ({ ...v, [key]: event.target.value }))

  async function submit(event) {
    event.preventDefault()
    if (busy) return

    const found = validatePassword(values)
    setErrors(found)
    setFormError('')
    setDone(false)
    if (Object.keys(found).length) return

    setBusy(true)
    try {
      await api.me.changePassword(values.current, values.next)
      setValues(empty)
      setDone(true)
    } catch (error) {
      if (error.status === 400 && error.fieldErrors.newPassword) setErrors({ next: error.fieldErrors.newPassword })
      else if (error.status === 400 && /current password/i.test(error.message)) setErrors({ current: error.message })
      else setFormError(error.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <form onSubmit={submit} noValidate className={CARD}>
      <h2 className="text-lg font-semibold">Change password</h2>
      <div className="mt-4 space-y-4">
        {done && <Alert tone="success">Your password was changed. Use it the next time you sign in.</Alert>}
        {formError && <Alert>{formError}</Alert>}
        <TextField label="Current password" type="password" autoComplete="current-password"
                   value={values.current} error={errors.current} onChange={set('current')} />
        <TextField label="New password" type="password" autoComplete="new-password"
                   value={values.next} error={errors.next} onChange={set('next')}
                   hint={`${LIMITS.passwordMin} to ${LIMITS.passwordMax} characters.`} />
        <TextField label="Confirm new password" type="password" autoComplete="new-password"
                   value={values.confirm} error={errors.confirm} onChange={set('confirm')} />
      </div>
      <div className="mt-6 flex justify-end">
        <Button type="submit" disabled={busy}>{busy ? 'Changing…' : 'Change password'}</Button>
      </div>
    </form>
  )
}

// GET /api/me, PUT /api/me, POST /api/me/password. Only the signed-in user's own account.
export default function Profile() {
  const { loading, data, error, retry } = useFetch(api.me.profile)

  return (
    <>
      <PageHeader title="Profile">Your account details and password.</PageHeader>

      {error ? (
        <Alert title="Your profile could not be loaded"
               action={
                 <Button variant="secondary" size="sm" onClick={retry}>
                   <RefreshCw className="size-4" aria-hidden="true" /> Try again
                 </Button>
               }>
          {error}
        </Alert>
      ) : loading ? (
        <div className="space-y-4" role="status" aria-label="Loading your profile">
          <Skeleton className="h-64 w-full" /><Skeleton className="h-64 w-full" />
        </div>
      ) : (
        <div className="grid gap-6 lg:grid-cols-2">
          <div className="space-y-6">
            <ProfileForm profile={data} />
            <dl className={`${CARD} grid grid-cols-2 gap-4 text-sm`}>
              <div>
                <dt className="text-muted">Account type</dt>
                <dd className="mt-0.5 font-medium">{data.role === 'ADMIN' ? 'Administrator' : 'Member'}</dd>
              </div>
              <div>
                <dt className="text-muted">Member since</dt>
                <dd className="mt-0.5 font-medium">{formatInstant(data.createdAt)}</dd>
              </div>
            </dl>
          </div>
          <PasswordForm />
        </div>
      )}
    </>
  )
}
