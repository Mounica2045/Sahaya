import { ArrowUpRight, BadgeCheck, ExternalLink, FileSearch, HandHeart } from 'lucide-react'

const schemes = [
  {
    title: 'One Stop Centre',
    detail: 'Find information about integrated support services.',
    icon: HandHeart,
  },
  {
    title: 'Beti Bachao Beti Padhao',
    detail: 'Explore information about the national campaign.',
    icon: BadgeCheck,
  },
  {
    title: 'Women-focused schemes',
    detail: 'Browse current programmes through the official ministry.',
    icon: FileSearch,
  },
]

const schemesUrl = 'https://wcd.gov.in/schemes'

export function SchemesSection() {
  return (
    <section className="schemes-section" id="schemes" aria-labelledby="schemes-heading">
      <div className="container schemes-grid">
        <div className="schemes-copy">
          <span className="eyebrow">Know your opportunities</span>
          <h2 className="section-title" id="schemes-heading">
            Support can start with knowing what’s available.
          </h2>
          <p className="section-copy">
            Government programmes and eligibility can change. Use these
            examples as a starting point, then check the latest details with
            the official Ministry of Women and Child Development.
          </p>
          <a className="button button--primary" href={schemesUrl} target="_blank" rel="noreferrer">
            Explore official schemes <ArrowUpRight aria-hidden="true" />
          </a>
          <div className="official-note">
            <ExternalLink aria-hidden="true" />
            <span>Opens the Government of India’s Ministry of Women and Child Development website.</span>
          </div>
        </div>
        <div className="scheme-list">
          {schemes.map(({ title, detail, icon: Icon }) => (
            <a
              className="scheme-item"
              href={schemesUrl}
              target="_blank"
              rel="noreferrer"
              key={title}
            >
              <span><Icon aria-hidden="true" /></span>
              <span>
                <strong>{title}</strong>
                <small>{detail}</small>
              </span>
              <ArrowUpRight aria-hidden="true" />
            </a>
          ))}
        </div>
      </div>
    </section>
  )
}
