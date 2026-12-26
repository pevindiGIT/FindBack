import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import AuthCard from '../components/AuthCard'
import TextField from '../components/ui/TextField'
import Button from '../components/ui/Button'
import Alert from '../components/ui/Alert'
import { useAuth } from '../context/AuthContext'

// Mirrors the backend rules so most mistakes are caught before the request.
function validate({ fullName, email, password }) {
  const errors = {}
  if (!fullName.trim()) errors.fullName = 'Enter your full name.'
  if (!/^\S+@\S+\.\S+$/.test(email.trim())) errors.email = 'Enter a valid email address.'
  if (password.length < 8 || password.length > 72) {
    errors.password = 'Use 8 to 72 characters.'
  }
  return errors
}

export default function Register() {
  const { register } = useAuth()
  const navigate = useNavigate()

  const [form, setForm] = useState({ fullName: '', email: '', password: '' })
  const [fieldErrors, setFieldErrors] = useState({})
  const [error, setError] = useState(null)
  const [busy, setBusy] = useState(false)

  const update = (field) => (event) => setForm({ ...form, [field]: event.target.value })

  const submit = async (event) => {
    event.preventDefault()
    setError(null)

    const problems = validate(form)
    setFieldErrors(problems)
    if (Object.keys(problems).length > 0) return

    setBusy(true)
    try {
      await register(form.fullName.trim(), form.email.trim(), form.password)
      navigate('/dashboard', { replace: true })
    } catch (err) {
      // Show the server's per-field messages when it sends them.
      setFieldErrors(err.fieldErrors || {})
      setError(Object.keys(err.fieldErrors || {}).length ? null : err.message)
      setBusy(false)
    }
  }

  return (
    <AuthCard
      title="Create your account"
      subtitle="It takes a minute. You need an account to report an item or make a claim."
      footer={<>Already registered? <Link to="/login" className="font-medium text-brand underline">Sign in</Link></>}
    >
      <form onSubmit={submit} className="space-y-4" noValidate>
        {error && <Alert>{error}</Alert>}

        <TextField label="Full name" autoComplete="name" required
                   value={form.fullName} onChange={update('fullName')} error={fieldErrors.fullName} />
        <TextField label="Email" type="email" autoComplete="email" required
                   value={form.email} onChange={update('email')} error={fieldErrors.email} />
        <TextField label="Password" type="password" autoComplete="new-password" required
                   hint="8 to 72 characters."
                   value={form.password} onChange={update('password')} error={fieldErrors.password} />

        <Button type="submit" size="lg" className="w-full" disabled={busy}>
          {busy ? 'Creating account…' : 'Create account'}
        </Button>
      </form>
    </AuthCard>
  )
}
