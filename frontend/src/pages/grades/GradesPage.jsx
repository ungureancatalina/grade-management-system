import { useEffect, useMemo, useState } from 'react'
import { gradesApi } from '../../api/grades.js'
import { studentsApi } from '../../api/students.js'
import { subjectsApi } from '../../api/subjects.js'
import { useAuth } from '../../auth/AuthContext.jsx'
import Avatar from '../../components/Avatar.jsx'
import ConfirmDialog from '../../components/ConfirmDialog.jsx'
import EmptyState from '../../components/EmptyState.jsx'
import GradeBadge from '../../components/GradeBadge.jsx'
import StatCard from '../../components/StatCard.jsx'
import StatusMessage from '../../components/StatusMessage.jsx'
import { useAsyncList } from '../../hooks/useAsyncList.js'
import GradeForm from './GradeForm.jsx'

// Grade list with filters by student and by subject, plus the create, edit and delete flow.
// A student sees only their own marks, with no filter by person and no actions.
export default function GradesPage () {
  const { isStudent, studentId: ownStudentId } = useAuth()
  const [studentId, setStudentId] = useState('')
  const [subjectId, setSubjectId] = useState('')
  const [students, setStudents] = useState([])
  const [subjects, setSubjects] = useState([])
  const [creating, setCreating] = useState(false)
  const [editing, setEditing] = useState(null)
  const [deleting, setDeleting] = useState(null)
  const [busy, setBusy] = useState(false)
  const [notice, setNotice] = useState('')

  const filters = useMemo(() => ({
    studentId: isStudent ? ownStudentId : (studentId ? Number(studentId) : undefined),
    subjectId: subjectId ? Number(subjectId) : undefined
  }), [isStudent, ownStudentId, studentId, subjectId])

  const { items: loaded, loading, error, reload, setError } = useAsyncList(
    () => isStudent ? studentsApi.grades(ownStudentId) : gradesApi.list(filters),
    [isStudent, filters.studentId, isStudent ? null : filters.subjectId]
  )

  // The API applies only one filter. Keep the student scope and narrow it locally.
  const items = filters.studentId && filters.subjectId
    ? loaded.filter((grade) => grade.subjectId === filters.subjectId)
    : loaded

  // The dropdowns are needed by both the filters and the form, so they are
  // loaded once when the page mounts.
  useEffect(() => {
    if (isStudent) {
      studentsApi.subjects(ownStudentId)
        .then(setSubjects)
        .catch((failure) => setError(failure.message))
      return
    }
    Promise.all([studentsApi.list(), subjectsApi.list()])
      .then(([loadedStudents, loadedSubjects]) => {
        setStudents(loadedStudents)
        setSubjects(loadedSubjects)
      })
      .catch((failure) => setError(failure.message))
  }, [isStudent, ownStudentId, setError])

  const average = items.length
    ? (items.reduce((sum, grade) => sum + grade.value, 0) / items.length).toFixed(2)
    : null
  const failing = items.filter((grade) => !grade.passing).length

  // Awards a grade and refreshes the list
  const create = async (values) => {
    await gradesApi.create(values)
    setCreating(false)
    setNotice('Grade awarded')
    reload()
  }

  // Saves the grade currently being edited
  const update = async (values) => {
    await gradesApi.update(editing.id, values)
    setEditing(null)
    setNotice('Grade updated')
    reload()
  }

  // Deletes the grade held in the confirmation dialog
  const confirmDelete = async () => {
    setBusy(true)
    try {
      await gradesApi.remove(deleting.id)
      setDeleting(null)
      setNotice('Grade deleted')
      reload()
    } catch (failure) {
      setError(failure.message)
      setDeleting(null)
    } finally {
      setBusy(false)
    }
  }

  const canAward = students.length > 0 && subjects.length > 0

  return (
    <section>
      <div className="page-head">
        <div>
          <h2>{isStudent ? 'My grades' : 'Grades'}</h2>
          <p className="page-head__sub">
            {isStudent ? 'Every mark you have received' : 'Marks awarded to students for subjects'}
          </p>
        </div>
        {!isStudent && (
          <button type="button" className="button" onClick={() => setCreating(true)} disabled={!canAward}>
            Award a grade
          </button>
        )}
      </div>

      <div className="stat-row">
        <StatCard label="Grades listed" value={items.length} />
        <StatCard label="Average" value={average ?? '-'} tone="good" />
        <StatCard label="Passing" value={items.filter((grade) => grade.passing).length} />
        <StatCard
          label="Failing"
          value={failing}
          tone={failing ? 'warn' : 'plain'}
        />
      </div>

      <StatusMessage text={error} onClose={() => setError('')} />
      <StatusMessage kind="success" text={notice} onClose={() => setNotice('')} />

      {!isStudent && !canAward && (
        <StatusMessage
          text="Add at least one student and one subject before awarding grades."
        />
      )}

      <div className="toolbar">
        {!isStudent && (
          <select value={studentId} onChange={(event) => setStudentId(event.target.value)}>
            <option value="">All students</option>
            {students.map((student) => (
              <option key={student.id} value={student.id}>{student.fullName}</option>
            ))}
          </select>
        )}
        <select value={subjectId} onChange={(event) => setSubjectId(event.target.value)}>
          <option value="">All subjects</option>
          {subjects.map((subject) => (
            <option key={subject.id} value={subject.id}>{subject.code}</option>
          ))}
        </select>
      </div>

      {loading && <p className="loading">Loading grades...</p>}

      {!loading && items.length === 0 && (
        <EmptyState
          title="No grades found"
          hint={studentId || subjectId
            ? 'Try clearing the filters.'
            : (isStudent ? 'You have not been graded yet.' : 'Award the first one with the button above.')}
        />
      )}

      {!loading && items.length > 0 && (
        <div className="panel">
          <table className="table">
            <thead>
              <tr>
                {!isStudent && <th>Student</th>}
                <th>Subject</th>
                {isStudent && <th>Credits</th>}
                <th>Grade</th>
                <th>Exam date</th>
                <th>Observations</th>
                {!isStudent && <th aria-label="Actions" />}
              </tr>
            </thead>
            <tbody>
              {items.map((grade) => (
                <tr key={grade.id}>
                  {!isStudent && (
                    <td>
                      <div className="person">
                        <Avatar name={grade.studentName} />
                        <span className="person__name">{grade.studentName}</span>
                      </div>
                    </td>
                  )}
                  <td>
                    <span className="chip chip--code">{grade.subjectCode}</span>{' '}
                    {grade.subjectName}
                  </td>
                  {isStudent && <td className="table__num">{grade.credits}</td>}
                  <td><GradeBadge value={grade.value} passing={grade.passing} /></td>
                  <td className="mono">{grade.examDate}</td>
                  <td className="muted">{grade.observations || '-'}</td>
                  {!isStudent && (
                    <td className="table__actions">
                      <button type="button" className="button button--small button--ghost"
                              onClick={() => setEditing(grade)}>
                        Edit
                      </button>
                      <button type="button" className="button button--small button--danger"
                              onClick={() => setDeleting(grade)}>
                        Delete
                      </button>
                    </td>
                  )}
                </tr>
              ))}
              </tbody>
          </table>
        </div>
      )}

      {creating && (
        <GradeForm students={students} subjects={subjects}
                   onSubmit={create} onClose={() => setCreating(false)} />
      )}
      {editing && (
        <GradeForm grade={editing} students={students} subjects={subjects}
                   onSubmit={update} onClose={() => setEditing(null)} />
      )}
      {deleting && (
        <ConfirmDialog
          title="Delete grade"
          message={`Delete the grade ${deleting.value} of ${deleting.studentName} for ${deleting.subjectName}?`}
          onConfirm={confirmDelete}
          onCancel={() => setDeleting(null)}
          busy={busy}
        />
      )}
    </section>
  )
}
