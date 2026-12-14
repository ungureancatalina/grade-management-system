import { http } from './client.js'

// Calls against /api/auth, answered by auth-service once part 2 builds it.
// The gateway routes this prefix, so nothing here changes when it arrives.
export const authApi = {
  // Exchanges a username and a password for a token
  login (username, password) {
    return http.post('/auth/login', { username, password })
  },

  // Invalidates the current token on the server
  logout () {
    return http.post('/auth/logout', {})
  },

  // Who the current token belongs to: role, name, and studentId for a student
  me () {
    return http.get('/auth/me')
  }
}
