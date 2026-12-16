
<template>
  <el-dialog align-center append-to-body
    :model-value="modelValue"
    :title="$t('batchOrder.s61')"
    width="min(520px, 94vw)"
    :close-on-click-modal="!orderStore.creating"
    :close-on-press-escape="!orderStore.creating"
    :show-close="!orderStore.creating"
    @update:model-value="handleVisibility"
  >

    <div v-if="product" class="checkout">

      <p class="intro">
        {{ $t('batchOrder.s48') }}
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
          <p>{{ $t('batchOrder.s49') }}</p>
          <strong>{{ formatPrice(product.price) }}</strong>
        </div>
      </div>

      <section v-loading="addressLoading">
        <h3>{{ $t('batchOrder.s50') }}</h3>
        <el-select v-model="selectedAddressId" :placeholder="$t('batchOrder.s62')" style="width: 100%" :disabled="orderStore.creating || addressLoading">
          <el-option v-for="address in addresses" :key="address.id" :value="address.id"
            :label="address.recipientName + ' — ' + address.streetAddress + (address.isDefault ? ' (Default)' : '')" />
        </el-select>
        <p v-if="selectedAddress">{{ [selectedAddress.recipientName, selectedAddress.phoneNumber, selectedAddress.streetAddress, selectedAddress.district, selectedAddress.city, selectedAddress.province, selectedAddress.postalCode, selectedAddress.country].filter(Boolean).join(', ') }}</p>
        <el-alert v-if="addressError" :title="addressError" type="error" :closable="false" />
        <p v-if="!addressLoading && !addressError && !addresses.length">{{ $t('batchOrder.s51') }}</p>
        <el-button :disabled="orderStore.creating || addressLoading" @click="loadAddresses">{{ $t('batchOrder.s52') }}</el-button>
        <router-link v-if="!orderStore.creating" :to="{ name: 'delivery-addresses' }" target="_blank" rel="noopener">{{ $t('batchOrder.s53') }}</router-link>
      </section>

      <div class="payment-option">
        <Banknote :size="26" />

        <div>
          <strong>{{ $t('batchOrder.s54') }}</strong>
          <p>{{ $t('batchOrder.s55') }}</p>
        </div>

        <CircleCheck :size="21" />
      </div>

      <div class="price-row">
        <span>{{ $t('batchOrder.s56') }}</span>
        <strong>{{ formatPrice(product.price) }}</strong>
      </div>

      <div class="security-note">
        <ShieldCheck :size="22" />

        <p>
          {{ $t('batchOrder.s58') }}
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
      <div class="checkout-footer">
        <div v-if="product" class="price-row total">
          <span>{{ $t('batchOrder.s57') }}</span>
          <strong>{{ formatPrice(product.price) }}</strong>
        </div>
        <div class="dialog-actions">
          <el-button
            :disabled="orderStore.creating"
            @click="handleVisibility(false)"
          >
            {{ $t('batchOrder.s59') }}
          </el-button>

          <el-button
            type="primary"
            :loading="orderStore.creating"
            :disabled="!canPurchase"
            @click="placeOrder"
          >
            {{ $t('batchOrder.s60') }}
          </el-button>
        </div>
      </div>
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
  padding-top: 0;
  font-size: 18px;
  font-weight: 600;
}

.total strong {
  color: var(--tx-action);
  font-size: 24px;
}

.checkout-footer {
  width: 100%;
  display: grid;
  gap: 12px;
  text-align: start;
}

.checkout section {
  overflow-wrap: anywhere;
}

.checkout section .el-button {
  margin: 0 8px 8px 0;
}

.product-summary > div:last-child {
  min-width: 0;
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