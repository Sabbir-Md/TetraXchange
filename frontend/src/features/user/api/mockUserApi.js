
const STORAGE_KEY = 'tetraxchange.mock.profile'

const defaultProfile = {
  id: 1,
  identityId: 1,
  firstName: 'Mahamudul',
  lastName: 'Hasan',
  username: 'sabbir101',
  email: 'demo@example.com',
  phoneNumber: '',
  bio: 'Technology enthusiast and software developer.',
  avatarUrl: null
}

const editableFields = [
  'firstName',
  'lastName',
  'phoneNumber',
  'bio',
  'avatarUrl'
]

// Simulate network latency
function delay(ms = 400) {
  return new Promise(resolve => setTimeout(resolve, ms))
}

// Retrieve profile from local storage
function readProfile() {
  try {
    const stored = localStorage.getItem(STORAGE_KEY)

    return stored
      ? { ...defaultProfile, ...JSON.parse(stored) }
      : { ...defaultProfile }

  } catch {
    return { ...defaultProfile }
  }
}

export const mockUserApi = {

  // Retrieve current user's profile
  async getMyProfile() {
    await delay()

    return readProfile()
  },

  // Update current user's profile
  async updateMyProfile(request) {
    await delay(600)

    const profile = readProfile()

    editableFields.forEach(field => {
      if (request[field] !== undefined) {
        profile[field] = request[field]
      }
    })

    localStorage.setItem(
      STORAGE_KEY,
      JSON.stringify(profile)
    )

    return { ...profile }
  },

  // Reset demonstration profile
  async resetProfile() {
    localStorage.removeItem(STORAGE_KEY)

    return { ...defaultProfile }
  }

}

