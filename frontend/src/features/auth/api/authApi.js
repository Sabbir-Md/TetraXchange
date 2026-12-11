import apiClient from '@/services/api/client'

export const authApi = {

  // Register a new identity
  register(request) {
    return apiClient.post('/identity/Register', request)
  },

  // Authenticate and receive JWT
  login(request) {
    return apiClient.post('/identity/Login', request)
  },

  // Retrieve authenticated identity
  getCurrentIdentity() {
    return apiClient.get('/identity/Me')
  },

  // Retrieve own identity by ID
  getIdentityById(id) {
    return apiClient.get(`/identity/Find/${id}`)
  }

}