import { useEffect, useRef } from 'react'
import { X } from 'lucide-react'

// A native <dialog>: focus is trapped, Escape closes it, and the page behind
// is inert. Render it only while it should be open.
// While `busy`, Escape and the backdrop do nothing so a request can finish.
export default function Modal({ title, onClose, busy = false, wide = false, children }) {
  const ref = useRef(null)

  useEffect(() => {
    if (!ref.current.open) ref.current.showModal()
  }, [])

  return (
    <dialog
      ref={ref}
      aria-label={title}
      onCancel={(event) => {
        event.preventDefault()
        if (!busy) onClose()
      }}
      onClick={(event) => {
        if (event.target === ref.current && !busy) onClose()
      }}
      className={
        'm-auto max-h-[90vh] w-[calc(100%-2rem)] overflow-y-auto rounded-xl border border-line ' +
        'bg-surface p-0 text-ink shadow-xl backdrop:bg-black/50 ' +
        (wide ? 'max-w-2xl' : 'max-w-md')
      }
    >
      <div className="flex items-start justify-between gap-4 border-b border-line px-5 py-4 sm:px-6">
        <h2 className="text-lg font-semibold">{title}</h2>
        <button type="button" onClick={onClose} disabled={busy} aria-label="Close"
                className="-mr-1.5 grid size-8 cursor-pointer place-items-center rounded-md text-muted hover:bg-surface-2 hover:text-ink disabled:cursor-not-allowed disabled:opacity-60">
          <X className="size-5" aria-hidden="true" />
        </button>
      </div>
      <div className="px-5 py-5 sm:px-6">{children}</div>
    </dialog>
  )
}
