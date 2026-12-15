<template>
  <header class="app-header">
    <div class="header-container">

      <!-- Official TetraXchange Brand -->
      <BrandLogo />

      <!-- Main Navigation -->
      <nav
        class="navigation"
        :aria-label="$t('navigation.mainNavigation')"
      >

        <router-link
          :to="{ name: 'home' }"
          class="nav-link"
        >
          {{ $t('navigation.home') }}
        </router-link>

        <router-link
          :to="{ name: 'product-catalog' }"
          class="nav-link"
          :class="{
            'section-active': $route.path.startsWith('/products')
          }"
        >
          {{ $t('navigation.marketplace') }}
        </router-link>

        <router-link
          :to="{ name: 'live-auction' }"
          class="nav-link"
        >
          {{ $t('navigation.auction') }}
        </router-link>

        <router-link
          v-if="authStore.isAuthenticated"
          :to="{ name: 'ai-studio' }"
          class="nav-link"
        >
          {{ $t('navigation.intelligence') }}
        </router-link>

        <router-link
          v-if="authStore.isAuthenticated && isMarketplaceUser"
          :to="{ name: 'my-messages' }"
          class="nav-link"
        >
          {{ $t('navigation.messages') }}

          <span
            v-if="unread > 0"
            class="chat-count"
          >
            {{ unread > 99 ? '99+' : unread }}
          </span>
        </router-link>

      </nav>

      <!-- Authenticated User Actions -->
      <div
        v-if="authStore.isAuthenticated"
        class="header-auth-actions"
      >
      <ThemeSwitcher />
      <LanguageSwitcher />

        <!-- Notification Center -->
        <router-link
          v-if="isMarketplaceUser && accountStore.hasProfile"
          :to="{ name: 'notifications' }"
          class="header-logout notification-button"
          :aria-label="`${$t('batchAiAdmin.s65')} (${notificationStore.unreadCount})`"
          :title="$t('batchAiAdmin.s65')"
        >
          <Bell :size="18" aria-hidden="true" />
          <span
            v-if="notificationStore.unreadCount > 0"
            class="chat-count notification-badge"
          >
            {{ notificationStore.unreadCount > 99 ? '99+' : notificationStore.unreadCount }}
          </span>
        </router-link>

        <!-- Seller Action -->
        <router-link
          v-if="authStore.isSeller"
          :to="{ name: 'create-product' }"
          class="sell-button"
        >
          <Plus :size="18" />
          <span>{{ $t('navigation.sell') }}</span>
        </router-link>

        <!-- Account Dropdown -->
        <details
          ref="accountMenu"
          class="account-menu"
          @keydown.esc="closeMenu"
        >

          <summary
            class="header-user"
            :aria-label="$t('navigation.accountMenu')"
          >

            <UserAvatar
              :user="accountStore.profile || {
                username: authStore.username
              }"
              :size="34"
            />

            <span class="header-username">
              {{ authStore.username }}
            </span>

            <ChevronDown
              :size="15"
              class="account-chevron"
              aria-hidden="true"
            />

          </summary>

          <div
            class="account-links"
            @click="closeMenu"
          >

            <router-link
              v-if="isMarketplaceUser"
              :to="{ name: 'my-orders' }"
              class="nav-link"
            >
              {{ $t('navigation.myOrders') }}
            </router-link>

            <router-link
              v-if="isMarketplaceUser"
              :to="{ name: 'my-reviews' }"
              class="nav-link"
            >
              {{ $t('navigation.myReviews') }}
            </router-link>

            <router-link
              v-if="authStore.isSeller"
              :to="{ name: 'my-trades' }"
              class="nav-link"
            >
              {{ $t('navigation.myTrades') }}
            </router-link>

            <router-link
              v-if="authStore.isSeller"
              :to="{ name: 'my-listings' }"
              class="nav-link"
              :class="{
                'section-active': $route.path.startsWith('/seller/')
              }"
            >
              {{ $t('navigation.myListings') }}
            </router-link>

            <router-link
              v-if="authStore.isAdmin"
              :to="{ name: 'user-management' }"
              class="nav-link"
            >
              {{ $t('navigation.users') }}
            </router-link>

            <router-link
              :to="{ name: 'my-profile' }"
              class="nav-link"
              :class="{
                'section-active': $route.path.startsWith('/account/')
              }"
            >
              {{ $t('navigation.myAccount') }}
            </router-link>

          </div>

        </details>

        <!-- Logout -->
        <button
          type="button"
          class="header-logout"
          :aria-label="$t('navigation.signOut')"
          :title="$t('navigation.signOut')"
          @click="handleLogout"
        >
          <LogOut :size="18" />
        </button>

      </div>

      <!-- Guest Actions -->
      <div
        v-else
        class="header-guest-actions"
      >
       <ThemeSwitcher />
       <LanguageSwitcher />
        <router-link
          :to="{ name: 'login' }"
          class="sign-in-link"
        >
          {{ $t('navigation.signIn') }}
        </router-link>

        <router-link
          :to="{ name: 'register' }"
          class="register-button"
        >
          {{ $t('navigation.register') }}
        </router-link>

      </div>

    </div>
  </header>
