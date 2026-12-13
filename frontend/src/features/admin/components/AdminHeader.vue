
<template>
  <header class="admin-header">

    <div class="admin-header-left">

      <button
        type="button"
        class="admin-icon-button"
        :title="$t('admin.toggleSidebar')"
        :aria-label="$t('admin.toggleSidebar')"
        :aria-expanded="!admin.sidebarCollapsed"
        @click="admin.toggleSidebar()"
      >
        <Menu :size="20" />
      </button>

      <div class="admin-breadcrumb">
        <span>{{ $t('admin.administration') }}</span>
        <ChevronRight :size="15" />
        <strong>{{ $t(currentTitle) }}</strong>
      </div>

    </div>

    <div class="admin-header-right">

      <router-link
        :to="{ name: 'home' }"
        class="admin-marketplace-link"
      >
        <ExternalLink :size="16" />
        {{ $t('admin.marketplace') }}
      </router-link>

      <ThemeSwitcher />
      <LanguageSwitcher />

      <div class="admin-header-divider"></div>

      <UserAvatar
        :user="account.profile || {
          username: auth.username
        }"
        :size="36"
      />

      <div class="admin-user-info">
        <strong>
          {{ auth.username || $t('admin.administrator') }}
        </strong>

        <small>
          {{ $t('admin.administrator') }}
        </small>
      </div>

      <button
        type="button"
        class="admin-icon-button admin-logout"
        :title="$t('admin.signOut')"
        :aria-label="$t('admin.signOut')"
        @click="logout"
      >
        <LogOut :size="18" />
      </button>

    </div>
  </header>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import {
  Menu,
  ChevronRight,
  ExternalLink,
  LogOut
} from 'lucide-vue-next'

import ThemeSwitcher from '@/components/common/ThemeSwitcher.vue'
import LanguageSwitcher from '@/components/common/LanguageSwitcher.vue'

import UserAvatar from '@/features/user/components/UserAvatar.vue'

import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'
import { useAdminStore } from '../stores/adminStore'

import { adminNavigation } from '../config/adminNavigation'

const route = useRoute()
const router = useRouter()

const auth = useAuthStore()
const account = useAccountStore()
const admin = useAdminStore()

const currentTitle = computed(() => {

  const item = adminNavigation
    .flatMap(group => group.items)
    .find(item => item.name === route.name)

  return item?.label || 'admin.dashboard'
})

async function logout() {

  await router.push({
    name: 'login',
    query: {
      signout: '1'
    }
  })
}
</script>
