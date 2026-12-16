<template>
  <div class="product-details-page">

    <nav class="breadcrumb" :aria-label="$t('batchProduct.s19')">
      <router-link :to="{ name: 'home' }">
        {{ $t('batchProduct.s0') }}
      </router-link>

      <ChevronRight :size="15" />

      <router-link :to="{ name: 'product-catalog' }">
        {{ $t('batchProduct.s1') }}
      </router-link>

      <ChevronRight :size="15" />

      <span>{{ $t('batchProduct.s2') }}</span>
    </nav>

    <!-- Loading state -->
    <div v-if="productStore.detailLoading">
      <el-skeleton :rows="10" animated />
    </div>

    <!-- Error state -->
    <section
      v-else-if="productStore.detailError"
      class="details-state"
    >
      <AlertCircle :size="48" :stroke-width="1.4" />

      <h2>{{ $t('batchProduct.s3') }}</h2>

      <p>{{ productStore.detailError }}</p>

      <el-button type="primary" @click="loadProduct">
        {{ $t('batchProduct.s4') }}
      </el-button>

      <router-link :to="{ name: 'product-catalog' }">
        {{ $t('batchProduct.s5') }}
      </router-link>
    </section>

    <!-- Product information -->
    <section v-else-if="product" class="details-grid">

      <!-- Product image -->
      <div class="product-gallery">
        <div class="main-image">

          <img
            v-if="imageUrl && !imageFailed"
            :src="imageUrl"
            :alt="product.name"
            @error="imageFailed = true"
          />

          <div v-else class="image-placeholder">
            <ImageOff :size="64" :stroke-width="1.2" />
            <span>{{ $t('batchProduct.s6') }}</span>
          </div>

        </div>
      </div>

      <!-- Product details -->
      <div class="product-information">

        <router-link
          :to="{
            name: 'product-catalog',
            query: { category: product.category }
          }"
          class="product-category"
        >
          {{ product.category }}
        </router-link>

        <h1>{{ product.name }}</h1>
        <ReportButton
  target-type="PRODUCT"
  :target-id="product.id"
/>

        <div class="product-price">
          {{ formattedPrice }}
        </div>

        <div
          class="stock-status"
          :class="{ unavailable: product.stock <= 0 }"
        >
          <CheckCircle
            v-if="product.stock > 0"
            :size="19"
          />

          <PackageX v-else :size="19" />

          <span>
            {{
              product.stock > 0
                ? `In stock · ${product.stock} available`
                : 'Out of stock'
            }}
          </span>
        </div>

        <el-divider />

        <!-- Product description -->
        <section class="description-section">

          <h2>{{ $t('batchProduct.s7') }}</h2>

          <p>
            {{
              product.description ||
              'No description has been provided.'
            }}
          </p>

        </section>

        <!-- Delivery information -->
        <div class="delivery-information">

          <Truck :size="28" :stroke-width="1.5" />

          <div>
            <strong>{{ $t('batchProduct.s8') }}</strong>
            <p>{{ $t('batchProduct.s9') }}</p>
          </div>

        </div>

        <!-- Purchase actions -->
        <section class="purchase-section">

          <!-- Product owner -->
          <div
            v-if="isOwnProduct"
            class="owner-notice"
          >
            <Store :size="22" />

            <div>
              <strong>{{ $t('batchProduct.s10') }}</strong>

              <p>
                {{ $t('batchProduct.s11') }}
              </p>
            </div>
          </div>

          <!-- Buyer or seller purchasing another product -->
          <template v-else-if="canShowPurchase">

            <el-button
              type="primary"
              size="large"
              class="buy-now-button"
              :disabled="
                Number(product.stock) <= 0 ||
                orderStore.creating ||
                tradeStore.busy ||
                tradeVisible ||
                tradeLoading
              "
              :loading="checkoutLoading"
              @click="openCheckout"
            >
              <ShoppingBag
                v-if="product.stock > 0"
                :size="20"
              />

              <PackageX v-else :size="20" />

              <span>
                {{
                  product.stock > 0
                    ? 'Buy Now'
                    : 'Out of Stock'
                }}
              </span>

            </el-button>

            <div
              v-if="product.stock > 0"
              class="purchase-note"
            >
              <ShieldCheck :size="17" />

              <span>
                {{ $t('batchProduct.s12') }}
              </span>
            </div>

          </template>

        </section>

        <!-- Product exchange -->
        <section
          v-if="canShowTrade"
          class="trade-section"
        >
          <el-button
            size="large"
            class="propose-trade-button"
            :loading="tradeLoading"
            :disabled="
              checkoutLoading ||
              checkoutVisible ||
              orderStore.creating ||
              tradeStore.busy
            "
            @click="openTradeProposal"
          >
            <ArrowLeftRight :size="20" />

            <span>{{ $t('batchProduct.s13') }}</span>

          </el-button>

          <div class="trade-note">

            <ArrowLeftRight :size="16" />

            <span>
              {{ $t('batchProduct.s14') }}
            </span>

          </div>
        </section>

        <section v-if="!isOwnProduct && canShowPurchase" class="trade-section">
          <router-link class="message-seller" :to="{ name: 'my-messages', query: { product: product.id } }">
            {{ $t('batchProduct.s15') }}
          </router-link>
        </section>

        <!-- Seller information -->
        <section class="seller-section">
          <ReportButton
  v-if="seller"
  target-type="USER"
  :target-id="seller.id"
