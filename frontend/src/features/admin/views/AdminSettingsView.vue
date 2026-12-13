
<template>
  <div class="admin-settings-page">

    <AdminPageHeader
      :title="$t('admin.settings')"
      :description="$t('admin.settingsPage.description')"
    >
      <template #actions>

        <el-button
          :loading="loading"
          :disabled="saving"
          @click="reloadSettings"
        >
          <RefreshCw :size="16" class="admin-button-icon" />
          {{ $t('admin.refresh') }}
        </el-button>

      </template>
    </AdminPageHeader>

    <el-alert
      class="admin-form-notice"
      type="info"
      :title="$t('admin.settingsPage.settingsNotice')"
      :closable="false"
      show-icon
    />

    <el-alert
      v-if="error"
      class="admin-error"
      type="error"
      :title="error"
      :closable="false"
      show-icon
    />

    <div
      v-loading="loading"
      class="admin-settings-grid"
    >

      <!-- Platform Settings -->

      <section class="admin-panel">

        <div class="admin-section-heading">

          <Settings :size="21" />

          <h2>
            {{ $t('admin.settingsPage.platformSettings') }}
          </h2>

        </div>

        <el-divider />

        <el-form
          label-position="top"
          :disabled="!loaded || saving"
        >

          <el-form-item
            :label="$t('admin.settingsPage.platformName')"
          >

            <el-input
              v-model="form.platform_name"
              maxlength="100"
              show-word-limit
            />

            <div class="admin-form-help">
              {{ $t('admin.settingsPage.platformNameDescription') }}
            </div>

          </el-form-item>

          <el-form-item
            :label="$t('admin.settingsPage.supportEmail')"
          >

            <el-input
              v-model="form.support_email"
              type="email"
              maxlength="254"
            />

            <div class="admin-form-help">
              {{ $t('admin.settingsPage.supportEmailDescription') }}
            </div>

          </el-form-item>

          <el-form-item
            :label="$t('admin.settingsPage.adminNotice')"
          >

            <el-input
              v-model="form.admin_notice"
              type="textarea"
              :rows="5"
              maxlength="1000"
              show-word-limit
            />

            <div class="admin-form-help">
              {{ $t('admin.settingsPage.adminNoticeDescription') }}
            </div>

          </el-form-item>

          <div class="admin-settings-actions">

            <el-button
              :disabled="!hasChanges || saving || !loaded"
              @click="resetForm"
            >
              {{ $t('admin.reset') }}
            </el-button>

            <el-button
              type="primary"
              :loading="saving"
              :disabled="!hasChanges || !loaded"
              @click="saveSettings"
            >
              <Save :size="16" class="admin-button-icon" />

              {{ $t('admin.settingsPage.saveChanges') }}
            </el-button>

          </div>

        </el-form>

      </section>

      <!-- Payment Policy -->

      <section class="admin-panel">

        <div class="admin-section-heading">

          <Truck :size="21" />

          <h2>
            {{ $t('admin.settingsPage.paymentSettings') }}
          </h2>

        </div>

        <el-divider />

        <div class="admin-payment-policy">

          <div class="admin-payment-icon">
            <Truck :size="26" />
          </div>

          <div class="admin-payment-description">

            <strong>
              {{ $t('admin.settingsPage.paymentMethod') }}
            </strong>

            <h3>
              {{
                !loaded
                  ? '—'
                  : paymentMethod === 'COD'
                    ? $t('admin.cod')
                    : paymentMethod || '—'
              }}
            </h3>

            <p>
              {{ $t('admin.settingsPage.paymentMethodDescription') }}
            </p>

          </div>

          <div class="admin-readonly-label">

            <Lock :size="14" />

            {{ $t('admin.settingsPage.readOnly') }}

          </div>

        </div>

      </section>

    </div>

  </div>
</template>

<script setup>
import {
  ref,
  reactive,
  computed,
  onMounted,
  onBeforeUnmount
} from 'vue'

import { onBeforeRouteLeave } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'

