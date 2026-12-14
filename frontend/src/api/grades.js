import { http } from './client.js'

/**
 * Calls against /api/grades.
 */
export const gradesApi = {
  /**
   * Lists grades, optionally narrowed to one student or one subject.
   *
   * @param {{studentId?: number, subjectId?: number}} filters the two filters of the page
   * @returns {Promise<Array>} the matching grades
   */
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

  /**
   * Awards a grade.
   *
   * @param {object} payload form values
   * @returns {Promise<object>} the created grade
   */
  create (payload) {
    return http.post('/grades', payload)
  },

  /**
   * Updates a grade.
   *
   * @param {number|string} id identifier of the grade
   * @param {object} payload form values
   * @returns {Promise<object>} the updated grade
   */
  update (id, payload) {
    return http.put(`/grades/${id}`, payload)
  },

  /**
   * Deletes a grade.
   *
   * @param {number|string} id identifier of the grade
   * @returns {Promise<null>} nothing
   */
  remove (id) {
    return http.remove(`/grades/${id}`)
  }
}
