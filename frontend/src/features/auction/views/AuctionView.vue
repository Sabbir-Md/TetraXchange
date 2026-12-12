
<template>
  <main class="auction-page">

    <section class="auction-hero">
      <span class="eyebrow">{{ $t('batchOrder.s0') }}</span>
      <h1>{{ $t('batchOrder.s1') }}</h1>
      <p>{{ $t('batchOrder.s2') }}</p>
    </section>

    <AuctionManagement :role="authStore.role" @select="selectAuction" />
    <div v-if="loading && !auction" class="auction-panel">
      <el-skeleton :rows="6" animated />
    </div>

    <div v-else-if="!auction" class="auction-panel empty-state">
      <h2>{{ $t('batchOrder.s3') }}</h2>
      <p>{{ error || 'No auction is available right now.' }}</p>
      <el-button @click="refresh">{{ $t('batchOrder.s4') }}</el-button>
    </div>

    <template v-else>

      <div class="section-heading">
        <div>
          <span class="eyebrow">{{ $t('batchOrder.s5') }}</span>
          <h2>{{ $t('batchOrder.s6') }}</h2>
          <p>{{ auction.auctionDate }}</p>
        </div>

        <span class="status-badge" :class="auction.status.toLowerCase()">
          {{ statusLabel }}
        </span>
      </div>

      <el-alert
        v-if="error"
        :title="error"
        type="error"
        show-icon
        :closable="false"
      />

      <div class="auction-grid">

        <section class="auction-panel product-panel">

          <div class="product-image">
            <img
              v-if="product && product.imageId && !imageFailed"
              :src="mediaApi.getImageUrl(product.imageId)"
              :alt="product.name"
              @error="imageFailed = true"
            />

            <div v-else class="image-placeholder">
              <Package :size="64" />
              <p>{{ product ? 'Image unavailable' : 'Product selection pending' }}</p>
            </div>
          </div>

          <div class="product-content">
            <span class="eyebrow">
              {{ product?.category || 'Featured auction item' }}
            </span>

            <h2>{{ product?.name || 'Mystery auction product' }}</h2>

            <p>
              {{ product?.description ||
                 'The selected product will appear when the auction opens.' }}
            </p>

            <div class="product-meta">
              <span><Truck :size="18" /> {{ $t('batchOrder.s7') }}</span>
              <span><ShieldCheck :size="18" /> {{ $t('batchOrder.s8') }}</span>
            </div>

            <router-link
              v-if="product"
              :to="{ name: 'product-details', params: { id: product.id } }"
              class="details-link"
            >
              {{ $t('batchOrder.s9') }}
            </router-link>
          </div>
        </section>

        <section class="auction-panel bidding-panel">

          <div class="connection-line">
            <span class="connection-dot" :class="{ online: connected }"></span>
            {{ connected ? 'Live connection active' : 'Live connection offline' }}
          </div>

          <div class="price-section">
            <span>{{ $t('batchOrder.s10') }}</span>
            <strong>
              {{ money(auction.highestAmount ?? auction.startingPrice) }}
            </strong>
            <small>
              Starting price: {{ money(auction.startingPrice) }}
            </small>
          </div>

          <div class="countdown-section">
            <span>{{ countdownLabel }}</span>
            <strong>{{ countdown }}</strong>
          </div>

          <div class="capacity-section">
            <div class="capacity-heading">
              <span>{{ $t('batchOrder.s11') }}</span>
              <strong>
                {{ auction.joinedCount }} / {{ auction.capacity }}
              </strong>
            </div>

            <div class="capacity-track">
              <div
                class="capacity-fill"
                :style="{ width: capacityPercent + '%' }"
              ></div>
            </div>
          </div>

          <el-alert
            v-if="isOwner"
            :title="$t('batchOrder.s30')"
            type="info"
            :closable="false"
            show-icon
          />

          <template v-if="activeAuction">

            <button
              v-if="!authStore.isAuthenticated"
              class="primary-button"
              @click="goToLogin"
            >
              {{ $t('batchOrder.s12') }}
            </button>

            <button
              v-else-if="accountStore.profileMissing"
              class="primary-button"
              @click="$router.push({ name: 'create-profile' })"
            >
              {{ $t('batchOrder.s13') }}
            </button>

            <template v-else-if="eligible && !isOwner">

              <button
                v-if="!joined"
                class="primary-button"
                :disabled="joining || !accountStore.hasProfile"
                @click="joinAuction"
              >
                {{ joining ? 'Checking participation...' :
                   auction.status === 'BIDDING' ?
                   'Verify participation' : 'Join auction' }}
              </button>

              <div v-if="joined" class="joined-message">
                <CheckCircle :size="18" />
                {{ $t('batchOrder.s14') }}
              </div>

              <template v-if="joined && auction.status === 'BIDDING'">

                <label class="bid-label">{{ $t('batchOrder.s15') }}</label>

                <el-input-number
                  v-model="bidAmount"
                  :min="0.01"
                  :max="9999999999.99"
                  :precision="2"
                  :step="5"
                  controls-position="right"
                  class="bid-input"
                />

                <button
                  class="primary-button"
                  :disabled="!canBid"
                  @click="placeBid"
                >
                  <Gavel :size="18" />
                  {{ bidding ? 'Submitting bid...' : 'Place bid' }}
                </button>

                <small class="bid-hint">
                  {{ $t('batchOrder.s16') }}
                </small>

              </template>

              <p v-else-if="joined" class="muted">
                {{ $t('batchOrder.s17') }}
              </p>

            </template>
          </template>

          <div v-else class="auction-notice">
            {{ winner && auction.status === 'SETTLING' ? 'You won! Confirm your delivery address to create your COD order.' : statusMessage }}
            <template v-if="winner && auction.status === 'SETTLING'">
              <label>{{ $t('batchOrder.s18') }}</label>
              <el-input v-model="checkoutAddress" :placeholder="$t('batchOrder.s31')" />
              <button class="primary-button" :disabled="checkingOut" @click="checkoutWinner">{{ $t('batchOrder.s19') }}</button>
            </template>
          </div>

          <button class="secondary-button" @click="refresh">
            <RefreshCw :size="16" />
            {{ $t('batchOrder.s20') }}
          </button>

        </section>

      </div>

      <section class="auction-panel activity-panel">
        <h2>{{ $t('batchOrder.s21') }}</h2>

        <p v-if="!activity.length" class="muted">
          {{ $t('batchOrder.s22') }}
        </p>

        <div
          v-for="event in activity"
          :key="event.id"
          class="activity-row"
        >
          <span>{{ event.message }}</span>
          <small>{{ event.time }}</small>
        </div>
      </section>

      <section class="auction-rules">
        <h2>{{ $t('batchOrder.s23') }}</h2>

        <div class="rules-grid">
          <div>
            <Users :size="28" />
            <h3>{{ $t('batchOrder.s24') }}</h3>
            <p>{{ $t('batchOrder.s25') }}</p>
          </div>

          <div>
            <Gavel :size="28" />
            <h3>{{ $t('batchOrder.s26') }}</h3>
            <p>{{ $t('batchOrder.s27') }}</p>
          </div>

          <div>
            <Trophy :size="28" />
            <h3>{{ $t('batchOrder.s28') }}</h3>
            <p>{{ $t('batchOrder.s29') }}</p>
          </div>
        </div>
      </section>

    </template>

  </main>
