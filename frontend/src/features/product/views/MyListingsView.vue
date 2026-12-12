<template>
  <div class="listings-page">

    <!-- Page heading -->
    <header class="page-heading">

      <div>
        <span class="eyebrow">{{ $t('batchProduct.s30') }}</span>

        <h1>{{ $t('batchProduct.s31') }}</h1>

        <p>
          {{ $t('batchProduct.s32') }}
        </p>
      </div>

      <router-link
        :to="{ name: 'create-product' }"
        class="primary-link"
      >
        <Plus :size="19" />
        {{ $t('batchProduct.s33') }}
      </router-link>

    </header>

    <!-- Listing statistics -->
    <section class="statistics-grid">

      <div class="stat-card">

        <div class="stat-icon">
          <Package :size="24" />
        </div>

        <div>
          <strong>{{ loading || error ? '—' : total }}</strong>
          <span>{{ $t('batchProduct.s34') }}</span>
        </div>

      </div>

      <div class="stat-card">

        <div class="stat-icon success">
          <CheckCircle :size="24" />
        </div>

        <div>
          <strong>{{ loading || error ? '—' : inStock }}</strong>
          <span>{{ $t('batchProduct.s35') }}</span>
        </div>

      </div>

      <div class="stat-card">

        <div class="stat-icon danger">
          <PackageX :size="24" />
        </div>

        <div>
          <strong>{{ loading || error ? '—' : outOfStock }}</strong>
          <span>{{ $t('batchProduct.s36') }}</span>
        </div>

      </div>

    </section>

    <!-- Listings -->
    <section class="listings-panel">

      <div class="panel-heading">

        <div>
          <h2>{{ $t('batchProduct.s37') }}</h2>
          <p>{{ $t('batchProduct.s38') }}</p>
        </div>

        <el-button
          :loading="loading"
          :disabled="deletingId !== null"
          @click="loadListings"
        >
          <RefreshCw :size="16" />
          {{ $t('batchProduct.s39') }}
        </el-button>

      </div>

      <!-- Loading -->
      <el-skeleton
        v-if="loading"
        :rows="6"
        animated
      />

      <!-- Error -->
      <div v-else-if="error" class="empty-state">

        <AlertCircle :size="42" />

        <h3>{{ $t('batchProduct.s40') }}</h3>

        <p>{{ error }}</p>

        <el-button type="primary" @click="loadListings">
          {{ $t('batchProduct.s4') }}
        </el-button>

      </div>

      <!-- Empty -->
      <div
        v-else-if="products.length === 0"
        class="empty-state"
      >

        <PackageOpen :size="54" :stroke-width="1.3" />

        <h3>{{ $t('batchProduct.s41') }}</h3>

        <p>
          {{ $t('batchProduct.s42') }}
        </p>

        <router-link
          :to="{ name: 'create-product' }"
          class="primary-link"
        >
          <Plus :size="18" />
          {{ $t('batchProduct.s43') }}
        </router-link>

      </div>

      <!-- Product table -->
      <div v-else class="table-wrapper">

        <el-table
          :data="products"
          row-key="id"
          style="width: 100%"
        >

          <el-table-column
            :label="$t('batchProduct.s46')"
            min-width="260"
          >

            <template #default="{ row }">

              <router-link
                :to="{
                  name: 'product-details',
                  params: { id: row.id }
                }"
                class="table-product"
              >

                <div class="product-thumbnail">

                  <img
                    v-if="
                      mediaApi.getImageUrl(row.imageId) &&
                      !failedImages[row.id]
                    "
                    :src="mediaApi.getImageUrl(row.imageId)"
                    :alt="row.name"
                    loading="lazy"
                    @error="failedImages[row.id] = true"
                  />

                  <ImageOff
                    v-else
                    :size="24"
                    :stroke-width="1.4"
                  />

                </div>

                <div class="product-summary">
                  <strong>{{ row.name }}</strong>
                  <span>{{ row.category }}</span>
                </div>

              </router-link>

            </template>

          </el-table-column>

          <el-table-column
            :label="$t('batchProduct.s47')"
            min-width="130"
          >

            <template #default="{ row }">
              <span class="price">
                {{ formatPrice(row.price) }}
              </span>
            </template>

          </el-table-column>

          <el-table-column
            prop="stock"
            :label="$t('batchProduct.s48')"
            width="90"
          />

          <el-table-column
            :label="$t('batchProduct.s49')"
            width="135"
          >

            <template #default="{ row }">

              <el-tag
                :type="row.stock > 0 ? 'success' : 'danger'"
                effect="light"
              >
                {{ row.stock > 0 ? 'In stock' : 'Out of stock' }}
              </el-tag>

            </template>

          </el-table-column>

          <el-table-column
            :label="$t('batchProduct.s50')"
            width="190"
          >

            <template #default="{ row }">

              <div class="table-actions">

                <el-button
                  size="small"
                  :disabled="deletingId !== null"
                  @click="editProduct(row.id)"
                >
                  <Pencil :size="14" />
                  {{ $t('batchProduct.s44') }}
                </el-button>

                <el-button
                  type="danger"
                  plain
                  size="small"
                  :loading="deletingId === row.id"
                  :disabled="deletingId !== null"
                  @click="deleteProduct(row)"
                >
                  <Trash2 :size="14" />
                  {{ $t('batchProduct.s45') }}
                </el-button>

              </div>

            </template>

          </el-table-column>

        </el-table>

      </div>

      <!-- Pagination -->
      <div
        v-if="!loading && !error && total > size"
        class="pagination"
      >

        <el-pagination
          background
          layout="prev, pager, next"
          :current-page="page"
          :page-size="size"
          :total="total"
          :pager-count="5"
          :disabled="deletingId !== null"
          @current-change="changePage"
        />

      </div>

    </section>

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

