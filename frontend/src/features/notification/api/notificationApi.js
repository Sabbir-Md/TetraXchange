import api from '@/services/api/client'

export const notificationApi = {

  getAll(page = 1, size = 20) {
    return api.get('/notifications/MyNotifications', {
      params: { page, size }
    })
  },

  getUnread(page = 1, size = 20) {
    return api.get('/notifications/Unread', {
      params: { page, size }
    })
  },

  getUnreadCount() {
    return api.get('/notifications/UnreadCount')
  },

  markAsRead(id) {
    return api.put(`/notifications/${id}/read`)
  },

  markAllAsRead() {
    return api.put('/notifications/ReadAll')
  },

  remove(id) {
    return api.delete(`/notifications/${id}`)
  }

}