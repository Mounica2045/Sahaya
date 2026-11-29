import { motion } from 'framer-motion'
import { ArrowRight, ArrowUpRight, BookOpen, Flower2 } from 'lucide-react'

export function HeroSection() {
  return (
    <section className="hero-section" aria-labelledby="hero-heading">
      <div className="container hero-grid">
        <motion.div
          className="hero-copy"
          initial={{ opacity: 0, y: 18 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.65, ease: 'easeOut' }}
        >
          <span className="eyebrow">A little knowledge. A world of possibility.</span>
          <h1 id="hero-heading">
            Knowledge is the beginning of <em>independence.</em>
          </h1>
          <p>
            Discover opportunities, understand your rights, build confidence
            and take control of your future.
          </p>
          <div className="hero-actions">
            <a className="button button--primary" href="#learning-hub">
              Explore resources <ArrowRight aria-hidden="true" />
            </a>
            <a className="button button--outline" href="#about">
              Start your journey <ArrowUpRight aria-hidden="true" />
            </a>
          </div>
          <div className="hero-note">
            <Flower2 aria-hidden="true" />
            <span>Made for every woman, wherever her journey begins.</span>
          </div>
        </motion.div>

        <motion.div
          className="hero-visual"
          initial={{ opacity: 0, y: 18 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.7, delay: 0.12, ease: 'easeOut' }}
          aria-label="A woman looking confidently toward the future"
          role="img"
        >
          <div className="hero-photo">
            <img
              src="https://images.unsplash.com/photo-1531123897727-8f129e1688ce?auto=format&fit=crop&w=1000&q=85"
              alt=""
              fetchPriority="high"
            />
          </div>
          <div className="photo-stamp" aria-hidden="true">
            <Flower2 />
            <span>Learn. Grow. Lead.</span>
          </div>
          <div className="hero-note-card">
            <span className="hero-note-icon"><BookOpen aria-hidden="true" /></span>
            <span>
              <strong>Your next chapter starts here</strong>
              <span>Knowledge and support, in one place</span>
            </span>
          </div>
        </motion.div>
      </div>
    </section>
  )
}
