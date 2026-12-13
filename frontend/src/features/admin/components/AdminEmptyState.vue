
<template>
  <div class="admin-empty">

    <Inbox
      :size="42"
      :stroke-width="1.3"
    />

    <h3>
      {{ title || $t('admin.noData') }}
    </h3>

    <p>
      {{ description || $t('admin.noDataDescription') }}
    </p>

    <slot />

  </div>
</template>

<script setup>
import { Inbox } from 'lucide-vue-next'

defineProps({
  title: {
    type: String,
    default: ''
  },

  description: {
    type: String,
    default: ''
  }
})
</script>
