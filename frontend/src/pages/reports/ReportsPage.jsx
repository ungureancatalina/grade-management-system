import { useState } from 'react'
import { Link } from 'react-router-dom'
import { reportsApi } from '../../api/reports.js'
import { studentsApi } from '../../api/students.js'
import { subjectsApi } from '../../api/subjects.js'
import { useAuth } from '../../auth/AuthContext.jsx'
import Avatar from '../../components/Avatar.jsx'
import EmptyState from '../../components/EmptyState.jsx'
import GradeBadge from '../../components/GradeBadge.jsx'
import StatCard from '../../components/StatCard.jsx'
import StatusMessage from '../../components/StatusMessage.jsx'
import { useAsyncList } from '../../hooks/useAsyncList.js'
import { DistributionChart, RankingChart } from './ReportCharts.jsx'

// Missing averages and rates mean there are no grades to count yet
const average = (value) => value == null ? '-' : value.toFixed(2)
const percentage = (value) => value == null ? '-' : `${value}%`

function ReportError ({ error, reload }) {
  return (
    <>
      <StatusMessage text={error} />
      <button type="button" className="button button--ghost" onClick={reload}>Try again</button>
    </>
  )
}

// The student view never requests the class ranking or the subject catalogue
export default function ReportsPage () {
  const { isTeacher, studentId } = useAuth()

  return (
    <section className="reports">
      <div className="page-head">
        <div>
          <h2>{isTeacher ? 'Reports' : 'My reports'}</h2>
          <p className="page-head__sub">
            {isTeacher
              ? 'Class averages, student ranking and results by subject'
              : 'Your averages, credits and position in the class'}
          </p>
        </div>
      </div>

      {isTeacher ? <TeacherReports /> : <StudentReports key={studentId} studentId={studentId} />}
    </section>
  )
}

