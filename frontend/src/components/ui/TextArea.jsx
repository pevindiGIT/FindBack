import { useId } from 'react'

// Same label / hint / error wiring as TextField, for longer text.
export default function TextArea({ label, error, hint, counter, className = '', ...props }) {
  const id = useId()
  const describedBy = [error && `${id}-error`, hint && `${id}-hint`].filter(Boolean).join(' ')

  return (
    <div className={className}>
      <label htmlFor={id} className="mb-1.5 block text-sm font-medium">{label}</label>
      <textarea
        id={id}
        rows={4}
        aria-invalid={error ? 'true' : undefined}
        aria-describedby={describedBy || undefined}
        className={
          'w-full resize-y rounded-lg border bg-surface px-3.5 py-2.5 text-ink placeholder:text-muted ' +
          (error ? 'border-danger' : 'border-line hover:border-muted')
        }
        {...props}
      />
      <div className="mt-1.5 flex justify-between gap-4 text-sm">
        <div>
          {hint && !error && <p id={`${id}-hint`} className="text-muted">{hint}</p>}
          {error && <p id={`${id}-error`} className="text-danger">{error}</p>}
        </div>
        {counter && <p className="shrink-0 text-muted tabular-nums">{counter}</p>}
      </div>
    </div>
  )
}
