import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import { api, errorMessage } from '../lib/api'
import { formatQuantity, formatRupees } from '../lib/format'
import { productImage } from '../lib/marketplace'
import { Button } from './Fields'

export function ProductPurchaseAction({ product }) {
  const { session } = useAuth()
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  async function addToCart() {
    setBusy(true); setError(''); setMessage('')
    try {
      await api.post('/cart/items', { productId: product.id, quantityKg: product.minimumOrderQuantityKg })
      setMessage('Added to cart.')
    } catch (err) { setError(errorMessage(err, 'Could not add this product to your cart.')) }
    finally { setBusy(false) }
  }
  return <>{session && session.role !== 'FARMER' && <><Button className="cart-button" disabled={busy} onClick={addToCart}>{busy ? 'Adding…' : 'Add to cart'}</Button>{message && <p className="cart-feedback" role="status">{message} <Link to="/cart">View cart</Link></p>}{error && <p className="cart-error" role="alert">{error}</p>}</>}{!session && <Link className="signin-order-link" to="/login">Sign in to order</Link>}</>
}

export default function ProductCard({ product, compact = false }) {
  return <article className={`product-card ${compact ? 'product-card-compact' : ''}`}>
    <Link to={`/products/${product.id}`} className="product-image product-image-link" aria-label={`View ${product.name}`}>
      <img src={productImage(product)} alt={product.name} loading="lazy" onError={(event) => { event.currentTarget.src = productImage({ category: product.category }); event.currentTarget.onerror = null }} />
    </Link>
    <div className="product-info">
      <p className="product-meta">{product.category}{product.organic ? <span className="organic-tag">Organic</span> : null}</p>
      <h2><Link to={`/products/${product.id}`}>{product.name}</Link></h2>
      <p className="product-origin">{product.farmerDistrict || 'India'} · Fresh harvest</p>
      <div className="product-price"><strong>{formatRupees(product.pricePerKg)}</strong><span>per kg</span></div>
      {!compact && <p className="minimum-order">Minimum order {formatQuantity(product.minimumOrderQuantityKg)}</p>}
      <ProductPurchaseAction product={product} />
    </div>
  </article>
}
