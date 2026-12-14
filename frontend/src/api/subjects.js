import { http } from './client.js'

// Calls against /api/subjects
export const subjectsApi = {
  // Lists subjects, optionally filtered
  list (filters = {}) {
    const params = new URLSearchParams()
    if (filters.name) {
      params.set('name', filters.name)
    }
    if (filters.semester) {
      params.set('semester', String(filters.semester))
    }
    const query = params.toString()
    return http.get(`/subjects${query ? `?${query}` : ''}`)
  },

  // Loads one subject
  get (id) {
    return http.get(`/subjects/${id}`)
  },

  // Loads the grades recorded for one subject
  grades (id) {
    return http.get(`/subjects/${id}/grades`)
  },

  // Creates a subject
  create (payload) {
    return http.post('/subjects', payload)
  },

  // Updates a subject
  update (id, payload) {
    return http.put(`/subjects/${id}`, payload)
  },

  // Deletes a subject together with its grades
  remove (id) {
    return http.remove(`/subjects/${id}`)
  }
}
