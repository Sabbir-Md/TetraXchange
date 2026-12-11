
<template>
  <header class="app-header">
    <div class="header-container">

      <!-- Brand -->
      <router-link
        :to="{ name: 'home' }"
        class="brand"
      >
        Tetra<span>X</span>change
      </router-link>

      <!-- Main navigation -->
      <nav
        class="navigation"
        aria-label="Main navigation"
      >

        <!-- Home -->
        <router-link
          :to="{ name: 'home' }"
          class="nav-link"
        >
          Home
        </router-link>

        <!-- Marketplace -->
        <router-link
          :to="{ name: 'product-catalog' }"
          class="nav-link"
          :class="{
            'section-active': $route.path.startsWith('/products')
          }"
        >
          Marketplace
        </router-link>

        <router-link
          :to="{ name: 'live-auction' }"
          class="nav-link"
        >
          Live Auction
        </router-link>

        <!-- AI Studio -->
        <router-link
          v-if="authStore.isAuthenticated"
          :to="{ name: 'ai-studio' }"
          class="nav-link"
        >
          AI Studio
        </router-link>

        <router-link v-if="authStore.isAuthenticated && ['BUYER','SELLER'].includes(authStore.role)"
          :to="{ name: 'my-messages' }" class="nav-link">Messages <span v-if="unread > 0" class="chat-count">{{ unread > 99 ? '99+' : unread }}</span></router-link>

        <!-- Order navigation -->
        <router-link
          v-if="
            authStore.isAuthenticated &&
            ['BUYER', 'SELLER'].includes(authStore.role)
          "
          :to="{ name: 'my-orders' }"
          class="nav-link"
        >
          My Orders
        </router-link>

        <!-- Review navigation -->
        <router-link
          v-if="
            authStore.isAuthenticated &&
            ['BUYER', 'SELLER'].includes(authStore.role)
          "
          :to="{ name: 'my-reviews' }"
          class="nav-link"
        >
          My Reviews
        </router-link>

        <!-- Seller navigation -->
         <!-- Trading navigation -->
          <router-link
            v-if="
              authStore.isAuthenticated &&
              authStore.isSeller
            "
            :to="{ name: 'my-trades' }"
            class="nav-link"
          >
            My Trades
          </router-link>

        <router-link
          v-if="
            authStore.isAuthenticated &&
            authStore.isSeller
          "
          :to="{ name: 'my-listings' }"
          class="nav-link"
          :class="{
            'section-active': $route.path.startsWith('/seller/')
          }"
        >
          My Listings
        </router-link>

        <!-- Administrator navigation -->
        <router-link
          v-if="
            authStore.isAuthenticated &&
            authStore.isAdmin
          "
          :to="{ name: 'user-management' }"
          class="nav-link"
        >
          Users
        </router-link>

        <!-- Account navigation -->
        <router-link
          v-if="authStore.isAuthenticated"
          :to="{ name: 'my-profile' }"
          class="nav-link"
          :class="{
            'section-active': $route.path.startsWith('/account/')
          }"
        >
          My Account
        </router-link>

      </nav>

      <!-- Authenticated user -->
      <div
        v-if="authStore.isAuthenticated"
        class="header-auth-actions"
      >

        <!-- Seller action -->
        <router-link
          v-if="authStore.isSeller"
          :to="{ name: 'create-product' }"
          class="sell-button"
        >
          <Plus :size="18" />
          <span>Sell</span>
        </router-link>

        <!-- User profile -->
        <router-link
          :to="{ name: 'my-profile' }"
          class="header-user"
          aria-label="My profile"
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

        </router-link>

        <!-- Sign out -->
        <button
          type="button"
          class="header-logout"
          aria-label="Sign out"
          title="Sign out"
          @click="handleLogout"
        >
          <LogOut :size="18" />
        </button>

      </div>

      <!-- Guest actions -->
      <div v-else class="header-guest-actions">

        <router-link
          :to="{ name: 'login' }"
          class="sign-in-link"
        >
          Sign In
        </router-link>

        <router-link
          :to="{ name: 'register' }"
          class="register-button"
        >
          Register
        </router-link>

      </div>

    </div>
  </header>
</template>

<script setup>
import { ref, watch, onMounted, onBeforeUnmount } from 'vue'
import { chatApi } from '@/features/chat/api/chatApi'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import {
  Plus,
  LogOut
} from 'lucide-vue-next'

import UserAvatar from
  '@/features/user/components/UserAvatar.vue'

import { useAuthStore } from
  '@/features/auth/stores/authStore'

import { useAccountStore } from
  '@/features/user/stores/accountStore'

const router = useRouter()

const authStore = useAuthStore()
const accountStore = useAccountStore()

