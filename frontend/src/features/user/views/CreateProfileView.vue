<template>
  <div class="tx-auth-page tx-auth-editorial tx-auth-profile">

    <header class="tx-auth-topbar">
      <BrandLogo />
      <div class="tx-profile-preferences">
        <LanguageSwitcher />
        <ThemeSwitcher />
      </div>
    </header>

    <aside class="tx-auth-showcase">
      <div class="tx-cover-background" aria-hidden="true"></div>
      <div class="tx-cover-glow" aria-hidden="true"></div>
      <div class="tx-sakura" aria-hidden="true">
        <span
          v-for="(petal, index) in petals"
          :key="index"
          class="tx-sakura-petal"
          :style="petal"
        />
      </div>

      <div class="tx-auth-story">
        <span class="tx-auth-eyebrow">{{ $t('batchProfile.s0') }}</span>
        <h1>{{ $t('batchProfile.s1') }}</h1>
        <p>{{ $t('batchProfile.s2') }}</p>
      </div>

      <ul class="tx-auth-features tx-profile-features">
        <li class="tx-auth-feature">
          <UserRound :size="21" aria-hidden="true" />
          <span>{{ $t('batchProfile.s3') }}</span>
        </li>
        <li class="tx-auth-feature">
          <Users :size="21" aria-hidden="true" />
          <span>{{ $t('batchProfile.s4') }}</span>
        </li>
        <li class="tx-auth-feature">
          <ShoppingBag :size="21" aria-hidden="true" />
          <span>{{ $t('batchProfile.s5') }}</span>
        </li>
      </ul>
    </aside>

    <main class="tx-auth-content">

      <section class="tx-auth-card">

        <span class="tx-auth-eyebrow">
          {{ $t('batchProfile.s7') }}
        </span>

        <h2>{{ $t('batchProfile.s8') }}</h2>

        <p class="tx-auth-subtitle">
          {{ $t('batchProfile.s9') }}
        </p>

        <div class="tx-auth-identity">
          <div class="tx-profile-identity-icon" aria-hidden="true">
            <UserRound :size="21" />
          </div>
          <div class="tx-profile-identity-text">
            <strong>{{ authStore.identity?.username }}</strong>
            <span>{{ authStore.identity?.email }}</span>
          </div>
        </div>

        <el-alert
          v-if="errorMessage"
          :title="errorMessage"
          type="error"
          :closable="false"
          show-icon
          class="tx-auth-alert"
        />

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          :disabled="submitting"
          label-position="top"
          class="tx-auth-form"
          @submit.prevent="handleCreateProfile"
        >

          <div class="tx-auth-name-row">

            <el-form-item
              :label="$t('batchProfile.s12')"
              prop="firstName"
            >
              <el-input
                v-model="form.firstName"
                :placeholder="$t('batchProfile.s12')"
                autocomplete="given-name"
                maxlength="50"
              />
            </el-form-item>

            <el-form-item
              :label="$t('batchProfile.s13')"
              prop="lastName"
            >
              <el-input
                v-model="form.lastName"
                :placeholder="$t('batchProfile.s13')"
                autocomplete="family-name"
                maxlength="50"
              />
            </el-form-item>

          </div>

          <el-form-item
            :label="$t('batchProfile.s14')"
            prop="phoneNumber"
          >
            <el-input
              v-model="form.phoneNumber"
              :placeholder="$t('batchProfile.s15')"
              autocomplete="tel"
              maxlength="20"
            />
          </el-form-item>

          <el-form-item
            :label="$t('batchProfile.s16')"
            prop="bio"
          >
            <el-input
              v-model="form.bio"
              type="textarea"
              :rows="3"
              maxlength="500"
              show-word-limit
              :placeholder="$t('batchProfile.s17')"
            />
          </el-form-item>

          <el-button
            type="primary"
            native-type="submit"
            :loading="submitting"
            class="tx-auth-submit"
          >
            {{ $t('batchProfile.s10') }}
          </el-button>

        </el-form>

        <div class="tx-auth-footer">

          <el-button
            link
            type="primary"
            :disabled="submitting"
            @click="handleLogout"
          >
            {{ $t('batchProfile.s11') }}
          </el-button>

        </div>

      </section>

    </main>

  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import {
  UserRound,
  Users,
  ShoppingBag
} from 'lucide-vue-next'

import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '../stores/accountStore'

import '@/styles/auth.css'
import BrandLogo from '@/components/BrandLogo.vue'
import LanguageSwitcher from '@/components/common/LanguageSwitcher.vue'
import ThemeSwitcher from '@/components/common/ThemeSwitcher.vue'

const petals = Array.from({ length: 20 }, (_, i) => ({
  '--petal-x': ((i * 37) % 110 - 10) + '%',
  '--petal-size': (8 + (i * 7) % 12) + 'px',
  '--petal-duration': (10 + (i * 3) % 9) + 's',
  '--petal-delay': (-i * 1.37) + 's',
  '--petal-drift': (45 + (i * 19) % 100) + 'px'
}))

