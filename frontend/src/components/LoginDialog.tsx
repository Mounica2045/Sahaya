import { useEffect, useRef, useState, type FormEvent } from 'react'
import { Flower2, X } from 'lucide-react'
import { api, type AuthResult } from '../lib/api'

type LoginDialogProps = {
  open: boolean
  onClose: () => void
  onAuthenticated: (result: AuthResult) => void
}

export function LoginDialog({ open, onClose, onAuthenticated }: LoginDialogProps) {
  const dialogRef = useRef<HTMLDialogElement>(null)
  const [registerMode, setRegisterMode] = useState(false)
  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    const dialog = dialogRef.current
    if (!dialog) return
    if (open && !dialog.open) dialog.showModal()
    if (!open && dialog.open) dialog.close()
  }, [open])

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setBusy(true)
    try {
      const result = await api<AuthResult>(registerMode ? '/api/auth/register' : '/api/auth/login', null, {
        method: 'POST',
        body: JSON.stringify(registerMode ? { fullName: fullName.trim(), email: email.trim(), password } : {
          email: email.trim(),
          password,
        }),
      })
      onAuthenticated(result)
      setPassword('')
      onClose()
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Unable to authenticate. Please try again.')
    } finally {
      setBusy(false)
    }
  }

  return (
    <dialog
      className="login-dialog"
      ref={dialogRef}
      aria-labelledby="login-heading"
      onClose={onClose}
      onClick={(event) => {
        if (event.target === dialogRef.current) dialogRef.current?.close()
      }}
    >
      <button className="login-close" type="button" aria-label="Close dialog" onClick={() => dialogRef.current?.close()}>
        <X aria-hidden="true" />
      </button>
      <span className="brand-mark"><Flower2 aria-hidden="true" /></span>
      <span className="eyebrow">Your SAHAYA account</span>
      <h2 id="login-heading">{registerMode ? 'Begin your journey.' : 'Welcome back.'}</h2>
      <p>{registerMode ? 'Create a member account to save resources and join community programmes.' : 'Sign in to continue learning and connect with your community.'}</p>
      <form className="stack-form" onSubmit={submit}>
        {registerMode && (
          <label>
            Full name
            <input autoComplete="name" maxLength={120} minLength={2} onChange={(event) => setFullName(event.target.value)} required value={fullName} />
          </label>
        )}
        <label>
          Email address
          <input autoComplete="email" onChange={(event) => setEmail(event.target.value)} required type="email" value={email} />
        </label>
        <label>
          Password
          <input
            autoComplete={registerMode ? 'new-password' : 'current-password'}
            maxLength={72}
            minLength={registerMode ? 12 : 1}
            onChange={(event) => setPassword(event.target.value)}
            required
            type="password"
            value={password}
          />
          {registerMode && <small>Use at least 12 characters.</small>}
        </label>
        {error && <p className="form-error" role="alert">{error}</p>}
        <button className="button button--primary" disabled={busy} type="submit">
          {busy ? 'Please wait…' : registerMode ? 'Create account' : 'Sign in'}
        </button>
      </form>
      <button
        className="text-button"
        onClick={() => {
          setError('')
          setRegisterMode((current) => !current)
        }}
        type="button"
      >
        {registerMode ? 'Already have an account? Sign in' : 'New to SAHAYA? Create an account'}
      </button>
    </dialog>
  )
}
