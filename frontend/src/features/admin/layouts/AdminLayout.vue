
<template>
  <div
    class="tx-admin"
    :class="{
      'sidebar-collapsed': admin.sidebarCollapsed
    }"
  >

    <AdminSidebar />

    <div class="admin-workspace">

      <AdminHeader />

      <main class="admin-content">
        <router-view :key="$route.name" />
      </main>

      <footer class="admin-footer">
        <span>
          TetraXchange · {{ $t('admin.console') }}
        </span>

        <span>
          {{ $t('admin.cod') }}
        </span>
      </footer>

    </div>

  </div>
</template>

<script setup>
import { onBeforeUnmount } from 'vue'

import { useAdminStore } from '../stores/adminStore'

import AdminSidebar from '../components/AdminSidebar.vue'
import AdminHeader from '../components/AdminHeader.vue'

import '../styles/admin.css'

const admin = useAdminStore()

onBeforeUnmount(() => {
  admin.resetSession()
})
</script>
