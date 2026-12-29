import { createContext, useContext, useEffect, useMemo, useRef, useState } from 'react'
import { api } from '../lib/api'
import { clearLegacySession, sanitizeSession } from '../lib/session'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [session, setSession] = useState(null)
  const [ready, setReady] = useState(false)
  const lifecycle = useRef(0)

  useEffect(() => {
    clearLegacySession()
    let active = true
    const requestLifecycle = lifecycle.current
    api.get('/auth/profile', { headers: { 'X-Skip-Auth-Event': '1' } })
      .then(({ data }) => { if (active && lifecycle.current === requestLifecycle) setSession(sanitizeSession(data)) })
      .catch(() => { if (active && lifecycle.current === requestLifecycle) setSession(null) })
      .finally(() => { if (active && lifecycle.current === requestLifecycle) setReady(true) })
    return () => { active = false }
  }, [])

  useEffect(() => {
    const handleUnauthorized = () => setSession(null)
    window.addEventListener('marketplace:unauthorized', handleUnauthorized)
    return () => window.removeEventListener('marketplace:unauthorized', handleUnauthorized)
  }, [])

  const value = useMemo(() => ({
    session,
    ready,
    signIn: (data) => {
      lifecycle.current += 1
      clearLegacySession()
      setReady(true)
      setSession(sanitizeSession(data))
    },
    signOut: () => {
      lifecycle.current += 1
      clearLegacySession()
      setSession(null)
      api.post('/auth/logout').catch(() => {})
    },
    async refreshProfile() {
      const { data } = await api.get('/auth/profile')
      setSession((current) => (current ? sanitizeSession(data) : current))
    },
  }), [session, ready])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const auth = useContext(AuthContext)
  if (!auth) throw new Error('useAuth must be used inside AuthProvider')
  return auth
}
