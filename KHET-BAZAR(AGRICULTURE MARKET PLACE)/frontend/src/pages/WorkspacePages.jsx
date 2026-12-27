import { useCallback, useEffect, useState } from 'react'
import { Link, useParams, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import { Button, DataTable, PageHeading, SelectField, TextField } from '../components/Fields'
import { EmptyState, ErrorState, InlineNotice, LoadingState } from '../components/States'
import { api, errorMessage } from '../lib/api'
import { formatDate, formatQuantity, formatRupees } from '../lib/format'
import { friendlyNotification, statusMessages } from '../lib/marketplace'
import RewrittenPaymentPage from './PaymentPage'

function StatusBadge({ status }) {
  return <span className={`status-badge status-${String(status).toLowerCase().replaceAll('_', '-')}`}>{statusMessages[status] || String(status).replaceAll('_', ' ')}</span>
}

export function DashboardPage() {
  const { session } = useAuth()
  const farmer = session?.role === 'FARMER'
  const actions = farmer
    ? [{ to: '/farmer/orders', title: 'Orders', text: 'Review incoming orders and update fulfilment.' }, { to: '/farmer/reports', title: 'Sales reports', text: 'See paid revenue and monthly sales.' }, { to: '/produce', title: 'Browse marketplace', text: 'View listings from across the marketplace.' }]
    : [{ to: '/produce', title: 'Find produce', text: 'Search listings by product, category, price, and district.' }, { to: '/orders', title: 'Your orders', text: 'Follow order progress from stock to delivery.' }, { to: '/notifications', title: 'Notifications', text: 'See recent order and payment updates.' }]
  return <><PageHeading eyebrow={farmer ? 'Farmer workspace' : 'Buyer workspace'} title={`Good to see you${session?.name ? `, ${session.name}` : ''}.`} description={farmer ? 'Keep track of orders and your marketplace activity.' : 'Find produce, manage your orders, and stay up to date.'} /><div className="workspace-cards">{actions.map((item, index) => <Link className="workspace-card" to={item.to} key={item.to}><span className="card-index">0{index + 1}</span><h2>{item.title}</h2><p>{item.text}</p><span className="card-link">Open section <span aria-hidden="true">→</span></span></Link>)}</div><section className="dashboard-note"><div className="note-rule" /><div><h2>Trade with clear information</h2><p>Listings show the farmer’s price per kilogram and minimum order. Final order prices are confirmed at checkout.</p></div></section></>
}

export function CartPage() {
  const navigate = useNavigate()
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)
  const load = useCallback(async () => {
    setLoading(true); setError('')
    try {
      const { data } = await api.get('/cart')
      const detailed = await Promise.all(data.map(async (line) => {
        const response = await api.get(`/products/${line.productId}`)
        return { ...line, product: response.data }
      }))
      setItems(detailed)
    } catch (err) { setError(errorMessage(err, 'Your cart is unavailable right now.')) }
    finally { setLoading(false) }
  }, [])
  useEffect(() => { load() }, [load])
  const updateQuantity = (id, value) => setItems((current) => current.map((item) => item.productId === id ? { ...item, quantityKg: value } : item))
  async function saveQuantity(item) {
    const quantityKg = Number(item.quantityKg)
    if (!Number.isFinite(quantityKg) || quantityKg <= 0) { setError('Enter a quantity greater than zero.'); return }
    setError('')
    try { await api.put(`/cart/items/${item.productId}`, { quantityKg }); await load() }
    catch (err) { setError(errorMessage(err, 'Could not update this cart item.')) }
  }
  async function removeItem(id) {
    setError('')
    try { await api.delete(`/cart/items/${id}`); await load() }
    catch (err) { setError(errorMessage(err, 'Could not remove this cart item.')) }
  }
  async function proceedToCheckout() {
    setSaving(true); setError('')
    try {
      for (const item of items) {
        const quantityKg = Number(item.quantityKg)
        const minimum = Number(item.product.minimumOrderQuantityKg)
        if (!Number.isFinite(quantityKg) || quantityKg < minimum) throw new Error(`${item.product.name} must be at least ${minimum} kg.`)
        await api.put(`/cart/items/${item.productId}`, { quantityKg })
      }
      navigate('/checkout')
    } catch (err) { setError(errorMessage(err, 'Save your cart quantities before checkout.')) }
    finally { setSaving(false) }
  }
  const estimatedTotal = items.reduce((total, item) => total + Number(item.quantityKg) * Number(item.product?.pricePerKg || 0), 0)
  const columns = [
    { key: 'product', label: 'Produce', render: (item) => <div className="cart-product"><strong>{item.product.name}</strong><span>{item.product.farmerDistrict || 'India'} · {formatRupees(item.product.pricePerKg)} per kg</span></div> },
    { key: 'quantityKg', label: 'Quantity', render: (item) => <label className="cart-quantity"><span className="sr-only">Quantity in kg for {item.product.name}</span><input type="number" min={item.product.minimumOrderQuantityKg} step="0.001" value={item.quantityKg} onChange={(event) => updateQuantity(item.productId, event.target.value)} /><span>kg</span><button className="text-button" onClick={() => saveQuantity(item)}>Update</button></label> },
    { key: 'subtotal', label: 'Estimated subtotal', render: (item) => formatRupees(Number(item.quantityKg) * Number(item.product.pricePerKg)) },
    { key: 'remove', label: 'Action', render: (item) => <button className="text-button remove-link" onClick={() => removeItem(item.productId)}>Remove</button> },
  ]
  return <><PageHeading eyebrow="Buyer workspace" title="Your cart" description="Review quantities before checkout. Final prices are checked against current product listings." />{error && <InlineNotice tone="error">{error}</InlineNotice>}{loading ? <LoadingState label="Loading cart" /> : items.length ? <><DataTable columns={columns} rows={items} /><div className="cart-summary"><span>Estimated total</span><strong>{formatRupees(estimatedTotal)}</strong><small>Order totals use current product prices at checkout.</small><Button disabled={saving} onClick={proceedToCheckout}>{saving ? 'Saving quantities…' : 'Proceed to checkout'}</Button></div></> : <EmptyState title="Your cart is empty" action={<Link className="button button-primary" to="/search">Browse produce</Link>}>Add produce from marketplace listings to start an order.</EmptyState>}</>
}

