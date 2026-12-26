import { Compass } from 'lucide-react'
import EmptyState from '../components/ui/EmptyState'
import Button from '../components/ui/Button'

export default function NotFound() {
  return (
    <div className="mx-auto max-w-2xl px-4 py-20">
      <EmptyState icon={Compass} title="This page does not exist"
                  action={<Button to="/">Back to home</Button>}>
        The link may be old or mistyped.
      </EmptyState>
    </div>
  )
}
