import client from '@/services/api/client'

export const auctionApi = {

  // Auction management

  upcoming() {
    return client.get('/auctions/upcoming')
  },

  mine() {
    return client.get('/auctions/requests/mine')
  },

  adminRequests() {
    return client.get('/auctions/requests/admin')
  },

  submit(body) {
    return client.post('/auctions/requests', body)
  },

  withdraw(id) {
    return client.post(`/auctions/requests/${id}/withdraw`)
  },

  approve(id, body) {
    return client.post(`/auctions/requests/${id}/approve`, body)
  },

  reject(id, note) {
    return client.post(`/auctions/requests/${id}/reject`, {
      note
    })
  },

  cancel(id, note) {
    return client.post(
      `/auctions/requests/auction/${id}/cancel`,
      { note }
    )
  },

  // Live auctions

  getToday() {
    return client.get('/auctions/today')
  },

  getById(id) {
    return client.get(`/auctions/${id}`)
  },

  participation(id) {
    return client.get(`/auctions/${id}/participation`)
  },

  join(id) {
    return client.post(`/auctions/${id}/join`)
  },

  checkout(id, addressId) {
    return client.post(
      `/orders/auction/${id}/checkout`,
      { addressId }
    )
  },

  // Public auction history

  history(page = 1, size = 12) {
    return client.get('/auctions/history', {
      params: { page, size }
    })
  },

  // Personal auction history

  myHistory(filter = 'ALL', page = 1, size = 12) {
    return client.get('/auctions/me/history', {
      params: { filter, page, size }
    })
  },

  // Personal statistics

  myStatistics() {
    return client.get('/auctions/me/statistics')
  },

  // Personal bid history

  myBids(id, page = 1, size = 20) {
    return client.get(`/auctions/${id}/me/bids`, {
      params: { page, size }
    })
  }

}