export function CheckoutPage() {
  const [items, setItems] = useState([])
  const [orders, setOrders] = useState(null)
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  useEffect(() => {
    let active = true
    async function load() {
      try {
        const { data } = await api.get('/cart')
        const detailed = await Promise.all(data.map(async (line) => ({ ...line, product: (await api.get(`/products/${line.productId}`)).data })))
        if (active) setItems(detailed)
      } catch (err) { if (active) setError(errorMessage(err, 'Your checkout details are unavailable.')) }
      finally { if (active) setLoading(false) }
    }
    load()
    return () => { active = false }
  }, [])
  async function placeOrders() {
    setBusy(true); setError('')
    try { const { data } = await api.post('/orders/checkout'); setOrders(data); setItems([]) }
    catch (err) { setError(errorMessage(err, 'Checkout could not be completed.')) }
    finally { setBusy(false) }
  }
  const estimated = items.reduce((sum, item) => sum + Number(item.quantityKg) * Number(item.product.pricePerKg), 0)
  if (loading) return <LoadingState label="Preparing checkout" />
  if (orders) return <><PageHeading eyebrow="Checkout complete" title="Orders placed" description="Each farmer has a separate order. Stock reservation can take a moment before payment opens." />{orders.map((order) => <section className="checkout-order" key={order.id}><div><strong>Order #{order.id.slice(0, 8).toUpperCase()}</strong><span>{formatRupees(order.total)} · <StatusBadge status={order.status} /></span></div><Link className="button button-primary" to={`/payments/${order.id}`}>Continue to payment</Link></section>)}<p className="muted-copy">The payment service verifies the order total and buyer before recording a simulated payment.</p></>
  return <><PageHeading eyebrow="Buyer workspace" title="Checkout" description="Review your order quantities. The final price is calculated from current product listings." />{error && <InlineNotice tone="error">{error}</InlineNotice>}{items.length ? <><div className="checkout-layout"><section className="panel"><h2>Order items</h2>{items.map((item) => <div className="order-line" key={item.productId}><div><strong>{item.product.name}</strong><span>{item.product.farmerDistrict} · {formatQuantity(item.quantityKg)} × {formatRupees(item.product.pricePerKg)} per kg</span></div><strong>{formatRupees(Number(item.quantityKg) * Number(item.product.pricePerKg))}</strong></div>)}</section><aside className="cart-summary"><span>Estimated total</span><strong>{formatRupees(estimated)}</strong><small>This estimate is for review. Final totals use the current product price.</small><Button disabled={busy} onClick={placeOrders}>{busy ? 'Placing orders…' : 'Place orders'}</Button><Link className="back-link" to="/cart">Back to cart</Link></aside></div></> : <EmptyState title="Your cart is empty" action={<Link className="button button-primary" to="/search">Browse produce</Link>}>Add produce to your cart before checkout.</EmptyState>}</>
}

function LegacyPaymentPage() {
  const { orderId } = useParams()
  const [order, setOrder] = useState(null)
  const [methods, setMethods] = useState([])
  const [outcomes, setOutcomes] = useState([])
  const [method, setMethod] = useState('UPI')
  const [outcome, setOutcome] = useState('SUCCESS')
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const load = useCallback(async () => {
    setLoading(true); setError('')
    try {
      const [orderResponse, modeResponse] = await Promise.all([api.get(`/orders/${orderId}`), api.get('/payments/test-mode')])
      setOrder(orderResponse.data); setMethods(modeResponse.data.methods); setOutcomes(modeResponse.data.outcomes)
    } catch (err) { setError(errorMessage(err, 'Payment details are unavailable.')) }
    finally { setLoading(false) }
  }, [orderId])
  useEffect(() => { load() }, [load])
  async function pay(event) {
    event.preventDefault(); setBusy(true); setError('')
    try { const { data } = await api.post(`/payments/orders/${orderId}`, { method, outcome }); setResult(data); await load() }
    catch (err) { setError(errorMessage(err, 'The payment attempt could not be completed.')) }
    finally { setBusy(false) }
  }
  if (loading) return <LoadingState label="Loading payment" />
  if (error && !order) return <ErrorState message={error} onRetry={load} />
  return <><PageHeading eyebrow="Secure order payment" title="Payment" description={`Order #${order.id.slice(0, 8).toUpperCase()} · ${formatRupees(order.total)}`} /><div className="test-mode-banner"><strong>TEST MODE</strong><span>Simulated payment only. No real money is moved and no card number is requested or stored.</span></div>{error && <InlineNotice tone="error">{error}</InlineNotice>}{result && <InlineNotice tone={result.outcome === 'SUCCESS' ? 'info' : 'error'}>Demo outcome: {result.outcome.toLowerCase()}. Order status will update after the payment event is processed.</InlineNotice>}<section className="payment-panel"><h2>Choose a payment method</h2>{order.status === 'AWAITING_PAYMENT' && !result ? <form className="payment-form stack-form" onSubmit={pay}><SelectField id="payment-method" label="Payment method" value={method} onChange={(event) => setMethod(event.target.value)}>{methods.map((item) => <option value={item} key={item}>{item === 'NET_BANKING' ? 'Net banking' : item}</option>)}</SelectField><SelectField id="payment-outcome" label="Simulated result" value={outcome} onChange={(event) => setOutcome(event.target.value)}>{outcomes.map((item) => <option value={item} key={item}>{item === 'SUCCESS' ? 'Success' : 'Failure'}</option>)}</SelectField><p className="muted-copy">The amount is loaded from the saved order and cannot be changed here.</p><Button type="submit" disabled={busy}>{busy ? 'Processing demo payment…' : `Pay ${formatRupees(order.total)}`}</Button></form> : <div className="payment-wait"><StatusBadge status={order.status} /><p>{result ? 'Your payment attempt was recorded. Refresh the order list to see the final event-driven status.' : order.status === 'PENDING_STOCK' ? 'Stock reservation is in progress. Refresh this page when the order is awaiting payment.' : order.status === 'CONFIRMED' ? 'This order is already paid.' : order.status === 'CANCELLED' ? 'This order is cancelled and cannot be paid.' : 'This order is not awaiting payment.'}</p>{order.status === 'PENDING_STOCK' && !result && <Button variant="secondary" onClick={load}>Refresh order status</Button>}</div>}</section><Link className="back-link" to="/orders">Return to my orders</Link></>
}

export { RewrittenPaymentPage as PaymentPage }

function OrdersTable({ farmer = false }) {
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const load = useCallback(async () => {
    setLoading(true); setError('')
    try { const { data } = await api.get(farmer ? '/orders/farmer' : '/orders'); setOrders(data) }
    catch (err) { setError(errorMessage(err, 'Orders are unavailable right now.')) }
    finally { setLoading(false) }
  }, [farmer])
  useEffect(() => { load() }, [load])
  const columns = [
    { key: 'id', label: 'Order', render: (row) => <Link className="order-link" to={`/orders/${row.id}`}>#{row.id.slice(0, 8).toUpperCase()}</Link> },
    ...(farmer ? [{ key: 'buyerId', label: 'Buyer', render: (row) => <span className="mono-id">{row.buyerId.slice(0, 8).toUpperCase()}</span> }] : [{ key: 'farmerId', label: 'Farmer', render: (row) => <span className="mono-id">{row.farmerId.slice(0, 8).toUpperCase()}</span> }]),
    { key: 'createdAt', label: 'Placed', render: (row) => formatDate(row.createdAt) },
    { key: 'status', label: 'Status', render: (row) => <StatusBadge status={row.status} /> },
    { key: 'total', label: 'Order total', render: (row) => formatRupees(row.total) },
  ]
  return loading ? <LoadingState label="Loading orders" /> : error ? <ErrorState message={error} onRetry={load} /> : <DataTable columns={columns} rows={orders} emptyTitle="No orders yet" emptyText={farmer ? 'Orders placed with you will appear here.' : 'When you place an order, its progress will appear here.'} />
}

export function OrdersPage({ farmer = false }) {
  return <><PageHeading eyebrow={farmer ? 'Farmer workspace' : 'Marketplace'} title={farmer ? 'Orders to fulfil' : 'Your orders'} description={farmer ? 'Review buyer orders and their current status.' : 'Track the status and total of each order.'} />{farmer && <InlineNotice>Update each order through the next status only: confirmed, packed, shipped, then delivered.</InlineNotice>}<OrdersTable farmer={farmer} /></>
}

export function NotificationsPage() {
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [unreadOnly, setUnreadOnly] = useState(false)
  const load = useCallback(async () => {
    setLoading(true); setError('')
    try { const { data } = await api.get('/notifications', { params: { unreadOnly } }); setItems(data) }
    catch (err) { setError(errorMessage(err, 'Notifications are unavailable right now.')) }
    finally { setLoading(false) }
  }, [unreadOnly])
  useEffect(() => { load() }, [load])
  async function markRead(id) {
    try { await api.patch(`/notifications/${id}/read`); await load() }
    catch (err) { setError(errorMessage(err, 'Could not update the notification.')) }
  }
  return <><PageHeading eyebrow="Account" title="Notifications" description="Order and payment updates for your account." action={<label className="checkbox-row filter-toggle"><input type="checkbox" checked={unreadOnly} onChange={(event) => setUnreadOnly(event.target.checked)} />Unread only</label>} />{loading ? <LoadingState label="Loading notifications" /> : error ? <ErrorState message={error} onRetry={load} /> : items.length ? <div className="notification-list">{items.map((item) => <article className={`notification-item ${item.read ? '' : 'notification-unread'}`} key={item.id}><div className="notification-marker" aria-hidden="true" /><div className="notification-copy"><div className="notification-top"><span className="notification-kind">Order update</span><time dateTime={item.createdAt}>{formatDate(item.createdAt)}</time></div><p>{friendlyNotification(item)}</p>{item.orderId && <Link to={`/orders/${item.orderId}`}>View order <span aria-hidden="true">→</span></Link>}</div>{!item.read && <Button variant="secondary" onClick={() => markRead(item.id)}>Mark as read</Button>}</article>)}</div> : <EmptyState title="You’re all caught up" action={<Button variant="secondary" onClick={load}>Refresh notifications</Button>}>Order and payment updates will appear here.</EmptyState>}</>
}

export function FarmerReportsPage() {
  const [report, setReport] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [downloading, setDownloading] = useState(false)
  const load = useCallback(async () => {
    setLoading(true); setError('')
    try { const { data } = await api.get('/orders/farmer/reports'); setReport(data) }
    catch (err) { setError(errorMessage(err, 'Reports are unavailable right now.')) }
    finally { setLoading(false) }
  }, [])
  useEffect(() => { load() }, [load])
  if (loading) return <><PageHeading eyebrow="Farmer workspace" title="Sales reports" /><LoadingState label="Loading sales report" /></>
  if (error) return <><PageHeading eyebrow="Farmer workspace" title="Sales reports" /><ErrorState message={error} onRetry={load} /></>
  const statuses = Object.entries(report.ordersByStatus || {}).map(([status, count]) => ({ status, count }))
  const sales = (report.monthlySales || []).map((item) => ({ ...item, revenue: formatRupees(item.revenue) }))
  const products = (report.topProducts || []).map((item) => ({ ...item, quantityKg: formatQuantity(item.quantityKg), revenue: formatRupees(item.revenue) }))
  async function downloadCsv() {
    setDownloading(true); setError('')
    try {
      const { data } = await api.get('/orders/farmer/reports.csv', { responseType: 'blob' })
      const url = URL.createObjectURL(data)
      const link = document.createElement('a')
      link.href = url; link.download = 'farmer-report.csv'; link.click()
      URL.revokeObjectURL(url)
    } catch (err) { setError(errorMessage(err, 'Could not download the report.')) }
    finally { setDownloading(false) }
  }
  return <><PageHeading eyebrow="Farmer workspace" title="Sales reports" description="Revenue includes paid orders. Cancelled and unpaid orders are excluded." action={<Button variant="secondary" disabled={downloading} onClick={downloadCsv}>{downloading ? 'Preparing…' : 'Download CSV'}</Button>} />{error && <InlineNotice tone="error">{error}</InlineNotice>}<div className="metric-panel"><span>Total paid revenue</span><strong>{formatRupees(report.totalRevenue)}</strong><small>From confirmed and fulfilled orders</small></div><div className="report-grid"><section><h2>Orders by status</h2><DataTable columns={[{ key: 'status', label: 'Status' }, { key: 'count', label: 'Orders' }]} rows={statuses} emptyTitle="No orders yet" /></section><section><h2>Monthly sales</h2><DataTable columns={[{ key: 'month', label: 'Month' }, { key: 'revenue', label: 'Revenue' }]} rows={sales} emptyTitle="No paid sales yet" /></section><section className="report-products"><h2>Top products</h2><DataTable columns={[{ key: 'productName', label: 'Product' }, { key: 'quantityKg', label: 'Quantity' }, { key: 'revenue', label: 'Revenue' }]} rows={products} emptyTitle="No product sales yet" /></section></div></>
}

export function ProfilePage() {
  const { session, refreshProfile } = useAuth()
  const [form, setForm] = useState({ name: session?.name || '', email: session?.email || '', phone: session?.phone || '', deliveryAddress: session?.deliveryAddress || '' })
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  useEffect(() => { api.get('/auth/profile').then(({ data }) => setForm({ name: data.name || '', email: data.email || session?.email || '', phone: data.phone || '', deliveryAddress: data.deliveryAddress || '' })).catch(() => {}) }, [session?.email])
  const change = (key) => (event) => setForm((current) => ({ ...current, [key]: event.target.value }))
  async function submit(event) {
    event.preventDefault(); setBusy(true); setError(''); setMessage('')
    try { await api.put('/auth/profile', form); await refreshProfile(); setMessage('Profile updated.') }
    catch (err) { setError(errorMessage(err, 'Could not update your profile.')) }
    finally { setBusy(false) }
  }
  return <><PageHeading eyebrow="Account" title="Your profile" description={`Account type: ${session?.role || ''}`} />{message && <InlineNotice>{message}</InlineNotice>}{error && <InlineNotice tone="error">{error}</InlineNotice>}<form className="profile-form stack-form" onSubmit={submit}><TextField id="profile-name" label="Full name" required value={form.name} onChange={change('name')} /><TextField id="profile-email" label="Email address" value={session?.email || ''} readOnly /><TextField id="profile-phone" label="Phone number" type="tel" value={form.phone} onChange={change('phone')} /><TextField id="profile-address" label="Delivery address" value={form.deliveryAddress} onChange={change('deliveryAddress')} /><Button type="submit" disabled={busy}>{busy ? 'Saving…' : 'Save changes'}</Button></form></>
}

export function OrderDetailPage() {
  const { session } = useAuth()
  const { orderId } = useParams()
  const [order, setOrder] = useState(null)
  const [error, setError] = useState('')
  const [cancelBusy, setCancelBusy] = useState(false)
  const [loading, setLoading] = useState(true)
  const load = useCallback(async () => {
    setLoading(true); setError('')
    try { const { data } = await api.get(`/orders/${orderId}`); setOrder(data) }
    catch (err) { setError(errorMessage(err, 'This order could not be loaded.')) }
    finally { setLoading(false) }
  }, [orderId])
  useEffect(() => { load() }, [load])
  async function cancelOrder() {
    setCancelBusy(true); setError('')
    try { await api.post(`/orders/${orderId}/cancel`); await load() }
    catch (err) { setError(errorMessage(err, 'Could not cancel this order.')) }
    finally { setCancelBusy(false) }
  }
  if (loading) return <LoadingState label="Loading order" />
  if (error) return <ErrorState message={error} onRetry={load} />
  return <><PageHeading eyebrow="Order detail" title={`Order #${order.id.slice(0, 8).toUpperCase()}`} description={`Placed ${formatDate(order.createdAt)} · ${formatRupees(order.total)}`} action={session?.role !== 'FARMER' && order.status === 'AWAITING_PAYMENT' ? <Link className="button button-primary" to={`/payments/${order.id}`}>Pay for this order</Link> : null} /><div className="detail-grid"><section className="panel"><h2>Items</h2>{order.items.map((item) => <div className="order-line" key={item.productId}><div><strong>{item.productName}</strong><span>{formatQuantity(item.quantityKg)} × {formatRupees(item.pricePerKg)} per kg</span></div><strong>{formatRupees(item.subtotal)}</strong></div>)}</section><section className="panel"><h2>Status timeline</h2><ol className="timeline">{order.timeline.map((entry, index) => <li key={`${entry.status}-${entry.occurredAt}-${index}`}><span className="timeline-dot" /><div><strong>{entry.status.replaceAll('_', ' ')}</strong><time>{formatDate(entry.occurredAt)}</time>{entry.note && <p>{entry.note}</p>}</div></li>)}</ol></section></div>{error && <InlineNotice tone="error">{error}</InlineNotice>}{session?.role !== 'FARMER' && !['SHIPPED', 'DELIVERED', 'CANCELLED'].includes(order.status) && <div className="status-action"><Button variant="secondary" disabled={cancelBusy} onClick={cancelOrder}>{cancelBusy ? 'Cancelling…' : 'Cancel order'}</Button></div>}{session?.role === 'FARMER' && <FarmerStatusAction order={order} onUpdated={load} />}</>
}

function FarmerStatusAction({ order, onUpdated }) {
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const next = { CONFIRMED: 'PACKED', PACKED: 'SHIPPED', SHIPPED: 'DELIVERED' }[order.status]
  if (!next) return null
  async function advance() {
    setBusy(true); setError('')
    try { await api.put(`/orders/${order.id}/status`, null, { params: { status: next } }); await onUpdated() }
    catch (err) { setError(errorMessage(err, 'Could not update order status.')) }
    finally { setBusy(false) }
  }
  return <div className="status-action">{error && <InlineNotice tone="error">{error}</InlineNotice>}<Button disabled={busy} onClick={advance}>{busy ? 'Updating…' : `Mark as ${next.toLowerCase()}`}</Button></div>
}
