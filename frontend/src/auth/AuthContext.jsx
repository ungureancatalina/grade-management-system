import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { authApi } from '../api/auth.js'
import { setAuthToken } from '../api/client.js'
import { ROLES } from './roles.js'

// Who is using the application, and what they are allowed to see.
//
// ============================ FOR PART 2 ============================
// This is the only place the rest of the front end learns about the signed in
// user. No page calls authApi and no page reads the token, so the login can be
// added without touching a single screen.
//
// There is no login page yet, so the application opens as a teacher. To plug
// the real login in:
//   1. replace the body of restoreSession below with  return authApi.me()
//   2. build the login page and have it call signIn with what authApi.login
//      returned
//   3. when restoreSession returns null, show that page instead of the routes
//
// A session is { role, displayName, studentId, token }, where studentId is the
// id of the student for a STUDENT and null for a TEACHER.
// ====================================================================

const STORAGE_KEY = 'gms.session'

// Stand in for a signed in teacher, so the application is usable before the
// login exists. The name is one of the teachers in the seed data.
const DEFAULT_SESSION = {
  role: ROLES.TEACHER,
  displayName: 'Ioan Badarinza',
  studentId: null,
  token: null
}

const AuthContext = createContext(null)

// Reads back the current session. Part 2 replaces this with authApi.me().
async function restoreSession () {
  const stored = window.localStorage.getItem(STORAGE_KEY)
  return stored ? JSON.parse(stored) : DEFAULT_SESSION
}

// Holds the signed in user and hands it to every page below it
export function AuthProvider ({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    restoreSession()
      .then((session) => {
        if (session?.token) {
          setAuthToken(session.token)
        }
        setUser(session)
      })
      .catch(() => setUser(DEFAULT_SESSION))
      .finally(() => setLoading(false))
  }, [])

  // Starts a session. The login page of part 2 calls this with what the server
  // answered, and every page immediately follows the new role.
  const signIn = useCallback((session) => {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(session))
    setAuthToken(session.token ?? null)
    setUser(session)
  }, [])

  // Ends the session and forgets the token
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
    setUser(DEFAULT_SESSION)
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
