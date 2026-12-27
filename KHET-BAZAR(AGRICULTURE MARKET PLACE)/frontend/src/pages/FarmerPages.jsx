import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { Button, DataTable, PageHeading, SelectField, TextField } from '../components/Fields'
import { EmptyState, ErrorState, InlineNotice, LoadingState } from '../components/States'
import { api, errorMessage } from '../lib/api'
import { formatDate, formatQuantity, formatRupees } from '../lib/format'
import { useAuth } from '../auth/AuthContext'
import { productImage } from '../lib/marketplace'
import RewrittenFarmerProductFormPage from './FarmerProductFormPage'
import RewrittenFarmProfilePage from './FarmProfilePage'

async function loadFarmerSummary() {
  const { data } = await api.get('/products/mine')
  return data
}

export function FarmerDashboardPage({ userId }) {
  const { session, ready } = useAuth()
  const [report, setReport] = useState(null)
  const [summary, setSummary] = useState({ totalListings: 0, activeListings: 0, inactiveListings: 0, activeProducts: [] })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const load = useCallback(async () => {
    if (!ready || session?.role !== 'FARMER' || session.userId !== userId) return
    setLoading(true); setError('')
    try {
      const [reportResponse, farmerSummary] = await Promise.all([api.get('/orders/farmer/reports'), loadFarmerSummary()])
      setReport(reportResponse.data); setSummary(farmerSummary)
    } catch (err) { setError(errorMessage(err, 'Your farmer dashboard is unavailable.')) }
    finally { setLoading(false) }
  }, [ready, session, userId])
  useEffect(() => { load() }, [load])
  if (loading) return <LoadingState label="Loading farmer dashboard" />
  if (error) return <ErrorState message={error} onRetry={load} />
  const months = report.monthlySales || []
  const maximum = Math.max(...months.map((month) => Number(month.revenue)), 1)
  return <><PageHeading eyebrow="Farmer workspace" title="Farm dashboard" description="A clear view of your listings and paid sales." /><div className="farmer-metrics"><Link to="/farmer/products"><span>Active listings</span><strong>{summary.activeListings}</strong><small>Total: {summary.totalListings} · Inactive: {summary.inactiveListings}</small></Link><Link to="/farmer/orders"><span>Orders by status</span><strong>{Object.values(report.ordersByStatus || {}).reduce((sum, value) => sum + value, 0)}</strong><small>Review incoming orders</small></Link><Link to="/farmer/reports"><span>Paid revenue</span><strong>{formatRupees(report.totalRevenue)}</strong><small>View detailed report</small></Link></div><section className="sales-chart panel"><div className="section-heading"><div><p className="eyebrow">Sales over time</p><h2>Monthly paid sales</h2></div><Link to="/farmer/reports">Full report <span aria-hidden="true">→</span></Link></div>{months.length ? <div className="chart-bars" role="img" aria-label={`Monthly paid sales: ${months.map((month) => `${month.month}, ${formatRupees(month.revenue)}`).join('; ')}`}>{months.map((month) => <div className="chart-month" key={month.month}><div className="chart-track"><div className="chart-bar" style={{ height: `${Math.max(Number(month.revenue) / maximum * 100, 4)}%` }} title={formatRupees(month.revenue)} /></div><strong>{formatRupees(month.revenue)}</strong><span>{month.month}</span></div>)}</div> : <EmptyState title="No paid sales yet">Monthly sales will appear after orders are paid.</EmptyState>}</section><div className="farmer-shortcuts"><Link to="/farmer/products/new" className="button button-primary">Add product</Link><Link to="/farmer/stock" className="button button-secondary">Update stock</Link><Link to="/farmer/profile" className="button button-secondary">Edit farm profile</Link></div></>
}

