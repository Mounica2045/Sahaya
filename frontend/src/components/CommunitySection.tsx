import { HeartHandshake, MessageCircleHeart } from 'lucide-react'

export function CommunitySection() {
  return (
    <section className="community-section" id="community" aria-labelledby="community-heading">
      <div className="container">
        <div className="community-panel">
          <div className="community-content">
            <span className="eyebrow">We grow stronger together</span>
            <h2 id="community-heading">Your voice belongs in the conversation.</h2>
            <p>
              Bring a question, share something you’ve learned or explore a
              topic with someone you trust. Small conversations can open
              meaningful doors.
            </p>
            <div className="community-actions">
              <a className="button button--primary" href="#explore">
                Find a conversation starter <MessageCircleHeart aria-hidden="true" />
              </a>
              <a className="button button--outline" href="#about">
                More about SAHAYA <HeartHandshake aria-hidden="true" />
              </a>
            </div>
          </div>
        </div>
      </div>
    </section>
  )
}
