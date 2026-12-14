import { useState } from 'react'
import Field from '../../components/Field.jsx'
import Modal from '../../components/Modal.jsx'
import StatusMessage from '../../components/StatusMessage.jsx'

const EMPTY = { code: '', name: '', teacher: '', credits: 5, semester: 1 }

/**
 * Create and edit form for a subject.
 *
 * @param {{subject?: object, onSubmit: Function, onClose: Function}} props
 *   subject to edit, the save callback and the close callback
 * @returns {JSX.Element} the form inside a dialog
 */
export default function SubjectForm ({ subject, onSubmit, onClose }) {
  const [values, setValues] = useState(subject
    ? {
        code: subject.code,
        name: subject.name,
        teacher: subject.teacher,
        credits: subject.credits,
        semester: subject.semester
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
      [name]: name === 'credits' || name === 'semester' ? Number(raw) : raw
    }))
  }

  /**
   * Mirrors the backend validation rules in the browser.
   *
   * @returns {boolean} true when the form may be submitted
   */
  const validate = () => {
    const found = {}
    if (!values.code.trim()) {
      found.code = 'Code is required'
    }
    if (!values.name.trim()) {
      found.name = 'Name is required'
    }
    if (!values.teacher.trim()) {
      found.teacher = 'Teacher is required'
    }
    if (!values.credits || values.credits < 1 || values.credits > 30) {
      found.credits = 'Credits must be between 1 and 30'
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
      await onSubmit(values)
    } catch (error) {
      setFailure(error.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <Modal title={subject ? 'Edit subject' : 'New subject'} onClose={onClose}>
      <form onSubmit={submit} noValidate>
        <StatusMessage text={failure} onClose={() => setFailure('')} />

        <div className="form-row">
          <Field label="Code" error={errors.code} hint="Unique, for example TPJAD">
            <input value={values.code} onChange={change('code')} maxLength={20} autoFocus />
          </Field>
          <Field label="Credits" error={errors.credits}>
            <input type="number" min={1} max={30} value={values.credits} onChange={change('credits')} />
          </Field>
        </div>

        <Field label="Name" error={errors.name}>
          <input value={values.name} onChange={change('name')} maxLength={160} />
        </Field>

        <div className="form-row">
          <Field label="Teacher" error={errors.teacher}>
            <input value={values.teacher} onChange={change('teacher')} maxLength={160} />
          </Field>
          <Field label="Semester" error={errors.semester}>
            <select value={values.semester} onChange={change('semester')}>
              <option value={1}>1</option>
              <option value={2}>2</option>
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