import { useRouter } from 'vue-router'

import {
  ElMessage,
  ElMessageBox
} from 'element-plus'

import {
  Plus,
  Package,
  CheckCircle,
  PackageX,
  PackageOpen,
  RefreshCw,
  AlertCircle,
  ImageOff,
  Pencil,
  Trash2
} from 'lucide-vue-next'

import { productApi } from '../api/productApi'
import { mediaApi } from '@/features/media/api/mediaApi'

import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'

const router = useRouter()

const authStore = useAuthStore()
const accountStore = useAccountStore()

const products = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(20)

const loading = ref(true)
const error = ref(null)
const deletingId = ref(null)

const failedImages = reactive({})

let requestVersion = 0
let active = true

const inStock = computed(() =>
  products.value.filter(product => product.stock > 0).length
)

const outOfStock = computed(() =>
  products.value.filter(product => product.stock <= 0).length
)

function formatPrice(price) {

  return new Intl.NumberFormat('en-CN', {
    style: 'currency',
    currency: 'CNY'
  }).format(Number(price))

}

async function loadListings() {

  const version = ++requestVersion
  const sessionVersion = authStore.sessionVersion

  const isCurrent = () =>
    active &&
    version === requestVersion &&
    sessionVersion === authStore.sessionVersion &&
    authStore.isAuthenticated

  loading.value = true
  error.value = null

  try {

    const result = await productApi.getMyListings({
      page: page.value,
      size: size.value
    })

    if (!isCurrent()) return

    if (!Array.isArray(result?.items)) {
      throw new Error('Invalid listings response')
    }

    const containsOtherSeller = result.items.some(
      product =>
        String(product.sellerId) !==
        String(accountStore.userId)
    )

    if (containsOtherSeller) {
      throw new Error('Unexpected listing ownership')
    }

    const lastPage = Math.max(
      1,
      Math.ceil(result.total / size.value)
    )

    if (page.value > lastPage) {

      page.value = lastPage

      return await loadListings()

    }

    products.value = result.items
    total.value = result.total
    page.value = result.page
    size.value = result.size

    Object.keys(failedImages).forEach(key => {
      delete failedImages[key]
    })

  } catch (err) {

    if (!isCurrent()) return

    products.value = []
    total.value = 0

    error.value =
      err.message || 'Unable to load your listings'

  } finally {

    if (version === requestVersion) {
      loading.value = false
    }

  }

}

function changePage(value) {

  if (deletingId.value !== null) return

  page.value = value

  loadListings()

}

function editProduct(id) {

  router.push({
    name: 'edit-product',
    params: { id }
  })

}

