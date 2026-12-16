<template>

  <section class="history-section">

    <header class="history-header">

      <div>

        <span class="history-eyebrow">
          TETRAXCHANGE AUCTIONS
        </span>

        <h2>
          {{ tr('Auction Center', '拍卖中心') }}
        </h2>

        <p>
          {{ tr(
            'Explore past auctions and manage your participation.',
            '浏览历史拍卖并管理您的参与记录。'
          ) }}
        </p>

      </div>

      <el-button
        :loading="loading"
        @click="loadAll"
      >
        <RefreshCw :size="15" />

        {{ tr('Refresh', '刷新') }}

      </el-button>

    </header>

    <!-- PERSONAL STATISTICS -->

    <div
      v-if="authenticated"
      class="history-statistics"
    >

      <button
        v-for="stat in statisticCards"
        :key="stat.filter"
        type="button"
        class="history-stat-card"
        @click="changeTab(stat.filter)"
      >

        <component
          :is="stat.icon"
          :size="23"
        />

        <strong>{{ stat.value }}</strong>

        <span>{{ stat.label }}</span>

      </button>

    </div>

    <el-alert v-if="authenticated && statisticsError"
      :title="tr('Personal statistics are temporarily unavailable.', '个人统计暂时不可用。')"
      type="warning" :closable="false" />

    <!-- HISTORY TABS -->

    <nav
      class="history-tabs"
      :aria-label="tr('Auction filters', '拍卖筛选')"
    >

      <button
        v-for="tab in tabs"
        :key="tab.value"
        type="button"
        :class="{ active: activeTab === tab.value }"
        :aria-pressed="activeTab === tab.value"
        @click="changeTab(tab.value)"
      >

        {{ tab.label }}

      </button>

    </nav>

    <!-- ERROR -->

    <el-alert
      v-if="error"
      :title="error"
      type="error"
      :closable="false"
      show-icon
    />

    <!-- LOADING -->

    <el-skeleton
      v-if="loading"
      :rows="6"
      animated
    />

    <!-- EMPTY STATE -->

    <div
      v-else-if="!error && !items.length"
      class="history-empty"
    >

      <Gavel :size="42" />

      <h3>
        {{ tr('No auctions found', '暂无拍卖记录') }}
      </h3>

      <p>
        {{ tr(
          'Your auction records will appear here.',
          '您的拍卖记录将在此处显示。'
        ) }}
      </p>

    </div>

    <!-- AUCTION RECORDS -->

    <div
      v-else-if="!error"
      class="history-grid"
    >

      <article
        v-for="item in items"
        :key="item.id"
        class="history-card"
      >

        <div class="history-product">

          <div class="history-image">

            <img
              v-if="
                products[item.productId]?.imageId &&
                !failedImages[item.productId]
              "
              :src="mediaApi.getImageUrl(
                products[item.productId].imageId
              )"
              :alt="products[item.productId]?.name || ''"
              @error="failedImages[item.productId] = true"
            />

            <Package
              v-else
              :size="38"
            />

          </div>

          <div class="history-product-info">

            <span class="history-id">
              {{ tr('Auction', '拍卖') }} #{{ item.id }}
            </span>

            <h3>
              {{
                products[item.productId]?.name ||
                (
                  item.productId
                    ? tr('Product', '商品') + ' #' + item.productId
                    : tr('Auction item', '拍卖商品')
                )
              }}
            </h3>

            <span class="history-date">
              {{ item.auctionDate || '—' }}
            </span>

          </div>

          <span
            class="history-status"
            :class="statusClass(item)"
          >

            {{ resultLabel(item) }}

          </span>

        </div>

        <!-- PRICES -->

        <div class="history-prices">

          <div>

            <span>
              {{ tr('Starting price', '起拍价') }}
            </span>

            <strong>
              {{ money(item.startingPrice) }}
            </strong>

          </div>

          <div>

            <span>
              {{ tr('Highest bid', '最高出价') }}
            </span>

            <strong class="history-final-price">
              {{ money(item.highestAmount) }}
            </strong>

          </div>

        </div>

        <!-- PARTICIPANTS -->

        <div class="history-meta">

          <Users :size="16" />

          {{ item.joinedCount || 0 }}
          /
          {{ item.capacity || 0 }}

          {{ tr('participants', '位参与者') }}

        </div>

        <!-- PERSONAL INFORMATION -->

        <div
          v-if="activeTab !== 'PUBLIC'"
          class="history-personal"
        >

          <div>

            <span>
              {{ tr('My highest bid', '我的最高出价') }}
            </span>

            <strong>
              {{ money(item.myHighestBid) }}
            </strong>

          </div>

          <div>

            <span>
              {{ tr('My bids', '我的出价次数') }}
            </span>

            <strong>
              {{ item.myBidCount || 0 }}
            </strong>

          </div>

        </div>

        <!-- ACTIONS -->

        <footer class="history-actions">

          <button
            type="button"
            class="history-button secondary"
            @click="emit('select', item.id)"
          >

            {{ tr('View details', '查看详情') }}

            <ArrowRight :size="15" />

          </button>

          <button
            v-if="
              activeTab !== 'PUBLIC' &&
              Number(item.myBidCount) > 0
            "
            type="button"
            class="history-button secondary"
            @click="openBids(item)"
          >

            {{ tr('My bids', '我的出价') }}

          </button>

          <button
            v-if="Number(item.pendingCheckout) === 1"
            type="button"
            class="history-button primary"
            @click="emit('select', item.id)"
          >

            <Truck :size="16" />

            {{ tr('Complete checkout', '完成结算') }}

          </button>

        </footer>

      </article>

    </div>

    <!-- PAGINATION -->

    <el-pagination
      v-if="total > pageSize"
      :current-page="page"
      :page-size="pageSize"
      :total="total"
      layout="prev, pager, next"
      @current-change="changePage"
    />

    <!-- PERSONAL BID HISTORY DIALOG -->

    <el-dialog align-center append-to-body
      v-model="bidsVisible"
      :title="tr('My bid history', '我的出价记录')"
      width="min(560px, 94vw)"
      @closed="clearBids"
    >

      <el-alert
        v-if="bidsError"
        :title="bidsError"
        type="error"
        :closable="false"
      />

      <el-skeleton
        v-if="bidsLoading"
        :rows="4"
        animated
      />

      <el-empty
        v-else-if="!bidsError && !bids.length"
        :description="tr('No bids found', '暂无出价记录')"
      />

      <div
        v-else-if="!bidsError"
        class="personal-bids"
      >

        <div
          v-for="bid in bids"
          :key="bid.id"
          class="personal-bid"
        >

          <div>

            <strong>
              {{ money(bid.amount) }}
            </strong>

            <span>
              {{ formatDate(bid.createdAt) }}
            </span>

          </div>

          <Gavel :size="19" />

        </div>

      </div>

      <el-pagination
        v-if="bidsTotal > bidsPageSize"
        :current-page="bidsPage"
        :page-size="bidsPageSize"
        :total="bidsTotal"
        layout="prev, pager, next"
        @current-change="changeBidsPage"
      />

    </el-dialog>

  </section>

