
<template>
  <div class="account-layout">

    <div class="account-heading">

      <div class="breadcrumb">
        <span>Account</span>
        <ChevronRight :size="14" />
        <span>Settings</span>
      </div>

      <h1>My Account</h1>

      <p>
        Manage your marketplace identity
        and preferences.
      </p>

    </div>

    <el-alert
      v-if="mockMode"
      class="development-alert"
      title="Development Mode"
      description="Profile changes are saved locally until the authentication service is connected."
      type="info"
      :closable="false"
      show-icon
    />

    <div class="account-grid">

      <AccountSidebar />

      <section class="account-content">
        <router-view />
      </section>

    </div>

  </div>
</template>

<script setup>
import { ChevronRight } from 'lucide-vue-next'

import AccountSidebar from
  '@/features/user/components/AccountSidebar.vue'

const mockMode =
  process.env.NODE_ENV === 'development' &&
  process.env.VUE_APP_USE_MOCK_ACCOUNT === 'true'
</script>

<style scoped>
.account-layout {
  max-width: 1280px;
  margin: 0 auto;
  padding: 40px 24px 64px;
}

.account-heading {
  margin-bottom: 28px;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;

  color: var(--tx-text-muted);
  font-size: 13px;
  margin-bottom: 12px;
}

.breadcrumb span:last-child {
  color: var(--tx-action);
  font-weight: 500;
}

.account-heading h1 {
  margin: 0 0 8px;
  font-size: 34px;
  font-weight: 700;
  color: var(--tx-text-primary);
}

.account-heading p {
  margin: 0;
  color: var(--tx-text-muted);
  font-size: 15px;
}

.development-alert {
  margin-bottom: 24px;
  border-radius: var(--tx-radius-md);
}

.account-grid {
  display: grid;
  grid-template-columns: 250px minmax(0, 1fr);
  align-items: start;
  gap: 24px;
}

.account-content {
  min-width: 0;
}

@media (max-width: 768px) {
  .account-layout {
    padding: 24px 16px 40px;
  }

  .account-grid {
    grid-template-columns: 1fr;
  }

  .account-heading h1 {
    font-size: 28px;
  }
}
</style>
