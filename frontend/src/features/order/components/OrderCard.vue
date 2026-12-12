
<template>
  <article class="order-card">

    <header class="order-header">
      <div>
        <strong>Order #{{ order.id }}</strong>
        <span class="order-date">
          {{ formatDate(order.createdAt) }}
        </span>
      </div>

      <OrderStatusBadge :status="order.status" />
    </header>

    <div class="order-content">

      <div class="product-image">
        <img
          v-if="imageUrl && !imageFailed"
          :src="imageUrl"
          :alt="product?.name || 'Product'"
          @error="imageFailed = true"
        />
        <Package v-else :size="34" />
      </div>

      <div class="product-info">
        <span class="eyebrow">{{ $t('batchOrder.s63') }}</span>

        <h3>
          {{ product?.name || `Product #${order.productId}` }}
        </h3>

        <p>
          {{ product?.category || 'Marketplace product' }}
        </p>

        <span class="payment-label">
          <Banknote :size="15" />
          {{ $t('batchOrder.s54') }}
        </span>
      </div>

      <div class="order-price">
        <span>{{ $t('batchOrder.s57') }}</span>
        <strong>{{ formatPrice(order.totalPrice) }}</strong>
        <small>{{ $t('batchOrder.s49') }}</small>
      </div>

    </div>

    <div class="order-participants">
      <span>Buyer #{{ order.buyerId }}</span>
      <span>Seller #{{ order.sellerId }}</span>
    </div>

    <section style="padding: 12px 22px; overflow-wrap: anywhere">
      <strong>{{ $t('batchOrder.s50') }}</strong>
      <p>{{ order.deliveryAddress || 'No delivery address recorded for this order' }}</p>
    </section>

<details
  v-if="mode === 'purchases'"
  class="order-tracking-dropdown"
>
  <summary class="tracking-dropdown-summary">

    <div class="tracking-dropdown-left">

      <PackageCheck :size="22" />

      <div class="tracking-dropdown-text">
        <strong>{{ $t('batchOrder.s64') }}</strong>
        <small>{{ $t('batchOrder.s65') }}</small>
      </div>

    </div>

    <ChevronDown
      :size="20"
      class="tracking-dropdown-arrow"
    />

  </summary>

  <div class="tracking-dropdown-content">
    <OrderTracking :order="order" />
  </div>

</details>
    <footer class="order-footer">

      <span class="updated-date">
        Updated {{ formatDate(order.updatedAt) }}
      </span>

      <div class="actions">

        <el-button
          v-if="canReview"
          class="review-action-button"
          :class="{ reviewed: review }"
          :disabled="disabled"
          @click="$emit('write-review', order)"
        >
          <Star
            :size="16"
            :fill="review ? 'currentColor' : 'none'"
          />

          <span>
            {{ review ? 'Edit review' : 'Write a review' }}
          </span>
        </el-button>

        <el-button
          v-if="product"
          plain
          @click="$emit('view-product', order.productId)"
        >
          {{ $t('batchOrder.s66') }}
        </el-button>

        <el-button
          v-for="action in availableActions"
          :key="action.status"
          :type="action.danger ? 'danger' : 'primary'"
          :plain="action.danger"
          :disabled="disabled"
          :loading="updating"
          @click="$emit('update-status', order, action)"
        >
          {{ action.label }}
        </el-button>

      </div>

    </footer>

  </article>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import OrderTracking from './OrderTracking.vue'
import {
  Package,
  Banknote,
  Star
} from 'lucide-vue-next'
import OrderStatusBadge from './OrderStatusBadge.vue'
import { mediaApi } from '@/features/media/api/mediaApi'
import { PackageCheck, ChevronDown } from 'lucide-vue-next'

const props = defineProps({
  order: {
    type: Object,
    required: true
  },
  product: {
    type: Object,
    default: null
  },
  mode: {
    type: String,
    default: 'purchases'
  },
  disabled: {
    type: Boolean,
    default: false
  },
  updating: {
  type: Boolean,
  default: false
},
review: {
  type: Object,
  default: null
},
reviewsReady: {
  type: Boolean,
  default: false
}
})

