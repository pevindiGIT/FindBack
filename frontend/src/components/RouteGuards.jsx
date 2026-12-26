import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import Skeleton from './ui/Skeleton'

function Restoring() {
  return (
    <div className="mx-auto max-w-md p-8" role="status" aria-label="Checking your session">
      <Skeleton className="h-8 w-48" />
    </div>
  )
}

// Signed-in users only. Anonymous visitors are sent to sign in and then back.
export function RequireAuth() {
  const { user, restoring } = useAuth()
  const location = useLocation()

  if (restoring) return <Restoring />
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname + location.search }} />
  return <Outlet />
}

// Admins only. A signed-in normal user is sent to their own dashboard.
export function RequireAdmin() {
  const { user, restoring, isAdmin } = useAuth()
  const location = useLocation()

  if (restoring) return <Restoring />
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname + location.search }} />
  if (!isAdmin) return <Navigate to="/dashboard" replace />
  return <Outlet />
}

// Login and register make no sense when already signed in.
export function GuestOnly() {
  const { user, restoring, isAdmin } = useAuth()

  if (restoring) return <Restoring />
  if (user) return <Navigate to={isAdmin ? '/admin' : '/dashboard'} replace />
  return <Outlet />
}