const router = useRouter()

const authStore = useAuthStore()
const accountStore = useAccountStore()

const formRef = ref(null)
const submitting = ref(false)
const localError = ref('')

const form = reactive({

  firstName: '',
  lastName: '',
  phoneNumber: '',
  bio: ''

})

const errorMessage = computed(() =>
  localError.value || accountStore.error
)

function validateName(rule, value, callback) {

  const name = value.trim()

  if (!name || name.length > 50) {

    callback(new Error(
      'Enter a name between 1 and 50 characters'
    ))

    return

  }

  if (/[\u0000-\u001F\u007F-\u009F]/.test(name)) {

    callback(new Error(
      'Name contains invalid characters'
    ))

    return

  }

  callback()

}

function validatePhone(rule, value, callback) {

  const phone = value.trim()

  if (!phone) {

    callback()
    return

  }

  const digits = phone.replace(/\D/g, '')

  if (
    !/^[+0-9()\-\s]{5,20}$/.test(phone) ||
    digits.length < 5 ||
    digits.length > 15
  ) {

    callback(new Error(
      'Enter a valid phone number'
    ))

    return

  }

  callback()

}

const rules = {

  firstName: [
    {
      required: true,
      message: 'Enter your first name',
      trigger: 'blur'
    },
    {
      validator: validateName,
      trigger: 'blur'
    }
  ],

  lastName: [
    {
      required: true,
      message: 'Enter your last name',
      trigger: 'blur'
    },
    {
      validator: validateName,
      trigger: 'blur'
    }
  ],

  phoneNumber: [
    {
      validator: validatePhone,
      trigger: 'blur'
    }
  ],

  bio: [
    {
      max: 500,
      message: 'Biography cannot exceed 500 characters',
      trigger: 'blur'
    }
  ]

}

async function handleCreateProfile() {

  if (submitting.value) return

  submitting.value = true
  localError.value = ''
  accountStore.clearError()

  try {

    const valid = await formRef.value
      .validate()
      .catch(() => false)

    if (!valid) return

    if (!authStore.isAuthenticated) {

      await handleLogout()
      return

    }

    const created = await accountStore.createProfile({

      firstName: form.firstName.trim(),
      lastName: form.lastName.trim(),
      phoneNumber: form.phoneNumber.trim(),
      bio: form.bio.trim()

    })

    if (created) {

      ElMessage.success(
        'Your profile is ready!'
      )

      await router.replace({
        name: 'my-profile'
      })

      return

    }

    if (accountStore.errorStatus === 409) {

      const loaded =
        await accountStore.fetchProfile()

      if (loaded) {

        await router.replace({
          name: 'my-profile'
        })

      }

      return

    }

    if (accountStore.errorStatus === 401) {

      await handleLogout()

    }

  } catch (error) {

    localError.value =
      error.message || 'Unable to create profile'

  } finally {

    submitting.value = false

  }

}

async function handleLogout() {

  authStore.logout()
  accountStore.clearProfile()

  await router.replace({
    name: 'login'
  })

}
</script>

<style>
/* Profile setup uses the same editorial layout as login and registration. */
.tx-auth-editorial.tx-auth-profile {
  --auth-input-height: 42px;
  --auth-form-spacing: 17px;
  --auth-panel-height: 560px;
}

.tx-auth-profile .tx-profile-preferences {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  flex-wrap: wrap;
  min-width: 0;
}

.tx-auth-editorial.tx-auth-profile .tx-auth-story h1 {
  overflow-wrap: anywhere;
}

.tx-auth-editorial.tx-auth-profile .tx-profile-features .tx-auth-feature {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  justify-content: flex-start;
  gap: 10px;
  padding: 14px 12px;
  font-size: 13px;
  font-weight: 500;
  line-height: 1.4;
}

.tx-auth-profile .tx-profile-features .tx-auth-feature svg {
  color: var(--auth-lime);
  flex-shrink: 0;
}

.tx-auth-editorial.tx-auth-profile .tx-auth-content {
  padding: 28px 36px;
}

.tx-auth-profile .tx-auth-card h2 {
  font-size: clamp(34px, 3.2vw, 44px);
}

.tx-auth-profile .tx-auth-subtitle {
  margin-bottom: 18px;
}

.tx-auth-editorial.tx-auth-profile .tx-auth-identity {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
  padding: 12px 14px;
  margin-bottom: 20px;
  border-color: var(--auth-input-border);
  background: var(--auth-input);
  color: var(--auth-ink);
}

.tx-auth-profile .tx-profile-identity-icon {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  flex-shrink: 0;
  border-radius: 50%;
  color: var(--tx-action);
  background: var(--tx-surface);
}

.tx-auth-profile .tx-profile-identity-text {
  min-width: 0;
  overflow-wrap: anywhere;
}

.tx-auth-profile .tx-auth-identity strong {
  color: var(--auth-ink);
  font-size: 14px;
  margin-bottom: 3px;
}