export function FarmerProductsPage({ userId }) {
  const { session, ready } = useAuth()
  const navigate = useNavigate()
  const [products, setProducts] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const load = useCallback(async () => {
    if (!ready || session?.role !== 'FARMER' || session.userId !== userId) return
    setLoading(true); setError('')
    try { const data = await loadFarmerSummary(); setProducts(data.activeProducts || []) }
    catch (err) { setError(errorMessage(err, 'Products are unavailable right now.')) }
    finally { setLoading(false) }
  }, [ready, session, userId])
  useEffect(() => { load() }, [load])
  async function deactivate(productId) {
    setMessage(''); setError('')
    try { await api.patch(`/products/${productId}/deactivate`); setMessage('Product listing deactivated.'); await load() }
    catch (err) { setError(errorMessage(err, 'Could not deactivate the listing.')) }
  }
  const columns = [
    { key: 'name', label: 'Produce', render: (item) => <Link className="order-link" to={`/products/${item.id}`}>{item.name}</Link> },
    { key: 'category', label: 'Category' },
    { key: 'pricePerKg', label: 'Price per kg', render: (item) => formatRupees(item.pricePerKg) },
    { key: 'minimumOrderQuantityKg', label: 'Minimum order', render: (item) => formatQuantity(item.minimumOrderQuantityKg) },
    { key: 'harvestDate', label: 'Harvest date', render: (item) => formatDate(item.harvestDate) },
    { key: 'actions', label: 'Actions', render: (item) => <span className="row-actions"><Link to={`/farmer/products/${item.id}/edit`}>Edit</Link><button className="text-button remove-link" onClick={() => deactivate(item.id)}>Deactivate</button></span> },
  ]
  return <><PageHeading eyebrow="Farmer workspace" title="My products" description="Create and maintain produce listings from your farm." action={<Button onClick={() => navigate('/farmer/products/new')}>Add product</Button>} />{message && <InlineNotice>{message}</InlineNotice>}{error && <ErrorState message={error} onRetry={load} />}{loading ? <LoadingState label="Loading your products" /> : products.length ? <DataTable columns={columns} rows={products} emptyTitle="No product listings" /> : <EmptyState title="No products listed" action={<Button onClick={() => navigate('/farmer/products/new')}>Add your first product</Button>}>Add the produce you have available to sell.</EmptyState>}</>
}

const blankProduct = { name: '', category: 'Rice', description: '', pricePerKg: '', minimumOrderQuantityKg: '', organic: false, harvestDate: '', image: '', farmerDistrict: '' }

