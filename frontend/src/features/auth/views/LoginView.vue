<template>
  <div class="tx-auth-page tx-auth-editorial">
<header class="tx-auth-topbar">
  <BrandLogo />

  <router-link
    :to="{ name: 'register' }"
    class="tx-auth-toplink"
  >
    {{ t('batchAuthMarket.s0') }}
  </router-link>
</header>

    <aside class="tx-auth-showcase">
      <div class="tx-cover-background" aria-hidden="true"></div>
    <div class="tx-cover-glow" aria-hidden="true"></div>
      <div class="tx-sakura" aria-hidden="true">
        <span v-for="(petal, index) in petals" :key="index" class="tx-sakura-petal" :style="petal" />
      </div>
      <div class="tx-auth-story">
        <span class="tx-auth-eyebrow">{{ t('batchAuthMarket.s1') }}</span>
        <h1>{{ t('batchAuthMarket.s2') }}<br /><em>{{ t('batchAuthMarket.s3') }}</em></h1>
        <p>{{ t('batchAuthMarket.s4') }}</p>
      </div>
      <div class="tx-auth-swap"><RefreshCw :size="30" /><div><strong>{{ t('batchAuthMarket.s5') }}</strong><small>{{ t('batchAuthMarket.s6') }}</small></div></div>
    </aside>

    <main class="tx-auth-content">

      <section class="tx-auth-card">



        <span class="tx-auth-eyebrow">
          {{ t('batchAuthMarket.s7') }}
        </span>

        <h2>{{ t('batchAuthMarket.s8') }}</h2>

        <p class="tx-auth-subtitle">
          {{ t('batchAuthMarket.s9') }}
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
            :label="t('batchAuthMarket.s10')"
            prop="usernameOrEmail"
          >
            <el-input
              v-model="form.usernameOrEmail"
              :placeholder="t('batchAuthMarket.s11')"
              autocomplete="username"
              maxlength="254"
            />
          </el-form-item>

          <el-form-item
            :label="t('batchAuthMarket.s12')"
            prop="password"
          >
            <el-input
              v-model="form.password"
              type="password"
              :placeholder="t('batchAuthMarket.s13')"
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
            {{ t('batchAuthMarket.s14') }}
          </el-button>

        </el-form>

        <p class="tx-auth-footer">

          {{ t('batchAuthMarket.s15') }}

          <router-link
            :to="{ name: 'register' }"
            class="tx-auth-link"
          >
            {{ t('batchAuthMarket.s16') }}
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

const petals = Array.from({ length: 20 }, (_, i) => ({
  '--petal-x': ((i * 37) % 110 - 10) + '%',
  '--petal-size': (8 + (i * 7) % 12) + 'px',
  '--petal-duration': (10 + (i * 3) % 9) + 's',
  '--petal-delay': (-i * 1.37) + 's',
  '--petal-drift': (45 + (i * 19) % 100) + 'px'
}))

function t(key) {
  return key
    .split('.')
    .reduce((value, part) => value?.[part], englishMessages)
    ?.replaceAll("{'@'}", '@') ?? key
}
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

// Administrator authentication
if (authStore.isAdmin) {

  ElMessage.success('Welcome back!')

  await router.replace({
    name: 'admin-dashboard'
  })

  return
}

// Marketplace user authentication
const profileLoaded =
  await accountStore.fetchProfile()

if (profileLoaded) {

  ElMessage.success('Welcome back!')

  await router.replace({
    name: 'home'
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