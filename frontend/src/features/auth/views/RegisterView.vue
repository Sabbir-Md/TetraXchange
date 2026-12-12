
<template>
  <div class="tx-auth-page tx-auth-editorial tx-auth-register">

    <!-- Header -->
 <header class="tx-auth-topbar">
  <BrandLogo />

  <router-link
    :to="{ name: 'login' }"
    class="tx-auth-toplink"
  >
    {{ t('batchAuthMarket.s14') }}
  </router-link>
</header>

    <!-- Animated showcase -->
    <aside class="tx-auth-showcase">

      <!-- Cinematic background -->
      <div
        class="tx-cover-background"
        aria-hidden="true"
      ></div>

      <!-- Animated ambient lighting -->
      <div
        class="tx-cover-glow"
        aria-hidden="true"
      ></div>

      <!-- Sakura rain animation -->
      <div class="tx-sakura" aria-hidden="true">
        <span
          v-for="(petal, index) in petals"
          :key="index"
          class="tx-sakura-petal"
          :style="petal"
        />
      </div>

      <!-- Showcase typography -->
      <div class="tx-auth-story">
        <span class="tx-auth-eyebrow">
          {{ t('batchAuthMarket.s1') }}
        </span>

        <h1>
          {{ t('batchAuthMarket.s17') }}
          <br />
          <em>{{ t('batchAuthMarket.s18') }}</em>
        </h1>

        <p>
          {{ t('batchAuthMarket.s4') }}
        </p>
      </div>

      <!-- Swap Studio -->
      <div class="tx-auth-swap">
        <RefreshCw :size="30" />

        <div>
          <strong>{{ t('batchAuthMarket.s5') }}</strong>
          <small>{{ t('batchAuthMarket.s6') }}</small>
        </div>
      </div>

    </aside>

    <!-- Registration content -->
    <main class="tx-auth-content">
      <section class="tx-auth-card">

        <span class="tx-auth-eyebrow">
          {{ t('batchAuthMarket.s7') }}
        </span>

        <h2>{{ t('batchAuthMarket.s19') }}</h2>

        <p class="tx-auth-subtitle">
          {{ t('batchAuthMarket.s20') }}
        </p>

        <!-- Error notification -->
        <el-alert
          v-if="errorMessage"
          :title="errorMessage"
          type="error"
          :closable="false"
          show-icon
          class="tx-auth-alert"
        />

        <!-- Registration form -->
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          :disabled="submitting"
          label-position="top"
          class="tx-auth-form"
          @submit.prevent="handleRegister"
        >

          <!-- Username -->
          <el-form-item
            :label="t('batchAuthMarket.s21')"
            prop="username"
          >
            <el-input
              v-model="form.username"
              :placeholder="t('batchAuthMarket.s22')"
              autocomplete="username"
              maxlength="50"
            />
          </el-form-item>

          <!-- Email address -->
          <el-form-item
            :label="t('batchAuthMarket.s23')"
            prop="email"
          >
            <el-input
              v-model="form.email"
              :placeholder="t('batchAuthMarket.s24')"
              autocomplete="email"
              maxlength="254"
            />
          </el-form-item>

          <!-- Password -->
          <el-form-item
            :label="t('batchAuthMarket.s12')"
            prop="password"
          >
            <el-input
              v-model="form.password"
              type="password"
              :placeholder="t('batchAuthMarket.s25')"
              autocomplete="new-password"
              show-password
            />
          </el-form-item>

          <!-- Confirm password -->
          <el-form-item
            :label="t('batchAuthMarket.s26')"
            prop="confirmPassword"
          >
            <el-input
              v-model="form.confirmPassword"
              type="password"
              :placeholder="t('batchAuthMarket.s27')"
              autocomplete="new-password"
              show-password
            />
          </el-form-item>

          <!-- Account type -->
          <el-form-item
            :label="t('batchAuthMarket.s28')"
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
                {{ t('batchAuthMarket.s29') }}
              </el-radio>

              <el-radio
                label="SELLER"
                value="SELLER"
                border
              >
                {{ t('batchAuthMarket.s30') }}
              </el-radio>
            </el-radio-group>
          </el-form-item>

          <!-- Submit button -->
          <el-button
            type="primary"
            native-type="submit"
            :loading="submitting"
            class="tx-auth-submit"
          >
            {{ t('batchAuthMarket.s0') }}
          </el-button>

        </el-form>

        <!-- Existing account -->
        <p class="tx-auth-footer">
          {{ t('batchAuthMarket.s31') }}

          <router-link
            :to="{ name: 'login' }"
            class="tx-auth-link"
          >
            {{ t('batchAuthMarket.s32') }}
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
import englishMessages from '@/i18n/locales/en.json'

import {
  Leaf,
  RefreshCw
} from 'lucide-vue-next'

import { useAuthStore } from '../stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'

import '@/styles/auth.css'
import BrandLogo from '@/components/BrandLogo.vue'

function t(key) {
  return key
    .split('.')
    .reduce((value, part) => value?.[part], englishMessages)
    ?.replaceAll("{'@'}", '@') ?? key
}

// ========================================
// ROUTER AND STORES
// ========================================

const router = useRouter()
const authStore = useAuthStore()
const accountStore = useAccountStore()

// ========================================
// SAKURA RAIN CONFIGURATION
// ========================================

const petals = Array.from({ length: 20 }, (_, i) => ({
  '--petal-x': ((i * 37) % 110 - 10) + '%',
  '--petal-size': (8 + (i * 7) % 12) + 'px',
  '--petal-duration': (10 + (i * 3) % 9) + 's',
  '--petal-delay': (-i * 1.37) + 's',
  '--petal-drift': (45 + (i * 19) % 100) + 'px'
}))

// ========================================
// FORM STATE
// ========================================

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

// ========================================
// FORM VALIDATION
// ========================================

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
        if (!value || !value.trim() || value.length < 8) {
          callback(
            new Error(
              'Password must contain at least 8 characters'
            )
          )
          return
        }

        if (new TextEncoder().encode(value).length > 72) {
          callback(
            new Error('Password exceeds 72 bytes')
          )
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
          callback(
            new Error('Passwords do not match')
          )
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

// ========================================
// REGISTRATION HANDLER
// ========================================

async function handleRegister() {
  if (submitting.value || !formRef.value) return

  submitting.value = true
  localError.value = ''
  authStore.clearError()

  try {
    // Validate the registration form

    const valid = await formRef.value
      .validate()
      .catch(() => false)

    if (!valid) return

    // Register the new account

    const registered = await authStore.register({
      username: form.username.trim(),
      email: form.email.trim().toLowerCase(),
      password: form.password,
      role: form.role
    })

    if (!registered) return

    // Clear previously cached profile

    accountStore.clearProfile()

    // Automatically authenticate the new user

    const authenticated = await authStore.login({
      usernameOrEmail: form.username.trim(),
      password: form.password
    })

    // Clear password fields

    form.password = ''
    form.confirmPassword = ''

    // Redirect to login if automatic login fails

    if (!authenticated) {
      ElMessage.warning(
        'Account created. Please sign in.'
      )

      await router.replace({
        name: 'login'
      })

      return
    }

    // Registration successful

    ElMessage.success(
      'Account created successfully'
    )

    // Redirect to profile creation

    await router.replace({
      name: 'create-profile'
    })

  } catch (error) {
    localError.value =
      error?.message || 'Unable to create account'

  } finally {
    submitting.value = false
  }
}
</script>