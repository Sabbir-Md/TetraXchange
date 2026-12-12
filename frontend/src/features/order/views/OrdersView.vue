
<template>
  <main class="orders-page">

    <header class="page-heading">
      <div>
        <span class="eyebrow">{{ $t('batchOrder.s32') }}</span>
        <h1>{{ $t('batchOrder.s33') }}</h1>
        <p>{{ $t('batchOrder.s34') }}</p>
        <div class="order-sync-indicator">
  <span
    class="sync-dot"
    :class="{ syncing: autoRefreshing }"
  ></span>

  {{
    autoRefreshing
      ? 'Checking for updates...'
      : 'Automatic updates enabled'
  }}
</div>
      </div>

      <el-button
        :loading="orderStore.loading"
        :disabled="busy"
        @click="loadOrders"
      >
        <RefreshCw :size="16" />
        &nbsp; {{ $t('batchOrder.s76') }}
      </el-button>
    </header>

    <div class="statistics">

      <div class="stat-card">
        <ShoppingBag :size="24" />
        <span>{{ $t('batchOrder.s35') }}</span>
        <strong>{{ orderStore.totalOrders }}</strong>
      </div>

      <div class="stat-card">
        <Truck :size="24" />
        <span>{{ $t('batchOrder.s36') }}</span>
        <strong>{{ orderStore.activeOrders }}</strong>
      </div>

      <div class="stat-card">
        <CircleCheck :size="24" />
        <span>{{ $t('batchOrder.s37') }}</span>
        <strong>{{ orderStore.completedOrders }}</strong>
      </div>

    </div>

    <div class="toolbar">

      <div class="tabs">
        <button
          :class="{ active: mode === 'purchases' }"
          :disabled="busy"
          @click="changeMode('purchases')"
        >
          <ShoppingBag :size="17" />
          {{ $t('batchOrder.s38') }}
        </button>

        <button
          v-if="authStore.isSeller"
          :class="{ active: mode === 'sales' }"
          :disabled="busy"
          @click="changeMode('sales')"
        >
          <Store :size="17" />
          {{ $t('batchOrder.s39') }}
        </button>
      </div>

      <div class="filters">

        <el-input
          v-model="keyword"
          :placeholder="$t('batchOrder.s46')"
          clearable
        />

        <el-select
          v-model="statusFilter"
          :placeholder="$t('batchOrder.s47')"
          style="width: 160px"
        >
          <el-option :label="$t('batchOrder.s47')" value="" />

          <el-option
            v-for="status in statuses"
            :key="status"
            :label="status"
            :value="status"
          />
        </el-select>

      </div>

    </div>

    <el-alert
      v-if="orderStore.error"
      :title="orderStore.error"
      type="error"
      :closable="false"
      show-icon
    />

          <el-alert
          v-if="reviewLoadError && mode === 'purchases'"
          type="warning"
          :closable="false"
          show-icon
        >
          <template #title>
            {{ $t('batchOrder.s40') }}
          </template>

          <p>{{ reviewLoadError }}</p>

          <el-button
            size="small"
            :loading="reviewStore.loading"
            @click="loadOrderReviews"
          >
            {{ $t('batchOrder.s41') }}
          </el-button>
        </el-alert>

    <div v-if="orderStore.loading" class="loading-list">
      <el-skeleton
        v-for="n in 3"
        :key="n"
        :rows="4"
        animated
      />
    </div>

    <div
      v-else-if="filteredOrders.length === 0"
      class="empty-state"
    >
      <PackageOpen :size="52" />

      <h2>{{ $t('batchOrder.s42') }}</h2>

      <p>
        {{
          keyword || statusFilter
            ? 'Try changing your search or filters.'
            : 'Your marketplace orders will appear here.'
        }}
      </p>

      <el-button
        v-if="keyword || statusFilter"
        @click="clearFilters"
      >
        {{ $t('batchOrder.s43') }}
      </el-button>

      <el-button
        v-else
        type="primary"
        @click="router.push({ name: 'product-catalog' })"
      >
        {{ $t('batchOrder.s44') }}
      </el-button>
    </div>

    <div v-else class="order-list">

      <OrderCard
        v-for="order in filteredOrders"
        :key="order.id"
        :order="order"
        :product="products[order.productId] || null"
        :mode="mode"
        :disabled="busy"
        :updating="orderStore.updatingId === order.id"
        :review="reviewStore.reviewForOrder(order.id)"
        :reviews-ready="
          reviewStore.loaded &&
          !reviewStore.loading &&
          !reviewLoadError
        "
        @update-status="updateStatus"
        @view-product="viewProduct"
        @write-review="openReviewDialog"
      />

    </div>

    <p class="footer-note">
      {{ $t('batchOrder.s45') }}
    </p>

    <!-- Verified purchase review dialog -->

    <ReviewDialog
      v-model="reviewDialogVisible"
      :order="selectedReviewOrder"
      :review="selectedReview"
      :product="
        products[selectedReviewOrder?.productId] || null
      "
      @saved="handleReviewSaved"
    />

  </main>
