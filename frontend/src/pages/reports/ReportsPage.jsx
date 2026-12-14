import EmptyState from '../../components/EmptyState.jsx'
import StatCard from '../../components/StatCard.jsx'

// Placeholder for the reports pages
export default function ReportsPage () {
  return (
    <section>
      <div className="page-head">
        <div>
          <h2>Reports</h2>
          <p className="page-head__sub">Averages, rankings and statistics</p>
        </div>
      </div>

      <div className="stat-row">
        <StatCard label="Weighted average" value="-" />
        <StatCard label="Pass rate" value="-" />
        <StatCard label="Top student" value="-" />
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
      </div>

      <h3 className="section-title">Ranking</h3>
      <EmptyState
        title="Waiting for the reports service"
        hint="GET /api/reports/ranking will fill this table."
      />
    </section>
  )
}
