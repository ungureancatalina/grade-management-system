import { NavLink } from 'react-router-dom'

/**
 * Application frame: header, navigation and the slot every page renders into.
 *
 * @param {{children: import('react').ReactNode}} props the active page
 * @returns {JSX.Element} the page wrapped in the shared chrome
 */
export default function Layout ({ children }) {
  return (
    <div className="app">
      <header className="app-header">
        <div className="app-header__inner">
          <div className="app-brand">
            <span className="app-brand__mark">GM</span>
            <div>
              <h1>Grade Management System</h1>
              <p>Students, subjects and grades</p>
            </div>
          </div>
          <nav className="app-nav">
            <NavLink to="/students">Students</NavLink>
            <NavLink to="/subjects">Subjects</NavLink>
            <NavLink to="/grades">Grades</NavLink>
            <NavLink to="/reports">Reports</NavLink>
          </nav>
        </div>
      </header>
      <main className="app-main">{children}</main>
      <footer className="app-footer">
        TPJAD project &middot; React front end, Spring Boot services, PostgreSQL
      </footer>
    </div>
  )
}