/>

          <h2>{{ $t('batchProduct.s16') }}</h2>

          <el-skeleton
            v-if="sellerLoading"
            :rows="2"
            animated
          />

          <router-link
            v-else-if="seller"
            :to="{
              name: 'user-profile',
              params: { id: seller.id }
            }"
            class="seller-card"
          >
            <UserAvatar :user="seller" :size="48" />

            <div class="seller-information">

              <strong>
                {{ seller.firstName }} {{ seller.lastName }}
              </strong>

              <span>@{{ seller.username }}</span>

            </div>

            <ChevronRight :size="20" />

          </router-link>

          <div v-else class="seller-unavailable">

            <UserRound :size="24" />

            <span>
              {{ $t('batchProduct.s17') }}
            </span>

          </div>

        </section>

        <router-link
          :to="{ name: 'product-catalog' }"
          class="back-link"
        >
          <ArrowLeft :size="17" />
          {{ $t('batchProduct.s18') }}
        </router-link>

      </div>

    </section>


    <!-- Customer reviews -->
    <ReviewSection
      v-if="
        product &&
        !productStore.detailLoading &&
        !productStore.detailError
      "
      :key="product.id"
      :product-id="product.id"
      :title="$t('batchProduct.s20')"
      class="product-reviews-section"
    />


    <!-- COD checkout dialog -->
    <CheckoutDialog
      v-if="product"
      v-model="checkoutVisible"
      :product="product"
      @ordered="handleOrderPlaced"
    />

    <!-- Product exchange proposal dialog -->
    <TradeProposalDialog
      v-if="product && authStore.isSeller"
      v-model="tradeVisible"
      :product="product"
      @created="handleTradeCreated"
    />

  </div>
</template>

<script setup>
import {
  computed,
  ref,
  watch,
  onBeforeUnmount
} from 'vue'

import {
  useRoute,
  useRouter
} from 'vue-router'

import { ElMessage } from 'element-plus'

import {
  ChevronRight,
  AlertCircle,
  ImageOff,
  CheckCircle,
  PackageX,
  Truck,
  UserRound,
  ArrowLeft,
  ShoppingBag,
  ShieldCheck,
  Store,
  ArrowLeftRight
} from 'lucide-vue-next'

// Product service
import { useProductStore } from '../stores/productStore'

// Media and user services
import { mediaApi } from '@/features/media/api/mediaApi'
import { userApi } from '@/features/user/api/userApi'

// Components
import UserAvatar from '@/features/user/components/UserAvatar.vue'
import CheckoutDialog from '@/features/order/components/CheckoutDialog.vue'
import TradeProposalDialog from '@/features/trading/components/TradeProposalDialog.vue'
import ReviewSection from '@/features/review/components/ReviewSection.vue'
import ReportButton from '@/features/moderation/components/ReportButton.vue'
// Stores
import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'
import { useOrderStore } from '@/features/order/stores/orderStore'
import { useTradeStore } from '@/features/trading/stores/tradeStore'



// Router
const route = useRoute()
const router = useRouter()

// Store initialization
const productStore = useProductStore()
const authStore = useAuthStore()
const accountStore = useAccountStore()
const orderStore = useOrderStore()
const tradeStore = useTradeStore()

// Product and seller state
const seller = ref(null)
const sellerLoading = ref(false)
const imageFailed = ref(false)

// Checkout state
const checkoutVisible = ref(false)
const checkoutLoading = ref(false)

// Trading state
const tradeVisible = ref(false)
const tradeLoading = ref(false)

