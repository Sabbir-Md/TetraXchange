<template>
  <header class="app-header">
    <div class="header-container">

      <!-- Brand -->
      <router-link to="/" class="brand">
        Tetra<span>X</span>change
      </router-link>

      <!-- Navigation -->
      <nav
        class="navigation"
        aria-label="Main navigation"
      >

        <router-link
          v-if="authStore.isAdmin"
          :to="{ name: 'user-management' }"
          class="nav-link"
        >
          Users
        </router-link>

        <template v-if="authStore.isAuthenticated">

          <router-link
            :to="{ name: 'my-profile' }"
            class="nav-link"
            :class="{
              'account-active':
                $route.path.startsWith('/account/')
            }"
          >
            My Account
          </router-link>

        </template>

        <template v-else>

          <router-link
            :to="{ name: 'login' }"
            class="nav-link"
          >
            Sign In
          </router-link>

          <router-link
            :to="{ name: 'register' }"
            class="nav-link"
          >
            Register
          </router-link>

        </template>

      </nav>

      <!-- Authenticated user -->
      <div
        v-if="authStore.isAuthenticated"
        class="header-auth-actions"
      >

        <router-link
          :to="{ name: 'my-profile' }"
          class="header-user"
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

      <!-- Guest marketplace label -->
      <div v-else class="header-label">
        <ShoppingBag :size="15" />
        <span>Marketplace</span>
      </div>

    </div>
  </header>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import {
  ShoppingBag,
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
/* ==========================================
   Application Header
========================================== */

.app-header {
  background: var(--tx-surface-white);
  border-bottom: 1px solid var(--tx-border);
  box-shadow: var(--tx-shadow-sm);
}

/* Header container */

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
  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: 28px;
  font-weight: 700;
  letter-spacing: -1px;

  white-space: nowrap;

  transition: color var(--tx-transition);
}

.brand span {
  color: var(--tx-primary);
}

.brand:hover {
  color: var(--tx-action);
}

/* ==========================================
   Navigation
========================================== */

.navigation {
  display: flex;
  align-items: center;
  gap: 32px;
}

.nav-link {
  position: relative;

  padding: 8px 0;

  color: var(--tx-text-muted);
  font-size: 14px;
  font-weight: 500;

  white-space: nowrap;

  transition: color var(--tx-transition);
}

.nav-link:hover {
  color: var(--tx-action);
}

/* Active navigation */

.nav-link.router-link-active,
.nav-link.account-active {
  color: var(--tx-action);
  font-weight: 600;
}

.nav-link.router-link-active::after,
.nav-link.account-active::after {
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
   Marketplace Label
========================================== */

.header-label {
  display: flex;
  align-items: center;
  gap: 8px;

  padding: 8px 14px;

  background: var(--tx-surface);
  color: var(--tx-text-primary);

  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-full);

  font-size: 12px;
  font-weight: 500;

  white-space: nowrap;
}

.header-label svg {
  color: var(--tx-accent);
}

/* ==========================================
   Responsive Design
========================================== */

@media (max-width: 768px) {
  .header-container {
    padding: 16px 24px;
    gap: 20px;
  }

  .brand {
    font-size: 25px;
  }

  .navigation {
    gap: 20px;
  }

  .header-label {
    display: none;
  }
}

@media (max-width: 480px) {
  .header-container {
    padding: 14px 16px;
    gap: 12px;
    flex-wrap: wrap;
  }

  .brand {
    font-size: 23px;
  }

  .navigation {
    gap: 16px;
  }

  .nav-link {
    font-size: 13px;
  }
}

.header-auth-actions {
  display: flex;
  align-items: center;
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

.header-logout:focus-visible {
  outline: 2px solid var(--tx-action);
  outline-offset: 3px;
}

@media (max-width: 768px) {
  .header-username {
    display: none;
  }

  .header-auth-actions {
    gap: 8px;
  }
}
</style>