function LegacyFarmerProductFormPage({ userId }) {
  const { productId } = useParams()
  const navigate = useNavigate()
  const editing = Boolean(productId)
  const [form, setForm] = useState(blankProduct)
  const [loading, setLoading] = useState(editing)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  useEffect(() => {
    let active = true
    async function load() {
      try {
        const [farmResponse, productResponse] = await Promise.all([
          api.get('/farmers/me').catch(() => ({ data: null })),
          editing ? api.get(`/products/${productId}`) : Promise.resolve({ data: null }),
        ])
        if (productResponse.data && productResponse.data.farmerId !== userId) throw new Error('This listing belongs to another farmer.')
        if (active) setForm(productResponse.data ? { ...productResponse.data, pricePerKg: String(productResponse.data.pricePerKg), minimumOrderQuantityKg: String(productResponse.data.minimumOrderQuantityKg) } : { ...blankProduct, farmerDistrict: farmResponse.data?.district || '' })
      } catch (err) { if (active) setError(errorMessage(err, 'Could not load product details.')) }
      finally { if (active) setLoading(false) }
    }
    load()
    return () => { active = false }
  }, [editing, productId, userId])
  const change = (key) => (event) => setForm((current) => ({ ...current, [key]: key === 'organic' ? event.target.checked : event.target.value }))
  async function submit(event) {
    event.preventDefault(); setBusy(true); setError('')
    const payload = { ...form, pricePerKg: Number(form.pricePerKg), minimumOrderQuantityKg: Number(form.minimumOrderQuantityKg), organic: Boolean(form.organic) }
    try {
      if (editing) await api.put(`/products/${productId}`, payload)
      else await api.post('/products', payload)
      navigate('/farmer/products')
    } catch (err) { setError(errorMessage(err, 'Could not save this product.')) }
    finally { setBusy(false) }
  }
  if (loading) return <LoadingState label="Loading product" />
  return <><PageHeading eyebrow="Farmer workspace" title={editing ? 'Edit product' : 'Add a product'} description="Prices are shown per kilogram. Use an image you own or have permission to share." />{error && <InlineNotice tone="error">{error}</InlineNotice>}<form className="product-form stack-form" onSubmit={submit}><TextField id="product-name" label="Product name" required maxLength="120" value={form.name} onChange={change('name')} /><SelectField id="product-category" label="Category" value={form.category} onChange={change('category')}>{['Rice', 'Wheat', 'Pulses', 'Vegetables', 'Fruits', 'Spices'].map((category) => <option key={category}>{category}</option>)}</SelectField><TextField id="product-description" label="Description" required maxLength="2000" value={form.description} onChange={change('description')} /><div className="form-two-col"><TextField id="product-price" label="Price per kg (₹)" required type="number" min="0.01" step="0.01" value={form.pricePerKg} onChange={change('pricePerKg')} /><TextField id="product-minimum" label="Minimum order (kg)" required type="number" min="0.001" step="0.001" value={form.minimumOrderQuantityKg} onChange={change('minimumOrderQuantityKg')} /></div><div className="form-two-col"><TextField id="product-harvest" label="Harvest date" required type="date" value={form.harvestDate} onChange={change('harvestDate')} /><TextField id="product-district" label="Farm district" required maxLength="100" value={form.farmerDistrict} onChange={change('farmerDistrict')} /></div><TextField id="product-image" label="Image URL (optional)" type="url" maxLength="2048" value={form.image || ''} onChange={change('image')} hint="Use a public image URL only when you have reuse rights." /><label className="checkbox-row"><input type="checkbox" checked={form.organic} onChange={change('organic')} />Organic produce</label><div className="button-row"><Button type="submit" disabled={busy}>{busy ? 'Saving…' : editing ? 'Save changes' : 'Create listing'}</Button><Link className="button button-secondary" to="/farmer/products">Cancel</Link></div></form></>
}

export { RewrittenFarmerProductFormPage as FarmerProductFormPage }

export function FarmerStockPage({ userId }) {
  const { session, ready } = useAuth()
  const [rows, setRows] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const load = useCallback(async () => {
    if (!ready || session?.role !== 'FARMER' || session.userId !== userId) return
    setLoading(true); setError('')
    try {
      const data = await loadFarmerSummary()
      const products = data.activeProducts || []
      const stocks = await Promise.all(products.map(async (product) => {
        try { const { data } = await api.get(`/inventory/products/${product.id}`); return { ...product, availableKg: String(data.availableKg), reservedKg: data.reservedKg } }
        catch (err) { if (err.response?.status === 404) return { ...product, availableKg: '0', reservedKg: 0 }; throw err }
      }))
      setRows(stocks)
    } catch (err) { setError(errorMessage(err, 'Stock information is unavailable.')) }
    finally { setLoading(false) }
  }, [ready, session, userId])
  useEffect(() => { load() }, [load])
  const change = (id, value) => setRows((current) => current.map((row) => row.id === id ? { ...row, availableKg: value } : row))
  async function update(row) {
    setError(''); setMessage('')
    try { const { data } = await api.put(`/inventory/products/${row.id}`, { availableKg: Number(row.availableKg) }); setRows((current) => current.map((item) => item.id === row.id ? { ...item, availableKg: String(data.availableKg), reservedKg: data.reservedKg } : item)); setMessage(`${row.name} stock updated.`) }
    catch (err) { setError(errorMessage(err, 'Could not update stock.')) }
  }
  const columns = [
    { key: 'name', label: 'Product' },
    { key: 'availableKg', label: 'Available (kg)', render: (row) => <label className="stock-input"><span className="sr-only">Available kilograms for {row.name}</span><input type="number" min="0" step="0.001" value={row.availableKg} onChange={(event) => change(row.id, event.target.value)} /></label> },
    { key: 'reservedKg', label: 'Reserved (kg)', render: (row) => formatQuantity(row.reservedKg) },
    { key: 'update', label: 'Action', render: (row) => <Button variant="secondary" onClick={() => update(row)}>Update stock</Button> },
  ]
  return <><PageHeading eyebrow="Farmer workspace" title="Stock" description="Set the available kilograms for your products. Reserved quantities remain protected for open orders." />{error && <ErrorState message={error} onRetry={load} />}{message && <InlineNotice>{message}</InlineNotice>}{loading ? <LoadingState label="Loading stock" /> : rows.length ? <DataTable columns={columns} rows={rows} emptyTitle="No products to stock" /> : <EmptyState title="Add a product first" action={<Link className="button button-primary" to="/farmer/products/new">Add product</Link>}>Stock can be managed after you list a product.</EmptyState>}</>
}

