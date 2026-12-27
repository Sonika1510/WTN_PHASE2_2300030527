import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import { Button, PageHeading, SelectField, TextField } from '../components/Fields'
import { InlineNotice } from '../components/States'
import { api, errorMessage } from '../lib/api'

export function LoginPage() {
  const { signIn } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const change = (key) => (event) => setForm((value) => ({ ...value, [key]: event.target.value }))
  async function submit(event) {
    event.preventDefault(); setBusy(true); setError('')
    try {
      const { data } = await api.post('/auth/login', form)
      signIn(data)
      navigate(data.role === 'FARMER' ? '/dashboard' : '/produce', { replace: true })
    } catch (err) { setError(errorMessage(err, 'Check your email and password, then try again.')) }
    finally { setBusy(false) }
  }
  return <section className="auth-wrap"><div className="auth-card"><PageHeading eyebrow="Welcome back" title="Sign in" description="Access your marketplace account." />{error && <InlineNotice tone="error">{error}</InlineNotice>}<form onSubmit={submit} className="stack-form"><TextField id="email" label="Email address" type="email" autoComplete="email" required value={form.email} onChange={change('email')} /><TextField id="password" label="Password" type="password" autoComplete="current-password" required value={form.password} onChange={change('password')} /><Button type="submit" disabled={busy}>{busy ? 'Signing in…' : 'Sign in'}</Button></form><p className="auth-foot">New to Khet Bazaar? <Link to="/register">Create an account</Link></p></div></section>
}

export function RegisterPage() {
  const { signIn } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ name: '', email: '', password: '', role: 'CUSTOMER', phone: '', deliveryAddress: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const change = (key) => (event) => setForm((value) => ({ ...value, [key]: event.target.value }))
  async function submit(event) {
    event.preventDefault(); setBusy(true); setError('')
    try {
      const { data } = await api.post('/auth/register', form)
      signIn(data)
      navigate(data.role === 'FARMER' ? '/dashboard' : '/produce', { replace: true })
    } catch (err) { setError(errorMessage(err, 'We couldn’t create the account. Please check the details.')) }
    finally { setBusy(false) }
  }
  return <section className="auth-wrap"><div className="auth-card auth-card-wide"><PageHeading eyebrow="Join the marketplace" title="Create an account" description="Choose how you take part in the produce trade." />{error && <InlineNotice tone="error">{error}</InlineNotice>}<form onSubmit={submit} className="stack-form"><TextField id="name" label="Full name" autoComplete="name" required maxLength="120" value={form.name} onChange={change('name')} /><TextField id="email" label="Email address" type="email" autoComplete="email" required value={form.email} onChange={change('email')} /><TextField id="password" label="Password" type="password" autoComplete="new-password" minLength="8" required value={form.password} onChange={change('password')} /><SelectField id="role" label="Account type" value={form.role} onChange={change('role')}><option value="CUSTOMER">Customer</option><option value="RETAILER">Retailer</option><option value="WHOLESALER">Wholesaler</option><option value="FARMER">Farmer</option></SelectField><TextField id="phone" label="Phone number" type="tel" autoComplete="tel" value={form.phone} onChange={change('phone')} /><TextField id="address" label="Delivery address" autoComplete="street-address" value={form.deliveryAddress} onChange={change('deliveryAddress')} />{form.role === 'FARMER' && <p className="form-note">Farmer profile and produce details can be added after registration.</p>}<Button type="submit" disabled={busy}>{busy ? 'Creating account…' : 'Create account'}</Button></form><p className="auth-foot">Already registered? <Link to="/login">Sign in</Link></p></div></section>
}
