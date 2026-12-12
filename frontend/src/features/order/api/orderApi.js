
import apiClient from '@/services/api/client'

export const orderApi = {

  createOrder(productId, addressId) {
    return apiClient.post('/orders', {
      productId,
      addressId
    })
  },

  getMyOrders() {
    return apiClient.get('/orders/MyOrders')
  },

  getPurchases() {
    return apiClient.get('/orders/Purchases')
  },

  getSales() {
    return apiClient.get('/orders/Sales')
  },

  getOrderById(id) {
    return apiClient.get(`/orders/Find/${id}`)
  },

  updateStatus(id, status) {
    return apiClient.put(`/orders/${id}/status`, {
      status
    })
  },

  getTracking(id) {
    return apiClient.get(`/orders/${id}/tracking`)
  }

}
