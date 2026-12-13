
<template>
  <aside class="admin-sidebar">

    <div class="admin-brand">
      <BrandLogo />

      <small class="admin-brand-caption">
        {{ $t('admin.console') }}
      </small>
    </div>

    <nav
      class="admin-navigation"
      :aria-label="$t('admin.administration')"
    >
      <section
        v-for="group in adminNavigation"
        :key="group.label"
        class="admin-nav-group"
      >
        <div class="admin-nav-label">
          {{ $t(group.label) }}
        </div>

        <router-link
          v-for="item in group.items"
          :key="item.name"
          :to="{ name: item.name }"
          :title="$t(item.label)"
          :aria-label="$t(item.label)"
          class="admin-nav-link"
          active-class="admin-nav-active"
        >
          <component
            :is="item.icon"
            :size="19"
            :stroke-width="1.8"
          />

          <span>{{ $t(item.label) }}</span>
        </router-link>
      </section>
    </nav>

    <div class="admin-sidebar-bottom">
      <div class="admin-session-indicator">
        <span class="admin-online-dot"></span>
        <span>{{ $t('admin.session') }}</span>
      </div>
    </div>

  </aside>
</template>

<script setup>
import BrandLogo from '@/components/BrandLogo.vue'
import { adminNavigation } from '../config/adminNavigation'
</script>
