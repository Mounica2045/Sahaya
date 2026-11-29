import { motion } from 'framer-motion'
import { ArrowRight } from 'lucide-react'

export function AboutSection() {
  return (
    <motion.section
      className="about-section"
      id="about"
      aria-labelledby="about-heading"
      initial={{ opacity: 0, y: 22 }}
      whileInView={{ opacity: 1, y: 0 }}
      viewport={{ once: true, amount: 0.2 }}
      transition={{ duration: 0.55 }}
    >
      <div className="container about-grid">
        <div className="about-heading">
          <span className="eyebrow">About Sahaya</span>
          <h2 className="section-title" id="about-heading">
            A thoughtful place to find your footing.
          </h2>
        </div>
        <div className="about-copy">
          <p className="section-copy">
            SAHAYA brings practical learning, trusted information and community
            opportunities together. Explore at your own pace, find guidance
            that speaks to you and take the next step on your terms.
          </p>
          <a className="text-link" href="#explore">
            Find what matters to you <ArrowRight aria-hidden="true" />
          </a>
        </div>
      </div>
    </motion.section>
  )
}