</template>

<script setup>
import {
  ref,
  computed,
  watch,
  onMounted,
  onBeforeUnmount
} from 'vue'

import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Client } from '@stomp/stompjs'

import {
  Package,
  Truck,
  ShieldCheck,
  CheckCircle,
  Gavel,
  RefreshCw,
  Users,
  Trophy
} from 'lucide-vue-next'

import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'
import { productApi } from '@/features/product/api/productApi'
import { mediaApi } from '@/features/media/api/mediaApi'
import { auctionApi } from '../api/auctionApi'
import AuctionManagement from '../components/AuctionManagement.vue'

const router = useRouter()
const authStore = useAuthStore()
const accountStore = useAccountStore()

const selectedId = ref(null)
function selectAuction(id) { selectedId.value = id; refresh() }
const auction = ref(null)
const product = ref(null)

const loading = ref(false)
const joining = ref(false)
const bidding = ref(false)
const joined = ref(false)
const winner = ref(false)
const checkoutAddress = ref('')
const checkingOut = ref(false)

async function checkoutWinner() {
  if (checkingOut.value || !winner.value || auction.value?.status !== 'SETTLING') return
  const addressId = Number(checkoutAddress.value)
  if (!Number.isSafeInteger(addressId) || addressId <= 0) {
    ElMessage.warning('Enter a valid saved address ID')
    return
  }
  checkingOut.value = true
  try {
    const result = await auctionApi.checkout(auction.value.id, addressId)
    ElMessage.success(`COD order ${result.orderId} created`)
    await refresh()
  } catch (err) {
    ElMessage.error(err.message || 'Checkout failed. Please retry.')
  } finally { checkingOut.value = false }
}
const connected = ref(false)
const imageFailed = ref(false)

