import client from '@/services/api/client'
export const chatApi = {
  create: productId => client.post('/chat/conversations', { productId }),
  list: () => client.get('/chat/conversations'),
  detail: id => client.get('/chat/conversations/' + id),
  history: (id, before) => client.get('/chat/conversations/' + id + '/messages', { params: { size: 50, ...(before ? { before } : {}) } }),
  read: id => client.put('/chat/conversations/' + id + '/read'),
  unread: () => client.get('/chat/unread-count')
}
