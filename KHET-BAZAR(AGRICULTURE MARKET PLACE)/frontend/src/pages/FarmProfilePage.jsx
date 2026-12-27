import { useEffect, useState } from 'react'
import { Button, PageHeading, TextField } from '../components/Fields'
import { EmptyState, InlineNotice, LoadingState } from '../components/States'
import { api, errorMessage } from '../lib/api'
import { useAuth } from '../auth/AuthContext'

const empty = { farmName: '', village: '', district: '', state: '', cropsGrown: '', bankName: '', bankIfsc: '', bankAccountNumber: '' }

export default function FarmProfilePage() {
  const { session, ready } = useAuth()
  const [form, setForm] = useState(empty)
  const [exists, setExists] = useState(false)
  const [loading, setLoading] = useState(true)
  const [missing, setMissing] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  useEffect(() => {
    if (!ready) return undefined
    if (session?.role !== 'FARMER') { setLoading(false); return undefined }
    let active = true
    api.get('/farmers/me').then(({ data }) => {
      if (!active) return
      setExists(true); setMissing(false)
      setForm({ ...empty, ...data, cropsGrown: (data.cropsGrown || []).join(', '), bankAccountNumber: '' })
    }).catch((err) => {
      if (!active) return
      if (err.response?.status === 404) { setMissing(true); setExists(false); setForm(empty) }
      else setError(errorMessage(err, 'Could not load your farm profile.'))
    }).finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [ready, session?.role])
  const change = (key) => (event) => setForm((current) => ({ ...current, [key]: event.target.value }))
  async function submit(event) {
    event.preventDefault(); setBusy(true); setError(''); setMessage('')
    const payload = { ...form, cropsGrown: form.cropsGrown.split(',').map((crop) => crop.trim()).filter(Boolean) }
    try { await api({ method: exists ? 'put' : 'post', url: '/farmers/me', data: payload }); setExists(true); setMissing(false); setMessage('Farm profile saved.') }
    catch (err) { setError(errorMessage(err, 'Could not save your farm profile.')) }
    finally { setBusy(false) }
  }
  if (loading) return <LoadingState label="Loading farm profile" />
  return <>
    <PageHeading eyebrow="Farmer workspace" title="Farm profile" description="Manage the farm details shown with your produce listings." />
    {error && <InlineNotice tone="error">{error}</InlineNotice>}{message && <InlineNotice>{message}</InlineNotice>}
    {missing && !error && <EmptyState title="Create your farm profile">Add your farm details to help buyers understand where your produce comes from.</EmptyState>}
    <form className="product-form stack-form" onSubmit={submit}>
      <TextField id="farm-name" label="Farm name" placeholder="e.g. Green Valley Farm" required value={form.farmName} onChange={change('farmName')} />
      <div className="form-two-col"><TextField id="farm-village" label="Village" placeholder="Enter village" required value={form.village} onChange={change('village')} /><TextField id="farm-district" label="District" placeholder="Enter district" required value={form.district} onChange={change('district')} /></div>
      <TextField id="farm-state" label="State" placeholder="Enter state" required value={form.state} onChange={change('state')} />
      <TextField id="farm-crops" label="Crops grown" placeholder="e.g. Rice, Wheat" required value={form.cropsGrown} onChange={change('cropsGrown')} hint="Separate crop names with commas." />
      <h2 className="form-subhead">Bank details</h2>
      <TextField id="farm-bank" label="Bank name" placeholder="Enter bank name" required value={form.bankName} onChange={change('bankName')} />
      <div className="form-two-col"><TextField id="farm-ifsc" label="IFSC" placeholder="Enter IFSC" required value={form.bankIfsc} onChange={change('bankIfsc')} /><TextField id="farm-account" label="Account number (re-enter to save)" placeholder="Enter account number" type="password" required autoComplete="new-password" value={form.bankAccountNumber} onChange={change('bankAccountNumber')} hint={exists ? 'The saved account number is masked. Re-enter it only to change it.' : 'Account numbers are masked in profile responses.'} /></div>
      <Button type="submit" disabled={busy}>{busy ? 'Saving…' : exists ? 'Update farm profile' : 'Create farm profile'}</Button>
    </form>
  </>
}