</template>

<script setup>

import {
  ref,
  computed,
  watch,
  onMounted,
  onBeforeUnmount
} from 'vue'

import { useI18n } from 'vue-i18n'

import {
  Gavel,
  Trophy,
  Users,
  Clock3,
  Package,
  Truck,
  ArrowRight,
  RefreshCw,
  XCircle
} from 'lucide-vue-next'

import { useAuthStore } from '@/features/auth/stores/authStore'
import { productApi } from '@/features/product/api/productApi'
import { mediaApi } from '@/features/media/api/mediaApi'

import { auctionApi } from '../api/auctionApi'

const emit = defineEmits(['select'])

const authStore = useAuthStore()

const { locale } = useI18n()

const tr = (en, zh) =>
  locale.value === 'zh-CN' ? zh : en

// ==========================================
// STATE
// ==========================================

const authenticated = computed(
  () => authStore.isAuthenticated
)

const activeTab = ref('PUBLIC')

const items = ref([])
const products = ref({})
const failedImages = ref({})

const loading = ref(false)
const error = ref('')

const page = ref(1)
const pageSize = 12
const total = ref(0)

const statisticsError = ref(false)
const statistics = ref({
  participated: 0,
  won: 0,
  lost: 0,
  pendingCheckout: 0
})

const bidsVisible = ref(false)
const bidsLoading = ref(false)
const bidsError = ref('')
const bids = ref([])
const bidsAuctionId = ref(null)
const bidsPage = ref(1)
const bidsPageSize = 20
const bidsTotal = ref(0)

let listVersion = 0
let statisticsVersion = 0
let bidsVersion = 0
let disposed = false

// ==========================================
// TABS AND STATISTICS
// ==========================================

