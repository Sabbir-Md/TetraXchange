import client from '@/services/api/client'

export const auctionApi = {

  getToday() {
    return client.get('/auctions/today')
  },

  getById(id) {
    return client.get(`/auctions/${id}`)
  },

  join(id) {
    return client.post(`/auctions/${id}/join`)
  }

}