</template>

<script setup>
import {
  computed,
  ref,
  watch,
  onMounted,
  onBeforeUnmount
} from 'vue'

import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'

import {
  Plus,
  LogOut,
  ChevronDown,
  Bell
} from 'lucide-vue-next'

import BrandLogo from '@/components/BrandLogo.vue'
import ThemeSwitcher from '@/components/common/ThemeSwitcher.vue'

import UserAvatar from
  '@/features/user/components/UserAvatar.vue'

import { useAuthStore } from
  '@/features/auth/stores/authStore'

import { useAccountStore } from
  '@/features/user/stores/accountStore'

import { useNotificationStore } from
  '@/features/notification/stores/notificationStore'

import { chatApi } from
  '@/features/chat/api/chatApi'

import LanguageSwitcher from '@/components/common/LanguageSwitcher.vue'

/* ==========================================
   Stores and Router
========================================== */

const router = useRouter()
const { t } = useI18n()

const authStore = useAuthStore()
const accountStore = useAccountStore()
const notificationStore = useNotificationStore()

const isMarketplaceUser = computed(() =>
  ['BUYER', 'SELLER'].includes(authStore.role)
)


/* ==========================================
   Account Dropdown
========================================== */

const accountMenu = ref(null)

function closeMenu() {
  if (accountMenu.value) {
    accountMenu.value.open = false
  }
}

function outsideMenu(event) {
  if (
    accountMenu.value &&
    !accountMenu.value.contains(event.target)
  ) {
    closeMenu()
  }
}

watch(
  () => router.currentRoute.value.fullPath,
  closeMenu
)


/* ==========================================
   Unread Messages
========================================== */

const unread = ref(0)

let active = true
let timer
let request = 0

async function refreshUnread() {

  const version = ++request
  const session = authStore.sessionVersion

  if (
    !authStore.isAuthenticated ||
    !isMarketplaceUser.value ||
    !accountStore.hasProfile
  ) {
    unread.value = 0
    return
  }

  try {

    const count = await chatApi.unread()

    if (
      active &&
      version === request &&
      session === authStore.sessionVersion
    ) {
      unread.value = Number(count) || 0
    }

  } catch {
    // Chat availability must not block navigation.
  }

}

watch(
  () => [
    authStore.sessionVersion,
    accountStore.hasProfile
  ],
  () => {
    unread.value = 0
    refreshUnread()
  }
)


/* ==========================================
   Component Lifecycle
========================================== */

onMounted(() => {

  document.addEventListener(
    'click',
    outsideMenu
  )

  refreshUnread()

  timer = setInterval(
    refreshUnread,
    15000
  )

  window.addEventListener(
    'tx-chat-changed',
    refreshUnread
  )

})

onBeforeUnmount(() => {

  active = false

  clearInterval(timer)

  document.removeEventListener(
    'click',
    outsideMenu
  )

  window.removeEventListener(
    'tx-chat-changed',
    refreshUnread
  )

})


/* ==========================================
   Logout
========================================== */

async function handleLogout() {

  closeMenu()

  const failure = await router.push({
    name: 'login',
    query: {
      signout: '1'
    }
  })

  if (failure) return

  ElMessage.success(
    t('navigation.signedOut')
  )

}
</script>