const tabs = computed(() => {

  const result = [
    {
      value: 'PUBLIC',
      label: tr('Auction history', '拍卖历史')
    }
  ]

  if (authenticated.value) {

    result.push(
      {
        value: 'ALL',
        label: tr('My auctions', '我的拍卖')
      },
      {
        value: 'WON',
        label: tr('My winnings', '我的竞拍成功记录')
      },
      {
        value: 'LOST',
        label: tr('Lost auctions', '未竞拍成功')
      },
      {
        value: 'PENDING',
        label: tr('Pending checkout', '待结算')
      }
    )

  }

  return result

})

const statisticCards = computed(() => [

  {
    filter: 'ALL',
    icon: Users,
    label: tr('Participated', '已参与'),
    value: statisticsError.value ? '—' : (statistics.value.participated ?? 0)
  },

  {
    filter: 'WON',
    icon: Trophy,
    label: tr('Won', '竞拍成功'),
    value: statisticsError.value ? '—' : (statistics.value.won ?? 0)
  },

  {
    filter: 'LOST',
    icon: XCircle,
    label: tr('Lost', '竞拍失败'),
    value: statisticsError.value ? '—' : (statistics.value.lost ?? 0)
  },

  {
    filter: 'PENDING',
    icon: Clock3,
    label: tr('Pending checkout', '待结算'),
    value: statisticsError.value ? '—' : (statistics.value.pendingCheckout ?? 0)
  }

])

// ==========================================
// FORMATTING
// ==========================================

function money(value) {

  if (
    value === null ||
    value === undefined ||
    !Number.isFinite(Number(value))
  ) {
    return '—'
  }

  return new Intl.NumberFormat(
    locale.value === 'zh-CN' ? 'zh-CN' : 'en-US',
    {
      style: 'currency',
      currency: 'CNY'
    }
  ).format(Number(value))

}

function formatDate(value) {

  if (!value) return '—'

  let timestamp = String(value)

  if (!/(Z|[+-]\d{2}:\d{2})$/.test(timestamp)) {
    timestamp = timestamp.replace(' ', 'T') + 'Z'
  }

  const date = new Date(timestamp)

  if (Number.isNaN(date.getTime())) return value

  return date.toLocaleString(
    locale.value === 'zh-CN' ? 'zh-CN' : 'en-US'
  )

}

function resultLabel(item) {

  if (Number(item.pendingCheckout) === 1) {
    return tr('Awaiting checkout', '待结算')
  }

  const labels = {

    WON: tr('Won', '竞拍成功'),

    LOST: tr('Lost', '竞拍失败'),

    NO_WINNER: tr('No winner', '无获胜者'),

    ACTIVE: tr('Active', '进行中'),

    SCHEDULED: tr('Scheduled', '已安排'),

    JOINING: tr('Joining', '报名中'),

    BIDDING: tr('Bidding', '竞价中'),

    SETTLING: tr('Awaiting checkout', '待结算'),

    COMPLETED: tr('Completed', '已完成'),

    FINISHED: tr('Finished', '已结束'),

    CANCELLED: tr('Cancelled', '已取消')

  }

  return labels[item.result || item.status] ||
    item.status

}

function statusClass(item) {

  if (Number(item.pendingCheckout) === 1) {
    return 'pending'
  }

  if (item.result === 'WON') {
    return 'won'
  }

  if (
    item.result === 'LOST' ||
    item.status === 'CANCELLED'
  ) {
    return 'closed'
  }

  return 'neutral'

}

// ==========================================
// PRODUCT INFORMATION
// ==========================================

async function loadProducts(records, version) {

  const ids = [
    ...new Set(
      records
        .map(item => item.productId)
        .filter(Boolean)
    )
  ]

  await Promise.allSettled(

    ids.map(async id => {

      if (products.value[id]) return

      const result = await productApi.getProductById(id)

      if (
        !disposed &&
        version === listVersion
      ) {

        products.value[id] = result

      }

    })

  )

}

// ==========================================
// LOAD AUCTION RECORDS
// ==========================================

async function loadHistory() {

  const version = ++listVersion

  const session = authStore.sessionVersion

  const filter = activeTab.value

  loading.value = true
  error.value = ''

  items.value = []

  try {

    const result = filter === 'PUBLIC'

      ? await auctionApi.history(
          page.value,
          pageSize
        )

      : await auctionApi.myHistory(
          filter,
          page.value,
          pageSize
        )

    if (
      disposed ||
      version !== listVersion ||
      session !== authStore.sessionVersion
    ) {
      return
    }

    items.value = Array.isArray(result?.items)
      ? result.items
      : []

    total.value = Number(result?.total || 0)
    const lastPage = Math.max(1, Math.ceil(total.value / pageSize))
    if (page.value > lastPage) {
      page.value = lastPage
      return loadHistory()
    }

    void loadProducts(items.value, version)

  } catch (err) {

    if (
      !disposed &&
      version === listVersion &&
      session === authStore.sessionVersion
    ) {

      error.value = err.message ||
        tr(
          'Unable to load auction history.',
          '无法加载拍卖历史。'
        )

    }

  } finally {

    if (
      !disposed &&
      version === listVersion
    ) {

      loading.value = false

    }

  }

}

