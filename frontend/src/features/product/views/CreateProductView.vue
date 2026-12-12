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
      <span>{{ $t('batchProduct.s23') }}</span>
      <h1>{{ $t('batchProduct.s24') }}</h1>
      <p>{{ $t('batchProduct.s25') }}</p>
    </header>

    <ProductForm
      ref="productForm"
      :saving="saving"
      :error="error"
      submit-label="Publish Listing"
      @submit="createProduct"
      @cancel="goBack"
      @dirty-change="dirty = $event"
      @uploading-change="uploading = $event"
    />

  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter, onBeforeRouteLeave } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from 'lucide-vue-next'

import ProductForm from '../components/ProductForm.vue'
import { productApi } from '../api/productApi'
import { useAuthStore } from '@/features/auth/stores/authStore'

const router = useRouter()
const authStore = useAuthStore()

const productForm = ref(null)
const saving = ref(false)
const uploading = ref(false)
const dirty = ref(false)
const error = ref(null)

let active = true

async function createProduct(request) {

  if (saving.value || uploading.value) return

  const sessionVersion = authStore.sessionVersion

  saving.value = true
  error.value = null

  let created = false

  try {

    const result = await productApi.createProduct(request)

    if (
      !active ||
      sessionVersion !== authStore.sessionVersion ||
      !authStore.isAuthenticated
    ) {
      return
    }

    if (!result?.id) {
      throw new Error('Invalid product creation response')
    }

    productForm.value?.markSaved()
    dirty.value = false
    created = true

    ElMessage.success('Product published successfully')

  } catch (err) {

    if (
      active &&
      sessionVersion === authStore.sessionVersion
    ) {
      error.value = err.message || 'Unable to publish product'
    }

  } finally {

    saving.value = false

  }

  if (created && active) {
    await router.replace({ name: 'my-listings' })
  }

}

function goBack() {
  router.push({ name: 'my-listings' })
}

onBeforeRouteLeave(async () => {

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

})

function handleBeforeUnload(event) {

  if (dirty.value || saving.value || uploading.value) {
    event.preventDefault()
    event.returnValue = ''
  }

}

onMounted(() => {
  window.addEventListener('beforeunload', handleBeforeUnload)
})

onBeforeUnmount(() => {
  active = false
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
</style>