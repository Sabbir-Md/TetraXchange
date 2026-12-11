<template>
  <section class="settings">
    <h1>Preferences</h1><p>Personalize your marketplace browsing on this device.</p>
    <el-form label-position="top" @submit.prevent="save">
      <el-form-item label="Preferred catalog category"><el-input v-model="category" maxlength="80" /></el-form-item>
      <el-form-item label="Shopping notes"><el-input v-model="notes" type="textarea" maxlength="500" /></el-form-item>
      <el-button native-type="submit" type="primary">Save preferences</el-button>
      <el-button @click="reset">Reset</el-button>
    </el-form>
    <p>These preferences are saved locally for your account. They do not change catalog filters automatically.</p>
  </section>
</template>
<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/features/auth/stores/authStore'
const auth = useAuthStore()
const category = ref('')
const notes = ref('')
const key = () => 'tetraxchange.preferences.' + auth.identityId
function load() {
  category.value = ''; notes.value = ''
  if (!auth.identityId) return
  try { const data = JSON.parse(localStorage.getItem(key()) || '{}'); category.value = data.category || ''; notes.value = data.notes || '' } catch { /* use defaults */ }
}
function save() {
  if (!auth.isAuthenticated) return
  try { localStorage.setItem(key(), JSON.stringify({ category: category.value, notes: notes.value })); ElMessage.success('Preferences saved on this device') }
  catch { ElMessage.error('Unable to save preferences') }
}
function reset() {
  if (!auth.isAuthenticated) return
  try { localStorage.removeItem(key()); load(); ElMessage.success('Preferences reset') } catch { ElMessage.error('Unable to reset preferences') }
}
watch(() => auth.identityId, load, { immediate: true })
</script>
<style scoped>
.settings { background: var(--tx-surface-white); border: 1px solid var(--tx-border); border-radius: 16px; padding: 28px; }
.settings p { color: var(--tx-text-muted); }
</style>
