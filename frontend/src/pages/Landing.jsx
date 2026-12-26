import { useState } from 'react'
import { Search } from 'lucide-react'
import Button from '../components/ui/Button'
import BrowseItems from '../components/BrowseItems'
import { useDebounced } from '../lib/hooks'

// Three tags fanned out like a handful of lost-property labels. Decorative.
function TagStack() {
  const tag = 'absolute w-56 overflow-hidden rounded-xl border border-line bg-surface shadow-card'

  return (
    <div className="relative mx-auto hidden h-72 w-72 lg:block" aria-hidden="true">
      {[
        { rotate: '-9deg', top: '1.5rem', left: '0' },
        { rotate: '5deg', top: '3.5rem', left: '2.5rem' },
        { rotate: '-2deg', top: '6rem', left: '1rem' },
      ].map((style, index) => (
        <div key={index} className={tag}
             style={{ transform: `rotate(${style.rotate})`, top: style.top, left: style.left }}>
          <div className="flex items-center gap-2 bg-tag px-3 py-2">
            <span className="size-3 rounded-full border-2 border-tag-ink/60 bg-bg" />
            <span className="h-2.5 w-14 rounded bg-tag-ink/70" />
          </div>
          <div className="space-y-2 p-3">
            <span className="block h-3 w-3/4 rounded bg-surface-2" />
            <span className="block h-2.5 w-full rounded bg-surface-2" />
            <span className="block h-2.5 w-1/2 rounded bg-surface-2" />
          </div>
        </div>
      ))}
    </div>
  )
}

const STEPS = [
  { title: 'Report', text: 'Describe the item and where and when it was lost or found.' },
  {
    title: 'Match',
    text: 'FindBack compares lost and found reports by category, place, date and name.',
  },
  {
    title: 'Claim',
    text: 'Describe something only the owner would know. An admin checks it and arranges the return.',
  },
]

export default function Landing() {
  const [search, setSearch] = useState('')
  const query = useDebounced(search.trim())

  const showResults = (event) => {
    event.preventDefault()
    document.getElementById('browse')?.scrollIntoView({ block: 'start' })
  }

  return (
    <>
      <section className="border-b border-line">
        <div className="mx-auto grid max-w-6xl items-center gap-10 px-4 py-14 sm:px-6 sm:py-20 lg:grid-cols-[1fr_20rem]">
          <div>
            <h1 className="max-w-2xl text-4xl font-bold sm:text-5xl">
              Lost something on campus? Look here first.
            </h1>
            <p className="mt-5 max-w-xl text-lg text-muted">
              Search what students and staff have handed in, or report what you have lost so a
              match can find you.
            </p>

            <form onSubmit={showResults} role="search" className="mt-8 flex max-w-xl gap-2">
              <div className="relative flex-1">
                <label htmlFor="hero-search" className="sr-only">Search items</label>
                <Search className="pointer-events-none absolute left-3.5 top-1/2 size-5 -translate-y-1/2 text-muted"
                        aria-hidden="true" />
                <input
                  id="hero-search"
                  type="search"
                  value={search}
                  onChange={(event) => setSearch(event.target.value)}
                  placeholder="Item, place or description"
                  className="h-12 w-full rounded-lg border border-line bg-surface pl-11 pr-3 placeholder:text-muted hover:border-muted"
                />
              </div>
              <Button type="submit" size="lg">Search</Button>
            </form>

            <div className="mt-6 flex flex-wrap gap-3">
              <Button variant="tag" to="/dashboard/report?type=LOST">Report a lost item</Button>
              <Button variant="secondary" to="/dashboard/report?type=FOUND">Report a found item</Button>
            </div>
          </div>

          <TagStack />
        </div>
      </section>

      <section id="browse" className="scroll-mt-16 mx-auto max-w-6xl px-4 py-14 sm:px-6">
        <h2 className="mb-8 text-3xl font-bold">Reported items</h2>
        <BrowseItems query={query} onClearQuery={() => setSearch('')} />
      </section>

      <section id="how-it-works" className="scroll-mt-16 border-t border-line bg-surface">
        <div className="mx-auto max-w-6xl px-4 py-14 sm:px-6">
          <h2 className="text-3xl font-bold">How it works</h2>
          <ol className="mt-8 grid gap-8 md:grid-cols-3">
            {STEPS.map((step, index) => (
              <li key={step.title}>
                <span className="grid size-9 place-items-center rounded-full bg-tag font-semibold text-tag-ink">
                  {index + 1}
                </span>
                <h3 className="mt-4 text-xl font-semibold">{step.title}</h3>
                <p className="mt-2 text-muted">{step.text}</p>
              </li>
            ))}
          </ol>
        </div>
      </section>
    </>
  )
}
