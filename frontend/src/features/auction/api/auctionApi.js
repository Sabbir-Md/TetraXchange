import client from '@/services/api/client'

export const auctionApi = {

  upcoming() { return client.get('/auctions/upcoming') },
  mine() { return client.get('/auctions/requests/mine') },
  adminRequests() { return client.get('/auctions/requests/admin') },
  submit(body) { return client.post('/auctions/requests', body) },
  withdraw(id) { return client.post(`/auctions/requests/${id}/withdraw`) },
  approve(id, body) { return client.post(`/auctions/requests/${id}/approve`, body) },
  reject(id, note) { return client.post(`/auctions/requests/${id}/reject`, { note }) },
  cancel(id, note) { return client.post(`/auctions/requests/auction/${id}/cancel`, { note }) },

  getToday() {
    return client.get('/auctions/today')
  },

  getById(id) {
    return client.get(`/auctions/${id}`)
  },

  participation(id) {
    return client.get(`/auctions/${id}/participation`)
  },

  checkout(id, addressId) {
    return client.post(`/orders/auction/${id}/checkout`, { addressId })
  },

  join(id) {
    return client.post(`/auctions/${id}/join`)
  }

}