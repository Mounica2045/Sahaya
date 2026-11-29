import { useState } from 'react'
import { Flower2, Menu, X } from 'lucide-react'
import type { Profile } from '../lib/api'

const links = [
  { label: 'Home', href: '#home' },
  { label: 'About', href: '#about' },
  { label: 'Explore', href: '#explore', view: 'learning' },
  { label: 'Learning Hub', href: '#learning-hub', view: 'learning' },
  { label: 'Schemes', href: '#schemes', view: 'schemes' },
  { label: 'Community', href: '#community', view: 'community-hub' },
]

type HeaderProps = {
  onLoginClick: () => void
  onNavigate: (view: string) => void
  user: Profile | null
  onLogout: () => void
}

export function Header({ onLoginClick, onNavigate, user, onLogout }: HeaderProps) {
  const [menuOpen, setMenuOpen] = useState(false)

  const closeMenu = () => setMenuOpen(false)
  const moduleLink = (label: string, view: string) => (
    <a className="nav-link" href={`#${view}`} key={view} onClick={(event) => {
      event.preventDefault()
      closeMenu()
      onNavigate(view)
    }}>
      {label}
    </a>
  )
  const renderLinks = () => links.map((link, index) => (
    <a
      aria-current={index === 0 ? 'page' : undefined}
      className="nav-link"
      href={link.href}
      key={link.href}
      onClick={(event) => {
        closeMenu()
        if (link.view) {
          event.preventDefault()
          onNavigate(link.view)
        }
      }}
    >
      {link.label}
    </a>
  ))

  return (
    <header className="site-header" id="home">
      <div className="container nav-shell">
        <a className="brand" href="#home" aria-label="SAHAYA home" onClick={closeMenu}>
          <span className="brand-mark"><Flower2 aria-hidden="true" /></span>
          <span className="brand-name">sahaya</span>
        </a>
        <nav className="desktop-nav" aria-label="Main navigation">
          {renderLinks()}
          {moduleLink('Dashboard', 'dashboard')}
          {moduleLink('Community Hub', 'community-hub')}
          {user?.role === 'ADMIN' && moduleLink('Admin', 'admin')}
          {user
            ? <button className="nav-login" onClick={onLogout} type="button">Sign out</button>
            : <button className="nav-login" onClick={onLoginClick} type="button">Login</button>}
        </nav>
        <button
          aria-expanded={menuOpen}
          aria-label={menuOpen ? 'Close navigation menu' : 'Open navigation menu'}
          className="menu-toggle"
          onClick={() => setMenuOpen((isOpen) => !isOpen)}
          type="button"
        >
          {menuOpen ? <X aria-hidden="true" /> : <Menu aria-hidden="true" />}
        </button>
      </div>
      <nav className="mobile-nav" aria-label="Mobile navigation" data-open={menuOpen}>
        {renderLinks()}
        {moduleLink('Dashboard', 'dashboard')}
        {moduleLink('Community Hub', 'community-hub')}
        {user?.role === 'ADMIN' && moduleLink('Admin', 'admin')}
        {user
          ? <button className="nav-login" onClick={() => { closeMenu(); onLogout() }} type="button">Sign out</button>
          : <button className="nav-login" onClick={() => { closeMenu(); onLoginClick() }} type="button">Login</button>}
      </nav>
    </header>
  )
}