// Request lifecycle tracking
let requestVersion = 0
let checkoutVersion = 0
let tradeVersion = 0
let disposed = false

// ========================================
// Computed properties
// ========================================

// Selected product
const product = computed(() =>
  productStore.selectedProduct
)

// Product image
const imageUrl = computed(() =>
  mediaApi.getImageUrl(product.value?.imageId)
)

// Formatted product price
const formattedPrice = computed(() =>
  new Intl.NumberFormat('en-CN', {
    style: 'currency',
    currency: 'CNY'
  }).format(Number(product.value?.price ?? 0))
)

// Check whether the current user owns this listing
const isOwnProduct = computed(() => {

  if (
    !authStore.isAuthenticated ||
    !accountStore.userId ||
    !product.value
  ) {
    return false
  }

  return String(product.value.sellerId) ===
    String(accountStore.userId)

})

// Guests can see Buy Now but must authenticate.
// Administrators cannot place marketplace orders.
const canShowPurchase = computed(() => {

  if (!product.value || isOwnProduct.value) {
    return false
  }

  if (!authStore.isAuthenticated) {
    return true
  }

  return ['BUYER', 'SELLER'].includes(authStore.role)

})

// Only sellers can propose product exchanges.
const canShowTrade = computed(() => {

  return Boolean(
    product.value &&
    authStore.isAuthenticated &&
    authStore.isSeller &&
    !isOwnProduct.value &&
    Number(product.value.stock) > 0
  )

})

// ========================================
// Dialog lifecycle management
// ========================================

function resetCheckoutState() {

  checkoutVersion++

  checkoutVisible.value = false
  checkoutLoading.value = false

}

function resetTradeState() {

  tradeVersion++

  tradeVisible.value = false
  tradeLoading.value = false

}

// ========================================
// Product and seller information
// ========================================

async function loadProduct() {

  const version = ++requestVersion

  resetCheckoutState()
  resetTradeState()

  seller.value = null
  sellerLoading.value = false
  imageFailed.value = false

  const id = String(route.params.id || '')

  if (!/^[1-9]\d*$/.test(id)) {

    productStore.clearSelectedProduct()
    productStore.detailError = 'Invalid product ID'

    return
  }

  const success =
    await productStore.fetchProductById(id)

  if (
    disposed ||
    version !== requestVersion ||
    !success
  ) {
    return
  }

  const sellerId = product.value?.sellerId

  if (!sellerId) return

  sellerLoading.value = true

  try {

    const result =
      await userApi.getUserById(sellerId)

    if (
      disposed ||
      version !== requestVersion
    ) {
      return
    }

    if (result?.id) {
      seller.value = result
    }

  } catch {

    if (
      disposed ||
      version !== requestVersion
    ) {
      return
    }

    seller.value = null

  } finally {

    if (
      !disposed &&
      version === requestVersion
    ) {
      sellerLoading.value = false
    }

  }

}

// ========================================
// Cash on Delivery checkout
// ========================================

async function openCheckout() {

  if (
    disposed ||
    checkoutLoading.value ||
    checkoutVisible.value ||
    tradeLoading.value ||
    tradeVisible.value ||
    orderStore.creating ||
    tradeStore.busy ||
    !product.value
  ) {
    return
  }

  if (Number(product.value.stock) <= 0) {

    ElMessage.warning('This product is out of stock')

    return
  }

  // Require authentication
  if (!authStore.isAuthenticated) {

    ElMessage.info('Please sign in to place an order')

    await router.push({
      name: 'login',
      query: {
        redirect: route.fullPath
      }
    })

    return
  }

  // Only buyer and seller accounts may place orders
  if (!['BUYER', 'SELLER'].includes(authStore.role)) {

    ElMessage.warning(
      'This account cannot place marketplace orders'
    )

    return
  }

  const session = authStore.sessionVersion
  const version = ++checkoutVersion
  const selectedId = String(product.value.id)

  checkoutLoading.value = true

  try {

    // Load the authenticated user's profile
    if (!accountStore.hasProfile) {
      await accountStore.fetchProfile()
    }

    // Prevent stale checkout after navigation or logout
    if (
      disposed ||
      version !== checkoutVersion ||
      session !== authStore.sessionVersion ||
      !authStore.isAuthenticated ||
      !['BUYER', 'SELLER'].includes(authStore.role) ||
      String(product.value?.id) !== selectedId
    ) {
      return
    }

    if (
      !accountStore.hasProfile ||
      !accountStore.userId
    ) {

      ElMessage.warning(
        'Please complete your user profile first'
      )

      return
    }

    // Verify ownership after loading the profile
    if (isOwnProduct.value) {

      ElMessage.warning(
        'You cannot purchase your own product'
      )

      return
    }

    // Recheck product availability
    if (Number(product.value.stock) <= 0) {

      ElMessage.warning(
        'This product is out of stock'
      )

      return
    }

    if (
      orderStore.creating ||
      orderStore.updatingId !== null ||
      tradeStore.busy ||
      tradeVisible.value ||
      tradeLoading.value
    ) {

      ElMessage.warning(
        'Please wait for the current operation to finish'
      )

      return
    }

    checkoutVisible.value = true

  } catch {

    if (
      !disposed &&
      version === checkoutVersion &&
      session === authStore.sessionVersion
    ) {

      ElMessage.error(
        'Unable to prepare checkout. Please try again.'
      )

    }

  } finally {

    if (
      !disposed &&
      version === checkoutVersion
    ) {
      checkoutLoading.value = false
    }

  }

}

