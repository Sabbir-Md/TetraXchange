
import { defineStore } from 'pinia'
import { aiApi } from '../api/aiApi'

export const useAiStore = defineStore('ai', {

  state: () => ({

    loading: false,
    error: null,

    currentResult: null,

    history: [],
    historyLoading: false,
    historyError: null,
    historyRequestVersion: 0,
    historyDeletingId: null,

    messages: [],
    conversationId: null,

    requestVersion: 0

  }),

  getters: {

    hasResult: state =>
      Boolean(state.currentResult?.output),

    hasHistory: state =>
      state.history.length > 0,

    isChatActive: state =>
      Boolean(state.conversationId)

  },

  actions: {

    async execute(operation, request) {

      const allowedOperations = [
        'generateTitle',
        'generateDescription',
        'generateTags',
        'suggestCategory',
        'suggestPrice',
        'smartSearch',
        'compareProducts',
        'recommendProducts',
        'analyzeImage',
        'translate',
        'smartReply',
        'summarizeReviews',
        'matchTrade',
        'detectScam',
        'moderateContent'
      ]

      if (!allowedOperations.includes(operation)) {
        throw new Error('Unsupported AI operation')
      }

      if (this.loading) return null

      const version = ++this.requestVersion

      this.loading = true
      this.error = null
      this.currentResult = null

      try {

        const result = await aiApi[operation](request)

        if (version !== this.requestVersion) {
          return null
        }

        if (!result?.output) {
          throw new Error('AI returned an empty response')
        }

        this.currentResult = result

        return result

      } catch (error) {

        if (version !== this.requestVersion) {
          return null
        }

        this.error = error.message || 'AI request failed'

        return null

      } finally {

        if (version === this.requestVersion) {
          this.loading = false
        }

      }

    },

    resetSession() {
      
        const version = this.requestVersion + 1      
        const historyVersion = this.historyRequestVersion + 1      
        this.$reset()     
        this.requestVersion = version   
        this.historyRequestVersion = historyVersion
      
    },

    async sendMessage(request) {

      if (this.loading) return null

      const version = ++this.requestVersion

      this.loading = true
      this.error = null

      const message = request.message?.trim()

      if (!message) {
        this.loading = false
        this.error = 'Please enter a message'
        return null
      }

      const userMessage = {
        role: 'user',
        content: message
      }

      this.messages.push(userMessage)

      try {

        const result = await aiApi.chat({
          ...request,
          message,
          conversationId: this.conversationId
        })

        if (version !== this.requestVersion) {
          return null
        }

        if (!result?.reply) {
          throw new Error('AI returned an empty reply')
        }

        this.conversationId = result.conversationId

        this.messages.push({
          role: 'assistant',
          content: result.reply,
          createdAt: result.createdAt
        })

        return result

      } catch (error) {

        if (version !== this.requestVersion) {
          return null
        }

        this.messages.pop()

        this.error = error.message || 'Unable to send message'

        return null

      } finally {

        if (version === this.requestVersion) {
          this.loading = false
        }

      }

    },

async fetchHistory(userId) {

  if (this.historyDeletingId !== null) {
    return false
  }

  const version = ++this.historyRequestVersion

  this.historyLoading = true
  this.historyError = null

  try {

    const result = await aiApi.getAllHistory(userId)

    if (version !== this.historyRequestVersion) {
      return false
    }

    if (!Array.isArray(result)) {
      throw new Error('Invalid AI history response')
    }

    this.history = result

    return true

  } catch (error) {

    if (version !== this.historyRequestVersion) {
      return false
    }

    this.historyError =
      error.message || 'Unable to load AI history'

    return false

  } finally {

    if (version === this.historyRequestVersion) {
      this.historyLoading = false
    }

  }

},

    async removeHistory(id, userId) {

  if (
    this.historyDeletingId !== null ||
    this.historyLoading
  ) {
    return false
  }

  const version = ++this.historyRequestVersion

  this.historyDeletingId = id
  this.historyError = null

  try {

    const result = await aiApi.deleteHistory(id, userId)

    if (version !== this.historyRequestVersion) {
      return false
    }

    if (result !== true) {
      throw new Error('Unable to confirm history deletion')
    }

    this.history = this.history.filter(
      item => item.id !== id
    )

    return true

  } catch (error) {

    if (version !== this.historyRequestVersion) {
      return false
    }

    this.historyError =
      error.message || 'Unable to delete AI history'

    return false

  } finally {

    if (version === this.historyRequestVersion) {
      this.historyDeletingId = null
    }

  }

},

    startNewConversation() {

      this.requestVersion++

      this.conversationId = null
      this.messages = []

      this.loading = false
      this.error = null

    },

    clearResult() {

      this.currentResult = null
      this.error = null

    },

    clearError() {

      this.error = null

    }

  }

})