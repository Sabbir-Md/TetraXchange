import axios from 'axios'

const SESSION_KEY = 'tetraxchange.auth.session'

const apiClient = axios.create({

  baseURL: '/api',

  timeout: 10000

})

// ========================================
// Request interceptor
// ========================================

apiClient.interceptors.request.use(

  config => {

    // Restrict requests to the application API
    if (
      config.baseURL !== '/api' ||
      typeof config.url !== 'string' ||
      !config.url.startsWith('/') ||
      config.url.startsWith('//') ||
      config.url.includes('\\')
    ) {
      throw new Error('Invalid API destination')
    }

    const publicAuthEndpoints = [
      '/identity/Login',
      '/identity/Register'
    ]

    if (publicAuthEndpoints.includes(config.url)) {
      return config
    }

    try {

      const stored = sessionStorage.getItem(SESSION_KEY)

      const session = stored
        ? JSON.parse(stored)
        : null

      if (
        session?.accessToken &&
        session.expiresAt > Date.now()
      ) {

        config.headers = config.headers || {}

        config.headers.Authorization =
          `Bearer ${session.accessToken}`

      }

    } catch {

      // Ignore unavailable or invalid session storage

    }

    return config

  },

  error => Promise.reject(error)

)

// ========================================
// Response interceptor
// ========================================

apiClient.interceptors.response.use(

  response => {

  // Successful DELETE requests may return no content
  if (response.status === 204) {
    return null
  }

  const result = response.data
    if (result?.code !== 200) {

      const error = new Error(
        result?.msg || 'Request failed'
      )

      error.status = response.status
      error.code = result?.code

      return Promise.reject(error)

    }

    return result.data

  },

  error => {

    const status = error.response?.status
    const response = error.response?.data

    const messages = {
  400: 'Invalid request',
  401: 'Authentication required or invalid credentials',
  403: 'Access denied',
  404: 'Requested resource not found',
  409: 'Resource already exists',
  413: 'The uploaded file is too large',
  415: 'Unsupported file type',
  422: 'Unable to process the request',
  500: 'Internal server error',
  503: 'Service temporarily unavailable'
}

    const apiError = new Error(

      response?.msg ||
      response?.message ||
      messages[status] ||
      error.message ||
      'Unable to connect to the server'

    )

    apiError.status = status
    apiError.code = response?.code

    return Promise.reject(apiError)

  }

)

export default apiClient