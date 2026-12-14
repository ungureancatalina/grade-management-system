import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { authApi } from '../api/auth.js'
import { setAuthToken } from '../api/client.js'
import { ROLES } from './roles.js'

// Who is using the application, and what they are allowed to see.
//
// ============================ FOR PART 2 ============================
// This file is the only place the rest of the front end learns about the
// signed in user. Nothing else calls authApi, and no page reads the token.
//
// To plug the real login in, change loadCurrentUser below so it calls
// authApi.me() instead of reading the stand in, and have the login page call
// signIn. Every page keeps working as it is.
// ====================================================================

const STORAGE_KEY = 'gms.currentUser'

const AuthContext = createContext(null)

// Until auth-service exists, the role is chosen in the header and kept here.
// Replace the body of this function with: return authApi.me()
async function loadCurrentUser () {
  const stored = window.localStorage.getItem(STORAGE_KEY)
  if (stored) {
    return JSON.parse(stored)
  }
  return { role: ROLES.TEACHER, displayName: 'Teacher', studentId: null }
}

// Holds the current user and hands it to every page below it
export function AuthProvider ({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    loadCurrentUser()
      .then(setUser)
      .catch(() => setUser({ role: ROLES.TEACHER, displayName: 'Teacher', studentId: null }))
      .finally(() => setLoading(false))
  }, [])

  // Signs a user in. Part 2 calls authApi.login first and passes what it returns.
  const signIn = useCallback((account) => {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(account))
    if (account.token) {
      setAuthToken(account.token)
    }
    setUser(account)
  }, [])

  // Signs the current user out and forgets the token
  const signOut = useCallback(async () => {
    try {
      if (user?.token) {
        await authApi.logout()
      }
    } catch {
      // The token is dropped locally either way.
    }
    window.localStorage.removeItem(STORAGE_KEY)
    setAuthToken(null)
    setUser({ role: ROLES.TEACHER, displayName: 'Teacher', studentId: null })
  }, [user])

  const value = useMemo(() => ({
    user,
    loading,
    signIn,
    signOut,
    role: user?.role ?? ROLES.TEACHER,
    isTeacher: (user?.role ?? ROLES.TEACHER) === ROLES.TEACHER,
    isStudent: user?.role === ROLES.STUDENT,
    // The student the signed in user is; null for a teacher
    studentId: user?.studentId ?? null
  }), [user, loading, signIn, signOut])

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
