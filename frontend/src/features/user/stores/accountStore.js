
import { defineStore } from 'pinia'
import { userApi } from '../api/userApi'

export const useAccountStore = defineStore('account', {

  // ========================================
  // State
  // ========================================

  state: () => ({
    profile: null,
    loading: false,
    saving: false,
    error: null
  }),

  // ========================================
  // Getters
  // ========================================

  getters: {

    fullName: state => {
      if (!state.profile) return ''

      return [
        state.profile.firstName,
        state.profile.lastName
      ].filter(Boolean).join(' ')
    },

    hasProfile: state => {
      return state.profile !== null
    },

    initials: state => {
      if (!state.profile) return ''

      const first =
        state.profile.firstName?.charAt(0) || ''

      const last =
        state.profile.lastName?.charAt(0) || ''

      return `${first}${last}`.toUpperCase()
    }

  },

  // ========================================
  // Actions
  // ========================================

  actions: {

    // Retrieve current user's profile
    async fetchProfile() {

      if (this.loading || this.saving) {
        return false
      }

      this.loading = true
      this.error = null

      try {

        this.profile = await userApi.getMyProfile()

        if (!this.profile) {
          throw new Error('Profile not found')
        }

        return true

      } catch (error) {

        this.profile = null

        this.error =
          error.message || 'Unable to load profile'

        return false

      } finally {

        this.loading = false

      }
    },

    // Update current user's profile
    async updateProfile(request) {

      if (this.saving || this.loading || !this.profile) {
        return false
      }

      this.saving = true
      this.error = null

      try {

        this.profile =
          await userApi.updateMyProfile(request)

        return true

      } catch (error) {

        this.error =
          error.message || 'Unable to update profile'

        return false

      } finally {

        this.saving = false

      }
    },

    // Clear existing error
    clearError() {
      this.error = null
    },

    // Clear account state
    clearProfile() {

      if (this.loading || this.saving) {
        return false
      }

      this.$reset()

      return true
    }

  }

})
