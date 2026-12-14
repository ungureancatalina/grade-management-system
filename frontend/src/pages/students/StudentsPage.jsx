import { useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { studentsApi } from '../../api/students.js'
import Avatar from '../../components/Avatar.jsx'
import ConfirmDialog from '../../components/ConfirmDialog.jsx'
import EmptyState from '../../components/EmptyState.jsx'
import StatCard from '../../components/StatCard.jsx'
import StatusMessage from '../../components/StatusMessage.jsx'
import { useAsyncList } from '../../hooks/useAsyncList.js'
import { useGradeStats } from '../../hooks/useGradeStats.js'
import StudentForm from './StudentForm.jsx'

/**
 * Student list with search, year filter and the full create, edit, delete flow.
 *
 * @returns {JSX.Element} the students page
 */
export default function StudentsPage () {
  const [search, setSearch] = useState('')
  const [studyYear, setStudyYear] = useState('')
  const [editing, setEditing] = useState(null)
  const [creating, setCreating] = useState(false)
  const [deleting, setDeleting] = useState(null)
  const [busy, setBusy] = useState(false)
  const [notice, setNotice] = useState('')

  const filters = useMemo(
    () => ({ name: search.trim(), studyYear: studyYear ? Number(studyYear) : undefined }),
    [search, studyYear]
  )

  const { items, loading, error, reload, setError } = useAsyncList(
    () => studentsApi.list(filters),
    [filters.name, filters.studyYear]
  )

  const stats = useGradeStats()

  /**
   * Reads the arithmetic mean of one student out of the tally the stats hook
   * built, so the table needs no extra request per row.
   *
   * @param {number} studentId identifier of the student
   * @returns {string} the average with two decimals, or a dash
   */
  const averageOf = (studentId) => {
    const tally = stats.byStudent.get(studentId)
    return tally && tally.count ? (tally.sum / tally.count).toFixed(2) : '-'
  }

  /**
   * Stores a new student and refreshes the list.
   *
   * @param {object} values form values
   */
  const create = async (values) => {
    await studentsApi.create(values)
    setCreating(false)
    setNotice('Student added')
    reload()
  }

  /**
   * Saves the student currently being edited.
   *
   * @param {object} values form values
   */
  const update = async (values) => {
    await studentsApi.update(editing.id, values)
    setEditing(null)
    setNotice('Student updated')
    reload()
  }

  /** Deletes the student held in the confirmation dialog. */
  const confirmDelete = async () => {
    setBusy(true)
    try {
      await studentsApi.remove(deleting.id)
      setDeleting(null)
      setNotice('Student deleted')
      reload()
    } catch (failure) {
      setError(failure.message)
      setDeleting(null)
    } finally {
      setBusy(false)
    }
  }

  return (
    <section>
      <div className="page-head">
        <div>
          <h2>Students</h2>
          <p className="page-head__sub">
            {items.length} student{items.length === 1 ? '' : 's'} listed,
            {' '}{stats.total} grade{stats.total === 1 ? '' : 's'} recorded
          </p>
        </div>
        <button type="button" className="button" onClick={() => setCreating(true)}>
          Add student
        </button>
      </div>

      <div className="stat-row">
        <StatCard label="Students" value={items.length} />
        <StatCard label="Grades" value={stats.total} />
        <StatCard label="Average" value={stats.average} tone="good" />
        <StatCard label="Failing" value={stats.failing} tone={stats.failing ? 'warn' : 'plain'} />
      </div>

      <StatusMessage text={error} onClose={() => setError('')} />
      <StatusMessage kind="success" text={notice} onClose={() => setNotice('')} />

      <div className="toolbar">
        <input
          className="toolbar__search"
          placeholder="Search by first or last name"
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />
        <select value={studyYear} onChange={(event) => setStudyYear(event.target.value)}>
          <option value="">All years</option>
          {[1, 2, 3, 4, 5, 6].map((year) => (
            <option key={year} value={year}>Year {year}</option>
          ))}
        </select>
      </div>

      {loading && <p className="loading">Loading students...</p>}

      {!loading && items.length === 0 && (
        <EmptyState
          title="No students found"
          hint={search || studyYear ? 'Try clearing the filters.' : 'Add the first one with the button above.'}
        />
      )}

      {!loading && items.length > 0 && (
        <div className="panel">
          <table className="table">
            <thead>
              <tr>
                <th>Student</th>
                <th>Registration</th>
                <th>Year</th>
                <th>Grades</th>
                <th>Average</th>
                <th aria-label="Actions" />
              </tr>
            </thead>
            <tbody>
              {items.map((student) => (
                <tr key={student.id}>
                  <td>
                    <div className="person">
                      <Avatar name={student.fullName} />
                      <span>
                        <Link className="person__name link" to={`/students/${student.id}`}>
                          {student.fullName}
                        </Link>
                        <span className="person__meta">{student.email}</span>
                      </span>
                    </div>
                  </td>
                  <td className="mono">{student.registrationNumber}</td>
                  <td><span className="chip">Year {student.studyYear}</span></td>
                  <td className="table__num">{student.gradeCount}</td>
                  <td className="table__num">{averageOf(student.id)}</td>
                  <td className="table__actions">
                    <button type="button" className="button button--small button--ghost"
                            onClick={() => setEditing(student)}>
                      Edit
                    </button>
                    <button type="button" className="button button--small button--danger"
                            onClick={() => setDeleting(student)}>
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {creating && <StudentForm onSubmit={create} onClose={() => setCreating(false)} />}
      {editing && <StudentForm student={editing} onSubmit={update} onClose={() => setEditing(null)} />}
      {deleting && (
        <ConfirmDialog
          title="Delete student"
          message={`Delete ${deleting.fullName}? Their ${deleting.gradeCount} grade(s) will be deleted as well.`}
          onConfirm={confirmDelete}
          onCancel={() => setDeleting(null)}
          busy={busy}
        />
      )}
    </section>
  )
}
