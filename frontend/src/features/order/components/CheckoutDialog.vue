
<template>
  <el-dialog
    :model-value="modelValue"
    title="Complete your purchase"
    width="min(520px, 94vw)"
    :close-on-click-modal="!orderStore.creating"
    :close-on-press-escape="!orderStore.creating"
    :show-close="!orderStore.creating"
    @update:model-value="handleVisibility"
  >

    <div v-if="product" class="checkout">

      <p class="intro">
        Review your order before confirming.
      </p>

      <div class="product-summary">
        <div class="product-image">
          <img
            v-if="imageUrl && !imageFailed"
            :src="imageUrl"
            :alt="product.name"
            @error="imageFailed = true"
          />
          <Package v-else :size="32" />
        </div>

        <div>
          <h3>{{ product.name }}</h3>
          <p>Quantity: 1</p>
          <strong>{{ formatPrice(product.price) }}</strong>
        </div>
      </div>

      <section v-loading="addressLoading">
        <h3>Delivery address</h3>
        <el-select v-model="selectedAddressId" placeholder="Select delivery address" style="width: 100%" :disabled="orderStore.creating || addressLoading">
          <el-option v-for="address in addresses" :key="address.id" :value="address.id"
            :label="address.recipientName + ' — ' + address.streetAddress + (address.isDefault ? ' (Default)' : '')" />
        </el-select>
        <p v-if="selectedAddress">{{ [selectedAddress.recipientName, selectedAddress.phoneNumber, selectedAddress.streetAddress, selectedAddress.district, selectedAddress.city, selectedAddress.province, selectedAddress.postalCode, selectedAddress.country].filter(Boolean).join(', ') }}</p>
        <el-alert v-if="addressError" :title="addressError" type="error" :closable="false" />
        <p v-if="!addressLoading && !addressError && !addresses.length">Add a delivery address before placing your order.</p>
        <el-button :disabled="orderStore.creating || addressLoading" @click="loadAddresses">Refresh addresses</el-button>
        <router-link v-if="!orderStore.creating" :to="{ name: 'delivery-addresses' }" target="_blank" rel="noopener">Manage addresses (new tab)</router-link>
      </section>

      <div class="payment-option">
        <Banknote :size="26" />

        <div>
          <strong>Cash on Delivery</strong>
          <p>Pay when you receive your product.</p>
        </div>

        <CircleCheck :size="21" />
      </div>

      <div class="price-row">
        <span>Product subtotal</span>
        <strong>{{ formatPrice(product.price) }}</strong>
      </div>

      <div class="price-row total">
        <span>Order total</span>
        <strong>{{ formatPrice(product.price) }}</strong>
      </div>

      <div class="security-note">
        <ShieldCheck :size="22" />

        <p>
          No online payment is required. The seller
          must confirm your order before shipping.
          The final product price is verified by the server.
        </p>
      </div>

      <el-alert
        v-if="localError"
        :title="localError"
        type="error"
        :closable="false"
        show-icon
      />

    </div>

    <template #footer>
      <el-button
        :disabled="orderStore.creating"
        @click="handleVisibility(false)"
      >
        Cancel
      </el-button>

      <el-button
        type="primary"
        :loading="orderStore.creating"
        :disabled="!canPurchase"
        @click="placeOrder"
      >
        Place COD order
      </el-button>
    </template>

  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { addressApi } from '@/features/user/api/addressApi'
import {
  Package,
  Banknote,
  CircleCheck,
  ShieldCheck
} from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import { useOrderStore } from '../stores/orderStore'
import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'
import { mediaApi } from '@/features/media/api/mediaApi'

const props = defineProps({
  modelValue: Boolean,
  product: {
    type: Object,
    default: null
  }
})

const emit = defineEmits([
  'update:modelValue',
  'ordered'
])

const orderStore = useOrderStore()
const authStore = useAuthStore()
const accountStore = useAccountStore()

