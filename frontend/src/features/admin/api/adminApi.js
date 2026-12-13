
import axios from 'axios'

const SESSION_KEY = 'tetraxchange.auth.session'

const client = axios.create({
  baseURL: '/api/admin',
  timeout: 30000
})

client.interceptors.request.use(config => {
  const session = JSON.parse(
    sessionStorage.getItem(SESSION_KEY) || 'null'
  )

  if (
    !session?.accessToken ||
    session.expiresAt <= Date.now() ||
    session.identity?.role !== 'ADMIN'
  ) {
    const error = new Error('Administrator authentication required')
    error.status = 401
    throw error
  }

  config.headers = config.headers || {}

  config.headers.Authorization =
    `Bearer ${session.accessToken}`

  return config
})

client.interceptors.response.use(
  response => {
    const result = response.data

    if (
      result &&
      typeof result === 'object' &&
      'code' in result
    ) {
      if (result.code !== 200) {
        throw new Error(result.msg || 'Request failed')
      }

      return result.data
    }

    return result
  },

  error => {
    const status = error.response?.status || error.status

    const messages = {
      400: 'Invalid request',
      401: 'Session expired or authentication required',
      403: 'Administrator access denied',
      404: 'Resource not found',
      409: 'Operation conflicts with current status',
      500: 'Internal server error',
      502: 'Downstream service unavailable',
      503: 'Service temporarily unavailable'
    }

    const apiError = new Error(
      error.response?.data?.message ||
      error.response?.data?.msg ||
      messages[status] ||
      error.message ||
      'Unable to connect to the server'
    )

    apiError.status = status

    return Promise.reject(apiError)
  }
)

export const adminApi = {

  // Dashboard
  dashboard: () =>
    client.get('/dashboard/overview'),

  services: () =>
    client.get('/system/services'),

  // Users
  users: params =>
    client.get('/users', { params }),

  user: id =>
    client.get(`/users/${id}`),

  userStatistics: () =>
    client.get('/users/statistics'),

  suspendUser: (id, reason) =>
    client.put(`/users/${id}/suspend`, { reason }),

  activateUser: (id, reason) =>
    client.put(`/users/${id}/activate`, { reason }),

  // Products
  products: params =>
    client.get('/products', { params }),

  product: id =>
    client.get(`/products/${id}`),

  productStatistics: () =>
    client.get('/products/statistics'),

  restrictProduct: (id, reason) =>
    client.put(`/products/${id}/restrict`, { reason }),

  restoreProduct: (id, reason) =>
    client.put(`/products/${id}/restore`, { reason }),

  // Orders
  orders: params =>
    client.get('/orders', { params }),

  order: id =>
    client.get(`/orders/${id}`),

  orderStatistics: () =>
    client.get('/orders/statistics'),

  // Auctions
  auctions: params =>
    client.get('/auctions', { params }),

  auction: id =>
    client.get(`/auctions/${id}`),

  auctionStatistics: () =>
    client.get('/auctions/statistics'),

  // Moderation
  reports: params =>
    client.get('/moderation/reports', { params }),

  moderationSummary: () =>
    client.get('/moderation/summary'),

  assignReport: id =>
    client.put(`/moderation/${id}/assign`),

  updateReportStatus: (id, status) =>
    client.put(`/moderation/${id}/status`, { status }),

  decideReport: (id, payload) =>
    client.post(`/moderation/${id}/decision`, payload),

  reportHistory: id =>
    client.get(`/moderation/${id}/history`),

  // Disputes
  disputes: params =>
    client.get('/disputes', { params }),

  dispute: id =>
    client.get(`/disputes/${id}`),

  disputeStatistics: () =>
    client.get('/disputes/statistics'),

  createDispute: payload =>
    client.post('/disputes', payload),

  reviewDispute: id =>
    client.put(`/disputes/${id}/review`),

  resolveDispute: (id, resolution) =>
    client.put(`/disputes/${id}/resolve`, { resolution }),

  // Announcements
  announcements: params =>
    client.get('/announcements', { params }),

  publishAnnouncement: payload =>
    client.post('/announcements', payload),

  // Audit
  auditLogs: params =>
    client.get('/audit-logs', { params }),

  // Settings
  settings: () =>
    client.get('/settings'),

  updateSetting: (key, value) =>
    client.put(`/settings/${key}`, { value })

}

export default adminApi
