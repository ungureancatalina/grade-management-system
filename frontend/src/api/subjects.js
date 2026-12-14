import { http } from './client.js'

/**
 * Calls against /api/subjects.
 */
export const subjectsApi = {
  /**
   * Lists subjects, optionally filtered.
   *
   * @param {{name?: string, semester?: number}} filters search box and semester filter
   * @returns {Promise<Array>} the matching subjects
   */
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

  /**
   * Loads one subject.
   *
   * @param {number|string} id identifier of the subject
   * @returns {Promise<object>} the subject
   */
  get (id) {
    return http.get(`/subjects/${id}`)
  },

  /**
   * Loads the grades recorded for one subject.
   *
   * @param {number|string} id identifier of the subject
   * @returns {Promise<Array>} that subject's grades
   */
  grades (id) {
    return http.get(`/subjects/${id}/grades`)
  },

  /**
   * Creates a subject.
   *
   * @param {object} payload form values
   * @returns {Promise<object>} the created subject
   */
  create (payload) {
    return http.post('/subjects', payload)
  },

  /**
   * Updates a subject.
   *
   * @param {number|string} id identifier of the subject
   * @param {object} payload form values
   * @returns {Promise<object>} the updated subject
   */
  update (id, payload) {
    return http.put(`/subjects/${id}`, payload)
  },

  /**
   * Deletes a subject together with its grades.
   *
   * @param {number|string} id identifier of the subject
   * @returns {Promise<null>} nothing
   */
  remove (id) {
    return http.remove(`/subjects/${id}`)
  }
}
