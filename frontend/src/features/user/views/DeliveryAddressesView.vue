<template>
  <section class="addresses" v-loading="loading">
    <header class="heading">
      <div><h2>{{ $t('batchAccount.s68') }}</h2><p>{{ $t('batchAccount.s69') }}</p></div>
      <el-button type="primary" :disabled="busy || loading" @click="openForm()">{{ $t('batchAccount.s70') }}</el-button>
    </header>
    <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon />
    <el-button v-if="error" :disabled="busy || loading" @click="load">{{ $t('batchAccount.s71') }}</el-button>
    <el-empty v-if="!loading && !error && !addresses.length" description="No saved addresses yet" />
    <div class="address-grid">
      <article v-for="address in addresses" :key="address.id" class="address-card">
        <div class="heading"><strong>{{ address.recipientName }}</strong><el-tag v-if="address.isDefault" type="success">{{ $t('batchAccount.s72') }}</el-tag></div>
        <p>{{ address.phoneNumber }}</p>
        <p>{{ address.streetAddress }}</p>
        <p>{{ [address.district, address.city, address.province, address.postalCode, address.country].filter(Boolean).join(', ') }}</p>
        <div class="actions">
          <el-button :disabled="busy || loading" @click="openForm(address)">{{ $t('batchAccount.s73') }}</el-button>
          <el-button v-if="!address.isDefault" :disabled="busy || loading" @click="makeDefault(address)">{{ $t('batchAccount.s74') }}</el-button>
          <el-button type="danger" plain :disabled="busy || loading" @click="remove(address)">{{ $t('batchAccount.s75') }}</el-button>
        </div>
      </article>
    </div>
    <el-dialog append-to-body align-center v-model="visible" :title="editingId ? 'Edit address' : 'Add address'" width="min(560px, 94vw)" :close-on-click-modal="!busy" :close-on-press-escape="!busy" :show-close="!busy">
      <el-form id="tx-delivery-address-form" label-position="top" @submit.prevent="save">
        <el-form-item v-for="field in fields" :key="field.key" :label="field.label" :required="field.required">
          <el-input v-model="form[field.key]" :maxlength="field.max" :disabled="busy" />
        </el-form-item>
        <el-alert v-if="formError" :title="formError" type="error" :closable="false" />
      </el-form>
      <template #footer>
        <div class="dialog-actions">
          <el-button :disabled="busy" @click="visible = false">{{ $t('batchAccount.s76') }}</el-button>
          <el-button type="primary" native-type="submit" form="tx-delivery-address-form" :loading="busy">{{ $t('batchAccount.s77') }}</el-button>
        </div>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/features/auth/stores/authStore'
import { addressApi } from '../api/addressApi'

const auth = useAuthStore()
const addresses = ref([])
const loading = ref(false)
const busy = ref(false)
const error = ref('')
const formError = ref('')
const visible = ref(false)
const editingId = ref(null)
const fields = [
  { key: 'recipientName', label: 'Recipient name', max: 100, required: true },
  { key: 'phoneNumber', label: 'Phone number', max: 32, required: true },
  { key: 'country', label: 'Country', max: 100, required: true },
  { key: 'province', label: 'Province / state', max: 100 },
  { key: 'city', label: 'City', max: 100, required: true },
  { key: 'district', label: 'District', max: 100 },
  { key: 'streetAddress', label: 'Street address / building / apartment', max: 255, required: true },
  { key: 'postalCode', label: 'Postal code', max: 20 }
]
const form = ref({})
let generation = 0
async function load() {
  const current = ++generation
  loading.value = true
  error.value = ''
  try {
    const result = await addressApi.list()
    if (current === generation) addresses.value = result
  } catch (e) {
    if (current === generation) error.value = e.message || 'Unable to load addresses'
  } finally {
    if (current === generation) loading.value = false
  }
}
function openForm(address = {}) {
  editingId.value = address.id || null
  form.value = Object.fromEntries(fields.map(f => [f.key, address[f.key] || '']))
  formError.value = ''
  visible.value = true
}
async function save() {
  if (busy.value) return
  const payload = Object.fromEntries(fields.map(f => [f.key, (form.value[f.key] || '').trim()]))
  const missing = fields.find(f => f.required && !payload[f.key])
  if (missing) { formError.value = missing.label + ' is required'; return }
  const phone = payload.phoneNumber
  const digits = phone.replace(/[^0-9]/g, '').length
  if (!/^\+?[0-9() -]+$/.test(phone) || digits < 5 || digits > 20) {
    formError.value = 'Enter a valid phone number'; return
  }
  const session = auth.sessionVersion
  busy.value = true
  formError.value = ''
  try {
    if (editingId.value) await addressApi.update(editingId.value, payload)
    else await addressApi.create(payload)
    if (session !== auth.sessionVersion) return
    visible.value = false
    ElMessage.success('Address saved')
    await load()
  } catch (e) {
    if (session === auth.sessionVersion) formError.value = e.message || 'Unable to save address'
  } finally { if (session === auth.sessionVersion) busy.value = false }
}
async function mutate(action, message) {
  if (busy.value) return
  const session = auth.sessionVersion
  busy.value = true
  error.value = ''
  try {
    await action()
    if (session !== auth.sessionVersion) return
    ElMessage.success(message)
    await load()
  } catch (e) {
    if (session === auth.sessionVersion) error.value = e.message || 'Unable to update address'
  } finally { if (session === auth.sessionVersion) busy.value = false }
}
function makeDefault(address) {
  return mutate(() => addressApi.setDefault(address.id), 'Default address updated')
}
async function remove(address) {
  const session = auth.sessionVersion
  try { await ElMessageBox.confirm('Delete this saved delivery address?', 'Delete address', { type: 'warning' }) }
  catch { return }
  if (session !== auth.sessionVersion) return
  await mutate(() => addressApi.remove(address.id), 'Address deleted')
}
watch(() => auth.sessionVersion, () => {
  generation++
  addresses.value = []
  visible.value = false
  form.value = {}
  busy.value = false
  loading.value = false
  error.value = ''
  formError.value = ''
  if (auth.isAuthenticated) load()
}, { flush: 'sync' })
onMounted(load)
</script>

<style scoped>
.addresses { display: grid; gap: 20px; min-width: 0; color: var(--tx-text-primary); }
.heading { display: flex; align-items: center; justify-content: space-between; gap: 12px; flex-wrap: wrap; }
.heading h2 { margin: 0; }
.heading p { color: var(--tx-text-muted); margin: 6px 0 0; }
.address-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(min(280px, 100%), 1fr)); gap: 16px; }
.address-card { padding: 20px; border: 1px solid var(--tx-border); border-radius: var(--tx-radius-lg); background: var(--tx-surface-white); box-shadow: var(--tx-shadow-sm); overflow-wrap: anywhere; }
.address-card p { margin: 10px 0; line-height: 1.5; }
.actions { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 16px; }
.actions :deep(.el-button) { margin-left: 0; }
</style>
