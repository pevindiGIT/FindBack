// Rules and wording for the Report lost / found form.
// Limits are the ones in the backend's CreateItemRequest.

export const LIMITS = { name: 150, category: 100, location: 200, description: 2000, contact: 255 }

// A fixed list, because matching compares categories for an exact (case-insensitive) match.
export const CATEGORIES = [
  'Electronics',
  'Bags',
  'Wallets and cards',
  'Keys',
  'Clothing',
  'Books and stationery',
  'Accessories',
  'ID and documents',
  'Sports gear',
  'Other',
]

export const COPY = {
  LOST: {
    heading: 'Report a lost item',
    intro: 'The more precisely you describe it, the better the chance of a match.',
    name: 'What did you lose?',
    location: 'Where did you last see it?',
    date: 'Date you lost it',
    description: 'Describe it',
    descriptionHint: 'Colour, brand, marks, what was inside.',
    contactHint: 'Private. It is never shown on the public list.',
    submit: 'Report lost item',
  },
  FOUND: {
    heading: 'Report a found item',
    intro: 'Say where you found it and, if you can, where it is being kept.',
    name: 'What did you find?',
    location: 'Where did you find it?',
    date: 'Date you found it',
    description: 'Describe it',
    descriptionHint: 'Keep one detail back. An owner should be able to name it when claiming.',
    contactHint: 'Private. It is never shown on the public list.',
    submit: 'Report found item',
  },
}

// Today as YYYY-MM-DD in the user's own timezone.
export function today() {
  return new Date().toLocaleDateString('en-CA')
}

export function validate(values) {
  const errors = {}
  const text = (field) => values[field].trim()

  if (!text('name')) errors.name = 'Enter the item name.'
  else if (text('name').length > LIMITS.name) errors.name = `Use at most ${LIMITS.name} characters.`

  if (!values.category) errors.category = 'Choose a category.'

  if (!text('location')) errors.location = 'Enter a location.'
  else if (text('location').length > LIMITS.location) {
    errors.location = `Use at most ${LIMITS.location} characters.`
  }

  if (!values.eventDate) errors.eventDate = 'Enter a date.'
  else if (!/^\d{4}-\d{2}-\d{2}$/.test(values.eventDate) || Number.isNaN(Date.parse(values.eventDate))) {
    errors.eventDate = 'Enter a valid date.'
  } else if (values.eventDate > today()) errors.eventDate = 'The date cannot be in the future.'

  if (!text('description')) errors.description = 'Add a description.'
  else if (text('description').length > LIMITS.description) {
    errors.description = `Use at most ${LIMITS.description} characters.`
  }

  if (!text('contact')) errors.contact = 'Enter a way to reach you.'
  else if (text('contact').length > LIMITS.contact) {
    errors.contact = `Use at most ${LIMITS.contact} characters.`
  }

  return errors
}
