import { defineStore } from 'pinia'
import { userApi } from '../api/userApi'
import { useAuthStore } from '@/features/auth/stores/authStore'

export const useAccountStore = defineStore('account', {

  // ========================================
  // State
  // ========================================

  state: () => ({

    profile: null,

    loading: false,

    saving: false,

    error: null,

    errorStatus: null,

    profileMissing: false,

    requestVersion: 0,

    ownerSessionVersion: null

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

    hasProfile: state =>
      state.profile !== null,

    userId: state =>
      state.profile?.id || null,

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

    // Synchronize profile state with authentication
    synchronizeSession() {

      const authStore = useAuthStore()

      if (
        this.ownerSessionVersion !==
        authStore.sessionVersion
      ) {

        this.clearProfile()

        this.ownerSessionVersion =
          authStore.sessionVersion

      }

      return authStore

    },

    // Retrieve current user's profile
    async fetchProfile() {

      const authStore = this.synchronizeSession()

      if (!authStore.isAuthenticated) {

        this.clearProfile()

        this.error = 'Please sign in first'
        this.errorStatus = 401

        return false

      }

      if (this.loading || this.saving) {

        return false

      }

      const version = ++this.requestVersion

      const sessionVersion =
        authStore.sessionVersion

      const isCurrent = () =>
        version === this.requestVersion &&
        sessionVersion === authStore.sessionVersion

      this.loading = true

      this.profileMissing = false

      this.clearError()

      try {

        const profile =
          await userApi.getMyProfile()

        if (!isCurrent()) return false

        if (
          !profile?.id ||
          profile.identityId !== authStore.identityId
        ) {

          throw new Error(
            'Invalid profile response'
          )

        }

        this.profile = profile

        return true

      } catch (error) {

        if (!isCurrent()) return false

        this.profile = null

        this.errorStatus =
          error.status || null

        if (error.status === 404) {

          this.profileMissing = true

        } else {

          this.error =
            error.message || 'Unable to load profile'

        }

        return false

      } finally {

        if (version === this.requestVersion) {

          this.loading = false

        }

      }

    },

    // Create authenticated user's profile
    async createProfile(request) {

      return this.saveProfile(request, true)

    },

    // Update authenticated user's profile
    async updateProfile(request) {

      this.synchronizeSession()

      if (!this.profile) {

        this.error = 'User profile is not loaded'

        return false

      }

      return this.saveProfile(request, false)

    },

    // Shared profile saving operation
    async saveProfile(request, creating) {

      const authStore = this.synchronizeSession()

      if (!authStore.isAuthenticated) {

        this.clearProfile()

        this.error = 'Please sign in first'
        this.errorStatus = 401

        return false

      }

      if (this.saving || this.loading) {

        return false

      }

      const version = ++this.requestVersion

      const sessionVersion =
        authStore.sessionVersion

      const isCurrent = () =>
        version === this.requestVersion &&
        sessionVersion === authStore.sessionVersion

      this.saving = true

      this.clearError()

      try {

        const profile = creating

          ? await userApi.createProfile(request)

          : await userApi.updateMyProfile(request)

        if (!isCurrent()) return false

        if (
          !profile?.id ||
          profile.identityId !== authStore.identityId
        ) {

          throw new Error(
            'Invalid profile response'
          )

        }

        this.profile = profile

        this.profileMissing = false

        return true

      } catch (error) {

        if (!isCurrent()) return false

        this.errorStatus =
          error.status || null

        this.error =
          error.message || 'Unable to save profile'

        return false

      } finally {

        if (version === this.requestVersion) {

          this.saving = false

        }

      }

    },

    // Clear existing errors
    clearError() {

      this.error = null

      this.errorStatus = null

    },

    // Clear profile and invalidate old requests
    clearProfile() {

      const nextVersion =
        this.requestVersion + 1

      this.$reset()

      this.requestVersion = nextVersion

      return true

    }

  }

})