<style scoped>

/* ==========================================
   Application Header
========================================== */

.app-header {
  position: relative;
  z-index: 30;

  background: var(--tx-surface-white);
  border-bottom: 1px solid var(--tx-border);
}

.header-container {
  max-width: var(--tx-container-width);
  min-height: var(--tx-header-height);

  margin: 0 auto;
  padding: 16px 32px;

  display: flex;
  align-items: center;
  justify-content: space-between;

  gap: clamp(16px, 2vw, 30px);
}


/* ==========================================
   Main Navigation
========================================== */

.navigation {
  display: flex;
  align-items: center;
  justify-content: center;

  flex-wrap: nowrap;
  min-width: 0;

  gap: clamp(14px, 1.7vw, 25px);
}

.nav-link {
  position: relative;

  display: inline-flex;
  align-items: center;
  gap: 6px;

  flex-shrink: 0;

  padding: 8px 0;

  color: var(--tx-text-muted);
  font-size: 14px;
  font-weight: 500;

  white-space: nowrap;
  text-decoration: none;

  transition: color var(--tx-transition);
}

.nav-link:hover {
  color: var(--tx-action);
}

.nav-link.router-link-exact-active,
.nav-link.section-active {
  color: var(--tx-action);
  font-weight: 600;
}


/* Animated Navigation Underline */

.nav-link::after {
  content: '';

  position: absolute;
  bottom: 0;
  left: 0;

  width: 100%;
  height: 2px;

  background: var(--tx-action);
  border-radius: var(--tx-radius-full);

  transform: scaleX(0);
  transform-origin: center;

  transition: transform 0.22s ease;
}

.nav-link:hover::after,
.nav-link.router-link-exact-active::after,
.nav-link.section-active::after {
  transform: scaleX(1);
}


/* ==========================================
   Unread Message Badge
========================================== */

.chat-count {
  display: inline-flex;
  align-items: center;
  justify-content: center;

  min-width: 18px;
  padding: 2px 6px;

  background: var(--tx-action);
  color: var(--tx-on-action);

  border-radius: 20px;

  font-size: 11px;
  font-weight: 600;
  line-height: 1.4;
}


/* ==========================================
   Authentication Actions
========================================== */

.header-auth-actions,
.header-guest-actions {
  display: flex;
  align-items: center;

  flex-shrink: 0;
  gap: 14px;
}

.header-user {
  display: flex;
  align-items: center;
  gap: 9px;

  color: var(--tx-text-primary);
  text-decoration: none;
}

.header-username {
  max-width: 120px;

  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;

  font-size: 13px;
  font-weight: 600;
}


/* ==========================================
   Account Dropdown
========================================== */

.account-menu {
  position: relative;
}

.account-menu summary {
  cursor: pointer;
  list-style: none;
}

.account-menu summary::-webkit-details-marker {
  display: none;
}

.account-chevron {
  flex-shrink: 0;

  color: var(--tx-text-muted);

  transition: transform 0.25s ease;
}

.account-menu[open] .account-chevron {
  transform: rotate(180deg);
}

.account-links {
  position: absolute;

  top: calc(100% + 12px);
  right: 0;

  width: 220px;
  padding: 10px;

  display: grid;
  gap: 3px;

  background: var(--tx-surface-white);

  border: 1px solid var(--tx-border);
  border-radius: 16px;

  box-shadow: var(--tx-shadow-lg);

  animation: account-menu-enter 0.2s ease both;
}

.account-links .nav-link {
  display: flex;

  padding: 10px 12px;
  border-radius: 8px;

  transition:
    background 0.2s ease,
    color 0.2s ease;
}

.account-links .nav-link:hover,
.account-links .nav-link.section-active,
.account-links .nav-link.router-link-exact-active {
  background: var(--tx-surface-hover);
  color: var(--tx-action);
}

.account-links .nav-link::after {
  display: none;
}

@keyframes account-menu-enter {

  from {
    opacity: 0;
    transform: translateY(-6px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }

}


/* ==========================================
   Logout Button
========================================== */

.header-logout {
  display: inline-flex;
  align-items: center;
  justify-content: center;

  width: 36px;
  height: 36px;

  flex-shrink: 0;

  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-md);

  background: transparent;
  color: var(--tx-text-muted);

  cursor: pointer;

  transition: var(--tx-transition);
}

