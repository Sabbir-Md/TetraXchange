<template>
  <aside class="account-sidebar">

    <div class="sidebar-heading">
      <h3>{{ $t('batchAccount.s31') }}</h3>
      <p>{{ $t('batchAccount.s32') }}</p>
    </div>

    <div class="sidebar-divider"></div>

    <!-- Account Settings -->
    <p class="sidebar-title">
      {{ $t('batchAccount.s33') }}
    </p>

    <nav
      class="sidebar-navigation"
      :aria-label="$t('batchAccount.s43')"
    >

      <router-link
        :to="{ name: 'my-profile' }"
        class="nav-item"
        :class="{ active: profileActive }"
      >
        <UserRound :size="19" />

        <span>{{ $t('batchAccount.s34') }}</span>

        <ChevronRight
          :size="15"
          class="nav-arrow"
        />
      </router-link>

      <router-link :to="{ name: 'delivery-addresses' }" class="nav-item">
        <MapPin :size="19" />
        <span>{{ $t('batchAccount.s35') }}</span>
        <ChevronRight :size="15" class="nav-arrow" />
      </router-link>

      <router-link v-if="['BUYER', 'SELLER'].includes(authStore.role)" :to="{ name: 'my-reports' }" class="nav-item">
        <Flag :size="19" />
        <span>{{ $i18n.locale.startsWith('zh') ? '我的举报' : 'My Reports' }}</span>
        <ChevronRight :size="15" class="nav-arrow" />
      </router-link>

      <router-link v-for="item in upcomingItems" :key="item.label" :to="{ name: item.route }" class="nav-item">
        <component :is="item.icon" :size="19" />
        <span>{{ item.label }}</span>
        <ChevronRight :size="15" class="nav-arrow" />
      </router-link>

    </nav>

    <!-- Seller workspace -->
    <template
      v-if="authStore.isAuthenticated && authStore.isSeller"
    >

      <div class="sidebar-divider"></div>

      <p class="sidebar-title">
        {{ $t('batchAccount.s36') }}
      </p>

      <nav
        class="sidebar-navigation"
        :aria-label="$t('batchAccount.s44')"
      >

        <router-link
          :to="{ name: 'my-listings' }"
          class="nav-item"
        >

          <Package :size="19" />

          <span>{{ $t('batchAccount.s37') }}</span>

          <ChevronRight
            :size="15"
            class="nav-arrow"
          />

        </router-link>

        <router-link
          :to="{ name: 'create-product' }"
          class="nav-item"
        >

          <CirclePlus :size="19" />

          <span>{{ $t('batchAccount.s38') }}</span>

          <ChevronRight
            :size="15"
            class="nav-arrow"
          />

        </router-link>

      </nav>

    </template>

    <!-- Marketplace -->
    <div class="sidebar-divider"></div>

    <p class="sidebar-title">
      {{ $t('batchAccount.s39') }}
    </p>

    <nav
      class="sidebar-navigation"
      :aria-label="$t('batchAccount.s45')"
    >

      <router-link
        :to="{ name: 'home' }"
        class="nav-item"
      >

        <House :size="19" />

        <span>{{ $t('batchAccount.s40') }}</span>

        <ChevronRight
          :size="15"
          class="nav-arrow"
        />

      </router-link>

      <router-link
        :to="{ name: 'product-catalog' }"
        class="nav-item"
      >

        <ShoppingBag :size="19" />

        <span>{{ $t('batchAccount.s41') }}</span>

        <ChevronRight
          :size="15"
          class="nav-arrow"
        />

      </router-link>

    </nav>

    <div class="sidebar-divider"></div>

    <div class="sidebar-footer">
      <ShieldCheck :size="16" />
      <span>{{ $t('batchAccount.s42') }}</span>
    </div>

  </aside>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

import {
  UserRound,
  MapPin,
  Settings,
  Shield,
  Bell,
  Flag,
  ChevronRight,
  ShieldCheck,
  Package,
  CirclePlus,
  House,
  ShoppingBag
} from 'lucide-vue-next'

import { useAuthStore } from
  '@/features/auth/stores/authStore'

const route = useRoute()
const authStore = useAuthStore()

const profileActive = computed(() =>
  ['my-profile', 'edit-profile'].includes(route.name)
)

const upcomingItems = [
  {
    label: 'Preferences', route: 'account-preferences',
    icon: Settings
  },
  {
    label: 'Security', route: 'account-security',
    icon: Shield
  },
  {
    label: 'Notifications', route: 'account-notifications',
    icon: Bell
  }
]
</script>

<style scoped>
.account-sidebar {
  padding: 20px 14px;

  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  box-shadow: var(--tx-shadow-sm);
}

.sidebar-heading {
  padding: 4px 10px 12px;
}

.sidebar-heading h3 {
  margin: 0 0 4px;
  font-size: 17px;
  font-weight: 700;
}

.sidebar-heading p {
  margin: 0;
  color: var(--tx-text-muted);
  font-size: 12px;
}

.sidebar-divider {
  height: 1px;
  background: var(--tx-border);
  margin: 14px 0;
}

.sidebar-title {
  margin: 16px 10px 12px;

  color: var(--tx-text-muted);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.8px;
  text-transform: uppercase;
}

.sidebar-navigation {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;

  padding: 13px 12px;

  color: var(--tx-text-muted);
  border: 1px solid transparent;
  border-radius: var(--tx-radius-md);

  font-size: 13px;
  font-weight: 500;
  text-decoration: none;

  transition:
    background var(--tx-transition),
    color var(--tx-transition);
}

.nav-item:not(.disabled):hover {
  background: var(--tx-surface-hover);
  color: var(--tx-action);
}

.nav-item.active,
.nav-item.router-link-exact-active {
  background: var(--tx-primary-soft);
  border-color: var(--tx-primary-border);
  color: var(--tx-action);
  font-weight: 600;
}

.nav-item:focus-visible {
  outline: 2px solid var(--tx-action);
  outline-offset: 2px;
}

.nav-arrow {
  margin-left: auto;
}

.nav-item.disabled {
  cursor: not-allowed;
}

.coming-soon {
  margin-left: auto;
  padding: 2px 6px;

  background: var(--tx-surface);
  color: var(--tx-text-muted);

  border-radius: var(--tx-radius-sm);
  font-size: 10px;
}

.sidebar-footer {
  display: flex;
  align-items: center;
  gap: 8px;

  padding: 4px 10px;

  color: var(--tx-text-muted);
  font-size: 12px;
}

.sidebar-footer svg {
  color: var(--tx-accent);
}
</style>