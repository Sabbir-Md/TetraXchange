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

import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'
import { useOrderStore } from '@/features/order/stores/orderStore'

const router = useRouter()
const route = useRoute()

const authStore = useAuthStore()
const accountStore = useAccountStore()
const orderStore = useOrderStore()

// ========================================
// Authentication session synchronization
// ========================================

watch(
  () => authStore.sessionVersion,

  () => {

    accountStore.clearProfile()

    if (
      !authStore.session &&
      route.meta.requiresAuth
    ) {

      router.replace({
        name: 'login'
      })

    }

  },

  {
    flush: 'post'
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