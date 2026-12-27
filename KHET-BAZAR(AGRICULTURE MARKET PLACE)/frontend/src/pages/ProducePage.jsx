import { useCallback, useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { api, errorMessage } from '../lib/api'
import ProductCard from '../components/ProductCard'
import { Button, SelectField, TextField } from '../components/Fields'
import { EmptyState, ErrorState, InlineNotice, LoadingState } from '../components/States'

const emptyFilters = { keyword: '', category: '', district: '', minPrice: '', maxPrice: '', organic: '' }

export default function ProducePage() {
  const [searchParams] = useSearchParams()
  const initialFilters = { ...emptyFilters, keyword: searchParams.get('keyword') || '', category: searchParams.get('category') || '' }
  const [filters, setFilters] = useState(initialFilters)
  const [query, setQuery] = useState(initialFilters)
  const [sortBy, setSortBy] = useState('name')
  const [direction, setDirection] = useState('asc')
  const [page, setPage] = useState(0)
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [filterError, setFilterError] = useState('')

  const load = useCallback(async () => {
    setLoading(true); setError('')
    try {
      const params = { ...query, sortBy, direction, page, size: 12 }
      Object.keys(params).forEach((key) => { if (params[key] === '' || params[key] == null) delete params[key] })
      const { data } = await api.get('/products', { params })
      setResult(data)
    } catch (err) { setError(errorMessage(err, 'The produce list is unavailable right now.')) }
    finally { setLoading(false) }
  }, [query, sortBy, direction, page])

  useEffect(() => { load() }, [load])
  useEffect(() => {
    const next = { ...emptyFilters, keyword: searchParams.get('keyword') || '', category: searchParams.get('category') || '' }
    setFilters(next); setQuery(next); setPage(0)
  }, [searchParams])
  const update = (key) => (event) => {
    setFilterError('')
    setFilters((current) => ({ ...current, [key]: event.target.value }))
  }
  const applyFilters = (event) => {
    event.preventDefault()
    const hasMin = filters.minPrice !== ''
    const hasMax = filters.maxPrice !== ''
    const minVal = Number(filters.minPrice)
    const maxVal = Number(filters.maxPrice)
    if ((hasMin && (!Number.isFinite(minVal) || minVal < 0)) || (hasMax && (!Number.isFinite(maxVal) || maxVal < 0))) {
      setFilterError('Prices must be zero or greater.')
      return
    }
    if (hasMin && hasMax && minVal > maxVal) {
      setFilterError('Minimum price cannot exceed maximum price.')
      return
    }
    setFilterError('')
    setPage(0)
    setQuery(filters)
  }
  const clearFilters = () => { setFilterError(''); setFilters(emptyFilters); setQuery(emptyFilters); setPage(0) }
  const products = result?.content ?? []

  return <>
    <div className="market-intro"><div><p className="eyebrow">Khet Bazaar · Produce exchange</p><h1>Find the right produce<br className="desktop-break" /> for your market.</h1><p>Browse seasonal harvests listed by farmers. Compare prices, minimum orders, and growing districts.</p></div><div className="intro-note"><span className="note-rule" /><p>For homes, shops, kitchens and wholesale buyers.</p></div></div>
    <div className="browse-heading"><div><h2>Fresh from the farm</h2><p className="page-description">Explore produce currently listed on the marketplace.</p></div><div className="sort-controls"><SelectField id="sort" label="Sort by" value={sortBy} onChange={(event) => { setSortBy(event.target.value); setPage(0) }}><option value="name">Product name</option><option value="price">Price</option><option value="harvestDate">Harvest date</option></SelectField><SelectField id="direction" label="Direction" value={direction} onChange={(event) => { setDirection(event.target.value); setPage(0) }}><option value="asc">Ascending</option><option value="desc">Descending</option></SelectField></div></div>
    <div className="catalog-layout">
      <aside className="filter-panel"><div className="filter-title"><h2>Filter produce</h2><button type="button" className="text-button" onClick={clearFilters}>Clear all</button></div>
        <form onSubmit={applyFilters}>
          <TextField id="keyword" label="Search produce" placeholder="e.g. basmati rice" value={filters.keyword} onChange={update('keyword')} />
          <SelectField id="category" label="Category" value={filters.category} onChange={update('category')}><option value="">All categories</option>{['Rice', 'Wheat', 'Pulses', 'Vegetables', 'Fruits', 'Spices'].map((category) => <option key={category}>{category}</option>)}</SelectField>
          <TextField id="district" label="District" placeholder="Enter district" value={filters.district} onChange={update('district')} />
          <fieldset className="price-fields"><legend>Price per kg</legend><TextField id="min-price" label="Minimum (₹)" placeholder="Min" inputMode="decimal" type="number" min="0" step="0.01" value={filters.minPrice} onChange={update('minPrice')} /><TextField id="max-price" label="Maximum (₹)" placeholder="Max" inputMode="decimal" type="number" min="0" step="0.01" value={filters.maxPrice} onChange={update('maxPrice')} /></fieldset>
          {filterError && <InlineNotice tone="error">{filterError}</InlineNotice>}
          <SelectField id="organic" label="Farming method" value={filters.organic} onChange={update('organic')}>
            <option value="">All products</option>
            <option value="true">Organic products</option>
            <option value="false">Non-organic products</option>
          </SelectField>
          <Button type="submit" className="filter-submit">Apply filters</Button>
        </form>
      </aside>
      <section className="catalog-results" aria-live="polite">
        {loading ? <LoadingState label="Loading produce" /> : error ? <ErrorState message={error} onRetry={load} /> : products.length ? <>
          <p className="result-count">{result.totalElements} {result.totalElements === 1 ? 'listing' : 'listings'} found</p>
          <div className="product-grid">{products.map((product) => <ProductCard product={product} key={product.id} />)}</div>
          <div className="pagination"><Button variant="secondary" disabled={page <= 0} onClick={() => setPage((current) => current - 1)}>Previous</Button><span>Page {page + 1} of {Math.max(result.totalPages, 1)}</span><Button variant="secondary" disabled={page + 1 >= result.totalPages} onClick={() => setPage((current) => current + 1)}>Next</Button></div>
        </> : <EmptyState title="No produce found" action={<Button variant="secondary" onClick={clearFilters}>Clear filters</Button>}>Try a different search or remove a filter to see more listings.</EmptyState>}
      </section>
    </div>
  </>
}
