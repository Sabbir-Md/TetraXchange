<template>
  <div class="tx-auth-page">

    <aside class="tx-auth-showcase">

      <div class="tx-auth-brand">
        <Leaf :size="30" />
        TetraXchange
      </div>

      <div>

        <span class="tx-auth-eyebrow">
          {{ $t('batchProfile.s0') }}
        </span>

        <h1>{{ $t('batchProfile.s1') }}</h1>

        <p>
          {{ $t('batchProfile.s2') }}
        </p>

        <div class="tx-auth-benefits">

          <div class="tx-auth-benefit">
            <UserRound :size="22" />
            {{ $t('batchProfile.s3') }}
          </div>

          <div class="tx-auth-benefit">
            <Users :size="22" />
            {{ $t('batchProfile.s4') }}
          </div>

          <div class="tx-auth-benefit">
            <ShoppingBag :size="22" />
            {{ $t('batchProfile.s5') }}
          </div>

        </div>

      </div>

      <small>{{ $t('batchProfile.s6') }}</small>

    </aside>

    <main class="tx-auth-content">

      <section class="tx-auth-card">

        <div class="tx-auth-brand tx-auth-mobile-brand">
          <Leaf :size="26" />
          TetraXchange
        </div>

        <span class="tx-auth-eyebrow">
          {{ $t('batchProfile.s7') }}
        </span>

        <h2>{{ $t('batchProfile.s8') }}</h2>

        <p class="tx-auth-subtitle">
          {{ $t('batchProfile.s9') }}
        </p>

        <div class="tx-auth-identity">

          <strong>
            {{ authStore.identity?.username }}
          </strong>

          <span>
            {{ authStore.identity?.email }}
          </span>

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
              :rows="4"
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
  Leaf,
  UserRound,
  Users,
  ShoppingBag
} from 'lucide-vue-next'

import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '../stores/accountStore'

import '@/styles/auth.css'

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