</template>

<script setup>
import {
  ref,
  reactive,
  computed,
  watch,
  onMounted,
  onUnmounted
} from 'vue'

import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

import {
  ShoppingBag,
  Truck,
  CircleCheck,
  Store,
  RefreshCw,
  PackageOpen
} from 'lucide-vue-next'

import OrderCard from '../components/OrderCard.vue'
import { useOrderStore } from '../stores/orderStore'
import { useAuthStore } from '@/features/auth/stores/authStore'
import { productApi } from '@/features/product/api/productApi'
import { useReviewStore } from '@/features/review/stores/reviewStore'
import ReviewDialog from '@/features/review/components/ReviewDialog.vue'
import { useAccountStore } from '@/features/user/stores/accountStore'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const orderStore = useOrderStore()
const reviewStore = useReviewStore()
const accountStore = useAccountStore()

const mode = ref(
  route.query.tab === 'sales' && authStore.isSeller
    ? 'sales'
    : 'purchases'
)

const keyword = ref('')
const statusFilter = ref('')
const products = reactive({})
const confirming = ref(false)
const reviewDialogVisible = ref(false)
const selectedReviewOrder = ref(null)
const selectedReview = ref(null)
const reviewLoadError = ref('')

let loadVersion = 0
let disposed = false
let refreshTimer = null

const autoRefreshing = ref(false)

const ORDER_REFRESH_INTERVAL = 10000

const statuses = [
  'PENDING',
  'PROCESSING',
  'SHIPPED',
  'COMPLETED',
  'CANCELLED'
]

const busy = computed(() =>
  orderStore.loading ||
  orderStore.creating ||
  orderStore.updatingId !== null ||
  confirming.value ||
  reviewStore.busy ||
  reviewDialogVisible.value
)

const filteredOrders = computed(() => {
  const query = keyword.value.trim().toLowerCase()

  return orderStore.orders.filter(order => {

    if (
      statusFilter.value &&
      order.status !== statusFilter.value
    ) return false

    if (!query) return true

    const product = products[order.productId]

    const searchable = [
      order.id,
      order.productId,
      order.status,
      product?.name,
      product?.category
    ].join(' ').toLowerCase()

    return searchable.includes(query)
  })
})

function clearFilters() {
  keyword.value = ''
  statusFilter.value = ''
}

async function loadOrderReviews() {

  if (
    disposed ||
    !authStore.isAuthenticated ||
    mode.value !== 'purchases'
  ) return

  const session = authStore.sessionVersion

  reviewLoadError.value = ''

  try {

    await reviewStore.fetchMyReviews()

  } catch (error) {

    if (
      !disposed &&
      session === authStore.sessionVersion
    ) {
      reviewLoadError.value =
        error.message || 'Unable to load your reviews.'
    }
  }
}

async function loadOrders() {
  if (!authStore.isAuthenticated || disposed) return

  const version = ++loadVersion
  const session = authStore.sessionVersion

  await Promise.all([
  orderStore.fetchOrders(mode.value),
  loadOrderReviews()
])

  if (
    disposed ||
    version !== loadVersion ||
    session !== authStore.sessionVersion
  ) return

  const productIds = [
    ...new Set(
      orderStore.orders.map(order => order.productId)
    )
  ]

  // Load product information in small batches.
  for (let i = 0; i < productIds.length; i += 5) {

    const batch = productIds.slice(i, i + 5)

    await Promise.allSettled(
      batch.map(async id => {

        try {
          const product = await productApi.getProductById(id)

          if (
            !disposed &&
            version === loadVersion &&
            session === authStore.sessionVersion
          ) {
            products[id] = product
          }

        } catch {
          // Orders remain visible even if a product was deleted.
        }
      })
    )

    if (
      disposed ||
      version !== loadVersion ||
      session !== authStore.sessionVersion
    ) return
  }
}



