import apiClient from '@/services/api/client'

export const adminOperationsApi = {

  // Moderation

  getReports(params) {
    return apiClient.get('/admin/moderation/reports', { params })
  },

  getModerationSummary() {
    return apiClient.get('/admin/moderation/summary')
  },

  assignReport(id) {
    return apiClient.put(`/admin/moderation/${id}/assign`)
  },

  updateReportStatus(id, status) {
    return apiClient.put(
      `/admin/moderation/${id}/status`,
      { status }
    )
  },

  submitDecision(id, payload) {
    return apiClient.post(
      `/admin/moderation/${id}/decision`,
      payload,
      { timeout: 35000 }
    )
  },

  getReportHistory(id) {
    return apiClient.get(`/admin/moderation/${id}/history`)
  },

  // Disputes

  getDisputes(params) {
    return apiClient.get('/admin/disputes', { params })
  },

  getDispute(id) {
    return apiClient.get(`/admin/disputes/${id}`)
  },

  getDisputeStatistics() {
    return apiClient.get('/admin/disputes/statistics')
  },

  createDispute(payload) {
    return apiClient.post('/admin/disputes', payload)
  },

  reviewDispute(id) {
    return apiClient.put(`/admin/disputes/${id}/review`)
  },

  resolveDispute(id, resolution) {
    return apiClient.put(
      `/admin/disputes/${id}/resolve`,
      { resolution }
    )
  },

  // Announcements

  getAnnouncements(params) {
    return apiClient.get('/admin/announcements', { params })
  },


  publishAnnouncement(payload) {
    return apiClient.post('/admin/announcements', payload)
  },

  // Audit Logs

  getAuditLogs(params) {
    return apiClient.get('/admin/audit-logs', { params })
  },

  // System Settings

  getSettings() {
    return apiClient.get('/admin/settings')
  },

  updateSetting(key, value) {
    return apiClient.put(
      `/admin/settings/${encodeURIComponent(key)}`,
      { value }
    )
  }

}
