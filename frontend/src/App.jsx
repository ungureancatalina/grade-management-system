import { Navigate, Route, Routes } from 'react-router-dom'
import Layout from './components/Layout.jsx'
import StudentsPage from './pages/students/StudentsPage.jsx'
import StudentDetailPage from './pages/students/StudentDetailPage.jsx'
import SubjectsPage from './pages/subjects/SubjectsPage.jsx'
import GradesPage from './pages/grades/GradesPage.jsx'
import ReportsPage from './pages/reports/ReportsPage.jsx'

/**
 * Route table of the whole front end.
 *
 * The students, subjects and grades branches belong to the grades service and
 * are complete. The reports branch is a placeholder waiting for the reports
 * service pages.
 */
export default function App () {
  return (
    <Layout>
      <Routes>
        <Route path="/" element={<Navigate to="/students" replace />} />
        <Route path="/students" element={<StudentsPage />} />
        <Route path="/students/:id" element={<StudentDetailPage />} />
        <Route path="/subjects" element={<SubjectsPage />} />
        <Route path="/grades" element={<GradesPage />} />
        <Route path="/reports" element={<ReportsPage />} />
        <Route path="*" element={<Navigate to="/students" replace />} />
      </Routes>
    </Layout>
  )
}
