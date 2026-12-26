import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import AuthCard from '../components/AuthCard'
import TextField from '../components/ui/TextField'
import Button from '../components/ui/Button'
import Alert from '../components/ui/Alert'
import { useAuth } from '../context/AuthContext'

export default function Login() {
  const { signIn } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState(null)
  const [busy, setBusy] = useState(false)

  const update = (field) => (event) => setForm({ ...form, [field]: event.target.value })

  const submit = async (event) => {
    event.preventDefault()
    setError(null)
    setBusy(true)

    try {
      const user = await signIn(form.email.trim(), form.password)
      // Go back to the page that asked for a sign in, else to the user's own area.
      navigate(location.state?.from || (user.role === 'ADMIN' ? '/admin' : '/dashboard'),
               { replace: true })
    } catch (err) {
      setError(err.message)
      setBusy(false)
    }
  }

  return (
    <AuthCard
      title="Sign in"
      subtitle="Use your FindBack account to report items and track claims."
      footer={<>New to FindBack? <Link to="/register" className="font-medium text-brand underline">Create an account</Link></>}
    >
      <form onSubmit={submit} className="space-y-4" noValidate>
        {error && <Alert>{error}</Alert>}

        <TextField label="Email" type="email" autoComplete="email" required
                   value={form.email} onChange={update('email')} />
        <TextField label="Password" type="password" autoComplete="current-password" required
                   value={form.password} onChange={update('password')} />

        <Button type="submit" size="lg" className="w-full" disabled={busy}>
          {busy ? 'Signing in…' : 'Sign in'}
        </Button>
      </form>
    </AuthCard>
  )
}
