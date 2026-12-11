
<template>
  <div class="main-layout">

    <AppHeader />

    <main class="main-content">
      <router-view />
    </main>

    <AppFooter />

  </div>
</template>

<script setup>
import AppHeader from '@/components/common/AppHeader.vue'
import AppFooter from '@/components/common/AppFooter.vue'
</script>

<style scoped>
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;

  background: var(--tx-background);
  color: var(--tx-text-primary);
}

.main-content {
  flex: 1;
  min-width: 0;
  width: 100%;
}
</style>
