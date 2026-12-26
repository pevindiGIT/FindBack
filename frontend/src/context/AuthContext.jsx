import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { api, setAuthToken, setUnauthorizedHandler } from '../lib/api'

const TOKEN_KEY = 'findback-token'
const AuthContext = createContext(null)

// sessionStorage: survives a page refresh but ends when the tab closes.
function readToken() {
  try {
    return sessionStorage.getItem(TOKEN_KEY)
  } catch {
    return null
  }
}

function storeToken(token) {
  try {
    if (token) sessionStorage.setItem(TOKEN_KEY, token)
    else sessionStorage.removeItem(TOKEN_KEY)
  } catch {
    // Blocked storage: the user stays signed in until the page is reloaded.
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  // True while a saved token is being checked with the server.
  const [restoring, setRestoring] = useState(() => Boolean(readToken()))

  const signOut = useCallback(() => {
    setAuthToken(null)
    storeToken(null)
    setUser(null)
  }, [])

  useEffect(() => {
    setUnauthorizedHandler(signOut)
  }, [signOut])

  // Restore the session after a refresh.
  useEffect(() => {
    const saved = readToken()
    if (!saved) return

    const controller = new AbortController()
    setAuthToken(saved)

    api.me
      .profile(controller.signal)
      .then(setUser)
      .catch((error) => {
        if (error.name !== 'AbortError') signOut()
      })
      .finally(() => setRestoring(false))

    return () => controller.abort()
  }, [signOut])

  const startSession = useCallback((response) => {
    setAuthToken(response.token)
    storeToken(response.token)
    setUser(response.user)
    return response.user
  }, [])

  const signIn = useCallback(
    async (email, password) => startSession(await api.auth.login(email, password)),
    [startSession],
  )

  const register = useCallback(
    async (fullName, email, password) =>
      startSession(await api.auth.register(fullName, email, password)),
    [startSession],
  )

  const value = useMemo(
    () => ({
      user,
      restoring,
      isAdmin: user?.role === 'ADMIN',
      signIn,
      register,
      signOut,
      updateUser: setUser,   // after the profile was saved
    }),
    [user, restoring, signIn, register, signOut],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth must be used inside AuthProvider')
  return context
}
