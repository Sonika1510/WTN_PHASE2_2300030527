const LEGACY_SESSION_KEY = 'mandi-session'

export function clearLegacySession() {
  try {
    globalThis.localStorage?.removeItem?.(LEGACY_SESSION_KEY)
    globalThis.sessionStorage?.removeItem?.(LEGACY_SESSION_KEY)
  } catch {
    // Ignore storage access errors in restricted environments
  }
}

export function sanitizeSession(data) {
  if (!data || !data.userId) return null
  return {
    userId: data.userId,
    role: data.role,
    name: data.name,
    email: data.email,
    phone: data.phone || '',
    deliveryAddress: data.deliveryAddress || '',
  }
}
