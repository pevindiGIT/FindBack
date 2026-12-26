import Modal from './Modal'
import Alert from './Alert'
import Button from './Button'

// "Are you sure?" before a status change. `children` explains the effect.
// `error` is the server's message when the action failed.
export default function ConfirmDialog({
  title, children, confirmLabel, busyLabel = 'Working…', danger = false,
  busy = false, error, onConfirm, onCancel,
}) {
  return (
    <Modal title={title} onClose={onCancel} busy={busy}>
      <form
        noValidate
        onSubmit={(event) => {
          event.preventDefault()
          if (!busy) onConfirm()
        }}
      >
        <div className="space-y-4 text-sm text-muted">{children}</div>
        {error && <div className="mt-4"><Alert>{error}</Alert></div>}
        <div className="mt-6 flex flex-wrap justify-end gap-3">
          <Button variant="secondary" onClick={onCancel} disabled={busy}>Cancel</Button>
          <Button type="submit" variant={danger ? 'danger' : 'primary'} disabled={busy}>
            {busy ? busyLabel : confirmLabel}
          </Button>
        </div>
      </form>
    </Modal>
  )
}