const error = ref('')
const activity = ref([])
const bidAmount = ref(0.01)
const now = ref(Date.now())

let client = null
let clockTimer = null
let refreshTimer = null
let bidTimer = null
let pendingRequest = null

let disposed = false
let connectionVersion = 0
let productVersion = 0
let sessionVersion = 0

const eligible = computed(() =>
  authStore.isAuthenticated &&
  ['BUYER', 'SELLER'].includes(authStore.role)
)

const isOwner = computed(() =>
  Boolean(
    product.value &&
    accountStore.userId &&
    Number(product.value.sellerId) === Number(accountStore.userId)
  )
)

const activeAuction = computed(() =>
  ['JOINING', 'BIDDING'].includes(auction.value?.status)
)

const capacityPercent = computed(() => {
  if (!auction.value?.capacity) return 0

  return Math.min(
    100,
    auction.value.joinedCount / auction.value.capacity * 100
  )
})

const statusLabel = computed(() => ({
  SCHEDULED: 'Coming soon',
  JOINING: 'Entry open',
  BIDDING: 'Live bidding',
  CANCELLED: 'Cancelled',
  SETTLING: 'Settlement pending',
  COMPLETED: 'Completed',
  FINISHED: 'Finished'
}[auction.value?.status] || auction.value?.status))

const statusMessage = computed(() => ({
  SCHEDULED: 'The next auction has not started yet.',
  CANCELLED: 'This auction has been cancelled.',
  SETTLING: 'Bidding has ended. Settlement is pending.',
  COMPLETED: 'This auction has completed.',
  FINISHED: 'Bidding has ended.'
}[auction.value?.status] || 'Bidding is currently closed.'))

const countdownLabel = computed(() => ({
  SCHEDULED: 'Auction starts in',
  JOINING: 'Entry closes in',
  BIDDING: 'Bidding ends in'
}[auction.value?.status] || 'Auction closed'))

const countdown = computed(() => {
  if (!auction.value) return '--:--'

  const deadline = {
    SCHEDULED: auction.value.startsAt,
    JOINING: auction.value.entryClosesAt,
    BIDDING: auction.value.endsAt
  }[auction.value.status]

  if (!deadline) return '--:--'

  const seconds = Math.max(
    0,
    Math.ceil((Date.parse(deadline) - now.value) / 1000)
  )

  if (!Number.isFinite(seconds)) return '--:--'

  const h = String(Math.floor(seconds / 3600)).padStart(2, '0')
  const m = String(Math.floor(seconds % 3600 / 60)).padStart(2, '0')
  const s = String(seconds % 60).padStart(2, '0')

  return `${h}:${m}:${s}`
})

const canBid = computed(() =>
  eligible.value &&
  accountStore.hasProfile &&
  joined.value &&
  !isOwner.value &&
  connected.value &&
  !bidding.value &&
  auction.value?.status === 'BIDDING' &&
  Date.parse(auction.value.endsAt) > now.value &&
  Number.isFinite(Number(bidAmount.value)) &&
  Number(bidAmount.value) >= minimumBid.value
)

const minimumBid = computed(() => auction.value?.highestAmount == null
  ? Number(auction.value?.startingPrice)
  : Number((Number(auction.value.highestAmount) + 0.01).toFixed(2)))

async function restoreParticipation() {
  const id = auction.value?.id
  const session = sessionVersion
  if (!id || !eligible.value) return
  try {
    const result = await auctionApi.participation(id)
    if (!disposed && session === sessionVersion && auction.value?.id === id) {
      joined.value = result.joined === true
      winner.value = result.winner === true
    }
  } catch { /* Retry on next refresh. */ }
}

function money(value) {
  if (value === null || value === undefined) return '—'

  return new Intl.NumberFormat('zh-CN', {
    style: 'currency',
    currency: 'CNY'
  }).format(Number(value))
}

