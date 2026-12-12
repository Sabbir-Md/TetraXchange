<template>
  <div class="seller-page">

    <router-link
      :to="{ name: 'my-listings' }"
      class="back-link"
    >
      <ArrowLeft :size="18" />
      {{ $t('batchProduct.s22') }}
    </router-link>

    <header class="page-heading">
      <span>{{ $t('batchProduct.s26') }}</span>
      <h1>{{ $t('batchProduct.s27') }}</h1>
      <p>{{ $t('batchProduct.s28') }}</p>
    </header>

    <el-skeleton
      v-if="loading"
      :rows="10"
      animated
    />

    <section
      v-else-if="loadError"
      class="error-state"
    >

      <AlertCircle :size="42" />

      <h2>{{ $t('batchProduct.s29') }}</h2>

      <p>{{ loadError }}</p>

      <el-button type="primary" @click="loadProduct">
        {{ $t('batchProduct.s4') }}
      </el-button>

    </section>

    <ProductForm
      v-else-if="product"
      ref="productForm"
      :initial-product="product"
      :saving="saving"
      :error="saveError"
      submit-label="Save Changes"
      @submit="updateProduct"
      @cancel="goBack"
      @dirty-change="dirty = $event"
      @uploading-change="uploading = $event"
    />

  </div>
</template>

<script setup>
import {
  ref,
  watch,
  onMounted,
  onBeforeUnmount
} from 'vue'

import {
  useRoute,
  useRouter,
  onBeforeRouteLeave,
  onBeforeRouteUpdate
} from 'vue-router'

import {
  ElMessage,
  ElMessageBox
} from 'element-plus'

import {
  ArrowLeft,
  AlertCircle
} from 'lucide-vue-next'

import ProductForm from '../components/ProductForm.vue'
import { productApi } from '../api/productApi'

import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'

const route = useRoute()
const router = useRouter()

const authStore = useAuthStore()
const accountStore = useAccountStore()

const productForm = ref(null)
const product = ref(null)

const loading = ref(true)
const saving = ref(false)
const uploading = ref(false)
const dirty = ref(false)

const loadError = ref(null)
const saveError = ref(null)

let requestVersion = 0
let active = true

async function loadProduct() {

  const version = ++requestVersion
  const sessionVersion = authStore.sessionVersion

  loading.value = true
  loadError.value = null
  saveError.value = null
  product.value = null
  dirty.value = false

  const isCurrent = () =>
    active &&
    version === requestVersion &&
    sessionVersion === authStore.sessionVersion &&
    authStore.isAuthenticated

  try {

    const id = String(route.params.id || '')

    if (!/^[1-9]\d*$/.test(id)) {
      throw new Error('Invalid product ID')
    }

    if (!accountStore.hasProfile) {
      throw new Error('Your seller profile is unavailable')
    }

    const result = await productApi.getProductById(id)

    if (!isCurrent()) return

    if (!result?.id) {
      throw new Error('Invalid product response')
    }

    if (
      String(result.sellerId) !==
      String(accountStore.userId)
    ) {
      throw new Error('You do not own this listing')
    }

    product.value = result

  } catch (err) {

    if (isCurrent()) {
      loadError.value =
        err.message || 'Unable to load product'
    }

  } finally {

    if (version === requestVersion) {
      loading.value = false
    }

  }

}

async function updateProduct(request) {

  if (
    saving.value ||
    uploading.value ||
    !product.value
  ) return

  const sessionVersion = authStore.sessionVersion
  const id = product.value.id

  saving.value = true
  saveError.value = null

  let updated = false

  try {

    const result =
      await productApi.updateProduct(id, request)

    if (
      !active ||
      sessionVersion !== authStore.sessionVersion ||
      !authStore.isAuthenticated
    ) return

    if (!result?.id) {
      throw new Error('Invalid product update response')
    }

    productForm.value?.markSaved()

    dirty.value = false
    updated = true

    ElMessage.success('Listing updated successfully')

  } catch (err) {

    if (
      active &&
      sessionVersion === authStore.sessionVersion
    ) {
      saveError.value =
        err.message || 'Unable to update listing'
    }

  } finally {

    saving.value = false

  }

  if (updated && active) {
    await router.replace({ name: 'my-listings' })
  }

}

function goBack() {
  router.push({ name: 'my-listings' })
}

async function confirmNavigation() {

  if (!authStore.isAuthenticated) return true

  if (saving.value || uploading.value) {

    ElMessage.warning('Please wait for the current operation')

    return false

  }

  if (!dirty.value) return true

  try {

    await ElMessageBox.confirm(
      'Your unsaved changes will be lost.',
      'Discard changes?',
      {
        type: 'warning',
        confirmButtonText: 'Discard',
        cancelButtonText: 'Keep Editing'
      }
    )

    return true

  } catch {

    return false

  }

}

onBeforeRouteLeave(confirmNavigation)

onBeforeRouteUpdate((to, from) => {

  if (to.params.id !== from.params.id) {
    return confirmNavigation()
  }

  return true

})

function handleBeforeUnload(event) {

  if (dirty.value || saving.value || uploading.value) {
    event.preventDefault()
    event.returnValue = ''
  }

}

watch(
  () => route.params.id,
  () => {

    if (route.name === 'edit-product') {
      loadProduct()
    }

  },
  { immediate: true }
)

onMounted(() => {
  window.addEventListener('beforeunload', handleBeforeUnload)
})

onBeforeUnmount(() => {

  active = false
  requestVersion++

  window.removeEventListener('beforeunload', handleBeforeUnload)

})
</script>

<style scoped>
.seller-page {
  max-width: 900px;
  min-height: 70vh;
  margin: 0 auto;
  padding: 32px 24px 64px;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  color: var(--tx-action);
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
}

.page-heading {
  margin: 32px 0;
}

.page-heading span {
  color: var(--tx-accent);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 1.5px;
}

.page-heading h1 {
  margin: 12px 0;
  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: clamp(32px, 4vw, 44px);
}

.page-heading p {
  color: var(--tx-text-muted);
  font-size: 15px;
}

.error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 48px 24px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  background: var(--tx-surface-white);
  color: var(--tx-text-muted);
  text-align: center;
}

.error-state h2 {
  margin: 0;
  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
}

.error-state p {
  margin: 0;
}
</style>