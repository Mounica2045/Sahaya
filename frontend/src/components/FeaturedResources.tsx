import { motion } from 'framer-motion'
import { ArrowUpRight, BookOpen, GraduationCap, Landmark } from 'lucide-react'

const resources = [
  {
    category: 'Rights & support',
    source: 'National Commission for Women',
    title: 'Know where to find support',
    description: 'Explore information and services from the national body working for women’s rights.',
    href: 'https://www.ncw.gov.in/',
    icon: Landmark,
  },
  {
    category: 'Learning',
    source: 'SWAYAM',
    title: 'Keep learning, at your pace',
    description: 'Discover online courses from India’s national learning platform.',
    href: 'https://swayam.gov.in/',
    icon: GraduationCap,
  },
  {
    category: 'Everyday knowledge',
    source: 'SAHAYA learning guide',
    title: 'Make room for your next step',
    description: 'Browse SAHAYA’s learning topics and choose a place to begin.',
    href: '#explore',
    icon: BookOpen,
  },
]

export function FeaturedResources() {
  return (
    <section
      className="resources-section"
      id="learning-hub"
      aria-labelledby="resources-heading"
    >
      <div className="container">
        <div className="section-heading-row">
          <div>
            <span className="eyebrow">The learning hub</span>
            <h2 className="section-title" id="resources-heading">Good places to begin.</h2>
          </div>
          <p className="section-copy">
            A small collection of trusted starting points, chosen to help you
            keep learning and find reliable information.
          </p>
        </div>
        <div className="resource-grid">
          {resources.map(({ category, source, title, description, href, icon: Icon }, index) => (
            <motion.article
              className="resource-card"
              key={title}
              initial={{ opacity: 0, y: 18 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, amount: 0.15 }}
              transition={{ duration: 0.45, delay: index * 0.08 }}
            >
              <div className="resource-topline">
                <span className="resource-type">{category}</span>
                <span>{source}</span>
              </div>
              <div className="resource-art" aria-hidden="true"><Icon /></div>
              <h3>{title}</h3>
              <p>{description}</p>
              <a
                className="text-link"
                href={href}
                target={href.startsWith('http') ? '_blank' : undefined}
                rel={href.startsWith('http') ? 'noreferrer' : undefined}
              >
                {href.startsWith('http') ? 'Visit official resource' : 'Explore topics'}
                <ArrowUpRight aria-hidden="true" />
              </a>
            </motion.article>
          ))}
        </div>
      </div>
    </section>
  )
}
