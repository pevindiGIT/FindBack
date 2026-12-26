import { Monitor, Moon, Sun } from 'lucide-react'
import { useTheme } from '../../context/ThemeContext'

const options = [
  { value: 'light', label: 'Light theme', Icon: Sun },
  { value: 'system', label: 'Match system theme', Icon: Monitor },
  { value: 'dark', label: 'Dark theme', Icon: Moon },
]

export default function ThemeToggle() {
  const { choice, selectTheme } = useTheme()

  return (
    <div role="group" aria-label="Theme"
         className="inline-flex rounded-lg border border-line bg-surface p-0.5">
      {options.map(({ value, label, Icon }) => (
        <button
          key={value}
          type="button"
          title={label}
          aria-label={label}
          aria-pressed={choice === value}
          onClick={() => selectTheme(value)}
          className={
            'grid size-8 cursor-pointer place-items-center rounded-md transition-colors ' +
            (choice === value ? 'bg-brand text-brand-ink' : 'text-muted hover:text-ink')
          }
        >
          <Icon className="size-4" aria-hidden="true" />
        </button>
      ))}
    </div>
  )
}