function addActivity(message) {
  activity.value.unshift({
    id: crypto.randomUUID(),
    message,
    time: new Date().toLocaleTimeString()
  })

  activity.value = activity.value.slice(0, 15)
}

function finishPendingBid() {
  clearTimeout(bidTimer)
  pendingRequest = null
  bidding.value = false
}

function applyAuction(next) {
  if (!next || disposed) return

  const previous = auction.value
  const changed = previous?.id !== next.id

  if (!changed && Number(next.revision) < Number(previous.revision)) {
    return
  }

  if (changed) {
    joined.value = false
    winner.value = false
    activity.value = []
    finishPendingBid()
  }

  auction.value = next

  if (changed || previous?.status !== next.status) {
    addActivity(`Auction status: ${next.status}`)
  }

  if (
    next.highestAmount != null &&
    previous?.highestAmount !== next.highestAmount
  ) {
    addActivity(`Highest bid updated to ${money(next.highestAmount)}`)
  }

  const base = Number(next.highestAmount ?? next.startingPrice)

  if (Number.isFinite(base) && Number(bidAmount.value) <= base) {
    bidAmount.value = Number((base + 5).toFixed(2))
  }
}

async function loadProduct(id) {
  const version = ++productVersion

  product.value = null
  imageFailed.value = false

  if (!id) return

  try {
    const result = await productApi.getProductById(id)

    if (!disposed && version === productVersion) {
      product.value = result
    }
  } catch {
    if (!disposed && version === productVersion) {
      product.value = null
    }
  }
}

async function refresh() {
  if (loading.value || disposed) return

  loading.value = true

  try {
    const result = await (selectedId.value ? auctionApi.getById(selectedId.value) : auctionApi.getToday())

    if (!disposed) {
      applyAuction(result)
      error.value = ''
      await restoreParticipation()
    }
  } catch (err) {
    if (!disposed) {
      error.value = err.message || 'Unable to load auction.'
    }
  } finally {
    loading.value = false
  }
}

async function connectSocket() {
  const version = ++connectionVersion
  const oldClient = client

  client = null
  connected.value = false
  finishPendingBid()

  if (oldClient) await oldClient.deactivate()

  if (disposed || version !== connectionVersion || !auction.value?.id) {
    return
  }

  const id = auction.value.id
  const token = authStore.isAuthenticated ? authStore.accessToken : null

  const socket = new Client({
    brokerURL:
      process.env.VUE_APP_AUCTION_WS_URL ||
      'ws://localhost:8086/ws/auctions',

    connectHeaders: token
      ? { Authorization: `Bearer ${token}` }
      : {},

    reconnectDelay: 5000,
    connectionTimeout: 10000,
    heartbeatIncoming: 0,
    heartbeatOutgoing: 0,

    onConnect: () => {
      if (disposed || version !== connectionVersion) return

      connected.value = true

      socket.subscribe(`/topic/auctions/${id}`, message => {
        if (disposed || version !== connectionVersion) return

        try {
          applyAuction(JSON.parse(message.body))
        } catch {
          // REST refresh remains available.
        }
      })

      if (token) {
        socket.subscribe('/user/queue/auction-ack', message => {
          if (disposed || version !== connectionVersion) return

          try {
            const result = JSON.parse(message.body)

            if (result.requestId !== pendingRequest) return

            applyAuction(result.auction)
            finishPendingBid()

            ElMessage.success('Bid accepted successfully')
          } catch {
            finishPendingBid()
            refresh()
          }
        })

        socket.subscribe('/user/queue/auction-errors', message => {
          if (disposed || version !== connectionVersion) return

          finishPendingBid()

          try {
            const result = JSON.parse(message.body)
            ElMessage.error(result.message || 'Bid rejected')
          } catch {
            ElMessage.error('Bid rejected')
          }

          refresh()
        })
      }

      refresh()
    },

    onStompError: () => {
      if (version !== connectionVersion) return

      connected.value = false
      finishPendingBid()
    },

    onWebSocketClose: () => {
      if (version !== connectionVersion) return

      connected.value = false
      finishPendingBid()
    }
  })

  client = socket
  socket.activate()
}

