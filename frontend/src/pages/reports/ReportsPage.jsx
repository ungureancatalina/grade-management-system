import EmptyState from '../../components/EmptyState.jsx'
import StatCard from '../../components/StatCard.jsx'
import { useAuth } from '../../auth/AuthContext.jsx'

// Placeholder for the reports pages.
// A teacher will see the figures for everybody, a student only their own.
export default function ReportsPage () {
  const { isStudent, studentId } = useAuth()

  return (
    <section>
      <div className="page-head">
        <div>
          <h2>{isStudent ? 'My reports' : 'Reports'}</h2>
          <p className="page-head__sub">
            {isStudent
              ? 'Your average, your credits and where you stand'
              : 'Averages, rankings and statistics'}
          </p>
        </div>
      </div>

      <div className="stat-row">
        <StatCard label="Weighted average" value="-" />
        <StatCard label="Pass rate" value="-" />
        <StatCard label={isStudent ? 'My position' : 'Top student'} value="-" />
        <StatCard label="Subjects covered" value="-" />
      </div>

      <div className="placeholder">
        <p className="placeholder__title">This part belongs to the reports service</p>
        <p>
          The gateway already forwards <code>/api/reports/**</code> to
          reports-service on port 8082, and <code>/api/reports/ping</code>
          answers today. The report endpoints and these pages are the second
          part of the project.
        </p>
        <p>
          {isStudent
            ? `For a signed in student the page asks only for their own figures, with
               GET /api/reports/students/${studentId}/average.`
            : `For a teacher the page asks for the figures of everybody, with
               GET /api/reports/ranking and GET /api/reports/overview.`}
        </p>
      </div>

      <h3 className="section-title">{isStudent ? 'My subjects' : 'Ranking'}</h3>
      <EmptyState
        title="Waiting for the reports service"
        hint={isStudent
          ? `GET /api/reports/students/${studentId}/average will fill this.`
          : 'GET /api/reports/ranking will fill this table.'}
      />
    </section>
  )
}
