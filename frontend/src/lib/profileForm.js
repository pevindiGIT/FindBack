// Limits match the backend (UpdateProfileRequest, ChangePasswordRequest).
export const LIMITS = { name: 150, contact: 255, passwordMin: 8, passwordMax: 72 }

export function validateProfile({ fullName, contact }) {
  const errors = {}
  if (!fullName.trim()) errors.fullName = 'Enter your name.'
  else if (fullName.trim().length > LIMITS.name) errors.fullName = `Use at most ${LIMITS.name} characters.`
  if (contact.trim().length > LIMITS.contact) errors.contact = `Use at most ${LIMITS.contact} characters.`
  return errors
}

// BCrypt only reads 72 bytes, so the limit is in bytes, not characters.
const bytes = (text) => new TextEncoder().encode(text).length

export function validatePassword({ current, next, confirm }) {
  const errors = {}
  if (!current) errors.current = 'Enter your current password.'
  if (next.length < LIMITS.passwordMin) errors.next = `Use at least ${LIMITS.passwordMin} characters.`
  else if (bytes(next) > LIMITS.passwordMax) errors.next = `Use at most ${LIMITS.passwordMax} bytes (fewer with emoji or accents).`
  else if (next === current) errors.next = 'Choose a password different from the current one.'
  if (confirm !== next) errors.confirm = 'The two passwords do not match.'
  return errors
}