// Redirect after successful order placement
function handleOrderPlaced() {

  checkoutVisible.value = false

  if (!disposed && authStore.isAuthenticated) {

    router.push({
      name: 'my-orders',
      query: {
        tab: 'purchases'
      }
    })

  }

}

// ========================================
// Product Trading
// ========================================

async function openTradeProposal() {

  if (
    disposed ||
    tradeLoading.value ||
    tradeVisible.value ||
    checkoutLoading.value ||
    checkoutVisible.value ||
    orderStore.creating ||
    tradeStore.busy ||
    !product.value
  ) {
    return
  }

  // Require authentication
  if (!authStore.isAuthenticated) {

    ElMessage.info(
      'Please sign in to propose a trade'
    )

    await router.push({
      name: 'login',
      query: {
        redirect: route.fullPath
      }
    })

    return
  }

  // Only sellers can propose exchanges
  if (!authStore.isSeller) {

    ElMessage.warning(
      'Only sellers can propose product exchanges'
    )

    return
  }

  if (Number(product.value.stock) <= 0) {

    ElMessage.warning(
      'This product is out of stock'
    )

    return
  }

  const session = authStore.sessionVersion
  const version = ++tradeVersion
  const selectedId = String(product.value.id)

  tradeLoading.value = true

  try {

    // Ensure the authenticated seller has a profile
    if (!accountStore.hasProfile) {
      await accountStore.fetchProfile()
    }

    // Prevent stale operations after navigation
    // or authentication changes
    if (
      disposed ||
      version !== tradeVersion ||
      session !== authStore.sessionVersion ||
      !authStore.isAuthenticated ||
      !authStore.isSeller ||
      String(product.value?.id) !== selectedId
    ) {
      return
    }

    if (
      !accountStore.hasProfile ||
      !accountStore.userId
    ) {

      ElMessage.warning(
        'Please complete your user profile first'
      )

      return
    }

    // Prevent self-trading
    if (isOwnProduct.value) {

      ElMessage.warning(
        'You cannot trade your own product with yourself'
      )

      return
    }

    // Recheck product availability
    if (Number(product.value.stock) <= 0) {

      ElMessage.warning(
        'This product is out of stock'
      )

      return
    }

    // Prevent overlapping operations
    if (
      tradeStore.busy ||
      orderStore.creating ||
      orderStore.updatingId !== null ||
      checkoutVisible.value ||
      checkoutLoading.value
    ) {

      ElMessage.warning(
        'Please wait for the current operation to finish'
      )

      return
    }

    tradeVisible.value = true

  } catch {

    if (
      !disposed &&
      version === tradeVersion &&
      session === authStore.sessionVersion
    ) {

      ElMessage.error(
        'Unable to prepare trade proposal. Please try again.'
      )

    }

  } finally {

    if (
      !disposed &&
      version === tradeVersion
    ) {
      tradeLoading.value = false
    }

  }

}

// Redirect after successful trade creation
function handleTradeCreated() {

  tradeVisible.value = false

  if (
    !disposed &&
    authStore.isAuthenticated &&
    authStore.isSeller
  ) {

    router.push({
      name: 'my-trades',
      query: {
        tab: 'outgoing'
      }
    })

  }

}

// ========================================
// Watchers
// ========================================

// Reload when the selected product changes
watch(
  () => route.params.id,
  () => {

    if (route.name === 'product-details') {
      loadProduct()
    }

  },
  { immediate: true }
)

