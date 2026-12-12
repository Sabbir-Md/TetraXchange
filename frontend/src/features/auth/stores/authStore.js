
import { defineStore } from 'pinia'
import { authApi } from '../api/authApi'

const SESSION_KEY = 'tetraxchange.auth.session'

let expirationTimer = null

// ========================================
// Restore Existing Session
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

    // ========================================
    // Register a New Identity
    // ========================================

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

    // ========================================
    // Authenticate Identity
    // ========================================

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

    // ========================================
    // Change Authenticated User's Username
    // ========================================

    async changeUsername(request) {

      if (this.loading) return false

      if (!this.checkExpiration()) {

        this.error = 'Please sign in first'

        return false

      }

      // Validate request before calling the API.

      const newUsername =
        typeof request?.newUsername === 'string'
          ? request.newUsername.trim()
          : ''

      const currentPassword =
        request?.currentPassword

      if (
        !/^[a-zA-Z0-9_]{3,50}$/.test(newUsername)
      ) {

        this.error =
          'Username must contain 3–50 letters, numbers or underscores'

        return false

      }

      if (newUsername === this.username) {

        this.error =
          'Choose a different username'

        return false

      }

      if (
        typeof currentPassword !== 'string' ||
        !currentPassword.trim()
      ) {

        this.error =
          'Current password is required'

        return false

      }

      if (
        new TextEncoder()
          .encode(currentPassword).length > 72
      ) {

        this.error =
          'Current password exceeds the allowed length'

        return false

      }

      const version = this.sessionVersion

      const identityId = this.identityId

      this.loading = true

      this.error = null

      try {

        // Request username change from Identity Service.

        const result =
          await authApi.changeUsername({

            newUsername,

            currentPassword

          })

        // Ignore responses belonging to an old session.

        if (version !== this.sessionVersion) {

          return false

        }

        if (!this.checkExpiration()) {

          this.error =
            'Your session expired. Please sign in again.'

          return false

        }

        // Validate the replacement authentication response.

        if (
          typeof result?.accessToken !== 'string' ||
          !result.accessToken ||
          result.id !== identityId ||
          result.username !== newUsername ||
          !Number.isFinite(result.expiresIn) ||
          result.expiresIn <= 0
        ) {

          this.logout()

          this.error =
            'Invalid authentication response. Please sign in again.'

          return false

        }

        // Construct the updated authentication session.

        const updatedSession = {

          accessToken: result.accessToken,

          expiresAt:
            Date.now() + result.expiresIn * 1000,

          identity: {

            ...this.session.identity,

            id: result.id,

            username: result.username,

            email:
              result.email ??
              this.session.identity.email,

            role:
              result.role ??
              this.session.identity.role

          }

        }

        // Persist the replacement JWT.
        // The Axios interceptor reads from sessionStorage.

        try {

          sessionStorage.setItem(

            SESSION_KEY,

            JSON.stringify(updatedSession)

          )

        } catch {

          this.logout()

          this.error =
            'Username changed, but the new session could not be saved. Please sign in again.'

          return false

        }

        // Update the reactive authentication state.

        this.session = updatedSession

        // Invalidate asynchronous requests associated
        // with the previous authentication session.

        this.sessionVersion++

        this.loading = false

        this.error = null

        // Schedule expiration using the new JWT lifetime.

        this.scheduleExpiration()

        return true

      } catch (error) {

        if (version !== this.sessionVersion) {

          return false

        }

        if (error.status === 401) {

          this.logout()

          this.error =
            'Authentication expired. Please sign in again.'

          return false

        }

        this.error =
          error.message ||
          'Unable to change username'

        return false

      } finally {

        if (version === this.sessionVersion) {

          this.loading = false

        }

      }

    },

    // ========================================
    // Validate Current Session
    // ========================================

    async validateSession() {

      if (
        !this.session?.accessToken ||
        this.session.expiresAt <= Date.now()
      ) {

        this.logout()

        return false

      }

      const version = this.sessionVersion

      const token = this.accessToken

      try {

        const identity =
          await authApi.getCurrentIdentity()

        // Prevent outdated requests from replacing
        // a newly authenticated session.

        if (
          version !== this.sessionVersion ||
          token !== this.accessToken
        ) {

          return false

        }

        if (identity?.id !== this.identityId) {

          this.logout()

          return false

        }

        if (
          !this.session ||
          this.session.expiresAt <= Date.now()
        ) {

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

        if (
          version !== this.sessionVersion ||
          token !== this.accessToken
        ) {

          return false

        }

        if (
          error.status === 401 ||
          error.status === 403
        ) {

          this.logout()

        }

        this.error =
          error.message ||
          'Session validation failed'

        return false

      }

    },

    // ========================================
    // End Authentication Session
    // ========================================

    logout() {

      if (expirationTimer !== null) {

        clearTimeout(expirationTimer)

        expirationTimer = null

      }

      try {

        sessionStorage.removeItem(SESSION_KEY)

      } catch {

        // Clear in-memory session even
        // if browser storage is unavailable.

      }

      this.session = null

      this.loading = false

      this.error = null

      // Invalidate all previous session requests.

      this.sessionVersion++

    },

    // ========================================
    // Clear Authentication Errors
    // ========================================

    clearError() {

      this.error = null

    },

    // ========================================
    // Schedule Automatic Session Expiration
    // ========================================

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

    // ========================================
    // Check Current Session Expiration
    // ========================================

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