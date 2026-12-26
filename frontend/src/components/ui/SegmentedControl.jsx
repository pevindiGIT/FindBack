// A small group of mutually exclusive options (like tabs for a filter).
export default function SegmentedControl({ label, options, value, onChange }) {
  return (
    <div role="group" aria-label={label}
         className="inline-flex rounded-lg border border-line bg-surface p-1">
      {options.map((option) => (
        <button
          key={option.value}
          type="button"
          aria-pressed={value === option.value}
          onClick={() => onChange(option.value)}
          className={
            'h-9 cursor-pointer rounded-md px-4 text-sm font-medium transition-colors ' +
            (value === option.value
              ? 'bg-brand text-brand-ink'
              : 'text-muted hover:text-ink')
          }
        >
          {option.label}
        </button>
      ))}
    </div>
  )
}
