// Rules for the claim form. Limits are the ones in the backend's ClaimRequest.

export const LIMITS = { claimantName: 150, claimantContact: 255, proofDescription: 2000 }

export function validate(values) {
  const errors = {}
  const text = (field) => values[field].trim()

  if (!text('claimantName')) errors.claimantName = 'Enter your name.'
  else if (text('claimantName').length > LIMITS.claimantName) {
    errors.claimantName = `Use at most ${LIMITS.claimantName} characters.`
  }

  if (!text('claimantContact')) errors.claimantContact = 'Enter a way to reach you.'
  else if (text('claimantContact').length > LIMITS.claimantContact) {
    errors.claimantContact = `Use at most ${LIMITS.claimantContact} characters.`
  }

  if (!text('proofDescription')) errors.proofDescription = 'Describe how you can show the item is yours.'
  else if (text('proofDescription').length > LIMITS.proofDescription) {
    errors.proofDescription = `Use at most ${LIMITS.proofDescription} characters.`
  }

  return errors
}

// Why an item cannot be claimed, from its type and status. null = it can.
export function ineligibleReason(item) {
  if (item.type !== 'FOUND') {
    return 'Only found items can be claimed. If you found this item, report it instead.'
  }

  switch (item.status) {
    case 'FOUND':
      return null
    case 'CLAIM_PENDING':
      return 'Another claim on this item is waiting for review. If it is rejected, the item can be claimed again.'
    case 'APPROVED':
      return 'A claim on this item has already been approved.'
    case 'RETURNED':
      return 'This item has already been returned to its owner.'
    case 'CLOSED':
      return 'This item has been closed.'
    default:
      return 'This item cannot be claimed right now.'
  }
}
