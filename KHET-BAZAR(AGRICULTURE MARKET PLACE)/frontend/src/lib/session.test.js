import { afterEach, describe, expect, it } from 'vitest'
import { clearLegacySession, sanitizeSession } from './session'

describe('Cookie-backed UI session hygiene', () => {
  afterEach(() => {
    delete globalThis.localStorage
    delete globalThis.sessionStorage
  })

  it('strips accessToken from in-memory session state', () => {
    const clean = sanitizeSession({
      userId: '10000000-0000-0000-0000-000000000001',
      role: 'RETAILER',
      name: 'Buyer',
      email: 'buyer@test.local',
      accessToken: 'secret-jwt-should-not-remain',
    })
    expect(clean).toEqual({
      userId: '10000000-0000-0000-0000-000000000001',
      role: 'RETAILER',
      name: 'Buyer',
      email: 'buyer@test.local',
      phone: '',
      deliveryAddress: '',
    })
    expect('accessToken' in clean).toBe(false)
  })

  it('clears legacy mandi-session entries from browser storage', () => {
    const local = new Map([['mandi-session', '{"accessToken":"old"}']])
    const sess = new Map([['mandi-session', '{"accessToken":"old"}']])
    globalThis.localStorage = { removeItem: (k) => local.delete(k) }
    globalThis.sessionStorage = { removeItem: (k) => sess.delete(k) }

    clearLegacySession()
    expect(local.has('mandi-session')).toBe(false)
    expect(sess.has('mandi-session')).toBe(false)
  })
})
