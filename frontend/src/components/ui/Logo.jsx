import { Link } from 'react-router-dom'

// A claim tag: the same shape the item cards use.
export function TagMark({ className = 'size-8' }) {
  return (
    <svg viewBox="0 0 32 32" className={className} aria-hidden="true">
      <path fill="var(--brand)"
        d="M4 6a2 2 0 0 1 2-2h12.2a2 2 0 0 1 1.4.6l8 8a2 2 0 0 1 0 2.8l-9.2 9.2a2 2 0 0 1-2.8 0l-8-8A2 2 0 0 1 7 15.2V6z" />
      <circle cx="11" cy="11" r="2.4" fill="var(--tag)" />
    </svg>
  )
}

export default function Logo({ to = '/' }) {
  return (
    <Link to={to} className="inline-flex items-center gap-2 font-display text-xl font-bold tracking-tight">
      <TagMark />
      FindBack
    </Link>
  )
}