// Close both dialogs when authentication changes
watch(
  () => authStore.sessionVersion,
  () => {

    resetCheckoutState()
    resetTradeState()

  },
  { flush: 'sync' }
)

// ========================================
// Component cleanup
// ========================================

onBeforeUnmount(() => {

  disposed = true

  requestVersion++

  resetCheckoutState()
  resetTradeState()

  productStore.clearSelectedProduct()

})
</script>

<style scoped>
.message-seller { display:flex; align-items:center; justify-content:center; min-height:52px; border:1px solid var(--tx-action); border-radius:12px; color:var(--tx-action); text-decoration:none; font-weight:600; }
.message-seller:hover { background:var(--tx-surface-hover); }

.product-details-page {
  max-width: var(--tx-container-width, 1440px);
  min-height: 70vh;
  margin: 0 auto;
  padding: 32px 32px 64px;
}

/* ==========================================
   Breadcrumb
========================================== */

.breadcrumb {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 32px;
  color: var(--tx-text-muted);
  font-size: 13px;
}

.breadcrumb a {
  color: var(--tx-text-muted);
  text-decoration: none;
}

.breadcrumb a:hover {
  color: var(--tx-action);
}

/* ==========================================
   Product layout
========================================== */

.details-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  align-items: start;
  gap: 48px;
}

/* ==========================================
   Product gallery
========================================== */

.product-gallery {
  min-width: 0;
}

.main-image {
  position: relative;
  display: grid;
  width: 100%;
  min-width: 0;
  min-height: 0;
  place-items: center;
  aspect-ratio: 4 / 3;
  overflow: hidden;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-xl);
  background: var(--tx-surface);
}

/* Keep the image out of the gallery's intrinsic grid sizing so its
   natural dimensions cannot enlarge the grid track beyond the frame. */
.main-image img {
  position: absolute;
  inset: 0;
  display: block;
  width: 100%;
  height: 100%;
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
  object-position: center;
}

.image-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  color: var(--tx-text-muted);
  font-size: 13px;
}

/* ==========================================
   Product information
========================================== */

.product-information {
  min-width: 0;
}

.product-category {
  color: var(--tx-accent);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 1.5px;
  text-transform: uppercase;
  text-decoration: none;
  overflow-wrap: anywhere;
}

.product-information h1 {
  margin: 16px 0;
  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: clamp(30px, 4vw, 46px);
  font-weight: 600;
  line-height: 1.2;
  overflow-wrap: anywhere;
}

.product-price {
  margin: 24px 0;
  color: var(--tx-action);
  font-size: 36px;
  font-weight: 700;
}

/* ==========================================
   Stock availability
========================================== */

.stock-status {
  display: flex;
  align-items: center;
  gap: 9px;
  color: var(--tx-success);
  font-size: 14px;
  font-weight: 600;
}

.stock-status.unavailable {
  color: var(--tx-danger);
}

/* ==========================================
   Product description
========================================== */

.description-section h2,
.seller-section h2 {
  margin: 0 0 14px;
  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: 22px;
}

