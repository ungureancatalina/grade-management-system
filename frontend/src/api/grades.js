import { http } from './client.js'

// Calls against /api/grades
export const gradesApi = {
  // Lists grades, optionally narrowed to one student or one subject
  list (filters = {}) {
    const params = new URLSearchParams()
    if (filters.studentId) {
      params.set('studentId', String(filters.studentId))
    }
    if (filters.subjectId) {
      params.set('subjectId', String(filters.subjectId))
    }
    const query = params.toString()
    return http.get(`/grades${query ? `?${query}` : ''}`)
  },

  // Awards a grade
  create (payload) {
    return http.post('/grades', payload)
  },

  // Updates a grade
  update (id, payload) {
    return http.put(`/grades/${id}`, payload)
  },

  // Deletes a grade
  remove (id) {
    return http.remove(`/grades/${id}`)
  }
}