import {
  Settings,
  Truck,
  Lock,
  Save,
  RefreshCw
} from 'lucide-vue-next'

import { adminOperationsApi as api } from '../api/adminOperationsApi'

import AdminPageHeader from '../components/AdminPageHeader.vue'

const { t } = useI18n()

const loading = ref(false)
const saving = ref(false)
const loaded = ref(false)
const error = ref('')

const paymentMethod = ref(null)

const editableKeys = [
  'platform_name',
  'support_email',
  'admin_notice'
]

const form = reactive({
  platform_name: '',
  support_email: '',
  admin_notice: ''
})

const original = reactive({
  platform_name: '',
  support_email: '',
  admin_notice: ''
})

let requestVersion = 0
let disposed = false

const changedKeys = computed(() =>
  editableKeys.filter(
    key => form[key] !== original[key]
  )
)

const hasChanges = computed(() =>
  changedKeys.value.length > 0
)

async function loadSettings() {

  const version = ++requestVersion

  loading.value = true
  loaded.value = false
  error.value = ''

  try {

    const result = await api.getSettings()

    if (version !== requestVersion) return

    if (
      !result ||
      typeof result !== 'object' ||
      Array.isArray(result)
    ) {
      throw new Error(t('admin.requestFailed'))
    }

    editableKeys.forEach(key => {

      const value = String(result[key] ?? '')

      form[key] = value
      original[key] = value
    })

    paymentMethod.value =
      result.payment_method ?? null

    loaded.value = true

  } catch (err) {

    if (version !== requestVersion) return

    error.value =
      err.message || t('admin.requestFailed')

  } finally {

    if (version === requestVersion) {
      loading.value = false
    }
  }
}

function resetForm() {

  editableKeys.forEach(key => {
    form[key] = original[key]
  })
}

async function confirmDiscard() {

  if (!hasChanges.value) return true

  try {

    await ElMessageBox.confirm(
      t('admin.settingsPage.discardChanges'),
      t('admin.confirm'),
      {
        type: 'warning',
        confirmButtonText: t('admin.confirm'),
        cancelButtonText: t('admin.cancel')
      }
    )

    return true

  } catch {

    return false
  }
}

async function reloadSettings() {

  if (saving.value) return

  if (await confirmDiscard()) {
    await loadSettings()
  }
}

function validateSettings() {

  const name = form.platform_name.trim()
  const email = form.support_email.trim()

  if (
    changedKeys.value.includes('platform_name') &&
    (!name || name.length > 100)
  ) {

    ElMessage.warning(
      t('admin.settingsPage.invalidPlatformName')
    )

    return false
  }

  if (
    changedKeys.value.includes('support_email') &&
    (
      email.length > 254 ||
      !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)
    )
  ) {

    ElMessage.warning(
      t('admin.settingsPage.invalidEmail')
    )

    return false
  }

  if (form.admin_notice.length > 1000) {

    ElMessage.warning(t('admin.invalidInput'))
    return false
  }

  return true
}

async function saveSettings() {

  if (
    saving.value ||
    !loaded.value ||
    !hasChanges.value
  ) return

  if (!validateSettings()) return

  saving.value = true
  error.value = ''

  let savedCount = 0

  try {

    const keys = [...changedKeys.value]

    for (const key of keys) {

      if (disposed) return

      const value = form[key].trim()

      await api.updateSetting(key, value)

      if (disposed) return

      original[key] = value
      form[key] = value

      savedCount++
    }

    ElMessage.success(
      t('admin.settingsPage.saveSuccess')
    )

  } catch (err) {

    if (disposed) return

    error.value =
      err.message || t('admin.requestFailed')

    if (savedCount > 0) {

      ElMessage.warning(
        t('admin.settingsPage.partialSave')
      )

    } else {

      ElMessage.error(error.value)
    }

  } finally {

    saving.value = false
  }
}

onBeforeRouteLeave(async () => {

  if (saving.value) return false

  return await confirmDiscard()
})

onMounted(loadSettings)

onBeforeUnmount(() => {
  disposed = true
  requestVersion++
})
</script>
