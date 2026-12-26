import { useState } from 'react'
import { Link, NavLink, Outlet } from 'react-router-dom'
import { LayoutDashboard, LogOut, Menu, X } from 'lucide-react'
import Logo from '../ui/Logo'
import Button from '../ui/Button'
import ThemeToggle from '../ui/ThemeToggle'
import { useAuth } from '../../context/AuthContext'

function SiteHeader() {
  const { user, isAdmin, signOut } = useAuth()
  const [open, setOpen] = useState(false)

  const linkClass = ({ isActive }) =>
    'rounded-md px-3 py-2 text-sm font-medium ' +
    (isActive ? 'text-brand' : 'text-muted hover:text-ink')

  return (
    <header className="sticky top-0 z-30 border-b border-line bg-bg/90 backdrop-blur">
      <div className="mx-auto flex h-16 max-w-6xl items-center gap-4 px-4 sm:px-6">
        <Logo />

        <nav aria-label="Main" className="ml-6 hidden items-center gap-1 md:flex">
          <a href="/#browse" className="rounded-md px-3 py-2 text-sm font-medium text-muted hover:text-ink">
            Browse items
          </a>
          <a href="/#how-it-works" className="rounded-md px-3 py-2 text-sm font-medium text-muted hover:text-ink">
            How it works
          </a>
          {user && (
            <NavLink to={isAdmin ? '/admin' : '/dashboard'} className={linkClass}>
              Dashboard
            </NavLink>
          )}
        </nav>

        <div className="ml-auto hidden items-center gap-3 md:flex">
          <ThemeToggle />
          {user ? (
            <Button variant="secondary" size="sm" onClick={signOut}>
              <LogOut className="size-4" aria-hidden="true" /> Sign out
            </Button>
          ) : (
            <>
              <Button variant="ghost" size="sm" to="/login">Sign in</Button>
              <Button size="sm" to="/register">Create account</Button>
            </>
          )}
        </div>

        <button
          type="button"
          className="ml-auto grid size-10 cursor-pointer place-items-center rounded-lg border border-line md:hidden"
          aria-label={open ? 'Close menu' : 'Open menu'}
          aria-expanded={open}
          aria-controls="mobile-menu"
          onClick={() => setOpen(!open)}
        >
          {open ? <X className="size-5" /> : <Menu className="size-5" />}
        </button>
      </div>

      {open && (
        <div id="mobile-menu" className="border-t border-line bg-bg px-4 py-4 md:hidden">
          <nav aria-label="Mobile" className="flex flex-col gap-1" onClick={() => setOpen(false)}>
            <a href="/#browse" className="rounded-md px-3 py-2.5 font-medium">Browse items</a>
            <a href="/#how-it-works" className="rounded-md px-3 py-2.5 font-medium">How it works</a>
            {user ? (
              <>
                <Link to={isAdmin ? '/admin' : '/dashboard'} className="rounded-md px-3 py-2.5 font-medium">
                  <LayoutDashboard className="mr-2 inline size-4" aria-hidden="true" />Dashboard
                </Link>
                <button type="button" onClick={signOut}
                        className="cursor-pointer rounded-md px-3 py-2.5 text-left font-medium">
                  Sign out
                </button>
              </>
            ) : (
              <div className="mt-2 flex gap-2">
                <Button variant="secondary" to="/login" className="flex-1">Sign in</Button>
                <Button to="/register" className="flex-1">Create account</Button>
              </div>
            )}
          </nav>
          <div className="mt-4 flex items-center justify-between border-t border-line pt-4">
            <span className="text-sm text-muted">Theme</span>
            <ThemeToggle />
          </div>
        </div>
      )}
    </header>
  )
}

function SiteFooter() {
  return (
    <footer className="border-t border-line">
      <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-4 px-4 py-8 text-sm text-muted sm:px-6">
        <Logo />
        <p>Campus lost and found, built for students and staff.</p>
      </div>
    </footer>
  )
}

export default function PublicLayout() {
  return (
    <>
      <a href="#main"
         className="sr-only focus:not-sr-only focus:fixed focus:left-4 focus:top-4 focus:z-50 focus:rounded-lg focus:bg-brand focus:px-4 focus:py-2 focus:text-brand-ink">
        Skip to content
      </a>
      <SiteHeader />
      <main id="main"><Outlet /></main>
      <SiteFooter />
    </>
  )
}
