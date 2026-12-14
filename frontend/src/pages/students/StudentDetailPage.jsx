import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { studentsApi } from '../../api/students.js'
import { useAuth } from '../../auth/AuthContext.jsx'
import Avatar from '../../components/Avatar.jsx'
import EmptyState from '../../components/EmptyState.jsx'
import GradeBadge from '../../components/GradeBadge.jsx'
import StatCard from '../../components/StatCard.jsx'
import StatusMessage from '../../components/StatusMessage.jsx'

// Detail page of one student with the list of their grades.
// A signed in student lands here on their own record, so the links back to the
// list of everybody are left out for them.
export default function StudentDetailPage () {
  const { id } = useParams()
  const { isStudent } = useAuth()
  const [student, setStudent] = useState(null)
  const [grades, setGrades] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    const load = async () => {
      setLoading(true)
      try {
        const [loadedStudent, loadedGrades] = await Promise.all([
          studentsApi.get(id),
          studentsApi.grades(id)
        ])
        if (active) {
          setStudent(loadedStudent)
          setGrades(loadedGrades)
          setError('')
        }
      } catch (failure) {
        if (active) {
          setError(failure.message)
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    load()
    return () => { active = false }
  }, [id])

  const average = grades.length
    ? (grades.reduce((sum, grade) => sum + grade.value, 0) / grades.length).toFixed(2)
    : null

  const credits = grades
    .filter((grade) => grade.passing)
    .reduce((sum, grade) => sum + grade.credits, 0)

  const failing = grades.filter((grade) => !grade.passing).length

  if (loading) {
    return <p className="loading">Loading student...</p>
  }

  if (error) {
    return (
      <section>
        <StatusMessage text={error} />
        {!isStudent && <Link className="link" to="/students">Back to the student list</Link>}
      </section>
    )
  }

  return (
    <section>
      <div className="page-head">
        <div className="person">
          <Avatar name={student.fullName} large />
          <div>
            <h2>{student.fullName}</h2>
            <p className="page-head__sub">
              {student.registrationNumber} &middot; year {student.studyYear} &middot; {student.email}
            </p>
          </div>
        </div>
        {!isStudent && <Link className="button button--ghost" to="/students">Back</Link>}
      </div>

      <div className="stat-row">
        <StatCard label="Grades" value={grades.length} />
        <StatCard label="Average" value={average ?? '-'} tone="good" />
        <StatCard label="Credits earned" value={credits} />
        <StatCard label="Failing" value={failing} tone={failing ? 'warn' : 'plain'} />
      </div>

      <h3 className="section-title">Grades</h3>

      {grades.length === 0 && (
        <EmptyState
          title="No grades yet"
          hint={isStudent ? 'Nothing has been recorded for you yet.' : 'Award one from the Grades page.'}
        />
      )}

      {grades.length > 0 && (
        <div className="panel">
          <table className="table">
            <thead>
              <tr>
                <th>Subject</th>
                <th>Code</th>
                <th>Credits</th>
                <th>Grade</th>
                <th>Exam date</th>
                <th>Observations</th>
              </tr>
            </thead>
            <tbody>
              {grades.map((grade) => (
                <tr key={grade.id}>
                  <td className="person__name">{grade.subjectName}</td>
                  <td><span className="chip chip--code">{grade.subjectCode}</span></td>
                  <td className="table__num">{grade.credits}</td>
                  <td><GradeBadge value={grade.value} passing={grade.passing} /></td>
                  <td className="mono">{grade.examDate}</td>
                  <td className="muted">{grade.observations || '-'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