async function joinAuction() {
  if (
    joining.value ||
    !eligible.value ||
    isOwner.value ||
    !accountStore.hasProfile ||
    !activeAuction.value
  ) return

  joining.value = true

  const version = sessionVersion
  const id = auction.value.id

  try {
    const result = await auctionApi.join(id)

    if (
      disposed ||
      version !== sessionVersion ||
      auction.value?.id !== id
    ) return

    if (result.auction) applyAuction(result.auction)

    joined.value = result.joined === true

    if (joined.value) {
      ElMessage.success(
        result.reason === 'ALREADY_JOINED'
          ? 'Participation verified'
          : 'You joined the auction'
      )
    } else {
      const messages = {
        FULL: 'All participant slots are occupied.',
        SELLER_CANNOT_JOIN: 'The product owner cannot participate.',
        ENTRY_CLOSED: 'Auction entry is closed.'
      }

      ElMessage.warning(
        messages[result.reason] || result.reason || 'Unable to join'
      )
    }

    await refresh()

  } catch (err) {
    if (!disposed && version === sessionVersion) {
      ElMessage.error(err.message || 'Unable to join auction')
    }
  } finally {
    if (version === sessionVersion) joining.value = false
  }
}

async function placeBid() {
  if (!canBid.value) return

  const id = auction.value.id
  const version = sessionVersion
  const amount = Number(bidAmount.value)

  try {
    await ElMessageBox.confirm(
      `Submit a bid of ${money(amount)}?`,
      'Confirm your bid',
      {
        confirmButtonText: 'Place bid',
        cancelButtonText: 'Cancel',
        type: 'warning'
      }
    )
  } catch {
    return
  }

  if (
    disposed ||
    version !== sessionVersion ||
    auction.value?.id !== id ||
    !canBid.value ||
    !client?.connected
  ) return

  if (amount < minimumBid.value) {
    ElMessage.warning('The highest bid has changed. Enter a new amount.')
    return
  }

  pendingRequest = crypto.randomUUID()
  bidding.value = true

  try {
    client.publish({
      destination: `/app/auctions/${id}/bid`,
      headers: { 'content-type': 'application/json' },
      body: JSON.stringify({
        requestId: pendingRequest,
        amount
      })
    })

    bidTimer = setTimeout(() => {
      finishPendingBid()

      ElMessage.warning(
        'Bid confirmation timed out. Refresh before bidding again.'
      )

      refresh()
    }, 10000)

  } catch {
    finishPendingBid()
    ElMessage.error('Unable to submit bid')
  }
}

function goToLogin() {
  router.push({
    name: 'login',
    query: { redirect: '/auction' }
  })
}

watch(
  () => auction.value?.productId,
  id => loadProduct(id)
)

watch(
  () => auction.value?.id,
  () => connectSocket()
)

watch(
  () => authStore.sessionVersion,
  async () => {
    sessionVersion++
    joined.value = false
    winner.value = false
    joining.value = false

    finishPendingBid()

    connectSocket()

    if (authStore.isAuthenticated) {
      await accountStore.fetchProfile()
      await restoreParticipation()
    }
  }
)

onMounted(async () => {
  if (authStore.isAuthenticated && !accountStore.hasProfile) {
    accountStore.fetchProfile()
  }

  await refresh()

  if (disposed) return

  clockTimer = setInterval(() => {
    now.value = Date.now()
  }, 1000)

  refreshTimer = setInterval(refresh, 5000)
})

onBeforeUnmount(() => {
  disposed = true
  connectionVersion++
  productVersion++
  sessionVersion++

  clearInterval(clockTimer)
  clearInterval(refreshTimer)

  finishPendingBid()

  if (client) client.deactivate()
})
</script>

<style scoped>
.auction-page {
  max-width: 1320px;
  margin: 0 auto;
  padding: 32px 24px 64px;
  color: var(--tx-text-primary);
}

.auction-hero {
  padding: 48px 40px;
  border-radius: 22px;
  background: var(--tx-accent);
  color: #fff;
  margin-bottom: 32px;
}

.eyebrow {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 2px;
}

.auction-hero h1 {
  font-family: var(--tx-font-heading);
  font-size: clamp(28px, 4vw, 48px);
  margin: 14px 0;
  font-weight: 600;
}

.auction-hero p {
  margin: 0;
  opacity: .9;
}

.section-heading {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 22px;
  gap: 16px;
}

.section-heading h2,
.auction-panel h2,
.auction-rules h2 {
  font-family: var(--tx-font-heading);
  margin: 8px 0;
}

