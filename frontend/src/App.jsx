import { lazy, Suspense } from 'react'
import { Navigate, Route, Routes, useParams } from 'react-router-dom'
import Layout from './components/Layout.jsx'
import { useAuth } from './auth/AuthContext.jsx'
import LoginPage from './pages/auth/LoginPage.jsx'
import StudentsPage from './pages/students/StudentsPage.jsx'
import StudentDetailPage from './pages/students/StudentDetailPage.jsx'
import SubjectsPage from './pages/subjects/SubjectsPage.jsx'
import GradesPage from './pages/grades/GradesPage.jsx'

const ReportsPage = lazy(() => import('./pages/reports/ReportsPage.jsx'))

// Check the address before StudentDetailPage can request another student's data.
function StudentRoute () {
  const { id } = useParams()
  const { isStudent, studentId } = useAuth()
  if (isStudent && id !== String(studentId)) {
    return <Navigate to={`/students/${studentId}`} replace />
  }
  return <StudentDetailPage />
}

// Route table of the whole front end.
// A student never reaches the pages that list other people: those routes send
// them to their own record instead.
export default function App () {
  const { user, loading, isStudent, studentId } = useAuth()

  if (loading) {
    return <p className="loading">Loading...</p>
  }

  if (!user) {
    return (
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    )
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
        <Route path="/students/:id" element={<StudentRoute />} />
        <Route path="/subjects" element={<SubjectsPage />} />
        <Route path="/grades" element={<GradesPage />} />
        <Route path="/reports" element={
          <Suspense fallback={<p className="loading">Loading reports...</p>}>
            <ReportsPage />
          </Suspense>
        } />
        <Route path="*" element={<Navigate to={home} replace />} />
      </Routes>
    </Layout>
  )
}
