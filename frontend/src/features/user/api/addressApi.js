import apiClient from '@/services/api/client'

const root = '/user/addresses'
export const addressApi = {
  list: () => apiClient.get(root),
  create: payload => apiClient.post(root, payload),
  update: (id, payload) => apiClient.put(`${root}/${id}`, payload),
  remove: id => apiClient.delete(`${root}/${id}`),
  setDefault: id => apiClient.put(`${root}/${id}/default`)
}