.description-section p {
  margin: 0;
  color: var(--tx-text-muted);
  font-size: 15px;
  line-height: 1.8;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

/* ==========================================
   Cash on Delivery
========================================== */

.delivery-information {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: 28px;
  padding: 20px;
  border-radius: var(--tx-radius-lg);
  background: var(--tx-surface);
  color: var(--tx-accent);
}

.delivery-information svg {
  flex-shrink: 0;
}

.delivery-information strong {
  color: var(--tx-text-primary);
  font-size: 14px;
}

.delivery-information p {
  margin: 5px 0 0;
  color: var(--tx-text-muted);
  font-size: 13px;
}

/* ==========================================
   Purchase section
========================================== */

.purchase-section {
  margin-top: 20px;
}

.buy-now-button {
  width: 100%;
  min-height: 52px;
  margin: 0;
  border: 1px solid var(--tx-action);
  border-radius: var(--tx-radius-lg, 12px);
  background: var(--tx-action);
  color: var(--tx-on-action, #ffffff);
  font-size: 15px;
  font-weight: 600;
  transition:
    background 0.2s ease,
    border-color 0.2s ease;
}

.buy-now-button :deep(span) {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.buy-now-button:hover:not(:disabled) {
  background: var(--tx-action-hover);
  border-color: var(--tx-action-hover);
}

.buy-now-button:active:not(:disabled) {
  background: var(--tx-action-active);
  border-color: var(--tx-action-active);
}

.buy-now-button.is-disabled,
.buy-now-button.is-disabled:hover {
  background: var(--tx-surface);
  border-color: var(--tx-border);
  color: var(--tx-text-muted);
  cursor: not-allowed;
}

.purchase-note {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 7px;
  margin-top: 13px;
  color: var(--tx-text-muted);
  font-size: 12px;
  line-height: 1.5;
}

.purchase-note svg {
  flex-shrink: 0;
  color: var(--tx-accent);
}

/* ==========================================
   Product Trading
========================================== */

.trade-section {
  margin-top: 16px;
}

.propose-trade-button {
  width: 100%;
  min-height: 52px;
  margin: 0;

  border: 1px solid var(--tx-accent);
  border-radius: var(--tx-radius-lg, 12px);

  background: transparent;
  color: var(--tx-accent);

  font-size: 15px;
  font-weight: 600;

  transition:
    background 0.2s ease,
    border-color 0.2s ease,
    color 0.2s ease;
}

.propose-trade-button :deep(span) {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.propose-trade-button:hover:not(:disabled) {
  background: var(--tx-accent);
  border-color: var(--tx-accent);
  color: var(--tx-on-action);
}

.propose-trade-button:active:not(:disabled) {
  background: var(--tx-accent-hover);
  border-color: var(--tx-accent-hover);
  color: var(--tx-on-action);
}

.propose-trade-button.is-disabled,
.propose-trade-button.is-disabled:hover {
  background: var(--tx-surface);
  border-color: var(--tx-border);
  color: var(--tx-text-muted);
  cursor: not-allowed;
}

.trade-note {
  display: flex;
  align-items: center;
  justify-content: center;

  gap: 8px;
  margin-top: 12px;

  color: var(--tx-text-muted);
  font-size: 12px;
  line-height: 1.5;
}

.trade-note svg {
  flex-shrink: 0;
  color: var(--tx-accent);
}

/* ==========================================
   Owner notice
========================================== */

.owner-notice {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 17px 20px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg, 12px);
  background: var(--tx-surface-raised);
  color: var(--tx-accent);
}

.owner-notice svg {
  flex-shrink: 0;
}

.owner-notice strong {
  color: var(--tx-text-primary);
  font-size: 14px;
}

.owner-notice p {
  margin: 5px 0 0;
  color: var(--tx-text-muted);
  font-size: 12px;
  line-height: 1.5;
}

/* ==========================================
   Seller information
========================================== */

.seller-section {
  margin-top: 32px;
}

.seller-card,
.seller-unavailable {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  background: var(--tx-surface-white);
  color: var(--tx-text-primary);
  text-decoration: none;
}

.seller-card:hover {
  border-color: var(--tx-accent);
}

.seller-information {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
  overflow-wrap: anywhere;
}

.seller-information span {
  color: var(--tx-text-muted);
  font-size: 13px;
}

.seller-unavailable {
  color: var(--tx-text-muted);
  font-size: 13px;
}

/* ==========================================
   Back to marketplace
========================================== */

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  margin-top: 30px;
  color: var(--tx-action);
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
}

.back-link:hover {
  color: var(--tx-action-hover);
}

/* ==========================================
   Error state
========================================== */

.details-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 18px;
  min-height: 350px;
  padding: 32px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  background: var(--tx-surface-white);
  color: var(--tx-text-muted);
  text-align: center;
}

.details-state h2 {
  margin: 0;
  font-family: var(--tx-font-heading);
  color: var(--tx-text-primary);
}

.details-state p {
  margin: 0;
}

.details-state a {
  color: var(--tx-action);
  text-decoration: none;
}

/* ==========================================
   Responsive layout
========================================== */

@media (max-width: 850px) {

  .details-grid {
    grid-template-columns: minmax(0, 1fr);
    gap: 32px;
  }

}

@media (max-width: 600px) {

  .product-details-page {
    padding: 24px 16px 40px;
  }

  .product-price {
    font-size: 30px;
  }

  .breadcrumb {
    margin-bottom: 24px;
  }

  .delivery-information {
    padding: 16px;
  }

  .purchase-note,
  .trade-note {
    align-items: flex-start;
    text-align: center;
  }

  .seller-card,
  .seller-unavailable {
    padding: 16px;
  }

}

/* ==========================================
   Customer Reviews
========================================== */

.product-reviews-section {
  margin-top: 56px;
  padding-top: 36px;
  border-top: 1px solid var(--tx-border);
}

@media (max-width: 600px) {
  .product-reviews-section {
    margin-top: 36px;
    padding-top: 24px;
  }
}
</style>