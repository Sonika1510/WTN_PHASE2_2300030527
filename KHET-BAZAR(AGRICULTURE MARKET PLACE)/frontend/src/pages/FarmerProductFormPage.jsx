import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { Button, PageHeading, SelectField, TextField } from '../components/Fields'
import { InlineNotice, LoadingState } from '../components/States'
import { api, errorMessage } from '../lib/api'

const blankProduct = { name: '', category: 'Rice', description: '', pricePerKg: '', minimumOrderQuantityKg: '', organic: false, harvestDate: '', image: '', farmerDistrict: '' }
const categories = ['Rice', 'Wheat', 'Pulses', 'Vegetables', 'Fruits', 'Spices']

export default function FarmerProductFormPage({ userId }) {
  const { productId } = useParams()
  const navigate = useNavigate()
  const editing = Boolean(productId)
  const [form, setForm] = useState(blankProduct)
  const [loading, setLoading] = useState(editing)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [photo, setPhoto] = useState(null)
  const [savedProductId, setSavedProductId] = useState(productId || '')
  const [creationKey] = useState(() => crypto.randomUUID())

  useEffect(() => {
    let active = true
    async function load() {
      try {
        const productResponse = editing ? await api.get(`/products/${productId}`) : { data: null }
        if (productResponse.data && productResponse.data.farmerId !== userId) throw new Error('This listing belongs to another farmer.')
        if (active) setForm(productResponse.data
          ? { ...productResponse.data, pricePerKg: String(productResponse.data.pricePerKg), minimumOrderQuantityKg: String(productResponse.data.minimumOrderQuantityKg) }
          : { ...blankProduct })
      } catch (err) {
        if (active) setError(errorMessage(err, 'Could not load product details.'))
      } finally {
        if (active) setLoading(false)
      }
    }
    load()
    return () => { active = false }
  }, [editing, productId, userId])

  const change = (key) => (event) => setForm((current) => ({ ...current, [key]: key === 'organic' ? event.target.checked : event.target.value }))

  async function submit(event) {
    event.preventDefault()
    setBusy(true)
    setError('')
    const payload = { ...form, pricePerKg: Number(form.pricePerKg), minimumOrderQuantityKg: Number(form.minimumOrderQuantityKg), organic: Boolean(form.organic) }
    try {
      const response = editing ? await api.put(`/products/${productId}`, payload) : await api.post('/products', payload, { headers: { 'Idempotency-Key': creationKey } })
      const savedId = response.data.id; setSavedProductId(savedId)
      if (photo) { const uploaded = await uploadPhoto(savedId); if (!uploaded) return }
      navigate('/farmer/products')
    } catch (err) {
      setError(errorMessage(err, 'Could not save this product.'))
    } finally {
      setBusy(false)
    }
  }

  async function uploadPhoto(id = savedProductId) {
    if (!photo || !id) return
    setBusy(true); setError('')
    try { const body = new FormData(); body.append('photo', photo); await api.post(`/products/${id}/image`, body, { headers: { 'Content-Type': 'multipart/form-data' } }); return true }
    catch (err) { setError(errorMessage(err, 'Product saved, but the photo could not be uploaded. You can retry.')); return false }
    finally { setBusy(false) }
  }

  if (loading) return <LoadingState label="Loading product" />
  return <>
    <PageHeading eyebrow="Farmer workspace" title={editing ? 'Edit product' : 'Add a product'} description="Prices are shown per kilogram. Use an image you own or have permission to share." />
    {error && <InlineNotice tone="error">{error}</InlineNotice>}
    <form className="product-form stack-form" onSubmit={submit}>
      <TextField id="product-name" label="Product name" required maxLength="120" value={form.name} onChange={change('name')} />
      <SelectField id="product-category" label="Category" value={form.category} onChange={change('category')}>
        {categories.map((category) => <option key={category}>{category}</option>)}
      </SelectField>
      <TextField id="product-description" label="Description" required maxLength="2000" value={form.description} onChange={change('description')} />
      <div className="form-two-col">
        <TextField id="product-price" label="Price per kg (₹)" required type="number" min="0.01" step="0.01" value={form.pricePerKg} onChange={change('pricePerKg')} />
        <TextField id="product-minimum" label="Minimum order (kg)" required type="number" min="0.001" step="0.001" value={form.minimumOrderQuantityKg} onChange={change('minimumOrderQuantityKg')} />
      </div>
      <label className="field"><span>Product photo</span><input type="file" accept="image/jpeg,image/png,image/webp" onChange={(event) => { const file = event.target.files?.[0]; if (file && file.size <= 5 * 1024 * 1024) { setPhoto(file); setError('') } else if (file) setError('Choose a JPG, PNG, or WebP photo up to 5 MB.') }} /><small>Optional. JPG, PNG, or WebP up to 5 MB.</small></label>
      <div className="form-two-col">
        <TextField id="product-harvest" label="Harvest date" required type="date" value={form.harvestDate} onChange={change('harvestDate')} />
        <TextField id="product-district" label="Farm district" required maxLength="100" value={form.farmerDistrict} onChange={change('farmerDistrict')} />
      </div>
      <label className="checkbox-row"><input type="checkbox" checked={form.organic} onChange={change('organic')} />Organic produce</label>
      <div className="button-row">
        <Button type="submit" disabled={busy}>{busy ? 'Saving…' : editing ? 'Save changes' : 'Create listing'}</Button>
        {savedProductId && photo && <Button type="button" variant="secondary" disabled={busy} onClick={() => uploadPhoto()}>{busy ? 'Uploading…' : 'Retry photo upload'}</Button>}
        <Link className="button button-secondary" to="/farmer/products">Cancel</Link>
      </div>
    </form>
  </>
}
