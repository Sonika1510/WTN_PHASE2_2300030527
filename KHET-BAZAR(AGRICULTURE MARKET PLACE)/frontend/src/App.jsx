import { Navigate, Route, Routes } from 'react-router-dom'
import { AppLayout } from './components/AppLayout'
import { ProtectedRoute } from './components/ProtectedRoute'
import { LoginPage, RegisterPage } from './pages/AuthPages'
import HomePage from './pages/HomePage'
import ProducePage from './pages/ProducePage'
import ProductDetailPage from './pages/ProductDetailPage'
import { CartPage, CheckoutPage, DashboardPage, FarmerReportsPage, NotificationsPage, OrderDetailPage, OrdersPage, PaymentPage, ProfilePage } from './pages/WorkspacePages'
import { FarmerDashboardPage, FarmerProductFormPage, FarmerProductsPage, FarmerStockPage, FarmProfilePage } from './pages/FarmerPages'
import { useAuth } from './auth/AuthContext'

const buyers = ['CUSTOMER', 'RETAILER', 'WHOLESALER']
const members = [...buyers, 'FARMER']

function NotFound() {
  return <section className="not-found"><p className="eyebrow">Page not found</p><h1>This page isn’t in the marketplace.</h1><p>Return to produce listings or your account workspace.</p><div className="button-row"><a className="button button-primary" href="/produce">Browse produce</a><a className="button button-secondary" href="/dashboard">Open workspace</a></div></section>
}

function NotAllowed() {
  return <section className="not-found"><p className="eyebrow">Access restricted</p><h1>Not allowed</h1><p>Your account role does not have permission to open this page.</p><div className="button-row"><a className="button button-primary" href="/produce">Browse produce</a><a className="button button-secondary" href="/dashboard">Open workspace</a></div></section>
}

function RoleDashboard() {
  const { session } = useAuth()
  return session?.role === 'FARMER' ? <FarmerDashboardPage userId={session.userId} /> : <DashboardPage />
}

export default function App() {
  return <Routes><Route element={<AppLayout />}>
    <Route index element={<HomePage />} />
    <Route path="home" element={<HomePage />} />
    <Route path="produce" element={<ProducePage />} />
    <Route path="search" element={<ProducePage />} />
    <Route path="products/:productId" element={<ProductDetailPage />} />
    <Route path="login" element={<LoginPage />} />
    <Route path="register" element={<RegisterPage />} />
    <Route path="not-allowed" element={<NotAllowed />} />
    <Route element={<ProtectedRoute roles={members} />}>
      <Route path="dashboard" element={<RoleDashboard />} />
      <Route path="notifications" element={<NotificationsPage />} />
      <Route path="profile" element={<ProfilePage />} />
      <Route path="orders/:orderId" element={<OrderDetailPage />} />
    </Route>
    <Route element={<ProtectedRoute roles={buyers} />}><Route path="cart" element={<CartPage />} /><Route path="checkout" element={<CheckoutPage />} /><Route path="payments/:orderId" element={<PaymentPage />} /><Route path="orders" element={<OrdersPage />} /></Route>
    <Route element={<ProtectedRoute roles={['FARMER']} />}>
      <Route path="farmer/products" element={<FarmerProductsRoute />} />
      <Route path="farmer/products/new" element={<FarmerProductFormRoute />} />
      <Route path="farmer/products/:productId/edit" element={<FarmerProductFormRoute />} />
      <Route path="farmer/stock" element={<FarmerStockRoute />} />
      <Route path="farmer/profile" element={<FarmProfilePage />} />
      <Route path="farmer/orders" element={<OrdersPage farmer />} />
      <Route path="farmer/reports" element={<FarmerReportsPage />} />
    </Route>
    <Route path="*" element={<NotFound />} />
  </Route></Routes>
}

function FarmerProductsRoute() {
  const { session } = useAuth()
  return <FarmerProductsPage userId={session.userId} />
}

function FarmerProductFormRoute() {
  const { session } = useAuth()
  return <FarmerProductFormPage userId={session.userId} />
}

function FarmerStockRoute() {
  const { session } = useAuth()
  return <FarmerStockPage userId={session.userId} />
}
