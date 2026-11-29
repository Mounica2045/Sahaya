import { Flower2 } from 'lucide-react'

const footerLinks = [
  { label: 'About', href: '#about' },
  { label: 'Explore topics', href: '#explore' },
  { label: 'Learning hub', href: '#learning-hub' },
  { label: 'Government schemes', href: '#schemes' },
  { label: 'Community', href: '#community' },
]

export function Footer() {
  return (
    <footer className="site-footer">
      <div className="container">
        <div className="footer-main">
          <div className="footer-branding">
            <a className="brand" href="#home" aria-label="SAHAYA home">
              <span className="brand-mark"><Flower2 aria-hidden="true" /></span>
              <span className="brand-name">sahaya</span>
            </a>
            <p>Knowledge, confidence and community for the journey ahead.</p>
          </div>
          <nav className="footer-links" aria-label="Footer navigation">
            {footerLinks.map((link) => (
              <a href={link.href} key={link.href}>{link.label}</a>
            ))}
          </nav>
        </div>
        <div className="footer-bottom">
          <span>© SAHAYA</span>
          <span>Learn with care. Choose your own way forward.</span>
        </div>
      </div>
    </footer>
  )
}
