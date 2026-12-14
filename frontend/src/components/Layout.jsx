import { NavLink } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext.jsx'

// Application frame: header, navigation and the slot every page renders into.
// The navigation follows the role, so a student is never offered a page that
// lists other people.
export default function Layout ({ children }) {
  const { isStudent, studentId, user } = useAuth()

  return (
    <div className="app">
      <header className="app-header">
        <div className="app-header__inner">
          <div className="app-header__top">
            <div className="app-brand">
              <span className="app-brand__mark">GM</span>
              <div>
                <h1>Grade Management System</h1>
                <p>{isStudent ? 'Your subjects and your grades' : 'Students, subjects and grades'}</p>
              </div>
            </div>

            {/* Part 2 puts the log out button here, next to the name. */}
            <div className="app-account">
              <div className="app-account__who">
                <span className="app-account__name">{user?.displayName}</span>
                <span className="app-account__role">{isStudent ? 'Student' : 'Teacher'}</span>
              </div>
            </div>
          </div>

          <nav className="app-nav">
            {isStudent
              ? <NavLink to={`/students/${studentId}`}>My record</NavLink>
              : <NavLink to="/students">Students</NavLink>}
            <NavLink to="/subjects">{isStudent ? 'My subjects' : 'Subjects'}</NavLink>
            <NavLink to="/grades">{isStudent ? 'My grades' : 'Grades'}</NavLink>
            <NavLink to="/reports">Reports</NavLink>
          </nav>
        </div>
      </header>
      <main className="app-main">{children}</main>
    </div>
  )
}