async function refreshOrderStatuses() {

  if (
    disposed ||
    busy.value ||
    autoRefreshing.value ||
    !authStore.isAuthenticated ||
    document.visibilityState !== 'visible'
  ) {
    return
  }

  const session = authStore.sessionVersion
  const currentMode = mode.value

  autoRefreshing.value = true

  try {

    const refreshed = await orderStore.refreshOrders(
      currentMode
    )

    if (
      !refreshed ||
      disposed ||
      session !== authStore.sessionVersion ||
      currentMode !== mode.value
    ) return

    // Only retrieve product information for
    // newly discovered orders.

    const missingIds = [
      ...new Set(
        orderStore.orders
          .map(order => order.productId)
          .filter(id => !products[id])
      )
    ]

    for (let i = 0; i < missingIds.length; i += 5) {

      if (
        disposed ||
        session !== authStore.sessionVersion ||
        currentMode !== mode.value
      ) return

      const batch = missingIds.slice(i, i + 5)

      await Promise.allSettled(
        batch.map(async id => {

          try {

            const product =
              await productApi.getProductById(id)

            if (
              !disposed &&
              session === authStore.sessionVersion &&
              currentMode === mode.value
            ) {
              products[id] = product
            }

          } catch {
            // Deleted products must not prevent
            // order tracking from working.
          }

        })
      )

    }

  } finally {

    autoRefreshing.value = false

  }
}

function startOrderPolling() {

  stopOrderPolling()

  refreshTimer = window.setInterval(
    refreshOrderStatuses,
    ORDER_REFRESH_INTERVAL
  )
}

function stopOrderPolling() {

  if (refreshTimer !== null) {
    window.clearInterval(refreshTimer)
    refreshTimer = null
  }
}

function handleVisibilityChange() {

  if (document.visibilityState === 'visible') {
    refreshOrderStatuses()
  }
}

async function changeMode(value) {
  if (busy.value || mode.value === value) return

  mode.value = value
  clearFilters()

  await loadOrders()
}

async function updateStatus(order, action) {
  if (busy.value) return

  const session = authStore.sessionVersion

  const messages = {
    PROCESSING: 'Accept this order and begin processing?',
    SHIPPED: 'Confirm that this product has been shipped?',
    COMPLETED: 'Confirm that you received the product and paid on delivery?',
    CANCELLED: 'Are you sure you want to cancel this order?'
  }

  confirming.value = true

  try {

    await ElMessageBox.confirm(
      messages[action.status],
      action.label,
      {
        type: 'warning',
        confirmButtonText: 'Confirm',
        cancelButtonText: 'Back'
      }
    )

    if (
      disposed ||
      session !== authStore.sessionVersion
    ) return

    const result = await orderStore.updateStatus(
      order.id,
      action.status
    )

    if (
      disposed ||
      session !== authStore.sessionVersion
    ) return

    if (result) {
      ElMessage.success('Order status updated')
    } else {
      ElMessage.error(
        orderStore.error || 'Unable to update order'
      )
    }

  } catch {
    // Confirmation cancelled.
  } finally {
    confirming.value = false
  }
}

// ========================================
// Verified purchase reviews
// ========================================

async function openReviewDialog(order) {

  if (
    disposed ||
    busy.value ||
    mode.value !== 'purchases' ||
    order.status !== 'COMPLETED' ||
    !reviewStore.loaded ||
    reviewStore.loading
  ) return

  const session = authStore.sessionVersion

  try {

    if (!accountStore.hasProfile) {
      await accountStore.fetchProfile()
    }

    if (
      disposed ||
      session !== authStore.sessionVersion ||
      mode.value !== 'purchases' ||
      busy.value
    ) return

    if (
      !accountStore.userId ||
      String(order.buyerId) !==
        String(accountStore.userId)
    ) {

      ElMessage.warning(
        'Only the buyer can review this purchase.'
      )

      return
    }

    selectedReviewOrder.value = order

    selectedReview.value =
      reviewStore.reviewForOrder(order.id)

    reviewDialogVisible.value = true

  } catch (error) {

    if (
      !disposed &&
      session === authStore.sessionVersion
    ) {
      ElMessage.error(
        error.message || 'Unable to prepare review.'
      )
    }
  }
}

function handleReviewSaved() {

  reviewDialogVisible.value = false

  selectedReviewOrder.value = null
  selectedReview.value = null
}

