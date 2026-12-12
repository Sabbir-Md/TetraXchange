
<template>
  <section class="order-tracking">

    <header class="tracking-header">
      <div class="tracking-heading">
        <PackageCheck :size="20" />
        <h4>Order tracking</h4>
      </div>

      <button
        type="button"
        class="tracking-refresh"
        :disabled="loading"
        aria-label="Refresh tracking"
        title="Refresh tracking"
        @click="loadTracking"
      >
        <RefreshCw
          :size="16"
          :class="{ spinning: loading }"
        />
      </button>
    </header>

    <!-- Cancelled order -->

    <div
      v-if="status === 'CANCELLED'"
      class="cancelled-message"
    >
      <CircleX :size="24" />

      <div>
        <strong>Order cancelled</strong>
        <p>This order is no longer active.</p>

        <small v-if="eventTime('CANCELLED')">
          {{ eventTime('CANCELLED') }}
        </small>
      </div>
    </div>

    <!-- Order progress -->

    <div v-else class="tracking-steps">

      <div
        v-for="(step, index) in steps"
        :key="step.status"
        class="tracking-step"
        :class="{
          completed: index < currentIndex,
          current: index === currentIndex,
          reached: index <= currentIndex
        }"
      >

        <div class="step-marker">

          <Check
            v-if="index < currentIndex"
            :size="19"
          />

          <component
            v-else
            :is="step.icon"
            :size="19"
          />

        </div>

        <strong class="step-label">
          {{ step.label }}
        </strong>

        <small class="step-time">
          {{
            eventTime(step.status) ||
            (
              index <= currentIndex
                ? 'Time unavailable'
                : 'Pending'
            )
          }}
        </small>

      </div>

    </div>

    <!-- Current status message -->

    <div
      v-if="status !== 'CANCELLED'"
      class="tracking-message"
    >
      <component
        :is="currentIcon"
        :size="23"
      />

      <div>
        <strong>{{ currentMessage.title }}</strong>
        <p>{{ currentMessage.description }}</p>
      </div>
    </div>

    <!-- Actual recorded history -->

    <details
      v-if="trackingEvents.length"
      class="tracking-history"
    >
      <summary>View tracking history</summary>

      <div class="history-list">

        <div
          v-for="(event, index) in trackingEvents"
          :key="event.id || index"
          class="history-event"
        >
          <span class="history-dot"></span>

          <div>
            <strong>
              {{ statusLabel(event.status) }}
            </strong>

            <small>
              {{ formatDate(event.recordedAt) }}
            </small>
          </div>
        </div>

      </div>
    </details>

    <p
      v-if="!loading && !trackingError && !trackingEvents.length"
      class="tracking-note"
    >
      Historical timestamps are unavailable for this
      order. Progress reflects its current status.
    </p>

    <div
      v-if="trackingError"
      class="tracking-error"
      role="alert"
    >
      <span>{{ trackingError }}</span>

      <button
        type="button"
        :disabled="loading"
        @click="loadTracking"
      >
        Retry
      </button>
    </div>

  </section>
</template>

<script setup>
import {
  ref,
  computed,
  watch,
  onBeforeUnmount
} from 'vue'

import {
  Package,
  PackageCheck,
  Check,
  ClipboardCheck,
  Truck,
  CircleCheck,
  CircleX,
  RefreshCw
} from 'lucide-vue-next'

import { orderApi } from '../api/orderApi'
import { useAuthStore } from '@/features/auth/stores/authStore'

const props = defineProps({
  order: {
    type: Object,
    required: true
  }
})

const authStore = useAuthStore()

const trackingEvents = ref([])
const trackingError = ref('')
const loading = ref(false)

let requestVersion = 0
let disposed = false

const steps = [
  {
    status: 'PENDING',
    label: 'Order placed',
    icon: Package
  },
  {
    status: 'PROCESSING',
    label: 'Accepted',
    icon: ClipboardCheck
  },
  {
    status: 'SHIPPED',
    label: 'Shipped',
    icon: Truck
  },
  {
    status: 'COMPLETED',
    label: 'Delivered',
    icon: CircleCheck
  }
]

