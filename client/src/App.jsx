import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import Navbar from './components/Navbar';
import ProtectedRoute from './components/ProtectedRoute';
import { AuthProvider } from './context/AuthContext';
import AdminClassesPage from './pages/AdminClassesPage';
import AdminRevenuePage from './pages/AdminRevenuePage';
import ClassesPage from './pages/ClassesPage';
import LoginPage from './pages/LoginPage';
import MyRegistrationsPage from './pages/MyRegistrationsPage';
import RegisterPage from './pages/RegisterPage';
import TrainerRosterPage from './pages/TrainerRosterPage';

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Navbar />
        <main className="page-shell">
          <Routes>
            <Route path="/" element={<Navigate to="/classes" replace />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route path="/classes" element={<ClassesPage />} />

            <Route
              path="/my-registrations"
              element={
                <ProtectedRoute allowedRoles={['MEMBER', 'ADMIN']}>
                  <MyRegistrationsPage />
                </ProtectedRoute>
              }
            />

            <Route
              path="/roster"
              element={
                <ProtectedRoute allowedRoles={['TRAINER', 'ADMIN']}>
                  <TrainerRosterPage />
                </ProtectedRoute>
              }
            />

            <Route
              path="/admin/classes"
              element={
                <ProtectedRoute allowedRoles={['ADMIN']}>
                  <AdminClassesPage />
                </ProtectedRoute>
              }
            />

            <Route
              path="/admin/revenue"
              element={
                <ProtectedRoute allowedRoles={['ADMIN']}>
                  <AdminRevenuePage />
                </ProtectedRoute>
              }
            />
          </Routes>
        </main>
      </BrowserRouter>
    </AuthProvider>
  );
}