.header-logout:hover {
  background: var(--tx-surface-hover);
  color: var(--tx-danger);
}


/* ==========================================
   Sell and Registration Buttons
========================================== */

.sell-button,
.register-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;

  gap: 7px;
  padding: 10px 17px;

  border-radius: 999px;

  background: var(--tx-action);
  color: var(--tx-on-action);

  font-size: 13px;
  font-weight: 600;

  white-space: nowrap;
  text-decoration: none;

  transition:
    background 0.25s ease,
    transform 0.25s ease;
}

.sell-button:hover,
.register-button:hover {
  background: var(--tx-action-hover);
  transform: translateY(-1px);
}

.sign-in-link {
  color: var(--tx-text-primary);

  font-size: 13px;
  font-weight: 600;

  white-space: nowrap;
  text-decoration: none;

  transition: color 0.2s ease;
}

.sign-in-link:hover {
  color: var(--tx-action);
}


/* ==========================================
   Keyboard Accessibility
========================================== */

.header-logout:focus-visible,
.nav-link:focus-visible,
.header-user:focus-visible,
.sell-button:focus-visible,
.register-button:focus-visible,
.sign-in-link:focus-visible {
  outline: 2px solid var(--tx-action);
  outline-offset: 3px;
}


/* ==========================================
   Smaller Desktop Screens
========================================== */

@media (max-width: 1280px) {

  .header-container {
    padding: 14px 24px;
    gap: 18px;
  }

  .navigation {
    gap: 16px;
  }

  .header-username {
    display: none;
  }

}


/* ==========================================
   Tablet Navigation
========================================== */

@media (max-width: 1150px) {

  .header-container {
    flex-wrap: wrap;
    gap: 12px;
  }

  .navigation {
    order: 3;

    flex-basis: 100%;
    justify-content: flex-start;

    overflow-x: auto;

    padding: 4px 2px 8px;

    scrollbar-width: thin;
    scrollbar-color:
      var(--tx-border)
      transparent;
  }

  .header-auth-actions,
  .header-guest-actions {
    margin-left: auto;
  }

}


/* ==========================================
   Mobile Navigation
========================================== */

@media (max-width: 480px) {

  .header-container {
    padding: 12px;
    gap: 10px;
  }

  .navigation {
    gap: 18px;
  }

  .nav-link {
    font-size: 13px;
  }

  .header-auth-actions,
  .header-guest-actions {
    gap: 8px;
  }

  .sell-button,
  .register-button {
    padding: 8px 12px;
    font-size: 12px;
  }

  .sell-button span {
    display: none;
  }

  .header-logout {
    width: 32px;
    height: 32px;
  }

  .account-links {
    right: -35px;
    width: 200px;
  }

}

@media (max-width: 360px) {

  .header-container {
    flex-wrap: wrap;
  }

  .header-auth-actions,
  .header-guest-actions {
    margin-left: auto;
  }

}


/* ==========================================
   Reduced Motion Accessibility
========================================== */

@media (prefers-reduced-motion: reduce) {

  .nav-link,
  .nav-link::after,
  .account-chevron,
  .account-links,
  .header-logout,
  .sell-button,
  .register-button {
    animation: none;
    transition: none;
  }

  .sell-button:hover,
  .register-button:hover {
    transform: none;
  }

}

/* Theme and language control spacing */

.header-auth-actions,
.header-guest-actions {
  gap: 10px;
}

@media (max-width: 1360px) {
  .header-container {
    gap: 14px;
  }

  .navigation {
    gap: 14px;
  }

  .header-username {
    display: none;
  }
}

@media (max-width: 480px) {
  .header-auth-actions,
  .header-guest-actions {
    gap: 6px;
  }
}

/* Notification bell: reuse existing header controls and badge theme. */
.notification-button {
  position: relative;
  text-decoration: none;
}

.notification-button:hover,
.notification-button.router-link-active {
  color: var(--tx-action);
}

.notification-badge {
  position: absolute;
  top: -6px;
  right: -6px;
}
</style>