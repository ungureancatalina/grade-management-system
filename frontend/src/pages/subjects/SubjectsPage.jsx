import { useMemo, useState } from 'react'
import { subjectsApi } from '../../api/subjects.js'
import Avatar from '../../components/Avatar.jsx'
import ConfirmDialog from '../../components/ConfirmDialog.jsx'
import EmptyState from '../../components/EmptyState.jsx'
import StatCard from '../../components/StatCard.jsx'
import StatusMessage from '../../components/StatusMessage.jsx'
import { useAsyncList } from '../../hooks/useAsyncList.js'
import SubjectForm from './SubjectForm.jsx'

/**
 * Subject list with search, semester filter and the create, edit, delete flow.
 *
 * @returns {JSX.Element} the subjects page
 */
export default function SubjectsPage () {
  const [search, setSearch] = useState('')
  const [semester, setSemester] = useState('')
  const [creating, setCreating] = useState(false)
  const [editing, setEditing] = useState(null)
  const [deleting, setDeleting] = useState(null)
  const [busy, setBusy] = useState(false)
  const [notice, setNotice] = useState('')

  const filters = useMemo(
    () => ({ name: search.trim(), semester: semester ? Number(semester) : undefined }),
    [search, semester]
  )

  const { items, loading, error, reload, setError } = useAsyncList(
    () => subjectsApi.list(filters),
    [filters.name, filters.semester]
  )

  const totalCredits = items.reduce((sum, subject) => sum + subject.credits, 0)
  const totalGrades = items.reduce((sum, subject) => sum + subject.gradeCount, 0)

  /**
   * Stores a new subject and refreshes the list.
   *
   * @param {object} values form values
   */
  const create = async (values) => {
    await subjectsApi.create(values)
    setCreating(false)
    setNotice('Subject added')
    reload()
  }

  /**
   * Saves the subject currently being edited.
   *
   * @param {object} values form values
   */
  const update = async (values) => {
    await subjectsApi.update(editing.id, values)
    setEditing(null)
    setNotice('Subject updated')
    reload()
  }

  /** Deletes the subject held in the confirmation dialog. */
  const confirmDelete = async () => {
    setBusy(true)
    try {
      await subjectsApi.remove(deleting.id)
      setDeleting(null)
      setNotice('Subject deleted')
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
          <h2>Subjects</h2>
          <p className="page-head__sub">The courses students can be graded on</p>
        </div>
        <button type="button" className="button" onClick={() => setCreating(true)}>
          Add subject
        </button>
      </div>

      <div className="stat-row">
        <StatCard label="Subjects" value={items.length} />
        <StatCard label="Total credits" value={totalCredits} />
        <StatCard label="Grades recorded" value={totalGrades} />
        <StatCard
          label="Semester 1 / 2"
          value={`${items.filter((s) => s.semester === 1).length} / ${items.filter((s) => s.semester === 2).length}`}
        />
      </div>

      <StatusMessage text={error} onClose={() => setError('')} />
      <StatusMessage kind="success" text={notice} onClose={() => setNotice('')} />

      <div className="toolbar">
        <input
          className="toolbar__search"
          placeholder="Search by name"
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />
        <select value={semester} onChange={(event) => setSemester(event.target.value)}>
          <option value="">Both semesters</option>
          <option value="1">Semester 1</option>
          <option value="2">Semester 2</option>
        </select>
      </div>

      {loading && <p className="loading">Loading subjects...</p>}

      {!loading && items.length === 0 && (
        <EmptyState
          title="No subjects found"
          hint={search || semester ? 'Try clearing the filters.' : 'Add the first one with the button above.'}
        />
      )}

      {!loading && items.length > 0 && (
        <div className="panel">
          <table className="table">
            <thead>
              <tr>
                <th>Subject</th>
                <th>Code</th>
                <th>Credits</th>
                <th>Semester</th>
                <th>Grades</th>
                <th aria-label="Actions" />
              </tr>
            </thead>
            <tbody>
              {items.map((subject) => (
                <tr key={subject.id}>
                  <td>
                    <div className="person">
                      <Avatar name={subject.code} />
                      <span>
                        <span className="person__name">{subject.name}</span>
                        <span className="person__meta">Taught by {subject.teacher}</span>
                      </span>
                    </div>
                  </td>
                  <td><span className="chip chip--code">{subject.code}</span></td>
                  <td className="table__num">{subject.credits}</td>
                  <td><span className="chip">Sem {subject.semester}</span></td>
                  <td className="table__num">{subject.gradeCount}</td>
                  <td className="table__actions">
                    <button type="button" className="button button--small button--ghost"
                            onClick={() => setEditing(subject)}>
                      Edit
                    </button>
                    <button type="button" className="button button--small button--danger"
                            onClick={() => setDeleting(subject)}>
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {creating && <SubjectForm onSubmit={create} onClose={() => setCreating(false)} />}
      {editing && <SubjectForm subject={editing} onSubmit={update} onClose={() => setEditing(null)} />}
      {deleting && (
        <ConfirmDialog
          title="Delete subject"
          message={`Delete ${deleting.name}? Its ${deleting.gradeCount} grade(s) will be deleted as well.`}
          onConfirm={confirmDelete}
          onCancel={() => setDeleting(null)}
          busy={busy}
        />
      )}
    </section>
  )
}