const unread = ref(0)
let active = true
let timer
let request = 0
async function refreshUnread() {
  const version = ++request
  const session = authStore.sessionVersion
  if (!authStore.isAuthenticated || !['BUYER','SELLER'].includes(authStore.role) || !accountStore.hasProfile) { unread.value = 0; return }
  try {
    const count = await chatApi.unread()
    if (active && version === request && session === authStore.sessionVersion) unread.value = Number(count) || 0
  } catch { /* Chat availability must not block navigation. */ }
}
watch(() => [authStore.sessionVersion, accountStore.hasProfile], () => { unread.value = 0; refreshUnread() })
onMounted(() => { refreshUnread(); timer = setInterval(refreshUnread, 15000); window.addEventListener('tx-chat-changed', refreshUnread) })
onBeforeUnmount(() => { active = false; clearInterval(timer); window.removeEventListener('tx-chat-changed', refreshUnread) })

async function handleLogout() {

  const failure = await router.push({
    name: 'login',
    query: {
      signout: '1'
    }
  })

  if (failure) return

  ElMessage.success('Signed out successfully')

}
</script>

<style scoped>
.chat-count { background: var(--tx-action); color: var(--tx-on-action); border-radius: 20px; padding: 2px 6px; font-size: 11px; }
@media (min-width: 1281px) { .navigation { flex-wrap: wrap; } }

/* ==========================================
   Application Header
========================================== */

.app-header {
  background: var(--tx-surface-white);
  border-bottom: 1px solid var(--tx-border);
  box-shadow: var(--tx-shadow-sm);
}

.header-container {
  max-width: var(--tx-container-width);
  min-height: var(--tx-header-height);

  margin: 0 auto;
  padding: 16px 40px;

  display: flex;
  align-items: center;
  justify-content: space-between;

  gap: 24px;
}

/* ==========================================
   Brand
========================================== */

.brand {
  flex-shrink: 0;

  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: 28px;
  font-weight: 700;
  letter-spacing: -1px;

  white-space: nowrap;
  text-decoration: none;

  transition: color var(--tx-transition);
}

.brand span {
  color: var(--tx-primary);
}

.brand:hover {
  color: var(--tx-action);
}

/* ==========================================
   Main Navigation
========================================== */

.navigation {
  display: flex;
  align-items: center;
  justify-content: center;

  min-width: 0;
  gap: 24px;
}

.nav-link {
  position: relative;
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

.nav-link.router-link-exact-active::after,
.nav-link.section-active::after {
  content: '';

  position: absolute;
  bottom: 0;
  left: 0;

  width: 100%;
  height: 2px;

  background: var(--tx-action);
  border-radius: var(--tx-radius-full);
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

  text-decoration: none;
  color: var(--tx-text-primary);
}

.header-username {
  font-size: 13px;
  font-weight: 600;

  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.header-logout {
  display: inline-flex;
  align-items: center;
  justify-content: center;

  width: 36px;
  height: 36px;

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
   Seller and Registration Buttons
========================================== */

.sell-button,
.register-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 7px;

  padding: 10px 17px;

  border-radius: var(--tx-radius-md);

  background: var(--tx-action);
  color: var(--tx-on-action);

  font-size: 13px;
  font-weight: 600;

  white-space: nowrap;
  text-decoration: none;

  transition: background var(--tx-transition);
}

.sell-button:hover,
.register-button:hover {
  background: var(--tx-action-hover);
}

.sign-in-link {
  color: var(--tx-text-primary);
  font-size: 13px;
  font-weight: 600;
  text-decoration: none;
  white-space: nowrap;
}

.sign-in-link:hover {
  color: var(--tx-action);
}

/* ==========================================
   Keyboard Accessibility
========================================== */

.header-logout:focus-visible,
.nav-link:focus-visible,
.brand:focus-visible,
.header-user:focus-visible,
.sell-button:focus-visible,
.register-button:focus-visible,
.sign-in-link:focus-visible {
  outline: 2px solid var(--tx-action);
  outline-offset: 3px;
}

/* ==========================================
   Responsive Design
========================================== */

@media (max-width: 1280px) {

  .header-container {
    padding: 16px 24px;
    gap: 18px;
  }

  .navigation {
    gap: 18px;
  }

  .header-username {
    display: none;
  }

}

@media (max-width: 1280px) {

  .header-container {
    flex-wrap: wrap;
  }

  .navigation {
    order: 3;
    flex-basis: 100%;

    justify-content: flex-start;

    overflow-x: auto;
    padding: 4px 4px 8px;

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

@media (max-width: 480px) {

  .header-container {
    padding: 14px 16px;
    gap: 14px;
  }

  .brand {
    font-size: 23px;
  }

  .navigation {
    gap: 20px;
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
    padding: 9px 12px;
  }

}
</style>