async function deleteProduct(product) {

  if (deletingId.value !== null) return

  const sessionVersion = authStore.sessionVersion

  deletingId.value = product.id

  try {

    await ElMessageBox.confirm(
      `Are you sure you want to delete "${product.name}"? This action cannot be undone.`,
      'Delete Listing',
      {
        type: 'warning',
        confirmButtonText: 'Delete',
        cancelButtonText: 'Cancel',
        confirmButtonClass: 'el-button--danger',
        distinguishCancelAndClose: true
      }
    )

    if (
      !active ||
      sessionVersion !== authStore.sessionVersion ||
      !authStore.isAuthenticated
    ) return

    await productApi.deleteProduct(product.id)

    if (
      !active ||
      sessionVersion !== authStore.sessionVersion ||
      !authStore.isAuthenticated
    ) return

    ElMessage.success('Listing deleted successfully')

    await loadListings()

  } catch (err) {

    if (err === 'cancel' || err === 'close') return

    if (
      active &&
      sessionVersion === authStore.sessionVersion
    ) {
      ElMessage.error(
        err.message || 'Unable to delete listing'
      )
    }

  } finally {

    deletingId.value = null

  }

}

onMounted(loadListings)

onBeforeUnmount(() => {

  active = false
  requestVersion++

  products.value = []

})
</script>

<style scoped>
.listings-page {
  max-width: var(--tx-container-width, 1440px);
  min-height: 70vh;
  margin: 0 auto;
  padding: 40px 32px 64px;
}

.page-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 24px;
  margin-bottom: 32px;
}

.eyebrow {
  color: var(--tx-accent);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 1.5px;
  text-transform: uppercase;
}

.page-heading h1 {
  margin: 12px 0;
  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: clamp(32px, 4vw, 44px);
}

.page-heading p {
  margin: 0;
  color: var(--tx-text-muted);
  font-size: 14px;
}

.primary-link {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 14px 20px;
  border-radius: var(--tx-radius-md);
  background: var(--tx-action);
  color: var(--tx-on-action);
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
}

.primary-link:hover {
  background: var(--tx-action-hover);
}

.statistics-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 24px;
  margin-bottom: 32px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 24px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  background: var(--tx-surface-white);
}

.stat-icon {
  display: grid;
  place-items: center;
  flex-shrink: 0;
  width: 54px;
  height: 54px;
  border-radius: var(--tx-radius-md);
  background: var(--tx-surface);
  color: var(--tx-accent);
}

.stat-icon.success {
  color: var(--tx-success);
}

.stat-icon.danger {
  color: var(--tx-danger);
}

.stat-card strong {
  display: block;
  color: var(--tx-text-primary);
  font-size: 28px;
}

.stat-card span {
  display: block;
  margin-top: 6px;
  color: var(--tx-text-muted);
  font-size: 12px;
}

.listings-panel {
  padding: 28px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  background: var(--tx-surface-white);
}

.panel-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 28px;
}

.panel-heading h2 {
  margin: 0 0 8px;
  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: 25px;
}

.panel-heading p {
  margin: 0;
  color: var(--tx-text-muted);
  font-size: 13px;
}

.table-wrapper {
  overflow-x: auto;
}

.table-product {
  display: flex;
  align-items: center;
  gap: 14px;
  color: var(--tx-text-primary);
  text-decoration: none;
}

.product-thumbnail {
  display: grid;
  place-items: center;
  flex-shrink: 0;
  width: 64px;
  height: 64px;
  overflow: hidden;
  border-radius: var(--tx-radius-md);
  background: var(--tx-surface);
  color: var(--tx-text-muted);
}

.product-thumbnail img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-summary {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
  overflow-wrap: anywhere;
}

.product-summary span {
  color: var(--tx-text-muted);
  font-size: 12px;
}

.price {
  color: var(--tx-action);
  font-weight: 600;
}

.table-actions {
  display: flex;
  gap: 8px;
}

.table-actions :deep(.el-button) {
  margin: 0;
}

.table-actions :deep(.el-button span),
.panel-heading :deep(.el-button span) {
  display: flex;
  align-items: center;
  gap: 6px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 18px;
  min-height: 320px;
  padding: 32px 16px;
  color: var(--tx-accent);
  text-align: center;
}

.empty-state h3 {
  margin: 0;
  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: 24px;
}

.empty-state p {
  max-width: 400px;
  margin: 0;
  color: var(--tx-text-muted);
  font-size: 14px;
  line-height: 1.7;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

@media (max-width: 850px) {
  .statistics-grid {
    grid-template-columns: 1fr;
    gap: 14px;
  }
}

@media (max-width: 600px) {
  .listings-page {
    padding: 24px 16px 40px;
  }

  .listings-panel {
    padding: 16px;
  }

  .page-heading .primary-link {
    width: 100%;
  }
}
</style>