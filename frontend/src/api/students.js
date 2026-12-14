import { http } from './client.js'

// Calls against /api/students
export const studentsApi = {
  // Lists students, optionally filtered
  list (filters = {}) {
    const params = new URLSearchParams()
    if (filters.name) {
      params.set('name', filters.name)
    }
    if (filters.studyYear) {
      params.set('studyYear', String(filters.studyYear))
    }
    const query = params.toString()
    return http.get(`/students${query ? `?${query}` : ''}`)
  },

  // Loads one student
  get (id) {
    return http.get(`/students/${id}`)
  },

  // Loads the grades of one student
  grades (id) {
    return http.get(`/students/${id}/grades`)
  },

  // Loads the subjects this student has a grade in
  subjects (id) {
    return http.get(`/students/${id}/subjects`)
  },

  // Creates a student
  create (payload) {
    return http.post('/students', payload)
  },

  // Updates a student
  update (id, payload) {
    return http.put(`/students/${id}`, payload)
  },

  // Deletes a student together with their grades
  remove (id) {
    return http.remove(`/students/${id}`)
  }
}
