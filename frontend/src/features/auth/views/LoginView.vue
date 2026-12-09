<template>
  <div class="tx-auth-page">

    <aside class="tx-auth-showcase">

      <div class="tx-auth-brand">
        <Leaf :size="30" />
        TetraXchange
      </div>

      <div>

        <span class="tx-auth-eyebrow">
          A better way to exchange
        </span>

        <h1>Good finds. New beginnings.</h1>

        <p>
          Buy, sell and exchange with a community
          that believes in second chances.
        </p>

        <div class="tx-auth-benefits">

          <div class="tx-auth-benefit">
            <ShieldCheck :size="22" />
            Secure authentication
          </div>

          <div class="tx-auth-benefit">
            <RefreshCw :size="22" />
            Sustainable shopping
          </div>

          <div class="tx-auth-benefit">
            <Truck :size="22" />
            Cash on delivery
          </div>

        </div>

      </div>

      <small>
        Better finds. Less waste. More possibilities.
      </small>

    </aside>

    <main class="tx-auth-content">

      <section class="tx-auth-card">

        <div class="tx-auth-brand tx-auth-mobile-brand">
          <Leaf :size="26" />
          TetraXchange
        </div>

        <span class="tx-auth-eyebrow">
          Your marketplace awaits
        </span>

        <h2>Welcome back.</h2>

        <p class="tx-auth-subtitle">
          Sign in to your TetraXchange account.
        </p>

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
          @submit.prevent="handleLogin"
        >

          <el-form-item
            label="Username or email"
            prop="usernameOrEmail"
          >
            <el-input
              v-model="form.usernameOrEmail"
              placeholder="Enter username or email"
              autocomplete="username"
              maxlength="254"
            />
          </el-form-item>

          <el-form-item
            label="Password"
            prop="password"
          >
            <el-input
              v-model="form.password"
              type="password"
              placeholder="Enter your password"
              autocomplete="current-password"
              show-password
            />
          </el-form-item>

          <el-button
            type="primary"
            native-type="submit"
            :loading="submitting"
            class="tx-auth-submit"
          >
            Sign in
          </el-button>

        </el-form>

        <p class="tx-auth-footer">

          New to TetraXchange?

          <router-link
            :to="{ name: 'register' }"
            class="tx-auth-link"
          >
            Create an account
          </router-link>

        </p>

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
  ShieldCheck,
  RefreshCw,
  Truck
} from 'lucide-vue-next'

import { useAuthStore } from '../stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'

import '@/styles/auth.css'

const router = useRouter()

const authStore = useAuthStore()
const accountStore = useAccountStore()

const formRef = ref(null)
const submitting = ref(false)
const localError = ref('')

const form = reactive({
  usernameOrEmail: '',
  password: ''
})

const errorMessage = computed(() =>
  localError.value || authStore.error
)

const rules = {

  usernameOrEmail: [
    {
      required: true,
      whitespace: true,
      message: 'Enter your username or email',
      trigger: 'blur'
    }
  ],

  password: [
    {
      required: true,
      message: 'Enter your password',
      trigger: 'blur'
    },
    {
      validator: (rule, value, callback) => {

        if (new TextEncoder().encode(value).length > 72) {
          callback(new Error('Password exceeds 72 bytes'))
          return
        }

        callback()

      },
      trigger: 'blur'
    }
  ]

}

async function handleLogin() {

  if (submitting.value) return

  submitting.value = true
  localError.value = ''
  authStore.clearError()

  try {

    const valid = await formRef.value
      .validate()
      .catch(() => false)

    if (!valid) return

    accountStore.clearProfile()

    const authenticated = await authStore.login({

      usernameOrEmail: form.usernameOrEmail.trim(),
      password: form.password

    })

    if (!authenticated) return

    form.password = ''

    const profileLoaded =
      await accountStore.fetchProfile()

if (profileLoaded) {

  ElMessage.success('Welcome back!')

  await router.replace({
    name: authStore.isAdmin
      ? 'user-management'
      : 'home'
  })

  return

}

    if (accountStore.profileMissing) {

      await router.replace({
        name: 'create-profile'
      })

      return

    }

    localError.value =
      accountStore.error ||
      'Unable to retrieve your profile'

    authStore.logout()
    accountStore.clearProfile()

  } catch (error) {

    localError.value =
      error.message || 'Unable to sign in'

  } finally {

    submitting.value = false

  }

}
</script>