function resetReviewState() {

  reviewDialogVisible.value = false
  selectedReviewOrder.value = null
  selectedReview.value = null
  reviewLoadError.value = ''
}

function viewProduct(id) {
  router.push({
    name: 'product-details',
    params: { id }
  })
}

watch(() => authStore.sessionVersion, () => {

  loadVersion++

  orderStore.resetSession()
  resetReviewState()

  Object.keys(products).forEach(key => {
    delete products[key]
  })

  clearFilters()

}, { flush: 'sync' })

onMounted(async () => {

  document.addEventListener(
    'visibilitychange',
    handleVisibilityChange
  )

  await loadOrders()

  if (!disposed) {
    startOrderPolling()
  }

})

onUnmounted(() => {

  disposed = true
  loadVersion++

  stopOrderPolling()

  document.removeEventListener(
    'visibilitychange',
    handleVisibilityChange
  )

  resetReviewState()

})
</script>

<style scoped>
.orders-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 24px 60px;
  color: var(--tx-text-primary);
}

.page-heading {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  margin-bottom: 28px;
}

.eyebrow {
  text-transform: uppercase;
  font-size: 11px;
  letter-spacing: 2px;
  font-weight: 600;
  color: var(--tx-accent);
}

.page-heading h1 {
  font-family: var(--tx-font-heading);
  font-size: 42px;
  margin: 8px 0;
}

.page-heading p {
  margin: 0;
  color: var(--tx-text-muted);
}

.statistics {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
  margin-bottom: 28px;
}

.stat-card {
  background: var(--tx-surface);
  border: 1px solid var(--tx-border);
  border-radius: 14px;
  padding: 22px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.stat-card svg {
  color: var(--tx-accent);
}

.stat-card span {
  font-size: 13px;
  color: var(--tx-text-muted);
}

.stat-card strong {
  font-size: 32px;
  font-weight: 600;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 22px;
}

.tabs,
.filters {
  display: flex;
  align-items: center;
  gap: 10px;
}

.tabs button {
  border: 1px solid var(--tx-border);
  border-radius: 9px;
  background: var(--tx-surface-white);
  color: var(--tx-text-primary);
  padding: 12px 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  font: inherit;
  font-size: 13px;
  cursor: pointer;
}

.tabs button.active {
  background: var(--tx-accent);
  border-color: var(--tx-accent);
  color: white;
}

.tabs button:disabled {
  cursor: not-allowed;
  opacity: 0.7;
}

.filters :deep(.el-input) {
  width: 220px;
}

.order-list,
.loading-list {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.loading-list,
.order-list,
.empty-state {
  margin-top: 20px;
}

.empty-state {
  padding: 60px 20px;
  text-align: center;
  border: 1px dashed var(--tx-border);
  border-radius: 16px;
  background: var(--tx-surface-white);
}

.empty-state svg {
  color: var(--tx-accent);
}

.empty-state h2 {
  margin: 20px 0 10px;
}

.empty-state p {
  color: var(--tx-text-muted);
  margin-bottom: 24px;
}

.footer-note {
  margin-top: 24px;
  text-align: center;
  font-size: 12px;
  color: var(--tx-text-muted);
}

@media (max-width: 650px) {
  .orders-page {
    padding: 24px 14px;
  }

  .page-heading h1 {
    font-size: 32px;
  }

  .statistics {
    gap: 8px;
  }

  .stat-card {
    padding: 14px;
  }

  .stat-card strong {
    font-size: 24px;
  }

  .filters {
    width: 100%;
  }

  .filters :deep(.el-input) {
    flex: 1;
    width: auto;
  }
}

.order-sync-indicator {
  display: inline-flex;
  align-items: center;
  gap: 7px;

  margin-top: 12px;

  color: #38664b;
  font-size: 12px;
  font-weight: 500;
}

.sync-dot {
  width: 7px;
  height: 7px;

  border-radius: 50%;
  background: #478565;

  box-shadow: 0 0 0 3px #dfe8d7;
}

.sync-dot.syncing {
  animation: sync-pulse 1s ease-in-out infinite;
}

@keyframes sync-pulse {
  0%, 100% {
    opacity: 1;
  }

  50% {
    opacity: 0.3;
  }
}

@media (prefers-reduced-motion: reduce) {
  .sync-dot.syncing {
    animation: none;
  }
}
</style>