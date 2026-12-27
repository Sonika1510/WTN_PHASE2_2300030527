const rupees = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 })
const numbers = new Intl.NumberFormat('en-IN', { maximumFractionDigits: 2 })

export const formatRupees = (amount) => rupees.format(Number(amount ?? 0))
export const formatQuantity = (quantity) => `${numbers.format(Number(quantity ?? 0))} kg`
export const formatDate = (value) => value ? new Intl.DateTimeFormat('en-IN', { dateStyle: 'medium' }).format(new Date(value)) : '—'
