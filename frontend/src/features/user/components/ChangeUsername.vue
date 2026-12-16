
<template>

  <section class="username-card">

    <div class="section-heading">

      <ShieldCheck :size="21" />

      <h2>{{ $t('batchProfile.s49') }}</h2>

    </div>

    <p class="description">
      {{ $t('batchProfile.s50') }}
    </p>

    <div class="username-row">

      <div class="username-information">

        <span class="field-label">
          {{ $t('batchProfile.s51') }}
        </span>

        <strong>
          @{{ authStore.username }}
        </strong>

      </div>

      <el-button
        type="primary"
        plain
        :disabled="disabled || authStore.loading"
        @click="openDialog"
      >
        <Pencil :size="15" />

        {{ $t('batchProfile.s52') }}

      </el-button>

    </div>

    <el-dialog align-center append-to-body
      v-model="visible"
      :title="$t('batchProfile.s52')"
      width="min(460px, 92vw)"
      :close-on-click-modal="false"
      :close-on-press-escape="!submitting"
      :show-close="!submitting"
      @closed="resetForm"
    >

      <el-form
        id="tx-change-username-form"
        ref="formRef"
        :model="form"
        :rules="rules"
        :disabled="submitting"
        label-position="top"
        @submit.prevent="submit"
      >

        <el-alert
          v-if="error"
          :title="error"
          type="error"
          show-icon
          :closable="false"
          class="form-alert"
        />

        <el-form-item :label="$t('batchProfile.s51')">

          <el-input
            :model-value="authStore.username"
            disabled
          />

        </el-form-item>

        <el-form-item
          :label="$t('batchProfile.s56')"
          prop="newUsername"
        >

          <el-input
            v-model="form.newUsername"
            :placeholder="$t('batchProfile.s57')"
            maxlength="50"
            autocomplete="off"
          />

          <small class="field-hint">
            {{ $t('batchProfile.s53') }}
          </small>

        </el-form-item>

        <el-form-item
          :label="$t('batchProfile.s58')"
          prop="currentPassword"
        >

          <el-input
            v-model="form.currentPassword"
            type="password"
            :placeholder="$t('batchProfile.s59')"
            autocomplete="current-password"
            show-password
          />

        </el-form-item>

        <div class="information-note">

          <Info :size="18" />

          <span>
            {{ $t('batchProfile.s54') }}
          </span>

        </div>

      </el-form>

      <template #footer>
        <div class="dialog-actions">

          <el-button
            native-type="button"
            :disabled="submitting"
            @click="visible = false"
          >
            {{ $t('batchProfile.s40') }}
          </el-button>

          <el-button
            type="primary"
            native-type="submit"
            form="tx-change-username-form"
            :loading="submitting"
          >
            {{ $t('batchProfile.s55') }}
          </el-button>

        </div>
      </template>

    </el-dialog>

  </section>

</template>

<script setup>

import {
  ref,
  reactive,
  watch
} from 'vue'

import {
  ShieldCheck,
  Pencil,
  Info
} from 'lucide-vue-next'

import { ElMessage } from 'element-plus'

import { useAuthStore }
  from '@/features/auth/stores/authStore'

import { useAccountStore }
  from '../stores/accountStore'

defineProps({

  disabled: {
    type: Boolean,
    default: false
  }

})

const emit = defineEmits([
  'updated',
  'busy-change'
])

const authStore = useAuthStore()
const accountStore = useAccountStore()

const visible = ref(false)
const submitting = ref(false)
const error = ref('')
const formRef = ref(null)

const form = reactive({

  newUsername: '',
  currentPassword: ''

})

watch(submitting, value => {

  emit('busy-change', value)

})

function validateUsername(rule, value, callback) {

  const username = (value || '').trim()

  if (!/^[a-zA-Z0-9_]{3,50}$/.test(username)) {

    callback(new Error(
      'Enter a valid username of 3–50 characters'
    ))

    return

  }

  if (username === authStore.username) {

    callback(new Error(
      'Choose a different username'
    ))

    return

  }

  callback()

}

const rules = {

  newUsername: [
    {
      required: true,
      validator: validateUsername,
      trigger: 'blur'
    }
  ],

  currentPassword: [
    {
      required: true,
      message: 'Current password is required',
      trigger: 'blur'
    }
  ]

}

function resetForm() {

  form.newUsername = ''
  form.currentPassword = ''

  error.value = ''

  formRef.value?.clearValidate()

}

function openDialog() {

  if (!authStore.isAuthenticated) return

  resetForm()

  visible.value = true

}

async function submit() {

  if (submitting.value || authStore.loading) return

  const valid = await formRef.value
    ?.validate()
    .catch(() => false)

  if (!valid || submitting.value) return

  submitting.value = true
  error.value = ''

  try {

    const success = await authStore.changeUsername({

      newUsername: form.newUsername.trim(),

      currentPassword: form.currentPassword

    })

    form.currentPassword = ''

    if (!success) {

      error.value =
        authStore.error ||
        'Unable to update username. Please check your session.'

      return

    }

    // Reload profile using the updated JWT.

    accountStore.synchronizeSession()

    const refreshed =
      await accountStore.fetchProfile()

    visible.value = false

    ElMessage.success(
      'Username updated successfully'
    )

    if (!refreshed) {

      ElMessage.warning(
        'Username changed. Please reload your profile.'
      )

    }

    emit('updated')

  } catch (exception) {

    error.value =
      exception.message ||
      'Unable to change username'

  } finally {

    form.currentPassword = ''
    submitting.value = false

  }

}

</script>

<style scoped>

.username-card {
  padding: 28px;
  margin-top: 24px;
  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  box-shadow: var(--tx-shadow-sm);
}

.section-heading {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.section-heading svg {
  color: var(--tx-action);
}

.section-heading h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: var(--tx-text-primary);
}

.description {
  margin: 0 0 24px;
  color: var(--tx-text-muted);
  font-size: 14px;
  line-height: 1.7;
}

.username-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 16px;
  padding: 20px;
  background: var(--tx-surface-raised);
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-md);
}

.username-information {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
}

.username-information strong {
  color: var(--tx-action);
  font-size: 17px;
  overflow-wrap: anywhere;
}

.field-label,
.field-hint {
  color: var(--tx-text-muted);
  font-size: 12px;
}

.field-hint {
  display: block;
  margin-top: 6px;
  line-height: 1.5;
}

.username-row .el-button svg {
  margin-right: 7px;
}

.form-alert {
  margin-bottom: 20px;
}

.information-note {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 14px;
  margin-top: 12px;
  border-radius: var(--tx-radius-md);
  background: var(--tx-surface);
  color: var(--tx-action);
  font-size: 13px;
  line-height: 1.6;
}

.information-note svg {
  flex-shrink: 0;
}

.dialog-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.dialog-actions .el-button {
  margin: 0;
}

@media (max-width: 600px) {

  .username-card {
    padding: 20px;
  }

  .username-row {
    align-items: flex-start;
    flex-direction: column;
  }

}

</style>