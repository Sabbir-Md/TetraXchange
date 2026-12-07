<template>
  <div class="tx-auth-page">

    <aside class="tx-auth-showcase">

      <div class="tx-auth-brand">
        <Leaf :size="30" />
        TetraXchange
      </div>

      <div>

        <span class="tx-auth-eyebrow">
          Join the community
        </span>

        <h1>Give great things a second life.</h1>

        <p>
          Discover unique products, find new owners
          for your belongings and exchange more
          sustainably.
        </p>

        <div class="tx-auth-benefits">

          <div class="tx-auth-benefit">
            <ShoppingBag :size="22" />
            Discover your next great find
          </div>

          <div class="tx-auth-benefit">
            <RefreshCw :size="22" />
            Exchange what you no longer need
          </div>

          <div class="tx-auth-benefit">
            <Sparkles :size="22" />
            AI-powered marketplace tools
          </div>

        </div>

      </div>

      <small>A marketplace with purpose.</small>

    </aside>

    <main class="tx-auth-content">

      <section class="tx-auth-card">

        <div class="tx-auth-brand tx-auth-mobile-brand">
          <Leaf :size="26" />
          TetraXchange
        </div>

        <span class="tx-auth-eyebrow">
          Get started
        </span>

        <h2>Create your account.</h2>

        <p class="tx-auth-subtitle">
          Start your TetraXchange journey today.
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
          @submit.prevent="handleRegister"
        >

          <el-form-item
            label="Username"
            prop="username"
          >
            <el-input
              v-model="form.username"
              placeholder="Choose a username"
              autocomplete="username"
              maxlength="50"
            />
          </el-form-item>

          <el-form-item
            label="Email address"
            prop="email"
          >
            <el-input
              v-model="form.email"
              placeholder="Enter your email"
              autocomplete="email"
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
              placeholder="At least 8 characters"
              autocomplete="new-password"
              show-password
            />
          </el-form-item>

          <el-form-item
            label="Confirm password"
            prop="confirmPassword"
          >
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="Repeat your password"
              autocomplete="new-password"
              show-password
            />
          </el-form-item>

          <el-form-item
            label="Account type"
            prop="role"
          >

            <el-radio-group
              v-model="form.role"
              class="tx-auth-role-options"
            >

              <el-radio
                label="BUYER"
                value="BUYER"
                border
              >
                Buyer
              </el-radio>

              <el-radio
                label="SELLER"
                value="SELLER"
                border
              >
                Seller
              </el-radio>

            </el-radio-group>

          </el-form-item>

          <el-button
            type="primary"
            native-type="submit"
            :loading="submitting"
            class="tx-auth-submit"
          >
            Create account
          </el-button>

        </el-form>

        <p class="tx-auth-footer">

          Already have an account?

          <router-link
            :to="{ name: 'login' }"
            class="tx-auth-link"
          >
            Sign in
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
  ShoppingBag,
  RefreshCw,
  Sparkles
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

  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  role: 'BUYER'

})

const errorMessage = computed(() =>
  localError.value || authStore.error
)

const rules = {

  username: [
    {
      required: true,
      message: 'Enter a username',
      trigger: 'blur'
    },
    {
      pattern: /^[a-zA-Z0-9_]{3,50}$/,
      message: 'Use 3–50 letters, numbers or underscores',
      trigger: 'blur'
    }
  ],

  email: [
    {
      required: true,
      message: 'Enter your email address',
      trigger: 'blur'
    },
    {
      pattern: /^[^\s@]+@[^\s@]+\.[^\s@]+$/,
      message: 'Enter a valid email address',
      trigger: 'blur'
    }
  ],

  password: [
    {
      required: true,
      message: 'Enter a password',
      trigger: 'blur'
    },
    {
      validator: (rule, value, callback) => {

        if (!value.trim() || value.length < 8) {

          callback(new Error(
            'Password must contain at least 8 characters'
          ))

          return

        }

        if (new TextEncoder().encode(value).length > 72) {

          callback(new Error(
            'Password exceeds 72 bytes'
          ))

          return

        }

        callback()

      },
      trigger: 'blur'
    }
  ],

  confirmPassword: [
    {
      required: true,
      message: 'Confirm your password',
      trigger: 'blur'
    },
    {
      validator: (rule, value, callback) => {

        if (value !== form.password) {

          callback(new Error(
            'Passwords do not match'
          ))

          return

        }

        callback()

      },
      trigger: 'blur'
    }
  ],

  role: [
    {
      required: true,
      message: 'Select an account type',
      trigger: 'change'
    }
  ]

}

async function handleRegister() {

  if (submitting.value) return

  submitting.value = true
  localError.value = ''
  authStore.clearError()

  try {

    const valid = await formRef.value
      .validate()
      .catch(() => false)

    if (!valid) return

    const registered = await authStore.register({

      username: form.username.trim(),
      email: form.email.trim().toLowerCase(),
      password: form.password,
      role: form.role

    })

    if (!registered) return

    accountStore.clearProfile()

    const authenticated = await authStore.login({

      usernameOrEmail: form.username.trim(),
      password: form.password

    })

    form.password = ''
    form.confirmPassword = ''

    if (!authenticated) {

      ElMessage.warning(
        'Account created. Please sign in.'
      )

      await router.replace({
        name: 'login'
      })

      return

    }

    ElMessage.success('Account created successfully')

    await router.replace({
      name: 'create-profile'
    })

  } catch (error) {

    localError.value =
      error.message || 'Unable to create account'

  } finally {

    submitting.value = false

  }

}
</script>