import client from '@/services/api/client'

export const auctionApi = {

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