<template>
  <router-view
    v-if="!route.meta.requiresAuth || authStore.isAuthenticated"
  />
</template>

<script setup>
import {
  watch,
  onMounted,
  onBeforeUnmount
} from 'vue'

import {
  useRouter,
  useRoute
} from 'vue-router'

// ========================================
// Store imports
// ========================================

import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'
import { useOrderStore } from '@/features/order/stores/orderStore'
import { useTradeStore } from '@/features/trading/stores/tradeStore'
import { useReviewStore } from '@/features/review/stores/reviewStore'

// ========================================
// Router initialization
// ========================================

const router = useRouter()
const route = useRoute()

// ========================================
// Store initialization
// ========================================

const authStore = useAuthStore()
const accountStore = useAccountStore()
const orderStore = useOrderStore()
const tradeStore = useTradeStore()
const reviewStore = useReviewStore()

// ========================================
// Authentication session synchronization
// ========================================

watch(
  () => authStore.sessionVersion,

  () => {

    // Clear previous user's profile
    accountStore.clearProfile()

    // Clear previous user's order data
    orderStore.resetSession()

    // Clear previous user's trading data
    tradeStore.resetSession()
    // Clear previous user's review data
    reviewStore.resetSession()

    // Redirect unauthenticated users
    // away from protected pages
    if (
      !authStore.isAuthenticated &&
      route.meta.requiresAuth
    ) {

      router.replace({
        name: 'login'
      })

    }

  },

  {
    flush: 'sync'
  }
)

// ========================================
// Session expiration checks
// ========================================

function handleVisibilityChange() {

  if (document.visibilityState === 'visible') {

    authStore.checkExpiration()

  }

}

// ========================================
// Application lifecycle
// ========================================

onMounted(() => {

  authStore.checkExpiration()

  document.addEventListener(
    'visibilitychange',
    handleVisibilityChange
  )

  window.addEventListener(
    'focus',
    handleVisibilityChange
  )

})

onBeforeUnmount(() => {

  document.removeEventListener(
    'visibilitychange',
    handleVisibilityChange
  )

  window.removeEventListener(
    'focus',
    handleVisibilityChange
  )

})
</script>