function LegacyFarmProfilePage() {
  const [form, setForm] = useState({ farmName: '', village: '', district: '', state: '', cropsGrown: '', bankName: '', bankIfsc: '', bankAccountNumber: '' })
  const [exists, setExists] = useState(false)
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  useEffect(() => {
    let active = true
    api.get('/farmers/me').then(({ data }) => { if (active) { setExists(true); setForm({ ...data, cropsGrown: (data.cropsGrown || []).join(', '), bankAccountNumber: '' }) } })
      .catch((err) => { if (active && err.response?.status !== 404) setError(errorMessage(err, 'Could not load farm profile.')) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [])
  const change = (key) => (event) => setForm((current) => ({ ...current, [key]: event.target.value }))
  async function submit(event) {
    event.preventDefault(); setBusy(true); setError(''); setMessage('')
    const payload = { ...form, cropsGrown: form.cropsGrown.split(',').map((crop) => crop.trim()).filter(Boolean) }
    try { await api({ method: exists ? 'put' : 'post', url: '/farmers/me', data: payload }); setExists(true); setMessage('Farm profile saved.') }
    catch (err) { setError(errorMessage(err, 'Could not save your farm profile.')) }
    finally { setBusy(false) }
  }
  if (loading) return <LoadingState label="Loading farm profile" />
  return <><PageHeading eyebrow="Farmer workspace" title="Farm profile" description="Your farm details support buyer confidence and district-based produce search." />{error && <InlineNotice tone="error">{error}</InlineNotice>}{message && <InlineNotice>{message}</InlineNotice>}<form className="product-form stack-form" onSubmit={submit}><TextField id="farm-name" label="Farm name" required value={form.farmName} onChange={change('farmName')} /><div className="form-two-col"><TextField id="farm-village" label="Village" required value={form.village} onChange={change('village')} /><TextField id="farm-district" label="District" required value={form.district} onChange={change('district')} /></div><TextField id="farm-state" label="State" required value={form.state} onChange={change('state')} /><TextField id="farm-crops" label="Crops grown" required value={form.cropsGrown} onChange={change('cropsGrown')} hint="Separate crop names with commas." /><h2 className="form-subhead">Bank details</h2><TextField id="farm-bank" label="Bank name" required value={form.bankName} onChange={change('bankName')} /><div className="form-two-col"><TextField id="farm-ifsc" label="IFSC" required value={form.bankIfsc} onChange={change('bankIfsc')} /><TextField id="farm-account" label="Account number (re-enter to save)" type="password" required autoComplete="new-password" value={form.bankAccountNumber} onChange={change('bankAccountNumber')} hint={exists ? 'The current account number is masked. Re-enter the full number to save changes.' : 'The account number is masked in profile responses.'} /></div><Button type="submit" disabled={busy}>{busy ? 'Saving…' : exists ? 'Save farm profile' : 'Create farm profile'}</Button></form></>
}

export { RewrittenFarmProfilePage as FarmProfilePage }
