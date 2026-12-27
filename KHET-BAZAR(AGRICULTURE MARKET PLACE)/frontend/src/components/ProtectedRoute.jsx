import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import { LoadingState } from './States'

export function ProtectedRoute({ roles }) {
  const { session, ready } = useAuth()
  const location = useLocation()
  if (!ready) return <LoadingState label="Checking session" />
  if (!session?.userId) return <Navigate to="/login" replace state={{ from: location }} />
  if (roles && !roles.includes(session.role)) return <Navigate to="/not-allowed" replace />
  return <Outlet />
}
