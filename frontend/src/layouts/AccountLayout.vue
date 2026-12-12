<template>
  <div class="account-layout">

    <div class="account-heading">

      <div class="breadcrumb">
        <span>{{ $t('batchAiAdmin.s88') }}</span>
        <ChevronRight :size="14" />
        <span>{{ $t('batchAiAdmin.s89') }}</span>
      </div>

      <h1>{{ $t('batchAiAdmin.s90') }}</h1>

      <p>
        {{ $t('batchAiAdmin.s91') }}
      </p>

    </div>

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