async function loadStatistics() {

  const version = ++statisticsVersion

  const session = authStore.sessionVersion

  if (!authenticated.value) return

  try {

    const result = await auctionApi.myStatistics()

    if (
      !disposed &&
      version === statisticsVersion &&
      session === authStore.sessionVersion
    ) {

      statistics.value = result || {}
      statisticsError.value = false

    }

  } catch {

    if (!disposed && version === statisticsVersion && session === authStore.sessionVersion) {
      statisticsError.value = true
    }

  }

}

async function loadAll() {

  await Promise.allSettled([
    loadHistory(),
    loadStatistics()
  ])

}

function changeTab(filter) {

  if (
    filter !== 'PUBLIC' &&
    !authenticated.value
  ) {
    return
  }

  activeTab.value = filter
  total.value = 0
  page.value = 1

  loadAll()

}

function changePage(value) {

  page.value = value

  loadHistory()

}

// ==========================================
// PERSONAL BID HISTORY
// ==========================================

async function loadBids() {

  if (
    !authenticated.value ||
    !bidsAuctionId.value
  ) {
    return
  }

  const version = ++bidsVersion

  const session = authStore.sessionVersion

  bidsLoading.value = true
  bidsError.value = ''
  bids.value = []

  try {

    const result = await auctionApi.myBids(
      bidsAuctionId.value,
      bidsPage.value,
      bidsPageSize
    )

    if (
      disposed ||
      version !== bidsVersion ||
      session !== authStore.sessionVersion
    ) {
      return
    }

    bids.value = result?.items || []

    bidsTotal.value = Number(result?.total || 0)

  } catch (err) {

    if (
      !disposed &&
      version === bidsVersion &&
      session === authStore.sessionVersion
    ) {

      bidsError.value = err.message ||
        tr(
          'Unable to load bid history.',
          '无法加载出价记录。'
        )

    }

  } finally {

    if (
      !disposed &&
      version === bidsVersion
    ) {

      bidsLoading.value = false

    }

  }

}

function openBids(item) {

  bidsAuctionId.value = item.id
  bidsPage.value = 1
  bidsTotal.value = 0
  bidsVisible.value = true

  loadBids()

}

function changeBidsPage(value) {

  bidsPage.value = value

  loadBids()

}

function clearBids() {

  bidsVersion++

  bidsVisible.value = false
  bidsLoading.value = false
  bidsError.value = ''
  bidsAuctionId.value = null
  bids.value = []
  bidsTotal.value = 0

}

// ==========================================
// AUTHENTICATION SESSION
// ==========================================

watch(
  () => authStore.sessionVersion,

  () => {

    listVersion++
    statisticsVersion++

    items.value = []
    products.value = {}
    failedImages.value = {}
    error.value = ''
    total.value = 0

    statisticsError.value = false
    statistics.value = {
      participated: 0,
      won: 0,
      lost: 0,
      pendingCheckout: 0
    }

    clearBids()

    activeTab.value = 'PUBLIC'
    page.value = 1

    loadAll()

  },

  { flush: 'sync' }
)

onMounted(loadAll)

onBeforeUnmount(() => {

  disposed = true

  listVersion++
  statisticsVersion++
  bidsVersion++

})

// Allow AuctionView to refresh history after checkout.

defineExpose({
  reload: loadAll
})

</script>

<style scoped>

.history-section {
  display: grid;
  gap: 24px;
  margin: 32px 0;
  padding: 28px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg, 17px);
  background: var(--tx-surface-white);
  color: var(--tx-text-primary);
}

.history-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 16px;
}

.history-eyebrow {
  color: var(--tx-action);
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 2px;
}

.history-header h2 {
  margin: 8px 0;
  font-size: clamp(24px, 4vw, 36px);
  color: var(--tx-text-primary);
}

.history-header p {
  margin: 0;
  color: var(--tx-text-muted);
  line-height: 1.6;
}

/* STATISTICS */

.history-statistics {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
}

.history-stat-card {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 10px;
  padding: 20px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg, 17px);
  background: var(--tx-surface-white);
  color: var(--tx-text-primary);
  cursor: pointer;
  text-align: left;
}

.history-stat-card:hover {
  border-color: var(--tx-action);
}

