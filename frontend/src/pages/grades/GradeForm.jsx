import { useState } from 'react'
import Field from '../../components/Field.jsx'
import Modal from '../../components/Modal.jsx'
import StatusMessage from '../../components/StatusMessage.jsx'

/**
 * Returns today as yyyy-MM-dd, the format the date input and the backend use.
 *
 * @returns {string} today's date
 */
function today () {
  return new Date().toISOString().slice(0, 10)
}

/**
 * Create and edit form for a grade.
 *
 * @param {{grade?: object, students: Array, subjects: Array, onSubmit: Function, onClose: Function}} props
 *   grade to edit, the two lists feeding the dropdowns, and the callbacks
 * @returns {JSX.Element} the form inside a dialog
 */
export default function GradeForm ({ grade, students, subjects, onSubmit, onClose }) {
  const [values, setValues] = useState(grade
    ? {
        studentId: grade.studentId,
        subjectId: grade.subjectId,
        value: grade.value,
        examDate: grade.examDate,
        observations: grade.observations ?? ''
      }
    : {
        studentId: students[0]?.id ?? '',
        subjectId: subjects[0]?.id ?? '',
        value: 10,
        examDate: today(),
        observations: ''
      })
  const [errors, setErrors] = useState({})
  const [failure, setFailure] = useState('')
  const [saving, setSaving] = useState(false)

  /**
   * Keeps one field of the form in state.
   *
   * @param {string} name field name
   * @returns {Function} the change handler for that input
   */
  const change = (name) => (event) => {
    const raw = event.target.value
    const numeric = ['studentId', 'subjectId', 'value'].includes(name)
    setValues((current) => ({ ...current, [name]: numeric ? Number(raw) : raw }))
  }

  /**
   * Mirrors the backend validation rules in the browser.
   *
   * @returns {boolean} true when the form may be submitted
   */
  const validate = () => {
    const found = {}
    if (!values.studentId) {
      found.studentId = 'Pick a student'
    }
    if (!values.subjectId) {
      found.subjectId = 'Pick a subject'
    }
    if (!values.value || values.value < 1 || values.value > 10) {
      found.value = 'The grade must be between 1 and 10'
    }
    if (!values.examDate) {
      found.examDate = 'Exam date is required'
    } else if (values.examDate > today()) {
      found.examDate = 'The exam date cannot be in the future'
    }
    setErrors(found)
    return Object.keys(found).length === 0
  }

  /**
   * Validates and sends the form.
   *
   * @param {import('react').FormEvent} event the submit event
   */
  const submit = async (event) => {
    event.preventDefault()
    if (!validate()) {
      return
    }
    setSaving(true)
    try {
      await onSubmit({ ...values, observations: values.observations.trim() || null })
    } catch (error) {
      setFailure(error.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <Modal title={grade ? 'Edit grade' : 'Award a grade'} onClose={onClose}>
      <form onSubmit={submit} noValidate>
        <StatusMessage text={failure} onClose={() => setFailure('')} />

        <Field label="Student" error={errors.studentId}>
          <select value={values.studentId} onChange={change('studentId')}>
            {students.map((student) => (
              <option key={student.id} value={student.id}>
                {student.fullName} ({student.registrationNumber})
              </option>
            ))}
          </select>
        </Field>

        <Field label="Subject" error={errors.subjectId}>
          <select value={values.subjectId} onChange={change('subjectId')}>
            {subjects.map((subject) => (
              <option key={subject.id} value={subject.id}>
                {subject.code} - {subject.name}
              </option>
            ))}
          </select>
        </Field>

        <div className="form-row">
          <Field label="Grade" error={errors.value} hint="1 to 10">
            <input type="number" min={1} max={10} value={values.value} onChange={change('value')} />
          </Field>
          <Field label="Exam date" error={errors.examDate}>
            <input type="date" max={today()} value={values.examDate} onChange={change('examDate')} />
          </Field>
        </div>

        <Field label="Observations">
          <input value={values.observations} onChange={change('observations')} maxLength={255}
                 placeholder="Optional" />
        </Field>

        <div className="form-actions">
          <button type="button" className="button button--ghost" onClick={onClose} disabled={saving}>
            Cancel
          </button>
          <button type="submit" className="button" disabled={saving}>
            {saving ? 'Saving...' : 'Save'}
          </button>
        </div>
      </form>
    </Modal>
  )
}
