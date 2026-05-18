import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { Toaster } from 'react-hot-toast'
import { AuthProvider, useAuth } from './context/AuthContext'
import Login          from './pages/Login'
import Register       from './pages/Register'
import DashboardProf  from './pages/DashboardProf'
import DashboardStudent from './pages/DashboardStudent'
import ExamPage       from './pages/ExamPage'
import StudentDashboard from './pages/StudentDashboard'
import QuizPlayer     from './pages/QuizPlayer'
import EvalNotificationsBridge from './components/EvalNotificationsBridge'
import './index.css'

// Guard: redirige vers /login si non connecté
function PrivateRoute({ children, role }) {
  const { user, loading } = useAuth()
  if (loading) return <div className="loading-screen"><div className="spinner" /></div>
  if (!user) return <Navigate to="/login" replace />
  if (role && !user.roles?.includes(role)) return <Navigate to="/login" replace />
  return children
}

function AppRoutes() {
  const { user } = useAuth()
  return (
    <Routes>
      <Route path="/login"    element={<Login />} />
      <Route path="/register" element={<Register />} />

      <Route path="/dashboard-prof" element={<Navigate to="/dashboard-prof/live" replace />} />
      <Route path="/dashboard-prof/:activeTab" element={
        <PrivateRoute role="ROLE_PROF"><DashboardProf /></PrivateRoute>
      }/>

      <Route path="/dashboard-etudiant" element={<Navigate to="/dashboard-etudiant/quizzes" replace />} />
      <Route path="/dashboard-etudiant/:activeTab" element={
        <PrivateRoute role="ROLE_ETUDIANT"><DashboardStudent /></PrivateRoute>
      }/>

      <Route path="/exam/:id" element={
        <PrivateRoute><ExamPage /></PrivateRoute>
      }/>

      <Route path="/quiz/:id" element={
        <PrivateRoute><ExamPage /></PrivateRoute>
      }/>

      <Route path="/student-dashboard" element={
        <PrivateRoute role="ROLE_ETUDIANT"><StudentDashboard /></PrivateRoute>
      }/>

      <Route path="/quiz/play/:tentativeId" element={
        <PrivateRoute role="ROLE_ETUDIANT"><QuizPlayer /></PrivateRoute>
      }/>

      <Route path="/teacher-dashboard" element={
        <Navigate to="/dashboard-prof/live" replace />
      }/>

      {/* Redirection racine selon le rôle */}
      <Route path="/" element={
        user
          ? user.roles?.includes('ROLE_PROF')
            ? <Navigate to="/dashboard-prof/live" replace />
            : <Navigate to="/student-dashboard" replace />
          : <Navigate to="/login" replace />
      }/>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <EvalNotificationsBridge />
        <Toaster
          position="top-right"
          toastOptions={{
            style: {
              background: '#1a1d27',
              color: '#e8eaf6',
              border: '1px solid #2e3347',
              borderRadius: 10
            },
            success: { iconTheme: { primary: '#00d4aa', secondary: '#1a1d27' } },
            error:   { iconTheme: { primary: '#ff4d6d', secondary: '#1a1d27' } }
          }}
        />
        <AppRoutes />
      </AuthProvider>
    </BrowserRouter>
  )
}
