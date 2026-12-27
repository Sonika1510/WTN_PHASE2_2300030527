import { useState } from 'react'
import { Link, NavLink, Outlet } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

const buyerRoles = ['CUSTOMER', 'RETAILER', 'WHOLESALER']

export function AppLayout() {
  const { session, signOut } = useAuth()
  const [menuOpen, setMenuOpen] = useState(false)
  const home = '/'
  const links = session?.role === 'FARMER'
    ? [{ to: '/dashboard', label: 'Overview' }, { to: '/produce', label: 'Browse produce' }, { to: '/farmer/products', label: 'Products' }, { to: '/farmer/stock', label: 'Stock' }, { to: '/farmer/orders', label: 'Orders' }, { to: '/farmer/reports', label: 'Reports' }, { to: '/notifications', label: 'Notifications' }, { to: '/farmer/profile', label: 'Farm profile' }]
    : [{ ...(session ? { to: '/dashboard', label: 'Overview' } : { to: '/produce', label: 'Produce' }) }, ...(session && buyerRoles.includes(session.role) ? [{ to: '/produce', label: 'Browse produce' }, { to: '/cart', label: 'Cart' }, { to: '/orders', label: 'Orders' }] : []), ...(session ? [{ to: '/notifications', label: 'Notifications' }] : [{ to: '/login', label: 'Sign in' }, { to: '/register', label: 'Create account' }])]

  return <div className="site-shell">
    <div className="topline"><div className="site-container topline-inner"><span>Produce trading, direct from Indian farms</span><span className="topline-right">A marketplace for growers and buyers</span></div></div>
    <header className="site-header">
      <div className="site-container header-inner">
        <Link to={home} className="brand" aria-label="Khet Bazaar home"><span className="brand-seal" aria-hidden="true">K</span><span>Khet<span className="brand-light"> Bazaar</span><small>Farm to market</small></span></Link>
        <button className="mobile-menu button button-secondary" aria-expanded={menuOpen} aria-controls="primary-navigation" onClick={() => setMenuOpen((open) => !open)}>Menu</button>
        <nav id="primary-navigation" className={`primary-nav ${menuOpen ? 'nav-open' : ''}`} aria-label="Main navigation">
          {links.map((link) => <NavLink key={link.to} to={link.to} onClick={() => setMenuOpen(false)} className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>{link.label}</NavLink>)}
        </nav>
        <div className="header-account">
          {session ? <><Link className="account-link" to="/profile">{session.name || session.email || session.role}</Link><button className="text-button" onClick={signOut}>Sign out</button></> : <><Link className="account-link" to="/login">Sign in</Link><Link className="button button-primary button-small" to="/register">Join marketplace</Link></>}
        </div>
      </div>
    </header>
    <main className="site-container main-content"><Outlet /></main>
    <footer className="site-footer"><div className="site-container footer-inner"><Link to="/produce" className="footer-brand">Khet Bazaar</Link><span>Built for India’s farms and markets</span><Link to="/produce">Browse produce</Link></div></footer>
  </div>
}
