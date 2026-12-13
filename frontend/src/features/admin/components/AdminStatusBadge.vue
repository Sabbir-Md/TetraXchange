
<template>
  <span
    class="admin-status"
    :class="variant"
  >
    {{ label }}
  </span>
</template>

<script setup>
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'

const { t, te } = useI18n()

const props = defineProps({
  status: {
    type: [String, Boolean],
    default: ''
  }
})

const normalized = computed(() => {

  if (props.status === true) return 'ACTIVE'
  if (props.status === false) return 'SUSPENDED'

  return String(props.status || '')
    .trim()
    .toUpperCase()
})

const label = computed(() => {

  const key = `admin.status.${normalized.value}`

  return te(key)
    ? t(key)
    : normalized.value.replaceAll('_', ' ') || '—'
})

const variant = computed(() => {

  const status = normalized.value

  if ([
    'ACTIVE',
    'AVAILABLE',
    'COMPLETED',
    'RESOLVED',
    'PUBLISHED',
    'SUCCESS'
  ].includes(status)) {
    return 'success'
  }

  if ([
    'PENDING',
    'OPEN',
    'UNDER_REVIEW',
    'PARTIALLY_AVAILABLE',
    'PARTIAL',
    'UNCONFIRMED'
  ].includes(status)) {
    return 'warning'
  }

  if ([
    'SUSPENDED',
    'RESTRICTED',
    'CANCELLED',
    'FAILURE',
    'NOT_REGISTERED',
    'DISCOVERY_UNAVAILABLE'
  ].includes(status)) {
    return 'danger'
  }

  if ([
    'PROCESSING',
    'SHIPPED',
    'REGISTERED_UNHEALTHY'
  ].includes(status)) {
    return 'info'
  }

  return ''
})
</script>