.section-heading p {
  margin: 0;
  color: var(--tx-text-muted);
}

.status-badge {
  padding: 9px 16px;
  border-radius: 24px;
  background: var(--tx-surface);
  font-size: 13px;
  font-weight: 600;
}

.status-badge.bidding,
.status-badge.joining {
  background: #e4eddf;
  color: var(--tx-success);
}

.status-badge.cancelled {
  background: #f4dfdc;
  color: var(--tx-danger);
}

.auction-grid {
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  gap: 24px;
  margin-top: 20px;
  align-items: start;
}

.auction-panel {
  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
  border-radius: 18px;
  padding: 28px;
}

.product-panel {
  overflow: hidden;
  padding: 0;
}

.product-image {
  aspect-ratio: 4 / 3;
  background: var(--tx-surface);
  overflow: hidden;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.image-placeholder {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: var(--tx-text-muted);
}

.product-content {
  padding: 28px;
}

.product-content p {
  color: var(--tx-text-muted);
  line-height: 1.8;
  overflow-wrap: anywhere;
}

.product-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin: 24px 0;
}

.product-meta span {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.details-link {
  color: var(--tx-action);
  font-weight: 600;
}

.bidding-panel {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.connection-line {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--tx-text-muted);
}

.connection-dot {
  width: 9px;
  height: 9px;
  border-radius: 50%;
  background: var(--tx-danger);
}

.connection-dot.online {
  background: var(--tx-success);
}

.price-section,
.countdown-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.price-section span,
.countdown-section span,
.capacity-heading,
.bid-label {
  font-size: 14px;
  color: var(--tx-text-muted);
}

.price-section strong {
  font-size: 42px;
  color: var(--tx-action);
  font-variant-numeric: tabular-nums;
}

.price-section small {
  color: var(--tx-text-muted);
}

.countdown-section {
  padding: 20px;
  background: var(--tx-background);
  border-radius: 12px;
}

.countdown-section strong {
  font-size: 30px;
  letter-spacing: 3px;
  font-variant-numeric: tabular-nums;
}

.capacity-heading {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.capacity-track {
  height: 9px;
  background: var(--tx-surface);
  border-radius: 20px;
  overflow: hidden;
}

.capacity-fill {
  height: 100%;
  background: var(--tx-accent);
  transition: width .3s;
}

.primary-button,
.secondary-button {
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
  padding: 15px;
  border-radius: 10px;
  font: inherit;
  font-weight: 600;
  cursor: pointer;
}

.primary-button {
  background: var(--tx-action);
  color: var(--tx-on-action);
  border: none;
}

.primary-button:hover:not(:disabled) {
  background: var(--tx-action-hover);
}

.primary-button:disabled {
  opacity: .5;
  cursor: not-allowed;
}

.secondary-button {
  border: 1px solid var(--tx-border);
  background: transparent;
  color: var(--tx-text-primary);
}

.joined-message {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--tx-success);
  font-size: 14px;
}

.bid-input {
  width: 100%;
}

.bid-hint,
.muted {
  color: var(--tx-text-muted);
  font-size: 13px;
}

.auction-notice {
  padding: 18px;
  border-radius: 10px;
  background: var(--tx-surface);
  line-height: 1.6;
}

.activity-panel {
  margin-top: 24px;
}

.activity-row {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 0;
  border-bottom: 1px solid var(--tx-border);
  font-size: 14px;
}

.activity-row small {
  color: var(--tx-text-muted);
  white-space: nowrap;
}

.auction-rules {
  background: var(--tx-surface);
  padding: 30px;
  border-radius: 18px;
  margin-top: 24px;
}

.rules-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  margin-top: 24px;
}

.rules-grid svg {
  color: var(--tx-accent);
}

.rules-grid p {
  color: var(--tx-text-muted);
  line-height: 1.6;
  font-size: 14px;
}

.empty-state {
  text-align: center;
}

@media (max-width: 800px) {
  .auction-grid,
  .rules-grid {
    grid-template-columns: 1fr;
  }

  .auction-page {
    padding: 20px 14px 40px;
  }

  .auction-hero {
    padding: 30px 24px;
  }

  .auction-panel {
    padding: 20px;
  }

  .product-panel {
    padding: 0;
  }

  .price-section strong {
    font-size: 34px;
  }
}
</style>
