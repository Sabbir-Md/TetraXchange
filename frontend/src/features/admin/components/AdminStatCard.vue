
<template>
  <article class="admin-stat-card">

    <div class="admin-stat-top">
      <span>{{ label }}</span>

      <div v-if="icon" class="admin-stat-icon">
        <component
          :is="icon"
          :size="22"
          :stroke-width="1.7"
        />
      </div>
    </div>

    <div class="admin-stat-value">
      {{ displayValue }}
    </div>

    <div class="admin-stat-description">
      {{ value == null
        ? $t('admin.unavailable')
        : description || $t('admin.dashboardPage.liveData')
      }}
    </div>

  </article>
</template>

<script setup>
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'

const { locale } = useI18n()

const props = defineProps({
  label: {
    type: String,
    required: true
  },

  value: {
    type: [Number, String],
    default: null
  },

  description: {
    type: String,
    default: ''
  },

  icon: {
    type: [Object, Function],
    default: null
  }
})

const displayValue = computed(() => {

  if (props.value == null) return '—'

  if (typeof props.value === 'number') {
    return new Intl.NumberFormat(
      locale.value
    ).format(props.value)
  }

  return props.value
})
</script>
