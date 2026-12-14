import { Navigate, Route, Routes } from 'react-router-dom'
import Layout from './components/Layout.jsx'
import { useAuth } from './auth/AuthContext.jsx'
import StudentsPage from './pages/students/StudentsPage.jsx'
import StudentDetailPage from './pages/students/StudentDetailPage.jsx'
import SubjectsPage from './pages/subjects/SubjectsPage.jsx'
import GradesPage from './pages/grades/GradesPage.jsx'
import ReportsPage from './pages/reports/ReportsPage.jsx'

// Route table of the whole front end.
// A student never reaches the pages that list other people: those routes send
// them to their own record instead.
export default function App () {
  const { loading, isStudent, studentId } = useAuth()

  if (loading) {
    return <p className="loading">Loading...</p>
  }

  const home = isStudent ? `/students/${studentId}` : '/students'

  return (
    <Layout>
      <Routes>
        <Route path="/" element={<Navigate to={home} replace />} />
        <Route
          path="/students"
          element={isStudent ? <Navigate to={home} replace /> : <StudentsPage />}
        />
        <Route path="/students/:id" element={<StudentDetailPage />} />
        <Route path="/subjects" element={<SubjectsPage />} />
        <Route path="/grades" element={<GradesPage />} />
        <Route path="/reports" element={<ReportsPage />} />
        <Route path="*" element={<Navigate to={home} replace />} />
      </Routes>
    </Layout>
  )
}
