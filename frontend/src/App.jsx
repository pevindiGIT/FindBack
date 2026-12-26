import { Route, Routes } from 'react-router-dom'
import {
  ClipboardCheck, ClipboardList, LayoutDashboard, Package, PackageSearch, PlusCircle, Settings, UserRound,
} from 'lucide-react'
import PublicLayout from './components/layout/PublicLayout'
import DashboardShell from './components/layout/DashboardShell'
import { GuestOnly, RequireAdmin, RequireAuth } from './components/RouteGuards'
import Landing from './pages/Landing'
import Login from './pages/Login'
import Register from './pages/Register'
import NotFound from './pages/NotFound'
import ItemDetails from './pages/ItemDetails'
import ScrollToTop from './components/ScrollToTop'
import UserOverview from './pages/dashboard/UserOverview'
import AdminOverview from './pages/admin/AdminOverview'
import AdminClaims from './pages/admin/AdminClaims'
import AdminItems from './pages/admin/AdminItems'
import MyItems from './pages/dashboard/MyItems'
import ReportItem from './pages/dashboard/ReportItem'
import MyClaims from './pages/dashboard/MyClaims'
import Profile from './pages/dashboard/Profile'
import AccountSettings from './pages/dashboard/AccountSettings'
import ClaimItem from './pages/ClaimItem'

const USER_NAV = [
  { to: '/dashboard', label: 'Overview', icon: LayoutDashboard, end: true },
  { to: '/dashboard/items', label: 'My items', icon: Package },
  { to: '/dashboard/claims', label: 'My claims', icon: ClipboardList },
  { to: '/dashboard/report', label: 'Report an item', icon: PlusCircle },
  { to: '/dashboard/profile', label: 'Profile', icon: UserRound },
  { to: '/dashboard/settings', label: 'Settings', icon: Settings },
]

const ADMIN_NAV = [
  { to: '/admin', label: 'Overview', icon: LayoutDashboard, end: true },
  { to: '/admin/claims', label: 'Claim review', icon: ClipboardCheck },
  { to: '/admin/items', label: 'All items', icon: PackageSearch },
  { to: '/dashboard/profile', label: 'My account', icon: UserRound },
]

export default function App() {
  return (
    <>
    <ScrollToTop />
    <Routes>
      <Route element={<PublicLayout />}>
        <Route index element={<Landing />} />
        <Route path="items/:code" element={<ItemDetails />} />
        <Route path="*" element={<NotFound />} />
      </Route>

      {/* Needs a login, but keeps the public layout. */}
      <Route element={<RequireAuth />}>
        <Route element={<PublicLayout />}>
          <Route path="items/:code/claim" element={<ClaimItem />} />
        </Route>
      </Route>

      <Route element={<GuestOnly />}>
        <Route path="login" element={<Login />} />
        <Route path="register" element={<Register />} />
      </Route>

      <Route element={<RequireAuth />}>
        <Route path="dashboard" element={<DashboardShell nav={USER_NAV} areaLabel="My account" />}>
          <Route index element={<UserOverview />} />
          <Route path="items" element={<MyItems />} />
          <Route path="claims" element={<MyClaims />} />
          <Route path="report" element={<ReportItem />} />
          <Route path="profile" element={<Profile />} />
          <Route path="settings" element={<AccountSettings />} />
        </Route>
      </Route>

      <Route element={<RequireAdmin />}>
        <Route path="admin" element={<DashboardShell nav={ADMIN_NAV} areaLabel="Administration" />}>
          <Route index element={<AdminOverview />} />
          <Route path="claims" element={<AdminClaims />} />
          <Route path="items" element={<AdminItems />} />
        </Route>
      </Route>
    </Routes>
    </>
  )
}
