import { useEffect, useState } from 'react'
import { gradesApi } from '../api/grades.js'

// Loads every grade once and derives the figures the stat cards show.
// These are plain averages over what the browser already holds. The weighted
// averages computed on the server belong to reports-service, in part 2.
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
