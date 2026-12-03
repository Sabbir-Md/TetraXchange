
import { defineStore } from 'pinia'
import { userApi } from '../api/userApi'

export const useUserStore = defineStore('user', {

  state: () => ({
    users: [],
    currentUser: null,
    loading: false,
    error: null
  }),

  getters: {
    totalUsers: state => state.users.length
  },

  actions: {

    async fetchUsers() {
      this.loading = true
      this.error = null

      try {
        this.users = await userApi.getAllUsers()
      } catch (error) {
        this.error = error.message
      } finally {
        this.loading = false
      }
    },

    async fetchUserById(id) {
      this.loading = true
      this.error = null
      this.currentUser = null

      try {
        this.currentUser = await userApi.getUserById(id)
      } catch (error) {
        this.error = error.message
      } finally {
        this.loading = false
      }
    }

  }

})