const status = computed(() =>
  props.order.status
)

const currentIndex = computed(() =>
  steps.findIndex(step => step.status === status.value)
)

const currentIcon = computed(() =>
  steps[currentIndex.value]?.icon || Package
)

const messages = {
  PENDING: {
    title: 'Waiting for seller',
    description:
      'Your order has been placed and is waiting for acceptance.'
  },

  PROCESSING: {
    title: 'Your order has been accepted',
    description:
      'The seller is preparing your product for shipment.'
  },

  SHIPPED: {
    title: 'Your order has been shipped',
    description:
      'Please confirm receipt only after receiving your product.'
  },

  COMPLETED: {
    title: 'Order completed',
    description:
      'You have confirmed receipt. Thank you for shopping sustainably.'
  }
}

const currentMessage = computed(() =>
  messages[status.value] || {
    title: 'Order status unavailable',
    description: 'Please refresh your orders.'
  }
)

function statusLabel(value) {
  if (value === 'CANCELLED') return 'Order cancelled'

  return steps.find(
    step => step.status === value
  )?.label || value
}

function formatDate(value) {
  if (!value) return 'Time unavailable'

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) {
    return 'Time unavailable'
  }

  return date.toLocaleString('en-GB', {
    day: '2-digit',
    month: 'short',
    hour: '2-digit',
    minute: '2-digit'
  })
}

function eventTime(value) {
  const event = trackingEvents.value.find(
    item => item.status === value
  )

  return event?.recordedAt
    ? formatDate(event.recordedAt)
    : ''
}

async function loadTracking() {

  if (disposed || !authStore.isAuthenticated) {
    return
  }

  const version = ++requestVersion
  const session = authStore.sessionVersion
  const orderId = props.order.id

  loading.value = true
  trackingError.value = ''

  try {

    const result = await orderApi.getTracking(orderId)

    if (
      disposed ||
      version !== requestVersion ||
      session !== authStore.sessionVersion ||
      orderId !== props.order.id
    ) return

    if (!Array.isArray(result)) {
      throw new Error('Invalid tracking response')
    }

    trackingEvents.value = result

  } catch (error) {

    if (
      !disposed &&
      version === requestVersion &&
      session === authStore.sessionVersion &&
      orderId === props.order.id
    ) {
      trackingError.value =
        error.message || 'Unable to load tracking history.'
    }

  } finally {

    if (
      !disposed &&
      version === requestVersion &&
      session === authStore.sessionVersion
    ) {
      loading.value = false
    }

  }
}

// Retrieve history when an order first appears
// or when its status changes.

watch(
  () => [
    props.order.id,
    props.order.status,
    authStore.sessionVersion
  ],
  (next, previous) => {

    if (
      !previous ||
      next[0] !== previous[0] ||
      next[2] !== previous[2]
    ) {
      trackingEvents.value = []
    }

    loadTracking()
  },
  { immediate: true }
)

onBeforeUnmount(() => {
  disposed = true
  requestVersion++
})
</script>

<style scoped>
.order-tracking {
  margin: 8px 22px 22px;
  padding: 22px;

  background: #edf0e7;
  border: 1px solid #d2dacb;
  border-radius: 16px;

  color: #17382e;
}

.tracking-header,
.tracking-heading {
  display: flex;
  align-items: center;
}

.tracking-header {
  justify-content: space-between;
  margin-bottom: 24px;
}

.tracking-heading {
  gap: 9px;
}

.tracking-heading h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
}

.tracking-refresh {
  display: grid;
  place-items: center;

  width: 32px;
  height: 32px;

  border: 1px solid #c4cdbf;
  border-radius: 9px;

  background: transparent;
  color: #17382e;
  cursor: pointer;
}

.tracking-refresh:hover {
  background: #dfe6d8;
}

