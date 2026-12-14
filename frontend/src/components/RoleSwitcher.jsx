import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { studentsApi } from '../api/students.js'
import { useAuth } from '../auth/AuthContext.jsx'
import { ROLES } from '../auth/roles.js'

// ============================ FOR PART 2 ============================
// Stand in for the login page. It lets the teacher side and the student side
// be used and demonstrated before auth-service exists.
//
// Delete this component and its two CSS rules once the real login works, and
// remove it from Layout. Nothing else depends on it: every page asks useAuth
// for the role, never this control.
// ====================================================================
export default function RoleSwitcher () {
  const { user, signIn } = useAuth()
  const [students, setStudents] = useState([])
  const navigate = useNavigate()

  useEffect(() => {
    studentsApi.list()
      .then(setStudents)
      .catch(() => setStudents([]))
  }, [])

  // Switches between the teacher and one of the students
  const change = (event) => {
    const value = event.target.value
    if (value === ROLES.TEACHER) {
      signIn({ role: ROLES.TEACHER, displayName: 'Teacher', studentId: null })
      navigate('/students')
      return
    }
    const chosen = students.find((student) => String(student.id) === value)
    signIn({
      role: ROLES.STUDENT,
      displayName: chosen ? chosen.fullName : 'Student',
      studentId: Number(value)
    })
    navigate(`/students/${value}`)
  }

  const current = user?.role === ROLES.STUDENT ? String(user.studentId) : ROLES.TEACHER

  return (
    <label className="role-switch" title="Temporary: replaced by the login page in part 2">
      <span className="role-switch__label">Viewing as</span>
      <select value={current} onChange={change}>
        <option value={ROLES.TEACHER}>Teacher</option>
        {students.map((student) => (
          <option key={student.id} value={student.id}>{student.fullName}</option>
        ))}
      </select>
    </label>
  )
}
