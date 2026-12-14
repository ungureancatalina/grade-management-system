import { useState } from 'react'
import Field from '../../components/Field.jsx'
import Modal from '../../components/Modal.jsx'
import StatusMessage from '../../components/StatusMessage.jsx'

const EMPTY = {
  firstName: '',
  lastName: '',
  email: '',
  registrationNumber: '',
  studyYear: 1
}

/**
 * Create and edit form for a student.
 *
 * The same component serves both cases: when a student is passed in, the fields
 * start filled and the submit handler sends a PUT, otherwise a POST.
 *
 * @param {{student?: object, onSubmit: Function, onClose: Function}} props
 *   student to edit, the save callback and the close callback
 * @returns {JSX.Element} the form inside a dialog
 */
export default function StudentForm ({ student, onSubmit, onClose }) {
  const [values, setValues] = useState(student
    ? {
        firstName: student.firstName,
        lastName: student.lastName,
        email: student.email,
        registrationNumber: student.registrationNumber,
        studyYear: student.studyYear
      }
    : EMPTY)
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
    setValues((current) => ({
      ...current,
      [name]: name === 'studyYear' ? Number(raw) : raw
    }))
  }

  /**
   * Checks the fields in the browser, mirroring the Bean Validation rules of
   * the backend so the user is told before a request goes out.
   *
   * @returns {boolean} true when the form may be submitted
   */
  const validate = () => {
    const found = {}
    if (!values.firstName.trim()) {
      found.firstName = 'First name is required'
    }
    if (!values.lastName.trim()) {
      found.lastName = 'Last name is required'
    }
    if (!values.email.trim()) {
      found.email = 'E-mail is required'
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(values.email.trim())) {
      found.email = 'E-mail must be a valid address'
    }
    if (!values.registrationNumber.trim()) {
      found.registrationNumber = 'Registration number is required'
    }
    if (!values.studyYear || values.studyYear < 1 || values.studyYear > 6) {
      found.studyYear = 'Study year must be between 1 and 6'
    }
    setErrors(found)
    return Object.keys(found).length === 0
  }

  /**
   * Validates and sends the form, showing the backend message on failure.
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
      await onSubmit(values)
    } catch (error) {
      setFailure(error.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <Modal title={student ? 'Edit student' : 'New student'} onClose={onClose}>
      <form onSubmit={submit} noValidate>
        <StatusMessage text={failure} onClose={() => setFailure('')} />

        <div className="form-row">
          <Field label="First name" error={errors.firstName}>
            <input value={values.firstName} onChange={change('firstName')} maxLength={80} autoFocus />
          </Field>
          <Field label="Last name" error={errors.lastName}>
            <input value={values.lastName} onChange={change('lastName')} maxLength={80} />
          </Field>
        </div>

        <Field label="E-mail" error={errors.email}>
          <input type="email" value={values.email} onChange={change('email')} maxLength={160} />
        </Field>

        <div className="form-row">
          <Field label="Registration number" error={errors.registrationNumber}
                 hint="Unique, for example SDI2026001">
            <input value={values.registrationNumber} onChange={change('registrationNumber')} maxLength={20} />
          </Field>
          <Field label="Study year" error={errors.studyYear}>
            <select value={values.studyYear} onChange={change('studyYear')}>
              {[1, 2, 3, 4, 5, 6].map((year) => (
                <option key={year} value={year}>{year}</option>
              ))}
            </select>
          </Field>
        </div>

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
