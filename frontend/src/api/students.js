import { http } from './client.js'

/**
 * Calls against /api/students.
 *
 * Every function maps one to one onto an endpoint of StudentController, so the
 * Swagger page is also the documentation of this module.
 */
export const studentsApi = {
  /**
   * Lists students, optionally filtered.
   *
   * @param {{name?: string, studyYear?: number}} filters search box and year filter
   * @returns {Promise<Array>} the matching students
   */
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

  /**
   * Loads one student.
   *
   * @param {number|string} id identifier of the student
   * @returns {Promise<object>} the student
   */
  get (id) {
    return http.get(`/students/${id}`)
  },

  /**
   * Loads the grades of one student.
   *
   * @param {number|string} id identifier of the student
   * @returns {Promise<Array>} that student's grades
   */
  grades (id) {
    return http.get(`/students/${id}/grades`)
  },

  /**
   * Creates a student.
   *
   * @param {object} payload form values
   * @returns {Promise<object>} the created student
   */
  create (payload) {
    return http.post('/students', payload)
  },

  /**
   * Updates a student.
   *
   * @param {number|string} id identifier of the student
   * @param {object} payload form values
   * @returns {Promise<object>} the updated student
   */
  update (id, payload) {
    return http.put(`/students/${id}`, payload)
  },

  /**
   * Deletes a student together with their grades.
   *
   * @param {number|string} id identifier of the student
   * @returns {Promise<null>} nothing
   */
  remove (id) {
    return http.remove(`/students/${id}`)
  }
}
