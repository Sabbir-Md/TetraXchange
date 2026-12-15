import api from '@/services/api/client'

export const moderationApi = {

  report(data) {
    return api.post('/moderation/Report', data)
  },

  getMyReports(page = 1, size = 20) {
    return api.get('/moderation/MyReports', {
      params: { page, size }
    })
  }

}