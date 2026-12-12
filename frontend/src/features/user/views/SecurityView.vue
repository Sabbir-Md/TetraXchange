<template>
  <section class="settings">
    <h1>{{ $t('batchAccount.s60') }}</h1><p>{{ $t('batchAccount.s61') }}</p>
    <el-form label-position="top" @submit.prevent="change">
      <el-form-item :label="$t('batchAccount.s65')"><el-input v-model="current" type="password" autocomplete="current-password" show-password /></el-form-item>
      <el-form-item :label="$t('batchAccount.s66')"><el-input v-model="next" type="password" autocomplete="new-password" show-password /></el-form-item>
      <el-form-item :label="$t('batchAccount.s67')"><el-input v-model="confirm" type="password" autocomplete="new-password" show-password /></el-form-item>
      <el-button type="primary" native-type="submit" :loading="busy">{{ $t('batchAccount.s62') }}</el-button>
    </el-form>
    <el-divider />
    <h2>{{ $t('batchAccount.s63') }}</h2><p>{{ auth.username }} · {{ auth.role }}</p>
    <el-button :disabled="busy" @click="signOut">{{ $t('batchAccount.s64') }}</el-button>
  </section>
</template>
<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '@/services/api/client'
import { useAuthStore } from '@/features/auth/stores/authStore'
const auth = useAuthStore()
const router = useRouter()
const current = ref(''), next = ref(''), confirm = ref(''), busy = ref(false)
function signOut() { router.replace({ name: 'login', query: { signout: '1' } }) }
async function change() {
  if (busy.value) return
  if (!current.value || !next.value || next.value !== confirm.value || current.value === next.value) { ElMessage.warning('Enter your current password and matching new passwords'); return }
  busy.value = true
  const version = auth.sessionVersion
  try {
    await api.put('/identity/password', { currentPassword: current.value, newPassword: next.value })
    if (version !== auth.sessionVersion) return
    ElMessage.success('Password changed. Please sign in again.')
    signOut()
  } catch (e) { if (version === auth.sessionVersion) ElMessage.error(e.message || 'Password change failed') }
  finally { current.value = ''; next.value = ''; confirm.value = ''; busy.value = false }
}
</script>
<style scoped>
.settings { background: var(--tx-surface-white); border: 1px solid var(--tx-border); border-radius: 16px; padding: 28px; }
.settings p { color: var(--tx-text-muted); }
</style>
