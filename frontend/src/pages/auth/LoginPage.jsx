import { useState } from 'react'
import { authApi } from '../../api/auth.js'
import { useAuth } from '../../auth/AuthContext.jsx'
import Field from '../../components/Field.jsx'
import StatusMessage from '../../components/StatusMessage.jsx'

// Both roles sign in here. App sends each user to their own home page.
export default function LoginPage () {
  const { signIn, message } = useAuth()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [visible, setVisible] = useState(false)
  const [errors, setErrors] = useState({})
  const [failure, setFailure] = useState(message)
  const [busy, setBusy] = useState(false)

  const submit = async (event) => {
    event.preventDefault()
    setFailure('')
    const found = {}
    if (!username.trim()) {
      found.username = 'Enter your username'
    }
    if (!password.trim()) {
      found.password = 'Enter your password'
    }
    setErrors(found)
    if (Object.keys(found).length || busy) {
      return
    }

    setBusy(true)
    try {
      signIn(await authApi.login(username.trim(), password))
    } catch (error) {
      setFailure(error.message)
      setBusy(false)
    }
  }

  return (
    <main className="login">
      <section className="login__card panel">
        <div className="app-brand">
          <span className="app-brand__mark" aria-hidden="true">GM</span>
          <h1>Grade Management System</h1>
        </div>
        <div className="page-head">
          <div>
            <h2>Sign in</h2>
            <p className="page-head__sub">Use your teacher or student account.</p>
          </div>
        </div>
        <form onSubmit={submit} noValidate>
          <StatusMessage text={failure} onClose={() => setFailure('')} />
          <Field label="Username" error={errors.username}>
            <input name="username" value={username} autoComplete="username" maxLength={80}
                   onChange={(event) => setUsername(event.target.value)}
                   required autoFocus aria-invalid={!!errors.username} disabled={busy} />
          </Field>
          <div className="login__password">
            <Field label="Password" error={errors.password}>
              <input name="password" type={visible ? 'text' : 'password'}
                     value={password} autoComplete="current-password"
                     onChange={(event) => setPassword(event.target.value)}
                     required aria-invalid={!!errors.password} disabled={busy} />
            </Field>
            <button type="button" className="link" onClick={() => setVisible(!visible)}
                    aria-label={visible ? 'Hide password' : 'Show password'}>
              {visible ? 'Hide' : 'Show'}
            </button>
          </div>
          <button type="submit" className="button" disabled={busy}>
            {busy ? 'Signing in...' : 'Sign in'}
          </button>
        </form>
      </section>
    </main>
  )
}
