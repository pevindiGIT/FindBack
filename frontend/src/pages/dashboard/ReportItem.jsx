import { useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { Lock } from 'lucide-react'
import { api } from '../../lib/api'
import { CATEGORIES, COPY, LIMITS, today, validate } from '../../lib/itemForm'
import { useAuth } from '../../context/AuthContext'
import PageHeader from '../../components/ui/PageHeader'
import SegmentedControl from '../../components/ui/SegmentedControl'
import TextField from '../../components/ui/TextField'
import TextArea from '../../components/ui/TextArea'
import SelectField from '../../components/ui/SelectField'
import Button from '../../components/ui/Button'
import Alert from '../../components/ui/Alert'

const TYPES = [
  { value: 'LOST', label: 'I lost something' },
  { value: 'FOUND', label: 'I found something' },
]

// POST /api/items. The route is behind RequireAuth, so a user always exists here.
export default function ReportItem() {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [params, setParams] = useSearchParams()

  // ?type=LOST or ?type=FOUND, so links from the landing page open the right form.
  const type = params.get('type') === 'FOUND' ? 'FOUND' : 'LOST'
  const copy = COPY[type]

  const [values, setValues] = useState({
    name: '', category: '', location: '', eventDate: today(),
    description: '', contact: user?.email ?? '',
  })
  const [errors, setErrors] = useState({})
  const [formError, setFormError] = useState(null)
  const [busy, setBusy] = useState(false)

  const update = (field) => (event) => {
    setValues({ ...values, [field]: event.target.value })
    // Clear the message for a field as soon as the user edits it.
    if (errors[field]) setErrors({ ...errors, [field]: undefined })
  }

  const focusFirstError = (form, problems) => {
    const first = Object.keys(problems).find((field) => problems[field])
    form.elements[first]?.focus()
  }

  const submit = async (event) => {
    event.preventDefault()
    const form = event.currentTarget
    setFormError(null)

    const problems = validate(values)
    setErrors(problems)
    if (Object.keys(problems).length > 0) {
      focusFirstError(form, problems)
      return
    }

    setBusy(true)
    try {
      const created = await api.items.create({
        type,
        name: values.name.trim(),
        category: values.category,
        location: values.location.trim(),
        eventDate: values.eventDate,
        description: values.description.trim(),
        contact: values.contact.trim(),
      })

      // My items loads fresh from the server, so the new item is there.
      navigate('/dashboard/items', { state: { reported: created } })
    } catch (error) {
      const fieldErrors = error.fieldErrors || {}
      setErrors(fieldErrors)
      setFormError(Object.keys(fieldErrors).length
        ? 'Some details need fixing. Check the fields marked below.'
        : error.message)
      focusFirstError(form, fieldErrors)
      setBusy(false)
    }
  }

  return (
    <>
      <PageHeader title={copy.heading}>{copy.intro}</PageHeader>

      <div className="mb-6">
        <SegmentedControl
          label="What are you reporting?"
          options={TYPES}
          value={type}
          onChange={(next) => setParams({ type: next }, { replace: true })}
        />
      </div>

      <form onSubmit={submit} noValidate
            className="max-w-2xl space-y-5 rounded-xl border border-line bg-surface p-5 shadow-card sm:p-7">
        {formError && <Alert title="The item was not reported">{formError}</Alert>}

        <TextField label={copy.name} name="name" required maxLength={LIMITS.name}
                   value={values.name} onChange={update('name')} error={errors.name} />

        <div className="grid gap-5 sm:grid-cols-2">
          <SelectField label="Category" name="category" required placeholder="Choose a category"
                       options={CATEGORIES} value={values.category}
                       onChange={update('category')} error={errors.category} />
          <TextField label={copy.date} name="eventDate" type="date" required max={today()}
                     value={values.eventDate} onChange={update('eventDate')} error={errors.eventDate} />
        </div>

        <TextField label={copy.location} name="location" required maxLength={LIMITS.location}
                   hint="A building, room or area, such as “Main library, second floor”."
                   value={values.location} onChange={update('location')} error={errors.location} />

        <TextArea label={copy.description} name="description" required
                  maxLength={LIMITS.description} hint={copy.descriptionHint}
                  counter={`${values.description.length} / ${LIMITS.description}`}
                  value={values.description} onChange={update('description')}
                  error={errors.description} />

        <div>
          <TextField label="Your contact details" name="contact" required
                     maxLength={LIMITS.contact} autoComplete="email"
                     value={values.contact} onChange={update('contact')} error={errors.contact} />
          {!errors.contact && (
            <p className="mt-1.5 flex items-center gap-1.5 text-sm text-muted">
              <Lock className="size-3.5" aria-hidden="true" /> {copy.contactHint}
            </p>
          )}
        </div>

        <div className="flex flex-wrap gap-3 pt-1">
          <Button type="submit" size="lg" variant={type === 'LOST' ? 'tag' : 'primary'} disabled={busy}>
            {busy ? 'Submitting…' : copy.submit}
          </Button>
          <Button variant="ghost" size="lg" to="/dashboard" disabled={busy}>Cancel</Button>
        </div>
      </form>
    </>
  )
}
