import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ProductPurchaseAction } from '../components/ProductCard'
import { ErrorState, LoadingState } from '../components/States'
import { api, errorMessage } from '../lib/api'
import { formatDate, formatQuantity, formatRupees } from '../lib/format'
import { productImage } from '../lib/marketplace'
import { useAuth } from '../auth/AuthContext'

export default function ProductDetailPage() {
  const { productId } = useParams()
  const { session } = useAuth()
  const [product, setProduct] = useState(null)
  const [stock, setStock] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    setLoading(true)
    setError('')
    api.get(`/products/${productId}`).then(async ({ data }) => {
      if (active) setProduct(data)
      if (session) {
        try {
          const response = await api.get(`/inventory/products/${productId}`)
          if (active) setStock(response.data)
        } catch { if (active) setStock(null) }
      }
    }).catch((err) => {
      if (active) setError(errorMessage(err, 'This listing is unavailable.'))
    }).finally(() => {
      if (active) setLoading(false)
    })
    return () => { active = false }
  }, [productId, session])

  if (loading) return <LoadingState label="Loading product" />
  if (error) return <ErrorState message={error} />

  const fallback = productImage({ category: product.category })
  return <>
    <p className="breadcrumb"><Link to="/search">Produce</Link><span aria-hidden="true">/</span><span>{product.category}</span></p>
    <section className="product-detail">
      <div className="detail-image">
        <img src={productImage(product)} alt={product.name} onError={(event) => { event.currentTarget.onerror = null; event.currentTarget.src = fallback }} />
      </div>
      <div className="detail-copy">
        <p className="eyebrow">{product.category} · Listed in {product.farmerDistrict || 'India'}</p>
        <h1>{product.name}</h1>
        <p className="detail-description">{product.description}</p>
        <div className="detail-price"><strong>{formatRupees(product.pricePerKg)}</strong><span>per kg</span></div>
        <dl className="product-facts">
          <div><dt>Minimum order</dt><dd>{formatQuantity(product.minimumOrderQuantityKg)}</dd></div>
          <div><dt>Harvest date</dt><dd>{formatDate(product.harvestDate)}</dd></div>
          <div><dt>Growing method</dt><dd>{product.organic ? 'Organic' : 'Standard growing'}</dd></div>
          <div><dt>Available stock</dt><dd>{stock ? formatQuantity(stock.availableKg) : 'Check at checkout'}</dd></div>
        </dl>
        <ProductPurchaseAction product={product} />
      </div>
    </section>
    <section className="product-detail-note"><span className="note-rule" /><p>Order totals are calculated from this listing at checkout. Stock is confirmed before payment.</p></section>
  </>
}
