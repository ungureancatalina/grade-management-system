import EmptyState from '../../components/EmptyState.jsx'
import StatCard from '../../components/StatCard.jsx'

/**
 * Placeholder for the reports pages.
 *
 * TODO team member 2: replace this with the real screens, reading from
 * /api/reports on the gateway, which already routes to reports-service:
 *   - average per student, weighted by credits
 *   - statistics per subject: average, pass rate, distribution
 *   - ranking of students
 * The API helper to add is src/api/reports.js, built like the other three.
 * The cards, tables, chips and badges of this theme are already in
 * styles/index.css, so these pages should need no new CSS.
 *
 * @returns {JSX.Element} the placeholder page
 */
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
