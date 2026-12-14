import { useEffect, useState } from 'react'
import { gradesApi } from '../api/grades.js'

/**
 * Loads every grade once and derives the figures the stat cards show.
 *
 * The averages computed here are plain arithmetic means over the grades the
 * browser already holds. The proper reports, weighted by credits and computed
 * server side, belong to reports-service and arrive with part 2; this hook is
 * only what the grades service alone can honestly provide.
 *
 * @returns {{total: number, average: string, failing: number, byStudent: Map<number, {sum: number, count: number}>}}
 *   the overall figures plus a per student tally used by the student table
 */
export function useGradeStats () {
  const [stats, setStats] = useState({
    total: 0,
    average: '-',
    failing: 0,
    byStudent: new Map()
  })

  useEffect(() => {
    let active = true

    gradesApi.list()
      .then((grades) => {
        if (!active) {
          return
        }
        const byStudent = new Map()
        let sum = 0
        let failing = 0

        grades.forEach((grade) => {
          sum += grade.value
          if (!grade.passing) {
            failing += 1
          }
          const tally = byStudent.get(grade.studentId) ?? { sum: 0, count: 0 }
          tally.sum += grade.value
          tally.count += 1
          byStudent.set(grade.studentId, tally)
        })

        setStats({
          total: grades.length,
          average: grades.length ? (sum / grades.length).toFixed(2) : '-',
          failing,
          byStudent
        })
      })
      .catch(() => {
        // The stat cards are decoration; a failure here must not break the
        // page, and the list below shows its own error if the API is down.
      })

    return () => { active = false }
  }, [])

  return stats
}