defineEmits([
  'update-status',
  'view-product',
  'write-review'
])

const imageFailed = ref(false)

const imageUrl = computed(() => {
  return props.product?.imageId
    ? mediaApi.getImageUrl(props.product.imageId)
    : null
})

watch(imageUrl, () => {
  imageFailed.value = false
})

const canReview = computed(() => {
  return (
    props.mode === 'purchases' &&
    props.order.status === 'COMPLETED' &&
    props.reviewsReady
  )
})

const availableActions = computed(() => {
  const status = props.order.status

  if (props.mode === 'sales') {
    if (status === 'PENDING') {
      return [
        {
          label: 'Accept order',
          status: 'PROCESSING'
        },
        {
          label: 'Cancel order',
          status: 'CANCELLED',
          danger: true
        }
      ]
    }

    if (status === 'PROCESSING') {
      return [
        {
          label: 'Mark as shipped',
          status: 'SHIPPED'
        },
        {
          label: 'Cancel order',
          status: 'CANCELLED',
          danger: true
        }
      ]
    }
  }

  if (props.mode === 'purchases') {
    if (status === 'PENDING') {
      return [{
        label: 'Cancel order',
        status: 'CANCELLED',
        danger: true
      }]
    }

    if (status === 'SHIPPED') {
      return [{
        label: 'Confirm receipt',
        status: 'COMPLETED'
      }]
    }
  }

  return []
})

function formatPrice(value) {
  return new Intl.NumberFormat('en-CN', {
    style: 'currency',
    currency: 'CNY'
  }).format(Number(value))
}

function formatDate(value) {
  if (!value) return '—'

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) return '—'

  return date.toLocaleString()
}
</script>

<style scoped>
.order-card {
  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
  border-radius: 16px;
  overflow: hidden;
}

