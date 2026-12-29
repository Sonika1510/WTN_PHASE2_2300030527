import { useCallback, useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { Button, PageHeading, SelectField } from '../components/Fields'
import { ErrorState, InlineNotice, LoadingState } from '../components/States'
import { api, errorMessage } from '../lib/api'
import { formatRupees } from '../lib/format'

const statusText = { PENDING_STOCK: 'Stock reservation is in progress. Refresh this page when the order is awaiting payment.', CONFIRMED: 'This order is already paid.', CANCELLED: 'This order is cancelled and cannot be paid.' }

export default function PaymentPage() {
  const { orderId } = useParams()
  const [order, setOrder] = useState(null); const [methods, setMethods] = useState([])
  const [method, setMethod] = useState('UPI'); const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(true); const [busy, setBusy] = useState(false); const [error, setError] = useState('')
  const load = useCallback(async () => { setLoading(true); setError(''); try { const [orderResponse, modeResponse] = await Promise.all([api.get(`/orders/${orderId}`), api.get('/payments/test-mode')]); setOrder(orderResponse.data); setMethods(modeResponse.data.methods) } catch (err) { setError(errorMessage(err, 'Payment details are unavailable.')) } finally { setLoading(false) } }, [orderId])
  useEffect(() => { load() }, [load])
  async function pay(event) { event.preventDefault(); setBusy(true); setError(''); try { const { data } = await api.post(`/payments/orders/${orderId}`, { method, outcome: 'SUCCESS' }); setResult(data); await load() } catch (err) { setError(errorMessage(err, 'The payment could not be completed. Please try again.')) } finally { setBusy(false) } }
  if (loading) return <LoadingState label="Loading payment" />
  if (error && !order) return <ErrorState message={error} onRetry={load} />
  return <>
    <PageHeading eyebrow="Secure order payment" title="Payment" description={`Order #${order.id.slice(0, 8).toUpperCase()} · ${formatRupees(order.total)}`} />
    <div className="test-mode-banner"><strong>SIMULATED PAYMENT</strong><span>No real money is transferred until a genuine payment gateway is integrated.</span></div>
    {error && <InlineNotice tone="error">{error}</InlineNotice>}
    {result && <InlineNotice tone={result.outcome === 'SUCCESS' ? 'info' : 'error'}>Payment result: {result.outcome.toLowerCase()}. Order status will update after the payment event is processed.</InlineNotice>}
    <section className="payment-panel"><h2>Choose a payment method</h2>
      {order.status === 'AWAITING_PAYMENT' && !result ? <form className="payment-form stack-form" onSubmit={pay}>
        <SelectField id="payment-method" label="Payment method" value={method} onChange={(event) => setMethod(event.target.value)}>{methods.map((item) => <option value={item} key={item}>{item === 'NET_BANKING' ? 'Net banking' : item}</option>)}</SelectField>
        <p className="muted-copy">The amount is loaded from the saved order and cannot be changed here.</p>
        <Button type="submit" disabled={busy}>{busy ? 'Processing simulated payment…' : `Pay ${formatRupees(order.total)}`}</Button>
      </form> : <div className="payment-wait"><p>{result ? 'Your payment attempt was recorded. Refresh the order list to see the final event-driven status.' : statusText[order.status] || 'This order is not awaiting payment.'}</p>{order.status === 'PENDING_STOCK' && !result && <Button variant="secondary" onClick={load}>Refresh order status</Button>}</div>}
    </section><Link className="back-link" to="/orders">Return to my orders</Link>
  </>
}
