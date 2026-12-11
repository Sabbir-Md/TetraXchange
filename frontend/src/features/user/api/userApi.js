import apiClient from '@/services/api/client'

export const userApi = {

  // Retrieve all public user profiles
  getAllUsers() {

    return apiClient.get('/user/FindAll')

  },

  // Retrieve an individual public profile
  getUserById(id) {

    return apiClient.get(`/user/Find/${id}`)

  },

  // Retrieve User Service port
  getServicePort() {

    return apiClient.get('/user/port')

  },

  // Create authenticated user's profile
  createProfile(request) {

    return apiClient.post('/user/Create', request)

  },

  // Retrieve authenticated user's profile
  getMyProfile() {

    return apiClient.get('/user/Me')

  },

  // Update authenticated user's profile
  updateMyProfile(request) {

    return apiClient.put('/user/Update', request)

  }

}