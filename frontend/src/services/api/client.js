
import axios from 'axios'

const apiClient = axios.create({
  baseURL: process.env.VUE_APP_API_BASE_URL || '/api',
  timeout: 10000,

  headers: {
    'Content-Type': 'application/json'
  }
})

apiClient.interceptors.response.use(
  response => {
    const result = response.data

    if (result.code !== 200) {
      return Promise.reject(
        new Error(result.msg || 'Request failed')
      )
    }

    return result.data
  },

  error => {
    return Promise.reject(
      new Error(
        error.response?.data?.msg ||
        error.message ||
        'Unable to connect to the server'
      )
    )
  }
)

export default apiClient
