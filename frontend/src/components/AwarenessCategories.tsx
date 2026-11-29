import { motion } from 'framer-motion'
import {
  ArrowUpRight,
  Banknote,
  BookOpenCheck,
  HeartPulse,
  Laptop,
  ShieldCheck,
  Scale,
} from 'lucide-react'

const categories = [
  {
    title: "Women's Rights",
    description: 'Understand your rights, protections and where to find trusted guidance.',
    icon: Scale,
  },
  {
    title: 'Education & Skills',
    description: 'Find learning pathways and build skills for the future you choose.',
    icon: BookOpenCheck,
  },
  {
    title: 'Health & Hygiene',
    description: 'Explore clear, respectful information for your health and wellbeing.',
    icon: HeartPulse,
  },
  {
    title: 'Personal Safety',
    description: 'Learn about safety planning, support services and staying informed.',
    icon: ShieldCheck,
  },
  {
    title: 'Financial Literacy',
    description: 'Build confidence with everyday money concepts and resources.',
    icon: Banknote,
  },
  {
    title: 'Digital Literacy',
    description: 'Navigate online tools, digital services and safer internet habits.',
    icon: Laptop,
  },
]

export function AwarenessCategories() {
  return (
    <section className="categories-section" id="explore" aria-labelledby="categories-heading">
      <div className="container">
        <motion.div
          className="section-heading-row"
          initial={{ opacity: 0, y: 18 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.25 }}
          transition={{ duration: 0.5 }}
        >
          <div>
            <span className="eyebrow">Explore your interests</span>
            <h2 className="section-title" id="categories-heading">Knowledge for every part of life.</h2>
          </div>
          <p className="section-copy">
            Start with a topic that matters to you. Every journey is different;
            your learning should be, too.
          </p>
        </motion.div>
        <div className="category-grid">
          {categories.map(({ title, description, icon: Icon }, index) => (
            <motion.a
              className="category-card"
              href="#learning-hub"
              key={title}
              initial={{ opacity: 0, y: 14 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, amount: 0.1 }}
              transition={{ duration: 0.4, delay: index * 0.04 }}
            >
              <span className="category-icon"><Icon aria-hidden="true" /></span>
              <h3>{title}</h3>
              <p>{description}</p>
              <span className="category-arrow">Explore topic <ArrowUpRight aria-hidden="true" /></span>
            </motion.a>
          ))}
        </div>
      </div>
    </section>
  )
}
