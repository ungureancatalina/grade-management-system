import { http } from './client.js'

// Calls against /api/reports
export const reportsApi = {
  // Loads one student's averages, credits and position
  average (studentId) {
    return http.get(`/reports/students/${studentId}/average`)
  },

  // Summarises the grades of one subject
  statistics (subjectId) {
    return http.get(`/reports/subjects/${subjectId}/statistics`)
  },

  // Counts the grades from 1 to 10 for one subject
  distribution (subjectId) {
    return http.get(`/reports/subjects/${subjectId}/distribution`)
  },

  // Lists graded students in order of weighted average
  ranking () {
    return http.get('/reports/ranking')
  },

  // Loads the figures for the whole class
  overview () {
    return http.get('/reports/overview')
  }
}
