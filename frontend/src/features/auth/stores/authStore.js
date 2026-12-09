import { defineStore } from 'pinia'
import { authApi } from '../api/authApi'

const SESSION_KEY = 'tetraxchange.auth.session'

let expirationTimer = null

// ========================================
// Restore existing session
// ========================================

function restoreSession() {
  try {
    const stored = sessionStorage.getItem(SESSION_KEY)

    if (!stored) return null

    const session = JSON.parse(stored)

    if (
      !session?.accessToken ||
      !session.identity?.id ||
      !Number.isFinite(session.expiresAt) ||
      session.expiresAt <= Date.now()
    ) {
      sessionStorage.removeItem(SESSION_KEY)

      return null
    }

    return session

  } catch {
    return null
  }
}

// ========================================
// Authentication Store
// ========================================

export const useAuthStore = defineStore('auth', {

  // ========================================
  // State
  // ========================================

  state: () => ({
    session: restoreSession(),
    loading: false,
    error: null,
    sessionVersion: 0
  }),

  // ========================================
  // Getters
  // ========================================

  getters: {

    identity: state =>
      state.session?.identity || null,

    accessToken: state =>
      state.session?.accessToken || null,

    identityId: state =>
      state.session?.identity?.id || null,

    username: state =>
      state.session?.identity?.username || '',

    role: state =>
      state.session?.identity?.role || null,

    isAuthenticated: state => Boolean(
      state.session?.accessToken &&
      state.session.expiresAt > Date.now()
    ),

    isAdmin() {
      return this.isAuthenticated &&
        this.role === 'ADMIN'
    },

    isBuyer() {
      return this.isAuthenticated &&
        this.role === 'BUYER'
    },

    isSeller() {
      return this.isAuthenticated &&
        this.role === 'SELLER'
    }

  },

  // ========================================
  // Actions
  // ========================================

  actions: {

    // Register a new identity
    async register(request) {

      if (this.loading) return false

      const version = this.sessionVersion

      this.loading = true
      this.error = null

      try {

        await authApi.register(request)

        return version === this.sessionVersion

      } catch (error) {

        if (version === this.sessionVersion) {
          this.error =
            error.message || 'Registration failed'
        }

        return false

      } finally {

        if (version === this.sessionVersion) {
          this.loading = false
        }

      }

    },

    // Authenticate identity
    async login(request) {

      if (this.loading) return false

      this.logout()

      const version = this.sessionVersion

      this.loading = true
      this.error = null

      try {

        const result = await authApi.login(request)

        if (version !== this.sessionVersion) {
          return false
        }

        if (
          !result?.accessToken ||
          !result?.id ||
          !Number.isFinite(result.expiresIn) ||
          result.expiresIn <= 0
        ) {
          throw new Error(
            'Invalid authentication response'
          )
        }

        const session = {

          accessToken: result.accessToken,

          expiresAt:
            Date.now() + result.expiresIn * 1000,

          identity: {
            id: result.id,
            username: result.username,
            email: result.email,
            role: result.role
          }

        }

        sessionStorage.setItem(
          SESSION_KEY,
          JSON.stringify(session)
        )

        this.session = session

        this.scheduleExpiration()

        return true

      } catch (error) {

        if (version === this.sessionVersion) {

          this.logout()

          this.error =
            error.message || 'Authentication failed'

        }

        return false

      } finally {

        if (version === this.sessionVersion) {
          this.loading = false
        }

      }

    },

    // Validate the current session
    async validateSession() {

      if (
        !this.session?.accessToken ||
        this.session.expiresAt <= Date.now()
      ) {
        this.logout()

        return false
      }

      const version = this.sessionVersion

      try {

        const identity =
          await authApi.getCurrentIdentity()

        if (version !== this.sessionVersion) {
          return false
        }

        if (identity?.id !== this.identityId) {
          this.logout()

          return false
        }

        if (this.session.expiresAt <= Date.now()) {
          this.logout()

          return false
        }

        const updatedSession = {
          ...this.session,
          identity
        }

        sessionStorage.setItem(
          SESSION_KEY,
          JSON.stringify(updatedSession)
        )

        this.session = updatedSession

        this.scheduleExpiration()

        return true

      } catch (error) {

        if (version !== this.sessionVersion) {
          return false
        }

        if (
          error.status === 401 ||
          error.status === 403
        ) {
          this.logout()
        }

        this.error =
          error.message || 'Session validation failed'

        return false

      }

    },

    // End authentication session
    logout() {

      if (expirationTimer !== null) {
        clearTimeout(expirationTimer)
        expirationTimer = null
      }

      try {

        sessionStorage.removeItem(SESSION_KEY)

      } catch {

        // Clear in-memory session even if storage fails

      }

      this.session = null
      this.loading = false
      this.error = null

      this.sessionVersion++

    },

    // Clear authentication errors
    clearError() {

      this.error = null

    },

    // Schedule automatic session expiration
    scheduleExpiration() {

      if (expirationTimer !== null) {
        clearTimeout(expirationTimer)
        expirationTimer = null
      }

      if (!this.session) return

      const remaining =
        this.session.expiresAt - Date.now()

      if (remaining <= 0) {
        this.logout()

        return
      }

      expirationTimer = setTimeout(() => {

        this.checkExpiration()

      }, Math.min(remaining, 2147483647))

    },

    // Check current session expiration
    checkExpiration() {

      if (!this.session) return false

      if (this.session.expiresAt <= Date.now()) {
        this.logout()

        return false
      }

      this.scheduleExpiration()

      return true

    }

  }

})