const addresses = ref([])
const selectedAddressId = ref(null)
const addressLoading = ref(false)
const addressError = ref('')
const selectedAddress = computed(() => addresses.value.find(a => a.id === selectedAddressId.value))
let addressVersion = 0
async function loadAddresses() {
  const version = ++addressVersion
  const session = authStore.sessionVersion
  addressLoading.value = true
  addressError.value = ''
  addresses.value = []
  selectedAddressId.value = null
  try {
    const result = await addressApi.list()
    if (version !== addressVersion || session !== authStore.sessionVersion) return
    if (!Array.isArray(result)) throw new Error('Invalid address response')
    addresses.value = result
    selectedAddressId.value = (result.find(a => a.isDefault) || result[0])?.id ?? null
  } catch (e) {
    if (version === addressVersion && session === authStore.sessionVersion) addressError.value = e.message || 'Unable to load addresses'
  } finally {
    if (version === addressVersion && session === authStore.sessionVersion) addressLoading.value = false
  }
}
const localError = ref('')
const imageFailed = ref(false)

const imageUrl = computed(() => {
  return props.product?.imageId
    ? mediaApi.getImageUrl(props.product.imageId)
    : null
})

const canPurchase = computed(() => {
  return Boolean(
    !addressLoading.value && selectedAddress.value &&
    authStore.isAuthenticated &&
    ['BUYER', 'SELLER'].includes(authStore.role) &&
    accountStore.userId &&
    props.product?.id &&
    Number(props.product.stock) > 0 &&
    Number(props.product.sellerId) !==
      Number(accountStore.userId) &&
    orderStore.updatingId === null
  )
})

watch(() => props.modelValue, (open) => {
  localError.value = ''
  imageFailed.value = false
  if (open) loadAddresses()
  else {
    addressVersion++
    addresses.value = []
    selectedAddressId.value = null
    addressLoading.value = false
  }
}, { immediate: true })

watch(() => authStore.sessionVersion, () => {
  addressVersion++
  addresses.value = []
  selectedAddressId.value = null
  addressLoading.value = false
  addressError.value = ''
  localError.value = ''
  emit('update:modelValue', false)
}, { flush: 'sync' })

function handleVisibility(value) {
  if (!orderStore.creating) {
    emit('update:modelValue', value)
  }
}

function formatPrice(value) {
  return new Intl.NumberFormat('en-CN', {
    style: 'currency',
    currency: 'CNY'
  }).format(Number(value))
}

async function placeOrder() {
  if (!canPurchase.value || orderStore.creating) return

  localError.value = ''

  const session = authStore.sessionVersion

  const result = await orderStore.createOrder(
    props.product.id, selectedAddressId.value
  )

  if (session !== authStore.sessionVersion) return

  if (!result) {
    localError.value =
      orderStore.error || 'Unable to place your order'
    return
  }

  ElMessage.success(`Order #${result.id} placed successfully`)

  emit('update:modelValue', false)
  emit('ordered', result)
}
</script>

<style scoped>
.checkout {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.intro {
  margin: 0;
  color: var(--tx-text-muted);
}

.product-summary {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border: 1px solid var(--tx-border);
  border-radius: 12px;
  background: var(--tx-surface-white);
}

.product-image {
  width: 80px;
  height: 80px;
  flex-shrink: 0;
  border-radius: 10px;
  overflow: hidden;
  background: var(--tx-surface);
  display: grid;
  place-items: center;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-summary h3 {
  margin: 0 0 6px;
  color: var(--tx-text-primary);
  overflow-wrap: anywhere;
}

.product-summary p {
  margin: 0 0 6px;
  color: var(--tx-text-muted);
  font-size: 13px;
}

.product-summary strong {
  color: var(--tx-action);
  font-size: 20px;
}

.payment-option {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border: 1px solid var(--tx-accent);
  border-radius: 12px;
  background: #e5eddf;
  color: var(--tx-accent);
}

.payment-option div {
  flex: 1;
}

.payment-option strong {
  color: var(--tx-text-primary);
}

.payment-option p {
  margin: 5px 0 0;
  font-size: 12px;
  color: var(--tx-text-muted);
}

.price-row {
  display: flex;
  justify-content: space-between;
  color: var(--tx-text-primary);
}

.total {
  padding-top: 18px;
  border-top: 1px solid var(--tx-border);
  font-size: 18px;
  font-weight: 600;
}

.total strong {
  color: var(--tx-action);
  font-size: 24px;
}

.security-note {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  color: var(--tx-accent);
}

.security-note svg {
  flex-shrink: 0;
}

.security-note p {
  margin: 0;
  color: var(--tx-text-muted);
  font-size: 12px;
  line-height: 1.6;
}
</style>