// The position comes from the student's own report
function StudentReports ({ studentId }) {
  const { items: [report, grades], loading, error, reload } = useAsyncList(() => Promise.all([
    reportsApi.average(studentId),
    studentsApi.grades(studentId)
  ]), [studentId])

  if (loading) {
    return <p className="loading">Loading your report...</p>
  }
  if (error) {
    return <ReportError error={error} reload={reload} />
  }
  if (!report.gradeCount) {
    return <EmptyState title="No grades yet" hint="Your report will appear after your first grade." />
  }

  return (
    <>
      <div className="stat-row">
        <StatCard label="Simple average" value={average(report.simpleAverage)} />
        <StatCard label="Weighted average" value={average(report.weightedAverage)} tone="good" />
        <StatCard label="Pass rate" value={percentage(report.passRate)} />
        <StatCard label="My position" value={report.position ?? '-'} />
      </div>

      <h3 className="section-title">My subjects</h3>
      <p className="reports__summary">
        <span>Subjects passed <strong>{report.passingCount} / {report.gradeCount}</strong></span>
        <span>Credits earned <strong>{report.earnedCredits} / {report.totalCredits}</strong></span>
      </p>
      <div className="panel">
        <table className="table" aria-label="My results by subject">
          <thead>
            <tr>
              <th>Subject</th>
              <th>Grade</th>
              <th>Credits earned</th>
            </tr>
          </thead>
          <tbody>
            {grades.map((grade) => (
              <tr key={grade.id}>
                <td><span className="chip chip--code">{grade.subjectCode}</span> {grade.subjectName}</td>
                <td><GradeBadge value={grade.value} passing={grade.passing} /></td>
                <td className="table__num">{grade.passing ? grade.credits : 0} / {grade.credits}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <p className="page-head__sub">
        Each grade counts towards your weighted average in proportion to the subject credits.
        You earn those credits when you pass.
      </p>
    </>
  )
}

// Loads the overview and ranking once, independently of the selected subject
function TeacherReports () {
  const [selectedId, setSelectedId] = useState('')
  const { items: [overview, ranking, subjects], loading, error, reload } = useAsyncList(() => Promise.all([
    reportsApi.overview(),
    reportsApi.ranking(),
    subjectsApi.list()
  ]))

  if (loading) {
    return <p className="loading">Loading reports...</p>
  }
  if (error) {
    return <ReportError error={error} reload={reload} />
  }

  const subjectId = selectedId || subjects[0]?.id

  return (
    <>
      <div className="stat-row">
        <StatCard label="Graded students" value={overview.gradedStudents} />
        <StatCard label="Weighted average" value={average(overview.weightedAverage)} />
        <StatCard label="Global pass rate" value={percentage(overview.passRate)} tone="good" />
        <StatCard label="Top student" value={overview.topStudent?.studentName ?? '-'} />
      </div>
      <p className="reports__summary">
        <span>Grades <strong>{overview.totalGrades}</strong></span>
        <span>Subjects covered <strong>{overview.subjectsCovered}</strong></span>
        <span>Simple average <strong>{average(overview.simpleAverage)}</strong></span>
      </p>

      <h3 className="section-title">Student ranking</h3>
      {ranking.length
        ? <Ranking entries={ranking} />
        : <EmptyState title="No students ranked yet" hint="Award a grade to start the ranking." />}

      <div className="reports__subject">
        <h3 className="section-title">Results by subject</h3>
        {subjects.length > 0 && (
          <select aria-label="Subject" value={subjectId} onChange={(event) => setSelectedId(event.target.value)}>
            {subjects.map((subject) => (
              <option key={subject.id} value={subject.id}>{subject.code} - {subject.name}</option>
            ))}
          </select>
        )}
      </div>
      {/* Changing the key keeps late responses from the previous subject out of the new report. */}
      {subjectId
        ? <SubjectReport key={subjectId} subjectId={subjectId} />
        : <EmptyState title="No subjects yet" hint="Add a subject to see its results here." />}
    </>
  )
}

// The table and chart share the order and positions computed by reports-service
function Ranking ({ entries }) {
  return (
    <div className="reports__ranking">
      <div className="panel">
        <table className="table" aria-label="Student ranking">
          <thead>
            <tr>
              <th>Rank</th>
              <th>Student</th>
              <th>Weighted</th>
              <th>Simple</th>
              <th>Grades</th>
            </tr>
          </thead>
          <tbody>
            {entries.map((entry) => (
              <tr key={entry.studentId}>
                <td className="table__num">{entry.position}</td>
                <td>
                  <div className="person">
                    <Avatar name={entry.studentName} />
                    <Link className="person__name link" to={`/students/${entry.studentId}`}>
                      {entry.studentName}
                    </Link>
                  </div>
                </td>
                <td className="table__num">{average(entry.weightedAverage)}</td>
                <td className="table__num">{average(entry.simpleAverage)}</td>
                <td className="table__num">{entry.gradeCount}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <RankingChart entries={entries} />
    </div>
  )
}

function SubjectReport ({ subjectId }) {
  const { items: [stats, distribution], loading, error, reload } = useAsyncList(() => Promise.all([
    reportsApi.statistics(subjectId),
    reportsApi.distribution(subjectId)
  ]), [subjectId])

  if (loading) {
    return <p className="loading">Loading subject results...</p>
  }
  if (error) {
    return <ReportError error={error} reload={reload} />
  }
  if (!stats.gradeCount) {
    return <EmptyState title="No grades for this subject" hint="Pick another subject to see its results." />
  }

  return (
    <div className="reports__results">
      <div className="stat-row">
        <StatCard label="Average" value={average(stats.average)} />
        <StatCard label="Pass rate" value={percentage(stats.passRate)} />
        <StatCard label="Highest grade" value={stats.highest} />
        <StatCard label="Lowest grade" value={stats.lowest} />
      </div>
      <DistributionChart distribution={distribution} />
    </div>
  )
}
