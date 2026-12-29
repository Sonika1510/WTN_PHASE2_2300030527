import { describe, expect, it } from 'vitest'
import { formatQuantity, formatRupees } from './format'

describe('Indian marketplace formatting', () => {
  it('formats prices as rupees with Indian grouping', () => {
    expect(formatRupees(12500)).toBe('₹12,500.00')
  })

  it('formats produce quantities in kilograms', () => {
    expect(formatQuantity(1250.5)).toBe('1,250.5 kg')
  })
})
