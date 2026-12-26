import { CircleAlert, CircleCheck, Info } from 'lucide-react'

const tones = {
  danger: { box: 'bg-danger-soft text-danger border-danger/30', Icon: CircleAlert },
  success: { box: 'bg-success-soft text-success border-success/30', Icon: CircleCheck },
  info: { box: 'bg-info-soft text-info border-info/30', Icon: Info },
}

export default function Alert({ tone = 'danger', title, children, action }) {
  const { box, Icon } = tones[tone]

  return (
    <div role={tone === 'danger' ? 'alert' : 'status'}
         className={`flex items-start gap-3 rounded-lg border p-4 ${box}`}>
      <Icon className="mt-0.5 size-5 shrink-0" aria-hidden="true" />
      <div className="min-w-0 flex-1 text-sm">
        {title && <p className="font-semibold">{title}</p>}
        <div className={title ? 'mt-0.5' : ''}>{children}</div>
      </div>
      {action}
    </div>
  )
}
