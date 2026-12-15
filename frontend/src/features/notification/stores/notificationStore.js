import { defineStore } from 'pinia'
import { ref } from 'vue'
import { ElNotification } from 'element-plus'

import { notificationApi } from '../api/notificationApi'
import { useAuthStore } from '@/features/auth/stores/authStore'

export const useNotificationStore = defineStore(
  'notifications',
  () => {

    const authStore = useAuthStore()

    const unreadCount = ref(0)
    const initialized = ref(false)

    const seenIds = new Set()
    const activeToasts = new Set()

    let timer = null
    let generation = 0
    let pending = false

    const POLLING_INTERVAL = 10000

    // ========================================
    // Display notification popup
    // ========================================

    function showPopup(item) {

      let instance

      instance = ElNotification({

        title: item.title || 'TetraXchange',

        message: item.message || 'You have a new notification.',

        type: 'info',

        position: 'top-right',

        duration: 6000,

        offset: 80,

        showClose: true,

        dangerouslyUseHTMLString: false,

        onClose: () => {
          activeToasts.delete(instance)
        }

      })

      activeToasts.add(instance)

    }

    // ========================================
    // Retrieve unread notifications
    // ========================================

    async function refresh() {

      if (!authStore.isAuthenticated || pending) {
        return
      }

      const currentGeneration = generation
      const session = authStore.sessionVersion
      const identityId = authStore.identityId

      pending = true

      try {

        const data = await notificationApi.getUnread(1, 100)

        // Ignore responses from previous sessions.

        if (
          currentGeneration !== generation ||
          session !== authStore.sessionVersion ||
          identityId !== authStore.identityId ||
          !authStore.isAuthenticated
        ) {
          return
        }

        const records = Array.isArray(data?.records)
          ? data.records
          : []

        unreadCount.value = Number(data?.total) || 0

        const newRecords = records.filter(
          item => item.id != null &&
            !seenIds.has(String(item.id))
        )

        records.forEach(item => {

          if (item.id != null) {
            seenIds.add(String(item.id))
          }

        })

        // Existing unread notifications establish
        // the initial baseline without popup flooding.

        if (!initialized.value) {

          initialized.value = true

          return

        }

        // Limit simultaneous popups.

        newRecords
          .slice(0, 3)
          .reverse()
          .forEach(showPopup)

        if (newRecords.length > 3) {

          showPopup({
            title: 'New notifications',
            message: `${newRecords.length - 3} more notifications are available.`
          })

        }

      } catch {

        // Notification service availability
        // must not interrupt marketplace usage.

      } finally {

        if (currentGeneration === generation) {
          pending = false
        }

      }

    }

    // ========================================
    // Start automatic polling
    // ========================================

    function startPolling() {

      if (
        timer !== null ||
        !authStore.isAuthenticated
      ) {
        return
      }

      refresh()

      timer = setInterval(
        refresh,
        POLLING_INTERVAL
      )

    }

    // ========================================
    // Stop polling
    // ========================================

    function stopPolling() {

      if (timer !== null) {

        clearInterval(timer)

        timer = null

      }

      generation++

      pending = false

    }

    // ========================================
    // Reset notification session
    // ========================================

    function resetSession() {

      stopPolling()

      unreadCount.value = 0

      initialized.value = false

      seenIds.clear()

      activeToasts.forEach(toast => toast.close())

      activeToasts.clear()

    }

    return {

      unreadCount,

      initialized,

      refresh,

      startPolling,

      stopPolling,

      resetSession

    }

  }
)