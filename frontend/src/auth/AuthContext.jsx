import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { authApi } from '../api/auth.js'
import { setAuthToken, setUnauthorizedHandler } from '../api/client.js'
import { ROLES } from './roles.js'

const STORAGE_KEY = 'gms.token'
const SESSION_ENDED = 'Your session has ended. Please sign in again.'
const AuthContext = createContext(null)

// Keep only the token in this tab. The server supplies the role on every refresh.
export function AuthProvider ({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const [message, setMessage] = useState('')

  const clearSession = useCallback((reason = '') => {
    sessionStorage.removeItem(STORAGE_KEY)
    setAuthToken(null)
    setUser(null)
    setMessage(reason)
  }, [])

  const signIn = useCallback((session) => {
    const teacher = session.role === ROLES.TEACHER && session.studentId == null
    const student = session.role === ROLES.STUDENT &&
      Number.isSafeInteger(session.studentId) && session.studentId > 0
    if (!session.token || (!teacher && !student) || !(Date.parse(session.expiresAt) > Date.now())) {
      throw new Error('The server returned an invalid session.')
    }
    sessionStorage.setItem(STORAGE_KEY, session.token)
    setAuthToken(session.token)
    setUser(session)
    setMessage('')
  }, [])

  useEffect(() => {
    let active = true
    setUnauthorizedHandler(() => clearSession(SESSION_ENDED))

    async function restoreSession () {
      const token = sessionStorage.getItem(STORAGE_KEY)
      if (token) {
        setAuthToken(token)
        const account = await authApi.me()
        if (active) {
          signIn({ ...account, token })
        }
      }
    }

    restoreSession()
      .catch((failure) => {
        if (active) {
          clearSession(failure.status === 401 ? SESSION_ENDED : failure.message)
        }
      })
      .finally(() => {
        if (active) {
          setLoading(false)
        }
      })

    return () => {
      active = false
      setUnauthorizedHandler(null)
    }
  }, [clearSession, signIn])

  // Return to login even if the user leaves a page open without making requests.
  useEffect(() => {
    if (!user) {
      return
    }
    let timer
    const checkExpiry = () => {
      const remaining = Date.parse(user.expiresAt) - Date.now()
      if (remaining <= 0) {
        clearSession(SESSION_ENDED)
      } else {
        // A browser timer accepts at most a signed 32-bit delay.
        timer = setTimeout(checkExpiry, Math.min(remaining, 2147483647))
      }
    }
    checkExpiry()
    return () => clearTimeout(timer)
  }, [user, clearSession])

  const signOut = useCallback(async () => {
    try {
      await authApi.logout()
      clearSession()
    } catch (failure) {
      clearSession(failure.status === 401 ? SESSION_ENDED
        : 'Signed out on this device. The server could not confirm token revocation.')
    }
  }, [clearSession])

  const value = useMemo(() => ({
    user,
    loading,
    message,
    signIn,
    signOut,
    role: user?.role,
    isTeacher: user?.role === ROLES.TEACHER,
    isStudent: user?.role === ROLES.STUDENT,
    studentId: user?.studentId ?? null
  }), [user, loading, message, signIn, signOut])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

// Reads the current user from any page
export function useAuth () {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used inside an AuthProvider')
  }
  return context
}