.history-stat-card svg {
  color: var(--tx-action);
}

.history-stat-card strong {
  font-size: 28px;
}

.history-stat-card span {
  color: var(--tx-text-muted);
  font-size: 12px;
}

/* TABS */

.history-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 9px;
}

.history-tabs button {
  padding: 11px 16px;
  border: 1px solid var(--tx-border);
  border-radius: 30px;
  background: transparent;
  color: var(--tx-text-primary);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
}

.history-tabs button.active {
  border-color: var(--tx-action);
  background: var(--tx-action);
  color: var(--tx-action-text, #fff);
}

/* AUCTION CARDS */

.history-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.history-card {
  display: grid;
  gap: 16px;
  padding: 20px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg, 17px);
  background: var(--tx-surface-white);
  min-width: 0;
}

.history-product {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.history-image {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 76px;
  height: 76px;
  flex-shrink: 0;
  overflow: hidden;
  border-radius: var(--tx-radius-md, 10px);
  background: var(--tx-surface-raised, transparent);
  color: var(--tx-action);
}

.history-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.history-product-info {
  flex: 1;
  min-width: 120px;
  overflow-wrap: anywhere;
}

.history-product-info h3 {
  margin: 5px 0;
  font-size: 15px;
  color: var(--tx-text-primary);
}

.history-id,
.history-date {
  color: var(--tx-text-muted);
  font-size: 11px;
}

/* STATUS */

.history-status {
  padding: 6px 10px;
  border: 1px solid var(--tx-border);
  border-radius: 20px;
  font-size: 11px;
  font-weight: 600;
}

.history-status.won {
  color: var(--tx-success, var(--tx-action));
  border-color: var(--tx-success, var(--tx-action));
}

.history-status.pending {
  color: var(--tx-warning, var(--tx-action));
  border-color: var(--tx-warning, var(--tx-action));
}

.history-status.closed {
  color: var(--tx-text-muted);
}

.history-status.neutral {
  color: var(--tx-action);
}

/* PRICE INFORMATION */

.history-prices,
.history-personal {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  padding: 15px 0;
  border-top: 1px solid var(--tx-border);
}

.history-prices > div,
.history-personal > div {
  display: flex;
  flex-direction: column;
  gap: 7px;
}

.history-prices span,
.history-personal span {
  color: var(--tx-text-muted);
  font-size: 12px;
}

.history-prices strong {
  font-size: 19px;
}

.history-final-price {
  color: var(--tx-price, var(--tx-text-primary));
}

.history-meta {
  display: flex;
  align-items: center;
  gap: 7px;
  color: var(--tx-text-muted);
  font-size: 12px;
}

/* ACTIONS */

.history-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 9px;
  padding-top: 14px;
  border-top: 1px solid var(--tx-border);
}

.history-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 7px;
  padding: 11px 14px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-md, 10px);
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
}

.history-button.secondary {
  background: transparent;
  color: var(--tx-action);
}

.history-button.primary {
  background: var(--tx-action);
  border-color: var(--tx-action);
  color: var(--tx-action-text, #fff);
}

.history-button:hover {
  opacity: 0.85;
}

.history-button:focus-visible,
.history-tabs button:focus-visible,
.history-stat-card:focus-visible {
  outline: 2px solid var(--tx-action);
  outline-offset: 3px;
}

/* EMPTY STATE */

.history-empty {
  display: grid;
  justify-items: center;
  gap: 12px;
  padding: 45px 20px;
  color: var(--tx-text-muted);
  text-align: center;
}

.history-empty svg {
  color: var(--tx-action);
}

.history-empty h3,
.history-empty p {
  margin: 0;
}

/* BID HISTORY */

.personal-bids {
  display: grid;
  gap: 12px;
}

.personal-bid {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 15px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-md, 10px);
}

.personal-bid > div {
  display: grid;
  gap: 6px;
}

.personal-bid strong {
  color: var(--tx-price, var(--tx-text-primary));
  font-size: 18px;
}

.personal-bid span {
  color: var(--tx-text-muted);
  font-size: 12px;
}

.personal-bid svg {
  color: var(--tx-action);
}

/* RESPONSIVE */

@media (max-width: 900px) {

  .history-statistics {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .history-grid {
    grid-template-columns: 1fr;
  }

}

@media (max-width: 520px) {

  .history-section {
    padding: 16px;
  }

  .history-stat-card {
    padding: 14px;
  }

  .history-card {
    padding: 14px;
  }

  .history-tabs button {
    padding: 9px 12px;
    font-size: 11px;
  }

}

</style>