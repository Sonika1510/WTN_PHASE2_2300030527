import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api, errorMessage } from '../lib/api'
import ProductCard from '../components/ProductCard'
import { Button, TextField } from '../components/Fields'
import { EmptyState, ErrorState, LoadingState } from '../components/States'

const categoryDetails = {
  Rice: 'Everyday grain and regional varieties',
  Wheat: 'Whole grain and seasonal harvests',
  Pulses: 'Dal, beans and lentils from growers',
  Vegetables: 'Fresh seasonal vegetables',
  Fruits: 'Orchard produce and local fruit',
  Spices: 'Whole and dried spices',
}

export default function HomePage() {
  const navigate = useNavigate()
  const [categories, setCategories] = useState([])
  const [products, setProducts] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [keyword, setKeyword] = useState('')
  useEffect(() => {
    async function load() {
      setLoading(true); setError('')
      try {
        const [categoryResponse, productResponse] = await Promise.all([
          api.get('/products/categories'),
          api.get('/products', { params: { sortBy: 'harvestDate', direction: 'desc', page: 0, size: 4 } }),
        ])
        setCategories(categoryResponse.data)
        setProducts(productResponse.data.content || [])
      } catch (err) { setError(errorMessage(err, 'Marketplace listings are unavailable right now.')) }
      finally { setLoading(false) }
    }
    load()
  }, [])
  function search(event) { event.preventDefault(); navigate(`/search${keyword.trim() ? `?keyword=${encodeURIComponent(keyword.trim())}` : ''}`) }

  return <>
    <section className="home-intro"><div className="home-copy"><p className="eyebrow">A produce marketplace rooted in India</p><h1>From the farm.<br /><span className="hero-highlight">Into the market.</span></h1><p>Find harvests listed by farmers, with clear prices per kilogram and minimum order quantities.</p><form className="home-search" onSubmit={search}><TextField id="home-search" label="Search produce" placeholder="Try rice, mango, Guntur" value={keyword} onChange={(event) => setKeyword(event.target.value)} /><Button type="submit">Search produce</Button></form></div><div className="home-side-note"><span className="note-rule" /><p>For households, retailers, kitchens and wholesale buyers.</p><Link to="/register">Join the marketplace <span aria-hidden="true">→</span></Link></div></section>
    <section className="home-section"><div className="section-heading"><div><p className="eyebrow">Shop by crop</p><h2>Browse categories</h2></div><Link to="/search">View all produce <span aria-hidden="true">→</span></Link></div>{error ? <ErrorState message={error} /> : loading ? <LoadingState label="Loading categories" /> : <div className="category-grid">{categories.map((category, index) => <Link key={category} className="category-card" to={`/search?category=${encodeURIComponent(category)}`}><span className="category-index">0{index + 1}</span><h3>{category}</h3><p>{categoryDetails[category] || `Browse ${category.toLowerCase()} listings`}</p><span className="category-arrow" aria-hidden="true">→</span></Link>)}</div>}</section>
    <section className="home-section latest-section"><div className="section-heading"><div><p className="eyebrow">Current listings</p><h2>Latest produce</h2><p>Listings with the most recent harvest dates.</p></div><Link to="/search">Search all produce <span aria-hidden="true">→</span></Link></div>{error ? <ErrorState message={error} /> : loading ? <LoadingState label="Loading latest produce" /> : products.length ? <div className="product-grid latest-grid">{products.map((product) => <ProductCard key={product.id} product={product} compact />)}</div> : <EmptyState title="No current listings" action={<Link className="button button-secondary" to="/register">Register as a farmer</Link>}>New produce listings will appear here as farmers add their harvest.</EmptyState>}</section>
    <section className="home-bottom"><p className="eyebrow">Khet Bazaar</p><h2>Clear listings for better buying decisions.</h2><p>Compare product details and prices before placing an order. The checkout price is confirmed from the current listing.</p><Link className="button button-primary" to="/search">Browse produce</Link></section>
  </>
}
