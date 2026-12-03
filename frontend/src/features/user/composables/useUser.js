
import { ref } from 'vue'
import { userApi } from '../api/userApi'

export function useUser() {

  const user = ref(null)
  const loading = ref(false)
  const error = ref(null)

  let requestId = 0

  async function fetchUser(id) {

    const currentRequest = ++requestId

    loading.value = true
    error.value = null
    user.value = null

    try {
      const result = await userApi.getUserById(id)

      if (currentRequest !== requestId) return

      if (!result) {
        throw new Error('User not found')
      }

      user.value = result

    } catch (err) {

      if (currentRequest === requestId) {
        error.value = err.message
      }

    } finally {

      if (currentRequest === requestId) {
        loading.value = false
      }

    }
  }

  return {
    user,
    loading,
    error,
    fetchUser
  }
}