.tx-auth-profile .tx-auth-identity span {
  display: block;
  color: var(--auth-muted);
  font-size: 12px;
}

.tx-auth-profile .tx-auth-name-row {
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.tx-auth-profile .tx-auth-form .el-form-item {
  min-width: 0;
}

.tx-auth-profile .el-textarea {
  --el-input-bg-color: var(--auth-input);
  --el-input-text-color: var(--auth-ink);
  --el-input-placeholder-color: var(--auth-muted);
  --el-input-border-color: var(--auth-input-border);
  --el-input-hover-border-color: var(--tx-border-hover);
  --el-input-focus-border-color: var(--auth-ink);
}

.tx-auth-profile .el-textarea__inner {
  min-height: 92px;
  padding: 10px 12px 24px;
  border-radius: 10px;
  font-size: 13px;
  line-height: 1.5;
  resize: vertical;
}

.tx-auth-profile .el-textarea .el-input__count {
  background: var(--auth-input);
  color: var(--auth-muted);
}

.tx-auth-profile .tx-auth-footer {
  margin-top: 12px;
}

/* Preserve the user's selected dark theme, using the existing night palette. */
html.dark body:has(.tx-auth-profile),
html.dark #app:has(.tx-auth-profile) {
  background: var(--tx-auth-background);
}

html.dark .tx-auth-editorial.tx-auth-profile {
  --auth-ink: var(--tx-text-primary);
  --auth-background: var(--tx-auth-background);
  --auth-panel: var(--tx-auth-surface);
  --auth-input: var(--tx-input-background);
  --auth-border: var(--tx-border);
  --auth-input-border: var(--tx-border);
  --auth-muted: var(--tx-text-muted);
}

html.dark .tx-auth-profile .tx-auth-topbar {
  border-color: var(--tx-border);
}

html.dark .tx-auth-profile .tetra-brand-title {
  color: var(--auth-ink);
}

html.dark .tx-auth-profile .tetra-brand-x {
  color: var(--tx-editorial);
}

html.dark .tx-auth-profile .tx-auth-card .tx-auth-eyebrow {
  color: var(--tx-action);
}

html.dark .tx-auth-profile .el-input__inner::placeholder {
  color: var(--auth-muted);
}

html.dark .tx-auth-editorial.tx-auth-profile .tx-auth-form .el-input__wrapper.is-focus {
  background: var(--auth-input);
  box-shadow: 0 0 0 1px var(--tx-action) inset, 0 0 0 3px var(--tx-focus-ring);
}

html.dark .tx-auth-editorial.tx-auth-profile .el-form-item.is-error .el-input__wrapper.is-focus {
  box-shadow: 0 0 0 1px var(--el-color-danger) inset;
}

html.dark .tx-auth-editorial.tx-auth-profile .el-input.is-disabled .el-input__wrapper {
  background: var(--tx-surface);
}

html.dark .tx-auth-editorial.tx-auth-profile .tx-auth-submit.el-button {
  --el-button-text-color: var(--tx-on-action);
  --el-button-bg-color: var(--tx-action);
  --el-button-border-color: var(--tx-action);
  --el-button-hover-text-color: var(--tx-on-action);
  --el-button-hover-bg-color: var(--tx-action-hover);
  --el-button-hover-border-color: var(--tx-action-hover);
  --el-button-active-text-color: var(--tx-on-action);
  --el-button-active-bg-color: var(--tx-action-active);
  --el-button-active-border-color: var(--tx-action-active);
  --el-button-disabled-bg-color: var(--tx-action-disabled);
  --el-button-disabled-border-color: var(--tx-action-disabled);
}

@media (min-width: 901px) and (max-height: 800px) {
  .tx-auth-editorial.tx-auth-profile {
    --auth-panel-height: 510px;
    --auth-form-spacing: 15px;
  }
  .tx-auth-editorial.tx-auth-profile .tx-auth-content {
    padding: 22px 28px;
  }
}

@media (max-width: 900px) {
  .tx-auth-editorial.tx-auth-profile {
    --auth-panel-height: 240px;
  }
  .tx-auth-profile .tx-auth-content {
    grid-row: 2;
  }
  .tx-auth-profile .tx-auth-showcase {
    grid-row: 3;
  }
  .tx-auth-editorial.tx-auth-profile .tx-auth-content {
    padding: 28px;
  }
}

@media (max-width: 480px) {
  .tx-auth-profile .tx-auth-topbar {
    flex-wrap: wrap;
    gap: 10px;
  }
  .tx-auth-editorial.tx-auth-profile .tx-auth-content {
    padding: 24px 20px;
  }
  .tx-auth-profile .tx-auth-name-row {
    grid-template-columns: minmax(0, 1fr);
    gap: 0;
  }
  .tx-auth-profile .el-textarea__inner {
    font-size: 16px;
  }
  .tx-auth-editorial.tx-auth-profile .tx-profile-features .tx-auth-feature {
    flex-direction: row;
    align-items: center;
    gap: 10px;
    padding: 9px 10px;
  }
}
</style>
