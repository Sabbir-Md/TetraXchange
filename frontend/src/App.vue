
<template>
  <el-config-provider :locale="elementLocale">

    <div
      v-if="showStandalonePreferences"
      class="standalone-preferences"
    >
      <LanguageSwitcher />
      <ThemeSwitcher />
    </div>

    <router-view
      v-if="!route.meta.requiresAuth || authStore.isAuthenticated"
    />

  </el-config-provider>
</template>


<script setup>
import {
  computed,
  watch,
  onMounted,
  onBeforeUnmount
} from 'vue'

import {
  useRouter,
  useRoute
} from 'vue-router'

import ThemeSwitcher from
  '@/components/common/ThemeSwitcher.vue'

// ========================================
// Store imports
// ========================================

import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'
import { useOrderStore } from '@/features/order/stores/orderStore'
import { useTradeStore } from '@/features/trading/stores/tradeStore'
import { useReviewStore } from '@/features/review/stores/reviewStore'


import en from 'element-plus/es/locale/lang/en'
import zhCn from 'element-plus/es/locale/lang/zh-cn'

import LanguageSwitcher from
  '@/components/common/LanguageSwitcher.vue'

import { usePreferenceStore } from
  '@/stores/preferenceStore'


// ========================================
// Router initialization
// ========================================

const router = useRouter()
const route = useRoute()
const standaloneRoutes = [
  'create-profile',
  'user-management'
]

const showStandalonePreferences = computed(() =>
  standaloneRoutes.includes(route.name)
)
// ========================================
// Store initialization
// ========================================

const authStore = useAuthStore()
const accountStore = useAccountStore()
const orderStore = useOrderStore()
const tradeStore = useTradeStore()
const reviewStore = useReviewStore()


const preferenceStore = usePreferenceStore()

// ========================================
// AUTHENTICATION PAGE APPEARANCE
// ========================================

const isAuthPage = computed(() =>
  ['login', 'register'].includes(route.name)
)

// Always display authentication pages
// using the original light theme.

watch(
  isAuthPage,

  enabled => {
    preferenceStore.setForceLightTheme(enabled)
  },

  {
    immediate: true,
    flush: 'sync'
  }
)

// ========================================
// AUTHENTICATION PAGE LANGUAGE
// ========================================

const elementLocale = computed(() => {
  if (isAuthPage.value) {
    return en
  }

  return preferenceStore.isChinese ? zhCn : en
})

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

<style scoped>
.standalone-preferences {
  position: fixed;
  top: 20px;
  right: 24px;

  z-index: 1000;

  display: flex;
  align-items: center;
  gap: 10px;
}

@media (max-width: 600px) {
  .standalone-preferences {
    top: 12px;
    right: 12px;
  }
}
</style>