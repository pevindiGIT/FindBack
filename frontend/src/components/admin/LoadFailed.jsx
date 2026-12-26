import { RefreshCw } from 'lucide-react'
import Alert from '../ui/Alert'
import Button from '../ui/Button'

// Error panel for admin pages. 401 never shows here: the app signs you out.
export default function LoadFailed({ error, status, onRetry }) {
  if (status === 403) {
    return (
      <Alert title="No admin access"
             action={<Button variant="secondary" size="sm" to="/dashboard">Go to my dashboard</Button>}>
        Your account no longer has the administrator role.
      </Alert>
    )
  }

  return (
    <Alert title="Could not load this page"
           action={
             <Button variant="secondary" size="sm" onClick={onRetry}>
               <RefreshCw className="size-4" aria-hidden="true" /> Try again
             </Button>
           }>
      {error}
    </Alert>
  )
}
