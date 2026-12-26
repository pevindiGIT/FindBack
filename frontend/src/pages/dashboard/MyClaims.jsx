import { useLocation } from 'react-router-dom'
import { ClipboardList, RefreshCw } from 'lucide-react'
import { loadClaimsWithItems } from '../../lib/dashboardData'
import { useFetch } from '../../lib/useFetch'
import PageHeader from '../../components/ui/PageHeader'
import EmptyState from '../../components/ui/EmptyState'
import Alert from '../../components/ui/Alert'
import Button from '../../components/ui/Button'
import Skeleton from '../../components/ui/Skeleton'
import ClaimCard from '../../components/ClaimCard'

// GET /api/me/claims: only the signed-in user's own claims.
export default function MyClaims() {
  const { loading, data, error, retry } = useFetch(loadClaimsWithItems)
  // Set by the claim form after a successful submission.
  const justClaimed = useLocation().state?.claimed

  return (
    <>
      <PageHeader title="My claims">
        The claims you made and what was decided. A rejected claim shows the reason.
      </PageHeader>

      {justClaimed && (
        <div className="mb-6">
          <Alert tone="success" title={`Claim ${justClaimed.code} was submitted`}>
            Your claim on {justClaimed.itemCode} is waiting for an administrator to review it.
            You will see the decision here.
          </Alert>
        </div>
      )}

      {error && (
        <Alert title="Your claims could not be loaded"
               action={
                 <Button variant="secondary" size="sm" onClick={retry}>
                   <RefreshCw className="size-4" aria-hidden="true" /> Try again
                 </Button>
               }>
          {error}
        </Alert>
      )}

      {loading && (
        <div className="space-y-5" role="status" aria-label="Loading your claims">
          {Array.from({ length: 2 }, (_, i) => <Skeleton key={i} className="h-56 rounded-xl" />)}
        </div>
      )}

      {data && data.claims.length === 0 && (
        <EmptyState icon={ClipboardList} title="You have not made a claim yet"
                    action={<Button to="/#browse">Browse found items</Button>}>
          If you see something that is yours, open it and claim it.
        </EmptyState>
      )}

      {data && data.claims.length > 0 && (
        <ul className="space-y-5">
          {data.claims.map((claim) => (
            <li key={claim.code}>
              <ClaimCard claim={claim} item={data.itemsByCode[claim.itemCode]} />
            </li>
          ))}
        </ul>
      )}
    </>
  )
}
