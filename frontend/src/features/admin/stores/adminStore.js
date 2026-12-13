
import { defineStore } from 'pinia'
import { adminApi } from '../api/adminApi'

export const useAdminStore = defineStore('admin', {

  state: () => ({
    dashboard: null,
    services: [],
    loading: false,
    error: '',
    lastUpdated: null,
    sidebarCollapsed: false,
    sessionVersion: 0
  }),

  actions: {

    async fetchDashboard() {
      if (this.loading) return

      const version = this.sessionVersion

      this.loading = true
      this.error = ''

      try {
        const result = await adminApi.dashboard()

        if (version !== this.sessionVersion) return

        this.dashboard = result?.sections
  ? {
      ...result,
      ...result.sections
    }
  : result
        this.lastUpdated = new Date().toISOString()

      } catch (error) {
        if (version === this.sessionVersion) {
          this.error = error.message
        }
      } finally {
        if (version === this.sessionVersion) {
          this.loading = false
        }
      }
    },

    async fetchServices() {
      const version = this.sessionVersion
      const services = await adminApi.services()

      if (version === this.sessionVersion) {
        this.services = services
      }
    },

    toggleSidebar() {
      this.sidebarCollapsed = !this.sidebarCollapsed
    },

    resetSession() {
      this.sessionVersion++
      this.dashboard = null
      this.services = []
      this.error = ''
      this.loading = false
      this.lastUpdated = null
    }
  }
})
