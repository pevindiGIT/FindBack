// The only place that talks to the Spring Boot backend.
// Pages call these functions and never use fetch directly.

const BASE = import.meta.env.VITE_API_BASE_URL || ''

export class ApiError extends Error {
  constructor(status, message, fieldErrors) {
    super(message)
    this.status = status
    this.fieldErrors = fieldErrors || {}
  }
}

// Set by AuthContext. Kept here so request() can attach the token.
let token = null
let onUnauthorized = () => {}

export function setAuthToken(value) {
  token = value
}

export function setUnauthorizedHandler(handler) {
  onUnauthorized = handler
}

async function request(path, { method = 'GET', body, params, signal } = {}) {
  const url = new URL(BASE + path, window.location.origin)

  Object.entries(params || {}).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      url.searchParams.set(key, value)
    }
  })

  let response
  try {
    response = await fetch(url, {
      method,
      signal,
      headers: {
        ...(body ? { 'Content-Type': 'application/json' } : {}),
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
      body: body ? JSON.stringify(body) : undefined,
    })
  } catch (error) {
    if (error.name === 'AbortError') throw error
    throw new ApiError(0, 'Cannot reach the server. Check that the backend is running.')
  }

  const data = await response.json().catch(() => null)

  if (!response.ok) {
    // A 401 on a request that carried a token means the session ended.
    if (response.status === 401 && token) onUnauthorized()

    // 502/503/504 come from the dev proxy or a gateway when the backend is down.
    const unreachable = [502, 503, 504].includes(response.status)

    throw new ApiError(
      response.status,
      data?.message ||
        (unreachable
          ? 'Cannot reach the server. Check that the backend is running.'
          : 'Something went wrong. Try again.'),
      data?.fieldErrors,
    )
  }

  return data
}

export const api = {
  auth: {
    login: (email, password) =>
      request('/api/auth/login', { method: 'POST', body: { email, password } }),
    register: (fullName, email, password) =>
      request('/api/auth/register', { method: 'POST', body: { fullName, email, password } }),
  },
  me: {
    profile: (signal) => request('/api/me', { signal }),
    items: (signal) => request('/api/me/items', { signal }),
    claims: (signal) => request('/api/me/claims', { signal }),
    updateProfile: (fullName, contact) =>
      request('/api/me', { method: 'PUT', body: { fullName, contact } }),
    changePassword: (currentPassword, newPassword) =>
      request('/api/me/password', { method: 'POST', body: { currentPassword, newPassword } }),
  },
  items: {
    list: (params, signal) => request('/api/items', { params, signal }),
    get: (code, signal) => request(`/api/items/${code}`, { signal }),
    matches: (code, signal) => request(`/api/items/${code}/matches`, { signal }),
    create: (item) => request('/api/items', { method: 'POST', body: item }),
  },
  claims: {
    submit: (claim) => request('/api/claims', { method: 'POST', body: claim }),
  },
  admin: {
    claims: (status, signal) => request('/api/admin/claims', { params: { status }, signal }),
    approve: (code) => request(`/api/admin/claims/${code}/approve`, { method: 'POST' }),
    reject: (code, reason) =>
      request(`/api/admin/claims/${code}/reject`, { method: 'POST', body: { reason } }),
    returnItem: (code) => request(`/api/admin/items/${code}/return`, { method: 'POST' }),
    closeItem: (code) => request(`/api/admin/items/${code}/close`, { method: 'POST' }),
  },
}
