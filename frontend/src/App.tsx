import { useEffect, useState } from 'react'
import { MotionConfig } from 'framer-motion'
import { api, type AuthResult, type Profile } from './lib/api'
import { AboutSection } from './components/AboutSection'
import { AwarenessCategories } from './components/AwarenessCategories'
import { CommunitySection } from './components/CommunitySection'
import { FeaturedResources } from './components/FeaturedResources'
import { Footer } from './components/Footer'
import { Header } from './components/Header'
import { HeroSection } from './components/HeroSection'
import { LoginDialog } from './components/LoginDialog'
import { Platform } from './components/Platform'
import { SchemesSection } from './components/SchemesSection'
import './App.css'

function App() {
  const [isLoginOpen, setIsLoginOpen] = useState(false)
  const [token, setToken] = useState(() => sessionStorage.getItem('sahaya.accessToken'))
  const [user, setUser] = useState<Profile | null>(null)
  const [authNotice, setAuthNotice] = useState('')
  const [page, setPage] = useState(() => {
    const hash = window.location.hash.slice(1)
    return ['dashboard', 'learning', 'schemes', 'community-hub', 'admin'].includes(hash) ? hash : 'home'
  })

  useEffect(() => {
    if (!token) return
    let active = true
    api<Profile>('/api/auth/profile', token).then((profile) => {
      if (active) setUser(profile)
    }).catch(() => {
      if (active) {
        sessionStorage.removeItem('sahaya.accessToken')
        setToken(null)
        setUser(null)
      }
    })
    return () => { active = false }
  }, [token])

  useEffect(() => {
    const syncPage = () => {
      const hash = window.location.hash.slice(1)
      setPage(['dashboard', 'learning', 'schemes', 'community-hub', 'admin'].includes(hash) ? hash : 'home')
    }
    window.addEventListener('popstate', syncPage)
    window.addEventListener('hashchange', syncPage)
    return () => {
      window.removeEventListener('popstate', syncPage)
      window.removeEventListener('hashchange', syncPage)
    }
  }, [])

  function navigate(view: string) {
    setAuthNotice('')
    setPage(view)
    window.history.pushState(null, '', view === 'home' ? '#home' : `#${view}`)
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  function authenticated(result: AuthResult) {
    sessionStorage.setItem('sahaya.accessToken', result.accessToken)
    setToken(result.accessToken)
    setUser(result.user)
  }

  async function logout() {
    if (token) {
      try {
        await api('/api/auth/logout', token, { method: 'POST' })
      } catch (reason) {
        setAuthNotice(reason instanceof Error
          ? `Signed out on this device. The server could not revoke this token: ${reason.message}`
          : 'Signed out on this device, but the server could not revoke the token.')
      } finally {
        sessionStorage.removeItem('sahaya.accessToken')
        setToken(null)
        setUser(null)
        navigate('home')
      }
    }
  }

  return (
    <MotionConfig reducedMotion="user">
      <a className="skip-link" href="#main-content">Skip to content</a>
      <Header onLoginClick={() => setIsLoginOpen(true)} onNavigate={navigate} user={user} onLogout={() => void logout()} />
      {authNotice && <p className="container form-error" role="alert">{authNotice}</p>}
      <main id="main-content" key={page}>
        {page === 'home' ? (
          <>
            <HeroSection />
            <AboutSection />
            <AwarenessCategories />
            <FeaturedResources />
            <SchemesSection />
            <CommunitySection />
          </>
        ) : (
          <Platform page={page as 'dashboard' | 'learning' | 'schemes' | 'community-hub' | 'admin'}
            user={user} token={token} onSignIn={() => setIsLoginOpen(true)} onNavigate={navigate} />
        )}
      </main>
      <Footer />
      <LoginDialog open={isLoginOpen} onClose={() => setIsLoginOpen(false)} onAuthenticated={authenticated} />
    </MotionConfig>
  )
}

export default App
