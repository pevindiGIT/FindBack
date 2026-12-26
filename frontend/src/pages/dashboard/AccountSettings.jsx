import { Link } from 'react-router-dom'
import { useTheme } from '../../context/ThemeContext'
import PageHeader from '../../components/ui/PageHeader'
import SegmentedControl from '../../components/ui/SegmentedControl'

const THEMES = [
  { value: 'light', label: 'Light' },
  { value: 'dark', label: 'Dark' },
  { value: 'system', label: 'System' },
]

// The theme choice already persists in localStorage (ThemeContext).
export default function AccountSettings() {
  const { choice, theme, selectTheme } = useTheme()

  return (
    <>
      <PageHeader title="Settings">How FindBack looks on this device.</PageHeader>

      <section className="max-w-2xl rounded-xl border border-line bg-surface p-5 shadow-card sm:p-6">
        <h2 className="text-lg font-semibold">Appearance</h2>
        <p className="mt-1 text-sm text-muted">
          System follows your device and switches with it. Your choice is saved in this browser only.
        </p>
        <div className="mt-4">
          <SegmentedControl label="Theme" options={THEMES} value={choice} onChange={selectTheme} />
        </div>
        <p className="mt-3 text-sm text-muted" aria-live="polite">Showing the {theme} theme now.</p>
      </section>

      <p className="mt-6 text-sm text-muted">
        To change your name, contact details or password, open your{' '}
        <Link to="/dashboard/profile" className="font-medium text-brand hover:underline">profile</Link>.
      </p>
    </>
  )
}
