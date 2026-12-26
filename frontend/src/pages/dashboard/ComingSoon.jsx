import EmptyState from '../../components/ui/EmptyState'
import PageHeader from '../../components/ui/PageHeader'

// Layout placeholder for pages whose API connection comes in a later phase.
export default function ComingSoon({ title, description, icon }) {
  return (
    <>
      <PageHeader title={title}>{description}</PageHeader>
      <EmptyState icon={icon} title="Not available yet">
        This page is laid out but not connected to the server yet.
      </EmptyState>
    </>
  )
}