.tracking-refresh:disabled {
  opacity: 0.6;
  cursor: wait;
}

.tracking-steps {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));

  margin: 12px 0 26px;
}

.tracking-step {
  position: relative;

  display: flex;
  flex-direction: column;
  align-items: center;

  gap: 8px;
  text-align: center;

  color: #6e7b6d;
}

.tracking-step:not(:last-child)::after {
  content: '';

  position: absolute;
  top: 20px;
  left: 50%;

  width: 100%;
  height: 3px;

  background: #c4cdbf;
}

.tracking-step.completed::after {
  background: #38664b;
}

.step-marker {
  position: relative;
  z-index: 1;

  display: grid;
  place-items: center;

  width: 42px;
  height: 42px;

  background: #f6f7f2;
  border: 2px solid #c4cdbf;
  border-radius: 50%;

  transition:
    background 0.25s ease,
    border-color 0.25s ease;
}

.tracking-step.reached {
  color: #17382e;
}

.tracking-step.reached .step-marker {
  background: #17382e;
  border-color: #17382e;
  color: #e8f2ae;
}

.tracking-step.current .step-marker {
  box-shadow: 0 0 0 5px #d3dfc7;
}

.step-label {
  font-size: 13px;
  font-weight: 600;
}

.step-time {
  padding: 0 4px;

  font-size: 11px;
  line-height: 1.5;
  color: #637363;
}

.tracking-message,
.cancelled-message {
  display: flex;
  align-items: flex-start;
  gap: 13px;

  padding: 15px;
  border-radius: 12px;

  background: #dfe8d7;
}

.tracking-message > svg,
.cancelled-message > svg {
  flex-shrink: 0;
  margin-top: 2px;
}

.tracking-message strong,
.cancelled-message strong {
  font-size: 14px;
}

.tracking-message p,
.cancelled-message p {
  margin: 5px 0 0;

  font-size: 12px;
  line-height: 1.6;
}

.cancelled-message {
  background: #f4e3df;
  color: #a34632;
}

.tracking-history {
  margin-top: 18px;
}

.tracking-history summary {
  cursor: pointer;
  font-size: 13px;
  font-weight: 600;
}

.history-list {
  display: grid;
  gap: 0;

  padding: 15px 8px 0;
}

.history-event {
  position: relative;

  display: flex;
  align-items: flex-start;
  gap: 12px;

  padding-bottom: 18px;
}

.history-event:not(:last-child)::before {
  content: '';

  position: absolute;
  top: 8px;
  bottom: 0;
  left: 4px;

  width: 2px;
  background: #b7c7ae;
}

.history-dot {
  position: relative;

  width: 10px;
  height: 10px;
  margin-top: 4px;

  flex-shrink: 0;

  border-radius: 50%;
  background: #38664b;
}

.history-event strong {
  display: block;
  font-size: 13px;
}

.history-event small {
  display: block;
  margin-top: 4px;

  font-size: 11px;
  color: #637363;
}

.tracking-note {
  margin: 14px 0 0;
  font-size: 12px;
  color: #637363;
}

.tracking-error {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;

  margin-top: 14px;

  color: #a34632;
  font-size: 12px;
}

.tracking-error button {
  border: none;
  background: transparent;

  color: inherit;
  font-weight: 700;
  cursor: pointer;
}

.spinning {
  animation: tracking-spin 0.8s linear infinite;
}

@keyframes tracking-spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 600px) {
  .order-tracking {
    margin: 8px 12px 16px;
    padding: 16px 10px;
  }

  .step-marker {
    width: 34px;
    height: 34px;
  }

  .step-marker svg {
    width: 16px;
    height: 16px;
  }

  .tracking-step:not(:last-child)::after {
    top: 16px;
  }

  .step-label {
    font-size: 10px;
  }

  .step-time {
    font-size: 10px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .spinning {
    animation: none;
  }

  .step-marker {
    transition: none;
  }
}
</style>
