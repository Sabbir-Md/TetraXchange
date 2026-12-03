
import apiClient from '@/services/api/client'
import { mockUserApi } from './mockUserApi'

const useMockAccount =
  process.env.NODE_ENV === 'development' &&
  process.env.VUE_APP_USE_MOCK_ACCOUNT === 'true'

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

  // Retrieve current user's private profile
  getMyProfile() {
    if (useMockAccount) {
      return mockUserApi.getMyProfile()
    }

    return apiClient.get('/user/me')
  },

  // Update current user's private profile
  updateMyProfile(request) {
    if (useMockAccount) {
      return mockUserApi.updateMyProfile(request)
    }

    return apiClient.patch('/user/me', request)
  }

}
