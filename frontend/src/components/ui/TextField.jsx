import { useId } from 'react'

// Label, input, hint and error message wired together for screen readers.
export default function TextField({ label, error, hint, className = '', ...props }) {
  const id = useId()
  const describedBy = [error && `${id}-error`, hint && `${id}-hint`].filter(Boolean).join(' ')

  return (
    <div className={className}>
      <label htmlFor={id} className="mb-1.5 block text-sm font-medium">
        {label}
      </label>
      <input
        id={id}
        aria-invalid={error ? 'true' : undefined}
        aria-describedby={describedBy || undefined}
        className={
          'h-11 w-full rounded-lg border bg-surface px-3.5 text-ink placeholder:text-muted ' +
          (error ? 'border-danger' : 'border-line hover:border-muted')
        }
        {...props}
      />
      {hint && !error && (
        <p id={`${id}-hint`} className="mt-1.5 text-sm text-muted">
          {hint}
        </p>
      )}
      {error && (
        <p id={`${id}-error`} className="mt-1.5 text-sm text-danger">
          {error}
        </p>
      )}
    </div>
  )
}
