import apiClient from '@/services/api/client'

export const adminManagementApi = {

  // User Management

  getUsers(params) {
    return apiClient.get('/admin/users', { params })
  },

  getUser(id) {
    return apiClient.get(`/admin/users/${id}`)
  },

  suspendUser(id, reason) {
    return apiClient.put(
      `/admin/users/${id}/suspend`,
      { reason }
    )
  },

  activateUser(id, reason) {
    return apiClient.put(
      `/admin/users/${id}/activate`,
      { reason }
    )
  },

  // Product Management

  getProducts(params) {
    return apiClient.get('/admin/products', { params })
  },

  getProduct(id) {
    return apiClient.get(`/admin/products/${id}`)
  },

  restrictProduct(id, reason) {
    return apiClient.put(
      `/admin/products/${id}/restrict`,
      { reason }
    )
  },

  restoreProduct(id, reason) {
    return apiClient.put(
      `/admin/products/${id}/restore`,
      { reason }
    )
  },

  // Order Management

  getOrders(params) {
    return apiClient.get('/admin/orders', { params })
  },

  getOrder(id) {
    return apiClient.get(`/admin/orders/${id}`)
  },

  // Auction Management

  getAuctions(params) {
    return apiClient.get('/admin/auctions', { params })
  },

  getAuction(id) {
    return apiClient.get(`/admin/auctions/${id}`)
  },
  getAuctionRequests() {
    return apiClient.get('/admin/auction-requests')
  },
  approveAuctionRequest(id, body) {
    return apiClient.post(`/admin/auction-requests/${id}/approve`, body)
  },
  rejectAuctionRequest(id, body) {
    return apiClient.post(`/admin/auction-requests/${id}/reject`, body)
  },
  cancelAuction(id, body) {
    return apiClient.post(`/admin/auctions/${id}/cancel`, body)
  }
}
