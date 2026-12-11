
<template>
  <el-avatar
    class="user-avatar"
    :size="size"
    :src="user?.avatarUrl || undefined"
    :alt="fullName"
  >
    {{ initials }}
  </el-avatar>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  user: {
    type: Object,
    default: () => ({})
  },

  size: {
    type: Number,
    default: 48
  }
})

const fullName = computed(() => {
  return [
    props.user?.firstName,
    props.user?.lastName
  ].filter(Boolean).join(' ') ||
    props.user?.username ||
    'User'
})

const initials = computed(() => {
  const first =
    props.user?.firstName?.charAt(0) || ''

  const last =
    props.user?.lastName?.charAt(0) || ''

  return `${first}${last}`.toUpperCase() ||
    props.user?.username?.charAt(0).toUpperCase() ||
    'U'
})
</script>

<style scoped>
.user-avatar {
  background: var(--tx-surface);
  color: var(--tx-action);

  border: 1px solid var(--tx-border);

  font-family: var(--tx-font-body);
  font-weight: 600;

  flex-shrink: 0;
}
</style>