.order-header,
.order-footer {
  padding: 16px 22px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.order-header {
  border-bottom: 1px solid var(--tx-border);
}

.order-header strong {
  color: var(--tx-text-primary);
  font-size: 14px;
}

.order-date,
.updated-date {
  font-size: 12px;
  color: var(--tx-text-muted);
}

.order-date {
  display: block;
  margin-top: 5px;
}

.order-content {
  padding: 22px;
  display: flex;
  align-items: center;
  gap: 20px;
}

.product-image {
  width: 100px;
  height: 100px;
  flex-shrink: 0;
  border-radius: 12px;
  overflow: hidden;
  display: grid;
  place-items: center;
  background: var(--tx-surface);
  color: var(--tx-text-muted);
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info {
  flex: 1;
  min-width: 0;
}

.eyebrow {
  font-size: 11px;
  color: var(--tx-text-muted);
  text-transform: uppercase;
  letter-spacing: 1px;
}

.product-info h3 {
  margin: 6px 0;
  font-size: 18px;
  color: var(--tx-text-primary);
  overflow-wrap: anywhere;
}

.product-info p {
  font-size: 13px;
  color: var(--tx-text-muted);
  margin: 0 0 12px;
}

.payment-label {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--tx-accent);
  font-size: 12px;
  font-weight: 600;
}

.order-price {
  text-align: right;
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.order-price span,
.order-price small {
  color: var(--tx-text-muted);
  font-size: 12px;
}

.order-price strong {
  color: var(--tx-action);
  font-size: 23px;
}

.order-participants {
  display: flex;
  gap: 20px;
  padding: 0 22px 16px;
  font-size: 12px;
  color: var(--tx-text-muted);
}

.order-footer {
  border-top: 1px solid var(--tx-border);
  background: var(--tx-surface-raised);
}

.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.actions :deep(.el-button) {
  margin: 0;
}

@media (max-width: 600px) {
  .order-content {
    flex-wrap: wrap;
  }

  .order-price {
    width: 100%;
    text-align: left;
  }

  .product-image {
    width: 75px;
    height: 75px;
  }
}

/* Review action */

.review-action-button {
  border-color: var(--tx-accent);
  background: transparent;
  color: var(--tx-accent);
  font-weight: 500;
}

.review-action-button :deep(span) {
  display: inline-flex;
  align-items: center;
  gap: 7px;
}

.review-action-button:hover:not(:disabled) {
  border-color: var(--tx-accent);
  background: var(--tx-accent);
  color: var(--tx-on-action);
}

.review-action-button.reviewed {
  color: var(--tx-action);
  border-color: var(--tx-border);
  background: var(--tx-surface-raised);
}

.review-action-button.reviewed:hover:not(:disabled) {
  background: var(--tx-surface-hover);
  border-color: var(--tx-action);
}
/* =========================================
   COLLAPSIBLE ORDER TRACKING
========================================= */

.order-tracking-dropdown {
  margin: 12px 22px 22px;

  background: #edf0e7;
  border: 1px solid #d2dacb;
  border-radius: 14px;

  overflow: hidden;

  transition:
    background 0.25s ease,
    border-color 0.25s ease,
    box-shadow 0.25s ease;
}

.order-tracking-dropdown:hover {
  border-color: #a8b9a1;
}

.tracking-dropdown-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;

  gap: 16px;
  padding: 16px 20px;

  color: #17382e;
  cursor: pointer;
  list-style: none;
  user-select: none;

  transition: background 0.25s ease;
}

.tracking-dropdown-summary::-webkit-details-marker {
  display: none;
}

.tracking-dropdown-summary::marker {
  content: '';
}

.tracking-dropdown-summary:hover {
  background: #e2e8db;
}

.tracking-dropdown-summary:focus-visible {
  outline: 2px solid #38664b;
  outline-offset: -3px;
}

.tracking-dropdown-left {
  display: flex;
  align-items: center;
  gap: 13px;
}

.tracking-dropdown-left > svg {
  flex-shrink: 0;
}

.tracking-dropdown-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.tracking-dropdown-text strong {
  font-size: 14px;
  font-weight: 700;
  color: #17382e;
}

.tracking-dropdown-text small {
  font-size: 12px;
  font-weight: 400;
  color: #637363;
}

.tracking-dropdown-arrow {
  flex-shrink: 0;
  transition: transform 0.3s ease;
}

/* Expanded state */

.order-tracking-dropdown[open]
.tracking-dropdown-arrow {
  transform: rotate(180deg);
}

.order-tracking-dropdown[open]
.tracking-dropdown-summary {
  border-bottom: 1px solid #d2dacb;
}

.tracking-dropdown-content {
  padding: 8px;
}

/* Remove duplicate styling from inner component */

.tracking-dropdown-content :deep(.order-tracking) {
  margin: 0;
  border: none;
  background: transparent;
}

/* Hide duplicate tracking heading,
   but retain the refresh button */

.tracking-dropdown-content :deep(.tracking-heading) {
  display: none;
}

.tracking-dropdown-content :deep(.tracking-header) {
  justify-content: flex-end;
  margin-bottom: 12px;
}

/* Opening animation */

.order-tracking-dropdown[open]
.tracking-dropdown-content {
  animation: tracking-expand 0.3s ease both;
}

@keyframes tracking-expand {
  from {
    opacity: 0;
    transform: translateY(-8px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* Mobile responsiveness */

@media (max-width: 600px) {
  .order-tracking-dropdown {
    margin: 10px 12px 16px;
  }

  .tracking-dropdown-summary {
    padding: 13px 14px;
  }

  .tracking-dropdown-content {
    padding: 4px;
  }
}

/* Accessibility */

@media (prefers-reduced-motion: reduce) {
  .tracking-dropdown-arrow {
    transition: none;
  }

  .order-tracking-dropdown[open]
  .tracking-dropdown-content {
    animation: none;
  }
}
</style>