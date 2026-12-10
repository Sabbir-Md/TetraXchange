import { defineStore } from 'pinia'
import { reviewApi } from '../api/reviewApi'
import { useAuthStore } from '@/features/auth/stores/authStore'

export const useReviewStore = defineStore('review', {

  state: () => ({
    myReviews: [],
    loading: false,
    loaded: false,
    saving: false,
    deletingId: null,
    error: '',
    requestVersion: 0,
    mutationVersion: 0,
    revision: 0
  }),

  getters: {

    totalReviews: state => state.myReviews.length,

    averageRating: state => {
      if (!state.myReviews.length) return 0

      return state.myReviews.reduce(
        (sum, review) => sum + review.rating,
        0
      ) / state.myReviews.length
    },

    busy: state =>
      state.saving || state.deletingId !== null,

    reviewForOrder: state => orderId =>
      state.myReviews.find(
        review => review.orderId === orderId
      ) || null
  },

  actions: {

    async fetchMyReviews() {

      const auth = useAuthStore()

      if (!auth.isBuyer && !auth.isSeller) {
        this.resetSession()
        return []
      }

      const version = ++this.requestVersion
      const session = auth.sessionVersion

      this.loading = true
      this.error = ''

      try {

        const result = await reviewApi.getMyReviews()

        if (
          version !== this.requestVersion ||
          session !== auth.sessionVersion
        ) return []

        if (!Array.isArray(result)) {
          throw new Error('Invalid review list response.')
        }

        this.myReviews = result
        this.loaded = true

        return result

      } catch (error) {

        if (
          version === this.requestVersion &&
          session === auth.sessionVersion
        ) {
          this.error =
            error.message || 'Unable to load reviews.'

          this.loaded = false
        }

        throw error

      } finally {

        if (
          version === this.requestVersion &&
          session === auth.sessionVersion
        ) {
          this.loading = false
        }
      }
    },

    async createReview(payload) {

      return this.performMutation(
        'create',
        null,
        () => reviewApi.createReview(payload)
      )
    },

    async updateReview(id, payload) {

      return this.performMutation(
        'update',
        id,
        () => reviewApi.updateReview(id, payload)
      )
    },

    async deleteReview(id) {

      return this.performMutation(
        'delete',
        id,
        () => reviewApi.deleteReview(id)
      )
    },

    async performMutation(type, id, operation) {

      const auth = useAuthStore()

      if (!auth.isBuyer && !auth.isSeller) {
        throw new Error('Please sign in first.')
      }

      if (this.busy) {
        throw new Error(
          'Another review operation is in progress.'
        )
      }

      const version = ++this.mutationVersion
      const session = auth.sessionVersion

      this.error = ''

      if (type === 'delete') {
        this.deletingId = id
      } else {
        this.saving = true
      }

      try {

        const result = await operation()

        if (
          version !== this.mutationVersion ||
          session !== auth.sessionVersion
        ) return null

        if (type !== 'delete') {

          if (!result?.id) {
            throw new Error('Invalid review response.')
          }

          if (type === 'update' && result.id !== id) {
            throw new Error('Unexpected review response.')
          }
        }

        // Invalidate older review list requests.
        this.requestVersion++
        this.loading = false

        if (type === 'delete') {

          this.myReviews = this.myReviews.filter(
            review => review.id !== id
          )

        } else {

          this.myReviews = [
            result,
            ...this.myReviews.filter(
              review => review.id !== result.id
            )
          ].sort((a, b) => b.id - a.id)
        }

        this.revision++

        return type === 'delete' ? true : result

      } catch (error) {

        if (
          version === this.mutationVersion &&
          session === auth.sessionVersion
        ) {
          this.error =
            error.message || 'Review operation failed.'
        }

        throw error

      } finally {

        if (
          version === this.mutationVersion &&
          session === auth.sessionVersion
        ) {
          this.saving = false
          this.deletingId = null
        }
      }
    },

    resetSession() {

      const requestVersion = this.requestVersion + 1
      const mutationVersion = this.mutationVersion + 1
      const revision = this.revision + 1

      this.$reset()

      this.requestVersion = requestVersion
      this.mutationVersion = mutationVersion
      this.revision = revision
    }
  }
})