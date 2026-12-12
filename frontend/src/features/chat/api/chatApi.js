
import client from '@/services/api/client'

// ========================================
// Chat API
// ========================================

export const chatApi = {

  // ========================================
  // Conversation Management
  // ========================================

  // Create or retrieve a conversation
  create(productId) {

    return client.post(

      '/chat/conversations',

      { productId }

    )

  },

  // Retrieve all visible conversations
  list() {

    return client.get(
      '/chat/conversations'
    )

  },

  // Retrieve conversation details
  detail(id) {

    return client.get(
      `/chat/conversations/${id}`
    )

  },

  // Delete a conversation for the current user
  deleteConversation(id) {

    return client.delete(
      `/chat/conversations/${id}`
    )

  },

  // ========================================
  // Message Management
  // ========================================

  // Retrieve paginated message history
  history(id, before) {

    return client.get(

      `/chat/conversations/${id}/messages`,

      {

        params: {

          size: 50,

          ...(before ? { before } : {})

        }

      }

    )

  },

  // Edit a previously sent message
  editMessage(messageId, content) {

    return client.patch(

      `/chat/messages/${messageId}`,

      { content }

    )

  },

  // Delete a message for the current user
  deleteMessageForMe(messageId) {

    return client.delete(
      `/chat/messages/${messageId}/me`
    )

  },

  // Delete a sent message for both participants
  deleteMessageForEveryone(messageId) {

    return client.delete(
      `/chat/messages/${messageId}/everyone`
    )

  },

  // ========================================
  // Read Status and Unread Messages
  // ========================================

  // Mark conversation messages as read
  read(id) {

    return client.put(
      `/chat/conversations/${id}/read`
    )

  },

  // Retrieve total unread message count
  unread() {

    return client.get(
      '/chat/unread-count'
    )

  }

}
