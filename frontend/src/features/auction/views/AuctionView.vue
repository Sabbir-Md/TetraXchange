<template>
  <main class="auction-page">

    <!-- PREMIUM AUCTION HERO -->

    <section class="auction-hero">

      <div class="hero-grid"></div>
      <div class="hero-orb hero-orb-one"></div>
      <div class="hero-orb hero-orb-two"></div>

      <div class="hero-content">

        <div class="hero-eyebrow">
          <Gavel :size="16" />
          TETRAXCHANGE AUCTIONS
        </div>

        <h1>
          {{ tr('Discover. Bid.', '发现。竞价。') }}
          <span>
            {{ tr('Make it yours.', '让它属于你。') }}
          </span>
        </h1>

        <p>
          {{ tr(
            'Discover exceptional products, participate in exclusive auctions and compete for your next great find.',
            '发现优质商品，参与专属拍卖，竞得您的心仪好物。'
          ) }}
        </p>

        <div class="hero-actions">

          <button
            class="hero-primary"
            @click="scrollToSchedule"
          >
            {{ tr('Explore auctions', '探索拍卖') }}
            <ArrowDown :size="17" />
          </button>

          <button type="button" class="hero-secondary" @click="scrollToHistory">
            <Trophy :size="17" />
            {{ authStore.isAuthenticated
              ? tr('My auctions & history', '我的拍卖与历史')
              : tr('Auction history', '拍卖历史') }}
          </button>

          <button
            v-if="authStore.role === 'SELLER'"
            class="hero-secondary"
            @click="scrollToRequest"
          >
            <Gavel :size="17" />
            {{ tr('Request an auction', '申请拍卖') }}
          </button>

        </div>

        <div class="hero-features">

          <span>
            <ShieldCheck :size="17" />
            {{ tr('Admin approved', '管理员审核') }}
          </span>

          <span>
            <Users :size="17" />
            {{ tr('Limited participants', '限量参与') }}
          </span>

          <span>
            <Truck :size="17" />
            {{ tr('Cash on delivery', '货到付款') }}
          </span>

        </div>

      </div>

      <div class="hero-art" aria-hidden="true">

        <div class="art-ring ring-one"></div>
        <div class="art-ring ring-two"></div>
        <div class="art-ring ring-three"></div>

        <div class="art-card">

          <div class="art-icon">
            <Gavel :size="105" :stroke-width="1.2" />
          </div>

          <div class="art-divider"></div>

          <span>THE AUCTION EXPERIENCE</span>

          <strong>
            {{ tr('Every bid matters.', '每一次出价都重要。') }}
          </strong>

        </div>

        <div class="floating-icon floating-trophy">
          <Trophy :size="28" />
        </div>

        <div class="floating-icon floating-shield">
          <ShieldCheck :size="26" />
        </div>

      </div>

    </section>


    <!-- AUCTION MANAGEMENT -->

    <div ref="scheduleSection" class="schedule-anchor">

      <AuctionManagement
        :role="authStore.role"
        @select="selectAuction"
      />

    </div>


    <!-- AUCTION HISTORY -->
    <div ref="historySection" class="auction-history-anchor">
      <AuctionHistory ref="auctionHistoryRef" @select="selectAuction" />
    </div>

    <!-- AUCTION DETAILS -->

    <section
      ref="detailSection"
      class="auction-details"
    >

      <div
        v-if="loading && !auction"
        class="auction-panel"
      >
        <el-skeleton :rows="6" animated />
      </div>


      <!-- EMPTY STATE -->

      <div
        v-else-if="!auction"
        class="auction-panel empty-state"
      >

        <div class="empty-icon">
          <Gavel :size="38" />
        </div>

        <h2>
          {{ tr('No active auction', '暂无进行中的拍卖') }}
        </h2>

        <p>
          {{ error || tr(
            'New auctions will become available after approval and scheduling.',
            '新的拍卖将在审核和安排时间后开放。'
          ) }}
        </p>

        <button
          class="secondary-button empty-refresh"
          @click="refresh"
        >
          <RefreshCw :size="16" />
          {{ tr('Refresh auctions', '刷新拍卖') }}
        </button>

      </div>


      <template v-else>

        <!-- SECTION HEADING -->

        <div class="section-heading">

          <div>

            <span class="eyebrow">
              {{ tr('AUCTION EXPERIENCE', '拍卖体验') }}
            </span>

            <h2>
              {{ tr('Auction details', '拍卖详情') }}
            </h2>

            <p>
              {{ tr('Auction', '拍卖') }}
              #{{ auction.id }}
              · {{ auction.auctionDate }}
            </p>

          </div>

          <span
            class="status-badge"
            :class="auction.status.toLowerCase()"
          >
            <span class="status-dot"></span>
            {{ statusLabel }}
          </span>

        </div>

        <el-alert
          v-if="error"
          :title="error"
          type="error"
          show-icon
          :closable="false"
          class="auction-error"
        />


        <div class="auction-grid">

          <!-- PRODUCT SHOWCASE -->

          <section class="auction-panel product-panel">

            <div class="product-image">

              <div class="image-badge">
                <Gavel :size="14" />
                {{ tr('Auction listing', '拍卖商品') }}
              </div>

              <img
                v-if="product && product.imageId && !imageFailed"
                :src="mediaApi.getImageUrl(product.imageId)"
                :alt="product.name"
                @error="imageFailed = true"
              />

              <div v-else class="image-placeholder">

                <Package :size="64" :stroke-width="1.2" />

                <p>
                  {{ product
                    ? tr('Image unavailable', '暂无图片')
                    : tr('Product information unavailable', '暂无商品信息') }}
                </p>

              </div>

            </div>

            <div class="product-content">

              <span class="eyebrow">

                {{ product?.category ||
                   tr('Featured auction item', '精选拍卖商品') }}

              </span>

              <h2>
                {{ product?.name ||
                   tr('Auction product', '拍卖商品') }}
              </h2>

              <p>
                {{ product?.description ||
                   tr('Product information will appear here when available.', '商品信息将在可用时显示。') }}
              </p>

              <div v-if="product" class="listing-price">

                <span>
                  {{ tr('Original listing price', '原商品价格') }}
                </span>

                <strong>{{ money(product.price) }}</strong>

              </div>

              <div class="product-meta">

                <span>
                  <Truck :size="18" />
                  {{ tr('Cash on delivery', '货到付款') }}
                </span>

                <span>
                  <ShieldCheck :size="18" />
                  {{ tr('Admin approved auction', '管理员审核拍卖') }}
                </span>

              </div>

              <router-link
                v-if="product"
                :to="{
                  name: 'product-details',
                  params: { id: product.id }
                }"
                class="details-link"
              >
                {{ tr('View product details', '查看商品详情') }}
                <ArrowRight :size="17" />
              </router-link>

            </div>

          </section>


          <!-- LIVE BIDDING PANEL -->

          <section class="auction-panel bidding-panel">

            <div class="bidding-header">

              <div>
                <span class="eyebrow">
                  {{ tr('AUCTION ROOM', '拍卖大厅') }}
                </span>

                <h2>
                  {{ tr('Bidding room', '竞价大厅') }}
                </h2>
              </div>

              <div
                class="connection-line"
                :class="{ 'is-connected': connected }"
              >

                <span
                  class="connection-dot"
                  :class="{ online: connected }"
                ></span>

                {{ connected
                  ? tr('Connected', '已连接')
                  : tr('Offline', '离线') }}

              </div>

            </div>


            <!-- CURRENT PRICE -->

            <div class="price-section">

              <div class="price-heading">

                <span>
                  {{ auction.highestAmount == null
                    ? tr('Starting bid', '起拍价')
                    : tr('Current highest bid', '当前最高出价') }}
                </span>

                <Gavel :size="22" />

              </div>

              <strong>
                {{ money(
                  auction.highestAmount ??
                  auction.startingPrice
                ) }}
              </strong>

              <small>
                {{ tr('Starting price', '起拍价') }}:
                {{ money(auction.startingPrice) }}
              </small>

            </div>


            <!-- COUNTDOWN -->

            <div class="countdown-section">

              <div class="countdown-heading">

                <Clock3 :size="18" />
                {{ countdownLabel }}

              </div>

              <div class="countdown-digits">

                <div
                  v-for="(unit, index) in countdownParts"
                  :key="index"
                  class="countdown-unit"
                >

                  <strong>{{ unit }}</strong>

                  <small>
                    {{ [
                      tr('Hours', '小时'),
                      tr('Minutes', '分钟'),
                      tr('Seconds', '秒')
                    ][index] }}
                  </small>

                </div>

              </div>

            </div>


            <!-- PARTICIPANT CAPACITY -->

            <div class="capacity-section">

              <div class="capacity-heading">

                <span>
                  <Users :size="18" />
                  {{ tr('Participants', '参与人数') }}
                </span>

                <strong>
                  {{ auction.joinedCount }} /
                  {{ auction.capacity }}
                </strong>

              </div>

              <div class="capacity-track">

                <div
                  class="capacity-fill"
                  :style="{ width: capacityPercent + '%' }"
                ></div>

              </div>

              <div class="capacity-footer">

                <span>
                  {{ tr('Minimum 5 participants', '至少5名参与者') }}
                </span>

                <span>
                  {{ Math.max(
                    0,
                    auction.capacity - auction.joinedCount
                  ) }}
                  {{ tr('slots remaining', '剩余名额') }}
                </span>

              </div>

            </div>


            <!-- OWNER RESTRICTION -->

            <el-alert
              v-if="isOwner"
              :title="tr(
                'You cannot bid on your own product.',
                '您不能对自己的商品出价。'
              )"
              type="info"
              :closable="false"
              show-icon
            />


            <!-- PARTICIPATION CONTROLS -->

            <template v-if="activeAuction">

              <button
                v-if="!authStore.isAuthenticated"
                class="primary-button"
                @click="goToLogin"
              >
                {{ tr('Sign in to participate', '登录后参与') }}
                <ArrowRight :size="18" />
              </button>

              <button
                v-else-if="accountStore.profileMissing"
                class="primary-button"
                @click="$router.push({ name: 'create-profile' })"
              >
                {{ tr('Complete your profile', '完善个人资料') }}
              </button>

              <template v-else-if="eligible && !isOwner">

                <button
                  v-if="!joined"
                  class="primary-button"
                  :disabled="joining || !accountStore.hasProfile"
                  @click="joinAuction"
                >

                  <Users :size="18" />

                  {{ joining
                    ? tr('Checking participation...', '正在检查参与资格……')
                    : auction.status === 'BIDDING'
                      ? tr('Verify participation', '验证参与资格')
                      : tr('Join auction', '参加拍卖') }}

                </button>

                <div v-if="joined" class="joined-message">

                  <CheckCircle :size="19" />

                  {{ tr(
                    'You have joined this auction.',
                    '您已参加此拍卖。'
                  ) }}

                </div>


                <!-- BID FORM -->

                <div
                  v-if="joined && auction.status === 'BIDDING'"
                  class="bid-form"
                >

                  <label class="bid-label">
                    {{ tr('Your bid amount (CNY)', '您的出价（元）') }}
                  </label>

                  <el-input-number
                    v-model="bidAmount"
                    :min="0.01"
                    :max="9999999999.99"
                    :precision="2"
                    :step="0.01"
                    controls-position="right"
                    size="large"
                    class="bid-input"
                  />

                  <div class="quick-bids">

                    <button
                      v-for="increment in [5, 10, 20]"
                      :key="increment"
                      :disabled="bidding"
                      @click="increaseBid(increment)"
                    >
                      +¥{{ increment }}
                    </button>

                  </div>

                  <small class="bid-hint">

                    {{ tr('Minimum valid bid', '最低有效出价') }}:
                    {{ money(minimumBid) }}

                  </small>

                  <button
                    class="primary-button"
                    :disabled="!canBid"
                    @click="placeBid"
                  >

                    <Gavel :size="19" />

                    {{ bidding
                      ? tr('Submitting bid...', '正在提交出价……')
                      : tr('Place bid', '立即出价') }}

                  </button>

                  <small class="bid-hint">

                    {{ tr(
                      'Your bid must meet the minimum valid amount.',
                      '您的出价必须达到最低有效金额。'
                    ) }}

                  </small>

                </div>

                <p v-else-if="joined" class="muted">

                  {{ tr(
                    'Waiting for the bidding session to begin.',
                    '正在等待竞价开始。'
                  ) }}

                </p>

              </template>

            </template>


            <!-- AUCTION STATUS AND WINNER CHECKOUT -->

            <div
              v-else
              class="auction-notice"
              :class="{
                'winner-notice':
                  winner && auction.status === 'SETTLING'
              }"
            >

              <template
                v-if="winner && auction.status === 'SETTLING'"
              >

                <div class="winner-icon">
                  <Trophy :size="32" />
                </div>

                <h3>
                  {{ tr('Congratulations! You won.', '恭喜！您赢得了拍卖。') }}
                </h3>

                <p>
                  {{ tr(
                    'Confirm your saved delivery address to create your cash-on-delivery order.',
                    '确认您的已保存收货地址以创建货到付款订单。'
                  ) }}
                </p>

                <div
                  v-if="auction.checkoutDeadline"
                  class="checkout-deadline"
                >

                  <Clock3 :size="16" />

                  {{ tr('Checkout deadline', '结算截止时间') }}:
                  {{ formatDate(auction.checkoutDeadline) }}

                </div>

                <div class="winner-address-section">

  <div class="winner-address-header">
    <h3>
      {{ tr('Delivery address', '收货地址') }}
    </h3>

    <button
      type="button"
      class="address-text-button"
      :disabled="checkingOut"
      @click="manageCheckoutAddresses"
    >
      {{ tr('Manage addresses', '管理地址') }}
    </button>
  </div>

  <!-- Loading state -->
  <div
    v-if="addressesLoading"
    class="checkout-address-state"
  >
    <RefreshCw
      :size="20"
      class="spinning"
    />

    <span>
      {{ tr('Loading saved addresses...', '正在加载收货地址……') }}
    </span>
  </div>

  <!-- Error state -->
  <div
    v-else-if="addressesError"
    class="checkout-address-state address-error"
  >
    <Info :size="20" />

    <span>{{ addressesError }}</span>

    <button
      type="button"
      class="address-text-button"
      @click="loadCheckoutAddresses"
    >
      {{ tr('Try again', '重试') }}
    </button>
  </div>

  <!-- No saved addresses -->
  <div
    v-else-if="!savedAddresses.length"
    class="checkout-address-state"
  >
    <Truck :size="28" />

    <strong>
      {{ tr('No saved delivery addresses', '暂无收货地址') }}
    </strong>

    <span>
      {{ tr(
        'Please add a delivery address before confirming your order.',
        '请先添加收货地址，再确认订单。'
      ) }}
    </span>

    <button
      type="button"
      class="secondary-button"
      @click="manageCheckoutAddresses"
    >
      {{ tr('Add delivery address', '添加收货地址') }}
    </button>
  </div>

  <!-- Saved address selection -->
  <div
    v-else
    class="checkout-address-list"
  >
    <label
      v-for="address in savedAddresses"
      :key="address.id"
      class="checkout-address-card"
      :class="{
        selected:
          String(checkoutAddress) === String(address.id)
      }"
    >
      <input
        v-model="checkoutAddress"
        type="radio"
        name="auction-delivery-address"
        :value="String(address.id)"
        :disabled="checkingOut"
      />

      <div class="checkout-address-content">

        <div class="checkout-recipient">

          <strong>
            {{ address.recipientName }}
          </strong>

          <span
            v-if="address.isDefault"
            class="checkout-default-tag"
          >
            {{ tr('Default', '默认') }}
          </span>

        </div>

        <span class="checkout-address-phone">
          {{ address.phoneNumber }}
        </span>

        <span class="checkout-address-line">
          {{ address.streetAddress }}
        </span>

        <span class="checkout-address-line">
          {{
            [
              address.district,
              address.city,
              address.province,
              address.postalCode,
              address.country
            ].filter(Boolean).join(', ')
          }}
        </span>

      </div>

    </label>

    <button
      type="button"
      class="address-text-button"
      :disabled="checkingOut"
      @click="manageCheckoutAddresses"
    >
      + {{ tr('Add another address', '添加其他地址') }}
    </button>

  </div>

  <!-- Payment method -->
  <div class="checkout-payment-method">

    <Truck :size="24" />

    <div>
      <strong>
        {{ tr('Cash on Delivery', '货到付款') }}
      </strong>

      <span>
        {{ tr(
          'Pay when you receive your product.',
          '收到商品后付款。'
        ) }}
      </span>
    </div>

    <CheckCircle :size="20" />

  </div>

</div>

                <button
  class="primary-button"
  :disabled="
    checkingOut ||
    addressesLoading ||
    !selectedCheckoutAddress
  "
  @click="checkoutWinner"
>

                  <Truck :size="18" />

                  {{ checkingOut
                    ? tr('Creating order...', '正在创建订单……')
                    : tr('Confirm COD order', '确认货到付款订单') }}

                </button>

              </template>

              <template v-else>

                <div class="notice-heading">
                  <Info :size="19" />
                  {{ statusLabel }}
                </div>

                <p>{{ statusMessage }}</p>

                <p v-if="auction.cancellationReason">
                  {{ auction.cancellationReason }}
                </p>

              </template>

            </div>

            <button
              class="secondary-button"
              :disabled="loading"
              @click="refresh"
            >
              <RefreshCw
                :size="16"
                :class="{ spinning: loading }"
              />

              {{ tr('Refresh auction status', '刷新拍卖状态') }}
            </button>

          </section>

        </div>


        <!-- LIVE ACTIVITY -->

        <section class="auction-panel activity-panel">

          <div class="activity-header">

            <div>

              <span class="eyebrow">
                {{ tr('REAL-TIME UPDATES', '实时更新') }}
              </span>

              <h2>
                {{ tr('Auction activity', '拍卖动态') }}
              </h2>

            </div>

            <Activity :size="25" />

          </div>

          <div
            v-if="!activity.length"
            class="activity-empty"
          >

            <Activity :size="30" />

            <p>
              {{ tr(
                'Auction updates will appear here.',
                '拍卖更新将在此处显示。'
              ) }}
            </p>

          </div>

          <div
            v-for="event in activity"
            :key="event.id"
            class="activity-row"
          >

            <div class="activity-event">

              <div class="activity-icon">
                <Activity :size="15" />
              </div>

              <span>{{ event.message }}</span>

            </div>

            <small>{{ event.time }}</small>

          </div>

        </section>

      </template>

    </section>


    <!-- AUCTION RULES -->

    <section class="auction-rules">

      <div class="rules-heading">

        <span class="eyebrow">
          {{ tr('HOW IT WORKS', '参与指南') }}
        </span>

        <h2>
          {{ tr('Your next great find starts here.', '您的下一件心仪好物从这里开始。') }}
        </h2>

        <p>
          {{ tr(
            'A simple and transparent auction experience.',
            '简单透明的拍卖体验。'
          ) }}
        </p>

      </div>

      <div class="rules-grid">

        <article class="rule-card">

          <span class="rule-number">01</span>

          <div class="rule-icon">
            <Users :size="28" />
          </div>

          <h3>{{ tr('Join the auction', '参加拍卖') }}</h3>

          <p>
            {{ tr(
              'Enter an approved auction during the registration window. At least five participants are required.',
              '在报名时间内参加已批准的拍卖，至少需要五名参与者。'
            ) }}
          </p>

        </article>

        <article class="rule-card">

          <span class="rule-number">02</span>

          <div class="rule-icon">
            <Gavel :size="28" />
          </div>

          <h3>{{ tr('Place your bid', '提交出价') }}</h3>

          <p>
            {{ tr(
              'Compete in real time during the five-minute bidding session.',
              '在五分钟的竞价时间内进行实时竞价。'
            ) }}
          </p>

        </article>

        <article class="rule-card">

          <span class="rule-number">03</span>

          <div class="rule-icon">
            <Trophy :size="28" />
          </div>

          <h3>{{ tr('Win and checkout', '赢得拍卖并结算') }}</h3>

          <p>
            {{ tr(
              'The highest valid bidder wins and confirms a delivery address for cash-on-delivery checkout.',
              '最高有效出价者获胜，并确认收货地址完成货到付款结算。'
            ) }}
          </p>

        </article>

      </div>

    </section>

  </main>
</template>


<script setup>
import {
  ref,
  computed,
  watch,
  nextTick,
  onMounted,
  onBeforeUnmount
} from 'vue'

import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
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
  Trophy,
  ArrowRight,
  ArrowDown,
  Clock3,
  Activity,
  Info
} from 'lucide-vue-next'

import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'
import { productApi } from '@/features/product/api/productApi'
import { mediaApi } from '@/features/media/api/mediaApi'
import { auctionApi } from '../api/auctionApi'
import AuctionManagement from '../components/AuctionManagement.vue'
import AuctionHistory from '../components/AuctionHistory.vue'
import { addressApi } from '@/features/user/api/addressApi'

// ==========================================
// STORES AND LOCALIZATION
// ==========================================

const router = useRouter()
const authStore = useAuthStore()
const accountStore = useAccountStore()

const { locale } = useI18n()

const tr = (en, zh) =>
  locale.value === 'zh-CN' ? zh : en


// ==========================================
// REACTIVE STATE
// ==========================================

const selectedId = ref(null)

const scheduleSection = ref(null)
const detailSection = ref(null)
const historySection = ref(null)
const auctionHistoryRef = ref(null)

const auction = ref(null)
const product = ref(null)

const loading = ref(false)
const joining = ref(false)
const bidding = ref(false)

const joined = ref(false)
const winner = ref(false)

const checkoutAddress = ref('')
const checkingOut = ref(false)

const savedAddresses = ref([])
const addressesLoading = ref(false)
const addressesError = ref('')

let addressRequestVersion = 0

const selectedCheckoutAddress = computed(() =>
  savedAddresses.value.find(
    address =>
      String(address.id) === String(checkoutAddress.value)
  ) || null
)

const connected = ref(false)
const imageFailed = ref(false)

const error = ref('')
const activity = ref([])

const bidAmount = ref(0.01)
const now = ref(Date.now())


// ==========================================
// CONNECTION AND REQUEST MANAGEMENT
// ==========================================

let client = null

let clockTimer = null
let refreshTimer = null
let bidTimer = null

let pendingRequest = null
let disposed = false

let connectionVersion = 0
let productVersion = 0
let sessionVersion = 0
let refreshVersion = 0
let participationVersion = 0


// ==========================================
// PAGE NAVIGATION
// ==========================================

function scrollToElement(element) {
  if (!element) return

  element.scrollIntoView({
    behavior: window.matchMedia(
      '(prefers-reduced-motion: reduce)'
    ).matches ? 'auto' : 'smooth',

    block: 'start'
  })
}

function scrollToSchedule() {
  scrollToElement(scheduleSection.value)
}

function scrollToHistory() {
  scrollToElement(historySection.value)
}

function scrollToRequest() {
  const section = scheduleSection.value?.querySelector(
    '.request-stage'
  )

  scrollToElement(section || scheduleSection.value)
}

async function selectAuction(id) {
  if (!id || disposed || checkingOut.value) return

  selectedId.value = id

  if (String(auction.value?.id) !== String(id)) {
    participationVersion++

    auction.value = null
    product.value = null

    joined.value = false
    winner.value = false
    joining.value = false

    checkoutAddress.value = ''
    activity.value = []

    finishPendingBid()
  }

  await refresh()
  await nextTick()

  scrollToElement(detailSection.value)
}

function goToLogin() {
  router.push({
    name: 'login',
    query: {
      redirect: '/auction'
    }
  })
}


// ==========================================
// AUCTION PERMISSIONS
// ==========================================

const eligible = computed(() =>
  authStore.isAuthenticated &&
  ['BUYER', 'SELLER'].includes(authStore.role)
)

const isOwner = computed(() =>
  Boolean(
    product.value &&
    accountStore.userId &&
    Number(product.value.sellerId) ===
      Number(accountStore.userId)
  )
)

const activeAuction = computed(() =>
  ['JOINING', 'BIDDING'].includes(
    auction.value?.status
  )
)

const capacityPercent = computed(() => {
  if (!auction.value?.capacity) return 0

  return Math.max(
    0,
    Math.min(
      100,
      Number(auction.value.joinedCount || 0) /
        Number(auction.value.capacity) * 100
    )
  )
})


// ==========================================
// STATUS LABELS
// ==========================================

function getStatusLabel(status) {
  const labels = {
    SCHEDULED: tr(
      'Scheduled',
      '已安排'
    ),

    JOINING: tr(
      'Entry open',
      '报名中'
    ),

    BIDDING: tr(
      'Live bidding',
      '实时竞价'
    ),

    CANCELLED: tr(
      'Cancelled',
      '已取消'
    ),

    SETTLING: tr(
      'Awaiting checkout',
      '待结算'
    ),

    COMPLETED: tr(
      'Completed',
      '已完成'
    ),

    FINISHED: tr(
      'Finished',
      '已结束'
    )
  }

  return labels[status] || status || '—'
}

const statusLabel = computed(() =>
  getStatusLabel(auction.value?.status)
)

const statusMessage = computed(() => ({
  SCHEDULED: tr(
    'This auction will open at its scheduled time.',
    '此拍卖将在预定时间开始。'
  ),

  CANCELLED: tr(
    'This auction has been cancelled.',
    '此拍卖已取消。'
  ),

  SETTLING: tr(
    'Bidding has ended. The winner is completing checkout.',
    '竞价已结束，获胜者正在完成结算。'
  ),

  COMPLETED: tr(
    'This auction has completed successfully.',
    '此拍卖已成功完成。'
  ),

  FINISHED: tr(
    'Bidding has ended.',
    '竞价已结束。'
  )

}[auction.value?.status] || tr(
  'Bidding is currently closed.',
  '当前竞价已关闭。'
)))


// ==========================================
// DATE AND CURRENCY FORMATTING
// ==========================================

function parseTimestamp(value) {
  if (!value) return NaN

  if (value instanceof Date) {
    return value.getTime()
  }

  const raw = String(value).replace(' ', 'T')

  // Backend timestamps without an explicit
  // timezone are treated as UTC.

  const normalized =
    /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}/.test(raw) &&
    !/(Z|[+-]\d{2}:?\d{2})$/i.test(raw)
      ? raw + 'Z'
      : raw

  return Date.parse(normalized)
}

function formatDate(value) {
  const timestamp = parseTimestamp(value)

  if (!Number.isFinite(timestamp)) {
    return '—'
  }

  return new Date(timestamp).toLocaleString(
    locale.value
  )
}

function money(value) {
  if (value === null || value === undefined) {
    return '—'
  }

  const amount = Number(value)

  if (!Number.isFinite(amount)) {
    return '—'
  }

  return new Intl.NumberFormat(locale.value, {
    style: 'currency',
    currency: 'CNY',
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  }).format(amount)
}


// ==========================================
// AUCTION COUNTDOWN
// ==========================================

const countdownLabel = computed(() => ({
  SCHEDULED: tr(
    'Auction starts in',
    '距离拍卖开始'
  ),

  JOINING: tr(
    'Entry closes in',
    '距离报名结束'
  ),

  BIDDING: tr(
    'Bidding ends in',
    '距离竞价结束'
  ),

  SETTLING: tr(
    'Checkout time remaining',
    '剩余结算时间'
  )

}[auction.value?.status] || tr(
  'Auction closed',
  '拍卖已结束'
)))

const countdown = computed(() => {
  if (!auction.value) {
    return '--:--:--'
  }

  const deadline = {
    SCHEDULED: auction.value.startsAt,
    JOINING: auction.value.entryClosesAt,
    BIDDING: auction.value.endsAt,
    SETTLING: auction.value.checkoutDeadline
  }[auction.value.status]

  const timestamp = parseTimestamp(deadline)

  if (!Number.isFinite(timestamp)) {
    return '--:--:--'
  }

  const seconds = Math.max(
    0,
    Math.ceil(
      (timestamp - now.value) / 1000
    )
  )

  const hours = String(
    Math.floor(seconds / 3600)
  ).padStart(2, '0')

  const minutes = String(
    Math.floor(seconds % 3600 / 60)
  ).padStart(2, '0')

  const remainingSeconds = String(
    seconds % 60
  ).padStart(2, '0')

  return `${hours}:${minutes}:${remainingSeconds}`
})

const countdownParts = computed(() =>
  countdown.value.split(':')
)


// ==========================================
// BID VALIDATION
// ==========================================

const minimumBid = computed(() => {
  if (!auction.value) return 0.01

  const highest = auction.value.highestAmount
  const starting = Number(
    auction.value.startingPrice
  )

  if (highest == null) {
    return Number.isFinite(starting)
      ? Math.max(0.01, starting)
      : 0.01
  }

  return Number(
    (Number(highest) + 0.01).toFixed(2)
  )
})

const canBid = computed(() =>
  eligible.value &&
  accountStore.hasProfile &&
  joined.value &&
  !isOwner.value &&
  connected.value &&
  !bidding.value &&
  !loading.value &&
  auction.value?.status === 'BIDDING' &&
  parseTimestamp(auction.value.endsAt) > now.value &&
  Number.isFinite(Number(bidAmount.value)) &&
  Number(bidAmount.value) >= minimumBid.value &&
  Number(bidAmount.value) <= 9999999999.99
)

function increaseBid(increment) {
  const current = Number(bidAmount.value)

  const base = Math.max(
    Number.isFinite(current) ? current : 0,
    minimumBid.value
  )

  bidAmount.value = Math.min(
    9999999999.99,
    Number((base + increment).toFixed(2))
  )
}


// ==========================================
// ACTIVITY MANAGEMENT
// ==========================================

function addActivity(message) {
  activity.value.unshift({
    id: crypto.randomUUID(),

    message,

    time: new Date().toLocaleTimeString(
      locale.value
    )
  })

  activity.value = activity.value.slice(0, 15)
}

function finishPendingBid() {
  clearTimeout(bidTimer)

  bidTimer = null
  pendingRequest = null

  bidding.value = false
}


// ==========================================
// APPLY AUCTION SNAPSHOT
// ==========================================

function applyAuction(next) {
  if (!next || disposed) return

  if (
    selectedId.value &&
    String(next.id) !== String(selectedId.value)
  ) {
    return
  }

  const previous = auction.value

  const changed =
    String(previous?.id) !== String(next.id)

  // Ignore outdated WebSocket or REST snapshots.

  if (
    !changed &&
    Number(next.revision) <
      Number(previous.revision)
  ) {
    return
  }

  if (changed) {
    participationVersion++

    joined.value = false
    winner.value = false
    joining.value = false

    checkoutAddress.value = ''
    activity.value = []

    finishPendingBid()
  }

  auction.value = next

  if (
    changed ||
    previous?.status !== next.status
  ) {
    addActivity(
      tr(
        `Auction status: ${getStatusLabel(next.status)}`,
        `拍卖状态：${getStatusLabel(next.status)}`
      )
    )
  }

  if (
    next.highestAmount != null &&
    (
      changed ||
      Number(previous?.highestAmount) !==
        Number(next.highestAmount)
    )
  ) {
    addActivity(
      tr(
        `Highest bid updated to ${money(next.highestAmount)}`,
        `最高出价已更新为 ${money(next.highestAmount)}`
      )
    )
  }

  if (
    !changed &&
    Number(previous?.joinedCount) !==
      Number(next.joinedCount)
  ) {
    addActivity(
      tr(
        `Participants: ${next.joinedCount}/${next.capacity}`,
        `参与人数：${next.joinedCount}/${next.capacity}`
      )
    )
  }

  const minimum = minimumBid.value

  if (
    changed ||
    !Number.isFinite(Number(bidAmount.value)) ||
    Number(bidAmount.value) < minimum
  ) {
    bidAmount.value = minimum
  }

  if (
    !changed &&
    previous?.status !== next.status
  ) {
    restoreParticipation()
    auctionHistoryRef.value?.reload()
  }
}


// ==========================================
// PRODUCT INFORMATION
// ==========================================

async function loadProduct(id) {
  const version = ++productVersion

  product.value = null
  imageFailed.value = false

  if (!id) return

  try {
    const result = await productApi.getProductById(id)

    if (
      !disposed &&
      version === productVersion
    ) {
      product.value = result
    }

  } catch {
    if (
      !disposed &&
      version === productVersion
    ) {
      product.value = null
    }
  }
}


// ==========================================
// RESTORE PARTICIPATION
// ==========================================

async function restoreParticipation() {
  const id = auction.value?.id

  const session = sessionVersion
  const version = ++participationVersion

  if (!id || !eligible.value) {
    joined.value = false
    winner.value = false
    return
  }

  try {
    const result = await auctionApi.participation(id)

    if (
      !disposed &&
      session === sessionVersion &&
      version === participationVersion &&
      String(auction.value?.id) === String(id)
    ) {
      joined.value = result.joined === true
      winner.value = result.winner === true
    }

  } catch {
    // The next REST refresh retries participation.
  }
}


// ==========================================
// REFRESH AUCTION
// ==========================================

async function refresh() {
  if (disposed) return

  const version = ++refreshVersion
  const requestedId = selectedId.value

  loading.value = true

  try {
    const result = await (
      requestedId
        ? auctionApi.getById(requestedId)
        : auctionApi.getToday()
    )

    if (
      disposed ||
      version !== refreshVersion ||
      requestedId !== selectedId.value
    ) {
      return
    }

    if (result) {
      applyAuction(result)

      await restoreParticipation()

    } else {
      participationVersion++

      auction.value = null
      product.value = null

      joined.value = false
      winner.value = false

      activity.value = []

      finishPendingBid()
    }

    if (
      !disposed &&
      version === refreshVersion
    ) {
      error.value = ''
    }

  } catch (err) {
    if (
      !disposed &&
      version === refreshVersion
    ) {
      if (
        requestedId &&
        String(auction.value?.id) !==
          String(requestedId)
      ) {
        auction.value = null
        product.value = null

        joined.value = false
        winner.value = false

        finishPendingBid()
      }

      error.value = err.message || tr(
        'Unable to load auction.',
        '无法加载拍卖。'
      )
    }

  } finally {
    if (version === refreshVersion) {
      loading.value = false
    }
  }
}


// ==========================================
// WEBSOCKET CONNECTION
// ==========================================

async function connectSocket() {
  const version = ++connectionVersion
  const oldClient = client

  client = null
  connected.value = false

  finishPendingBid()

  if (oldClient) {
    try {
      await oldClient.deactivate()
    } catch {
      // Continue with the new connection.
    }
  }

  if (
    disposed ||
    version !== connectionVersion ||
    !auction.value?.id
  ) {
    return
  }

  const id = auction.value.id

  const token = authStore.isAuthenticated
    ? authStore.accessToken
    : null

  const socket = new Client({

    brokerURL:
      process.env.VUE_APP_AUCTION_WS_URL ||
      'ws://localhost:8086/ws/auctions',

    connectHeaders: token
      ? {
          Authorization: `Bearer ${token}`
        }
      : {},

    reconnectDelay: 5000,
    connectionTimeout: 10000,

    heartbeatIncoming: 0,
    heartbeatOutgoing: 0,


    // ======================================
    // CONNECTED
    // ======================================

    onConnect: () => {
      if (
        disposed ||
        version !== connectionVersion
      ) {
        return
      }

      connected.value = true


      // Public auction updates.

      socket.subscribe(
        `/topic/auctions/${id}`,

        message => {
          if (
            disposed ||
            version !== connectionVersion ||
            String(auction.value?.id) !== String(id)
          ) {
            return
          }

          try {
            const result = JSON.parse(message.body)

            applyAuction(result)

          } catch {
            // REST refresh remains available.
          }
        }
      )


      // Private bid acknowledgements.

      if (token) {
        socket.subscribe(
          '/user/queue/auction-ack',

          message => {
            if (
              disposed ||
              version !== connectionVersion
            ) {
              return
            }

            try {
              const result = JSON.parse(
                message.body
              )

              if (
                !pendingRequest ||
                result.requestId !== pendingRequest
              ) {
                return
              }

              if (result.auction) {
                applyAuction(result.auction)
              }

              finishPendingBid()

              ElMessage.success(
                tr(
                  'Bid accepted successfully.',
                  '出价成功。'
                )
              )

            } catch {
              finishPendingBid()
              refresh()
            }
          }
        )


        // Private bid errors.

        socket.subscribe(
          '/user/queue/auction-errors',

          message => {
            if (
              disposed ||
              version !== connectionVersion
            ) {
              return
            }

            try {
              const result = JSON.parse(
                message.body
              )

              if (
                result.requestId &&
                result.requestId !== pendingRequest
              ) {
                return
              }

              finishPendingBid()

              ElMessage.error(
                result.message || tr(
                  'Bid rejected.',
                  '出价被拒绝。'
                )
              )

            } catch {
              finishPendingBid()

              ElMessage.error(
                tr(
                  'Bid rejected.',
                  '出价被拒绝。'
                )
              )
            }

            refresh()
          }
        )
      }

      if (!loading.value) {
        refresh()
      }
    },


    // ======================================
    // CONNECTION ERRORS
    // ======================================

    onStompError: () => {
      if (
        disposed ||
        version !== connectionVersion
      ) {
        return
      }

      connected.value = false
      finishPendingBid()
    },

    onWebSocketError: () => {
      if (
        disposed ||
        version !== connectionVersion
      ) {
        return
      }

      connected.value = false
      finishPendingBid()
    },

    onWebSocketClose: () => {
      if (
        disposed ||
        version !== connectionVersion
      ) {
        return
      }

      connected.value = false
      finishPendingBid()
    }
  })

  client = socket

  socket.activate()
}


// ==========================================
// JOIN AUCTION
// ==========================================

async function joinAuction() {
  if (
    joining.value ||
    !eligible.value ||
    isOwner.value ||
    !accountStore.hasProfile ||
    !activeAuction.value ||
    !auction.value?.id
  ) {
    return
  }

  joining.value = true

  const version = sessionVersion
  const id = auction.value.id

  try {
    const result = await auctionApi.join(id)

    if (
      disposed ||
      version !== sessionVersion ||
      String(auction.value?.id) !== String(id)
    ) {
      return
    }

    if (result.auction) {
      applyAuction(result.auction)
    }

    participationVersion++

    joined.value = result.joined === true

    if (joined.value) {
      auctionHistoryRef.value?.reload()
      ElMessage.success(
        result.reason === 'ALREADY_JOINED'
          ? tr(
              'Participation verified.',
              '参与资格已验证。'
            )
          : tr(
              'You joined the auction.',
              '您已成功参加拍卖。'
            )
      )

    } else {
      const messages = {
        FULL: tr(
          'All participant slots are occupied.',
          '所有参与名额已满。'
        ),

        SELLER_CANNOT_JOIN: tr(
          'The product owner cannot participate.',
          '商品所有者不能参与拍卖。'
        ),

        ENTRY_CLOSED: tr(
          'Auction entry is closed.',
          '拍卖报名已结束。'
        )
      }

      ElMessage.warning(
        messages[result.reason] ||
        result.reason ||
        tr(
          'Unable to join auction.',
          '无法参加拍卖。'
        )
      )
    }

    await refresh()

  } catch (err) {
    if (
      !disposed &&
      version === sessionVersion &&
      String(auction.value?.id) === String(id)
    ) {
      ElMessage.error(
        err.message || tr(
          'Unable to join auction.',
          '无法参加拍卖。'
        )
      )
    }

  } finally {
    if (
      version === sessionVersion &&
      String(auction.value?.id) === String(id)
    ) {
      joining.value = false
    }
  }
}


// ==========================================
// PLACE BID
// ==========================================

async function placeBid() {
  if (!canBid.value) return

  const id = auction.value.id
  const version = sessionVersion

  const amount = Number(
    Number(bidAmount.value).toFixed(2)
  )

  try {
    await ElMessageBox.confirm(

      tr(
        `Submit a bid of ${money(amount)}?`,
        `确认提交 ${money(amount)} 的出价吗？`
      ),

      tr(
        'Confirm your bid',
        '确认出价'
      ),

      {
        confirmButtonText: tr(
          'Place bid',
          '提交出价'
        ),

        cancelButtonText: tr(
          'Cancel',
          '取消'
        ),

        type: 'warning'
      }
    )

  } catch {
    return
  }

  if (
    disposed ||
    version !== sessionVersion ||
    String(auction.value?.id) !== String(id) ||
    !canBid.value ||
    !client?.connected
  ) {
    return
  }

  if (amount < minimumBid.value) {
    ElMessage.warning(
      tr(
        'The highest bid has changed. Enter a new amount.',
        '最高出价已变化，请输入新的金额。'
      )
    )

    return
  }

  if (amount > 9999999999.99) {
    ElMessage.warning(
      tr(
        'The bid exceeds the maximum allowed amount.',
        '出价超过允许的最大金额。'
      )
    )

    return
  }

  pendingRequest = crypto.randomUUID()
  bidding.value = true

  try {
    client.publish({

      destination: `/app/auctions/${id}/bid`,

      headers: {
        'content-type': 'application/json'
      },

      body: JSON.stringify({
        requestId: pendingRequest,
        amount
      })
    })

    bidTimer = setTimeout(() => {
      finishPendingBid()

      ElMessage.warning(
        tr(
          'Bid confirmation timed out. Refresh before bidding again.',
          '出价确认超时，请刷新后再次出价。'
        )
      )

      refresh()

    }, 10000)

  } catch {
    finishPendingBid()

    ElMessage.error(
      tr(
        'Unable to submit bid.',
        '无法提交出价。'
      )
    )
  }
}


// ==========================================
// WINNER COD CHECKOUT
// ==========================================

async function loadCheckoutAddresses() {

  if (
    disposed ||
    !authStore.isAuthenticated ||
    !winner.value ||
    auction.value?.status !== 'SETTLING'
  ) {
    return
  }

  const requestVersion = ++addressRequestVersion
  const currentSession = authStore.sessionVersion
  const auctionId = auction.value.id

  const isCurrentRequest = () =>
    !disposed &&
    requestVersion === addressRequestVersion &&
    currentSession === authStore.sessionVersion &&
    String(auction.value?.id) === String(auctionId) &&
    winner.value &&
    auction.value?.status === 'SETTLING'

  addressesLoading.value = true
  addressesError.value = ''

  try {

    const result = await addressApi.list()

    if (!isCurrentRequest()) return

    if (!Array.isArray(result)) {
      throw new Error(
        tr(
          'Invalid delivery address response.',
          '收货地址响应无效。'
        )
      )
    }

    savedAddresses.value = result

    const existingSelection = result.find(
      address =>
        String(address.id) === String(checkoutAddress.value)
    )

    if (existingSelection) {
      checkoutAddress.value = String(existingSelection.id)
      return
    }

    const defaultAddress = result.find(
      address => address.isDefault
    )

    const preferredAddress = defaultAddress || result[0]

    checkoutAddress.value = preferredAddress
      ? String(preferredAddress.id)
      : ''

  } catch (err) {

    if (!isCurrentRequest()) return

    savedAddresses.value = []
    checkoutAddress.value = ''

    addressesError.value =
      err.message ||
      tr(
        'Unable to load delivery addresses.',
        '无法加载收货地址。'
      )

  } finally {

    if (requestVersion === addressRequestVersion) {
      addressesLoading.value = false
    }

  }
}

function resetCheckoutAddresses() {

  addressRequestVersion++

  savedAddresses.value = []
  checkoutAddress.value = ''
  addressesError.value = ''
  addressesLoading.value = false

}

function manageCheckoutAddresses() {

  if (checkingOut.value) return

  router.push({
    name: 'delivery-addresses'
  })

}

async function checkoutWinner() {
  if (
    checkingOut.value ||
    !winner.value ||
    auction.value?.status !== 'SETTLING'
  ) {
    return
  }

  const id = auction.value.id
  const version = sessionVersion

  const deadline = parseTimestamp(
    auction.value.checkoutDeadline
  )

  if (
    Number.isFinite(deadline) &&
    deadline <= Date.now()
  ) {
    ElMessage.warning(
      tr(
        'The checkout deadline has expired.',
        '结算期限已过。'
      )
    )

    await refresh()
    return
  }

  const addressId = Number(
  selectedCheckoutAddress.value?.id
)

if (
  addressesLoading.value ||
  !selectedCheckoutAddress.value ||
  !Number.isSafeInteger(addressId) ||
  addressId <= 0
) {

  ElMessage.warning(
    tr(
      'Please select a valid delivery address.',
      '请选择有效的收货地址。'
    )
  )

  return
}

  checkingOut.value = true

  try {
    const result = await auctionApi.checkout(
      id,
      addressId
    )

    if (
      disposed ||
      version !== sessionVersion
    ) {
      return
    }

    ElMessage.success(
      tr(
        `COD order ${result.orderId} created successfully.`,
        `货到付款订单 ${result.orderId} 已成功创建。`
      )
    )

    auctionHistoryRef.value?.reload()

    if (
      String(auction.value?.id) === String(id)
    ) {
      checkoutAddress.value = ''

      await refresh()
    }

  } catch (err) {
    if (
      !disposed &&
      version === sessionVersion
    ) {
      ElMessage.error(
        err.message || tr(
          'Checkout failed. Please retry.',
          '结算失败，请重试。'
        )
      )
    }

  } finally {
    checkingOut.value = false
  }
}


// ==========================================
// WATCHERS
// ==========================================
watch(
  [
    () => authStore.sessionVersion,
    () => authStore.isAuthenticated,
    () => auction.value?.id,
    () => auction.value?.status,
    () => winner.value
  ],

  () => {

    resetCheckoutAddresses()

    if (
      !disposed &&
      authStore.isAuthenticated &&
      winner.value &&
      auction.value?.status === 'SETTLING'
    ) {

      loadCheckoutAddresses()

    }

  },

  {
    immediate: true
  }
)

watch(
  () => auction.value?.productId,

  id => {
    loadProduct(id)
  }
)

watch(
  () => auction.value?.id,

  () => {
    connectSocket()
  }
)

watch(
  () => authStore.sessionVersion,

  async () => {
    sessionVersion++
    participationVersion++

    const version = sessionVersion

    joined.value = false
    winner.value = false
    joining.value = false

    checkoutAddress.value = ''

    finishPendingBid()

    connectSocket()

    if (authStore.isAuthenticated) {
      try {
        await accountStore.fetchProfile()

        if (
          !disposed &&
          version === sessionVersion
        ) {
          await restoreParticipation()
        }

      } catch {
        // Profile loading can be retried.
      }
    }
  }
)


// ==========================================
// COMPONENT MOUNT
// ==========================================

onMounted(async () => {
  if (
    authStore.isAuthenticated &&
    !accountStore.hasProfile
  ) {
    try {
      await accountStore.fetchProfile()
    } catch {
      // Public auction browsing remains available.
    }
  }

  if (disposed) return

  clockTimer = setInterval(() => {
    now.value = Date.now()
  }, 1000)

  await refresh()

  if (disposed) return

  refreshTimer = setInterval(() => {
    if (!loading.value) {
      refresh()
    }
  }, 5000)
})


// ==========================================
// COMPONENT CLEANUP
// ==========================================

onBeforeUnmount(() => {
  disposed = true

  connectionVersion++
  productVersion++
  sessionVersion++
  refreshVersion++
  participationVersion++

  clearInterval(clockTimer)
  clearInterval(refreshTimer)

  finishPendingBid()

  if (client) {
    client.deactivate().catch(() => {})
    client = null
  }
})
</script>

<style scoped>

/* ==========================================
   PAGE LAYOUT
========================================== */

.auction-page {
  max-width: 1440px;
  margin: 0 auto;
  padding: 30px 24px 70px;
  color: var(--tx-text-primary);
}

.auction-page *,
.auction-page *::before,
.auction-page *::after {
  box-sizing: border-box;
}

.schedule-anchor,
.auction-history-anchor,
.auction-details,
:deep(.request-stage) {
  scroll-margin-top: 110px;
}

.auction-details {
  margin-top: 32px;
}

.eyebrow {
  color: var(--tx-action);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 2.3px;
}


/* ==========================================
   PREMIUM HERO
========================================== */

.auction-hero {
  position: relative;
  isolation: isolate;
  overflow: hidden;

  display: grid;
  grid-template-columns: 1.25fr .75fr;
  align-items: center;

  min-height: 390px;
  padding: 56px;
  margin-bottom: 34px;

  border-radius: 26px;

  background:
    radial-gradient(
      ellipse at 85% 15%,
      rgba(171, 202, 155, .18),
      transparent 48%
    ),
    linear-gradient(
      125deg,
      #102d24 0%,
      #254b3b 55%,
      #17372c 100%
    );

  color: #ffffff;

  box-shadow:
    0 18px 45px rgba(20, 47, 37, .10);
}

.hero-grid {
  position: absolute;
  inset: 0;
  z-index: -1;

  pointer-events: none;

  background-image:
    linear-gradient(
      rgba(255, 255, 255, .035) 1px,
      transparent 1px
    ),
    linear-gradient(
      90deg,
      rgba(255, 255, 255, .035) 1px,
      transparent 1px
    );

  background-size: 46px 46px;
}

.hero-orb {
  position: absolute;
  z-index: -1;

  border-radius: 50%;
  filter: blur(75px);

  pointer-events: none;
}

.hero-orb-one {
  width: 400px;
  height: 400px;

  right: -100px;
  top: -180px;

  background: rgba(161, 201, 143, .17);
}

.hero-orb-two {
  width: 350px;
  height: 350px;

  bottom: -180px;
  left: 15%;

  background: rgba(218, 192, 126, .13);
}

.hero-content {
  position: relative;
  z-index: 2;

  max-width: 680px;
  min-width: 0;
}

.hero-eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 9px;

  padding: 9px 14px;

  background: rgba(255, 255, 255, .07);
  border: 1px solid rgba(255, 255, 255, .17);
  border-radius: 30px;

  color: #d5e7d5;

  font-size: 10px;
  font-weight: 700;
  letter-spacing: 2px;
}

.auction-hero h1 {
  font-family: var(--tx-font-heading);

  font-size: clamp(34px, 4.5vw, 65px);
  line-height: 1.13;
  font-weight: 600;
  letter-spacing: -1.5px;

  color: #ffffff;

  margin: 24px 0 20px;
}

.auction-hero h1 span {
  display: block;
  color: #c6ddb9;
}

.auction-hero p {
  max-width: 520px;

  color: #d5e4d9;

  font-size: 15px;
  line-height: 1.9;

  margin: 0;
}


/* ==========================================
   HERO ACTION BUTTONS
========================================== */

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;

  margin-top: 30px;
}

.hero-primary,
.hero-secondary {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 10px;

  min-height: 48px;
  padding: 14px 20px;

  border-radius: 10px;

  font: inherit;
  font-size: 13px;
  font-weight: 600;

  cursor: pointer;

  transition:
    background .2s ease,
    transform .2s ease,
    border-color .2s ease;
}

.hero-primary {
  background: #e2edda;
  border: 1px solid #e2edda;

  color: #17372c;
}

.hero-primary:hover {
  background: #ffffff;
  border-color: #ffffff;

  transform: translateY(-2px);
}

.hero-secondary {
  background: rgba(255, 255, 255, .06);
  border: 1px solid rgba(255, 255, 255, .25);

  color: #ffffff;
}

.hero-secondary:hover {
  background: rgba(255, 255, 255, .13);

  transform: translateY(-2px);
}

.hero-features {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;

  margin-top: 32px;
  padding-top: 24px;

  border-top: 1px solid rgba(255, 255, 255, .12);
}

.hero-features span {
  display: inline-flex;
  align-items: center;
  gap: 7px;

  color: #c6d9ca;

  font-size: 12px;
}

.hero-features svg {
  flex-shrink: 0;
}


/* ==========================================
   HERO GLASS ARTWORK
========================================== */

.hero-art {
  position: relative;

  display: grid;
  place-items: center;

  min-height: 320px;
  min-width: 0;
}

.art-ring {
  position: absolute;

  border: 1px solid rgba(221, 239, 215, .10);
  border-radius: 50%;

  pointer-events: none;
}

.ring-one {
  width: 240px;
  height: 240px;
}

.ring-two {
  width: 320px;
  height: 320px;
}

.ring-three {
  width: 400px;
  height: 400px;
}

.art-card {
  position: relative;
  z-index: 1;

  display: flex;
  flex-direction: column;
  align-items: center;

  width: 230px;
  padding: 30px 22px;

  background: rgba(255, 255, 255, .075);
  border: 1px solid rgba(255, 255, 255, .20);
  border-radius: 24px;

  backdrop-filter: blur(18px);
  -webkit-backdrop-filter: blur(18px);

  box-shadow:
    0 24px 55px rgba(0, 0, 0, .20),
    inset 0 1px 0 rgba(255, 255, 255, .10);

  transform: rotate(-7deg);
}

.art-icon {
  width: 150px;
  height: 150px;

  display: grid;
  place-items: center;

  border-radius: 50%;

  background:
    radial-gradient(
      circle,
      rgba(213, 232, 199, .16),
      transparent 70%
    );

  color: #d7e8c9;
}

.art-icon svg {
  filter: drop-shadow(
    0 8px 15px rgba(0, 0, 0, .15)
  );
}

.art-divider {
  width: 100%;
  height: 1px;

  margin: 14px 0 20px;

  background: rgba(255, 255, 255, .16);
}

.art-card span {
  color: #b9ceba;

  font-size: 9px;
  letter-spacing: 2px;
  text-align: center;
}

.art-card strong {
  color: #ffffff;

  font-family: var(--tx-font-heading);
  font-size: 19px;

  text-align: center;

  margin-top: 10px;
}

.floating-icon {
  position: absolute;
  z-index: 2;

  display: grid;
  place-items: center;

  width: 65px;
  height: 65px;

  border-radius: 17px;

  background: rgba(220, 235, 208, .12);
  border: 1px solid rgba(255, 255, 255, .19);

  backdrop-filter: blur(15px);
  -webkit-backdrop-filter: blur(15px);

  color: #e0edce;

  box-shadow:
    0 12px 30px rgba(0, 0, 0, .15);
}

.floating-trophy {
  top: 20px;
  right: 10%;

  transform: rotate(10deg);
}

.floating-shield {
  bottom: 15px;
  left: 8%;

  transform: rotate(-10deg);
}


/* ==========================================
   SECTION HEADINGS
========================================== */

.section-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;

  margin-bottom: 24px;
}

.section-heading h2,
.auction-panel h2,
.auction-rules h2 {
  font-family: var(--tx-font-heading);

  color: var(--tx-text-primary);

  font-weight: 600;

  margin: 9px 0;
}

.section-heading h2 {
  font-size: 30px;
}

.section-heading p {
  margin: 0;

  color: var(--tx-text-muted);
  font-size: 13px;
}

.auction-error {
  margin-bottom: 20px;
}


/* ==========================================
   AUCTION STATUS BADGES
========================================== */

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;

  padding: 10px 15px;

  border-radius: 30px;

  background: var(--tx-surface);
  border: 1px solid var(--tx-border);

  color: var(--tx-text-muted);

  font-size: 12px;
  font-weight: 600;

  white-space: nowrap;
}

.status-dot {
  width: 7px;
  height: 7px;

  flex-shrink: 0;

  border-radius: 50%;
  background: currentColor;
}

.status-badge.joining,
.status-badge.bidding,
.status-badge.completed {
  background: rgba(48, 160, 102, .12);
  color: #238451;
  border-color: transparent;
}

.status-badge.scheduled {
  background: rgba(74, 125, 195, .13);
  color: #4979b9;
  border-color: transparent;
}

.status-badge.settling {
  background: rgba(217, 158, 45, .14);
  color: #a66d13;
  border-color: transparent;
}

.status-badge.cancelled {
  background: rgba(220, 70, 70, .12);
  color: #c44848;
  border-color: transparent;
}

.status-badge.bidding .status-dot {
  animation: pulse 1.8s infinite;
}


/* ==========================================
   AUCTION GRID AND PANELS
========================================== */

.auction-grid {
  display: grid;

  grid-template-columns:
    minmax(0, 1.15fr)
    minmax(0, 1fr);

  gap: 24px;
  align-items: start;
}

.auction-panel {
  min-width: 0;
  padding: 28px;

  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
  border-radius: 22px;

  box-shadow:
    0 6px 24px rgba(0, 0, 0, .025);
}


/* ==========================================
   PRODUCT SHOWCASE
========================================== */

.product-panel {
  padding: 0;
  overflow: hidden;
}

.product-image {
  position: relative;

  aspect-ratio: 4 / 3;

  display: grid;
  place-items: center;

  background: var(--tx-surface);

  overflow: hidden;
}

.product-image img {
  display: block;

  width: 100%;
  height: 100%;

  object-fit: contain;
}

.image-badge {
  position: absolute;
  top: 18px;
  left: 18px;
  z-index: 1;

  display: inline-flex;
  align-items: center;
  gap: 7px;

  padding: 9px 13px;

  border-radius: 30px;

  background: rgba(20, 47, 37, .85);

  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);

  color: #ffffff;

  font-size: 11px;
  font-weight: 600;
}

.image-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;

  width: 100%;
  height: 100%;

  color: var(--tx-text-muted);
}

.image-placeholder p {
  font-size: 13px;
  text-align: center;
}

.product-content {
  padding: 30px;
}

.product-content h2 {
  font-size: 29px;

  overflow-wrap: anywhere;
}

.product-content > p {
  color: var(--tx-text-muted);

  font-size: 14px;
  line-height: 1.9;

  overflow-wrap: anywhere;
}

.listing-price {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;

  padding: 16px;
  margin-top: 24px;

  border-radius: 12px;

  background: var(--tx-surface);
}

.listing-price span {
  color: var(--tx-text-muted);
  font-size: 12px;
}

.listing-price strong {
  color: var(--tx-text-primary);

  font-size: 19px;
  font-variant-numeric: tabular-nums;
}

.product-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;

  padding: 20px 0;
  margin: 12px 0;

  border-bottom: 1px solid var(--tx-border);
}

.product-meta span {
  display: inline-flex;
  align-items: center;
  gap: 7px;

  font-size: 12px;

  color: var(--tx-text-muted);
}

.product-meta svg {
  color: var(--tx-action);
  flex-shrink: 0;
}

.details-link {
  display: inline-flex;
  align-items: center;
  gap: 8px;

  color: var(--tx-action);

  font-size: 13px;
  font-weight: 600;

  text-decoration: none;
}

.details-link:hover {
  text-decoration: underline;
}


/* ==========================================
   LIVE BIDDING PANEL
========================================== */

.bidding-panel {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.bidding-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.bidding-header h2 {
  font-size: 25px;
}

.connection-line {
  display: inline-flex;
  align-items: center;
  gap: 7px;

  padding: 7px 10px;

  border-radius: 20px;

  background: var(--tx-surface);

  color: var(--tx-text-muted);

  font-size: 11px;
}

.connection-line.is-connected {
  color: var(--tx-success);
}

.connection-dot {
  width: 7px;
  height: 7px;

  border-radius: 50%;

  background: var(--tx-text-muted);
}

.connection-dot.online {
  background: var(--tx-success);

  animation: pulse 2s infinite;
}


/* ==========================================
   CURRENT PRICE DISPLAY
========================================== */

.price-section {
  position: relative;
  overflow: hidden;

  display: flex;
  flex-direction: column;
  gap: 10px;

  padding: 24px;

  border-radius: 16px;

  background:
    radial-gradient(
      circle at 100% 0,
      rgba(198, 221, 185, .12),
      transparent 55%
    ),
    linear-gradient(
      135deg,
      #183b2f,
      #315a46
    );

  color: #ffffff;
}

.price-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;

  color: #d0e2d1;

  font-size: 13px;
}

.price-heading svg {
  flex-shrink: 0;
}

.price-section > strong {
  color: #ffffff;

  font-size: clamp(32px, 4vw, 48px);
  font-weight: 600;

  font-variant-numeric: tabular-nums;

  overflow-wrap: anywhere;
}

.price-section small {
  color: #c4d8c7;
  font-size: 12px;
}


/* ==========================================
   COUNTDOWN TIMER
========================================== */

.countdown-section {
  padding: 20px;

  background: var(--tx-surface);
  border: 1px solid var(--tx-border);
  border-radius: 16px;
}

.countdown-heading {
  display: flex;
  align-items: center;
  gap: 8px;

  color: var(--tx-text-muted);

  font-size: 13px;

  margin-bottom: 16px;
}

.countdown-heading svg {
  color: var(--tx-action);
}

.countdown-digits {
  display: grid;

  grid-template-columns:
    repeat(3, minmax(0, 1fr));

  gap: 10px;
}

.countdown-unit {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;

  min-width: 0;
  padding: 15px 5px;

  border-radius: 12px;

  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
}

.countdown-unit strong {
  color: var(--tx-text-primary);

  font-size: clamp(20px, 3vw, 33px);
  font-weight: 600;

  font-variant-numeric: tabular-nums;

  overflow-wrap: anywhere;
}

.countdown-unit small {
  color: var(--tx-text-muted);
  font-size: 10px;
}


/* ==========================================
   PARTICIPANT CAPACITY
========================================== */

.capacity-section {
  padding: 4px 0;
}

.capacity-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;

  margin-bottom: 12px;
}

.capacity-heading span {
  display: flex;
  align-items: center;
  gap: 8px;

  color: var(--tx-text-muted);
  font-size: 13px;
}

.capacity-heading strong {
  color: var(--tx-text-primary);

  font-size: 14px;
  font-variant-numeric: tabular-nums;
}

.capacity-track {
  height: 9px;

  overflow: hidden;

  border-radius: 20px;

  background: var(--tx-surface);
  border: 1px solid var(--tx-border);
}

.capacity-fill {
  height: 100%;

  border-radius: 20px;

  background:
    linear-gradient(
      90deg,
      #46785b,
      #9aba88
    );

  transition: width .3s ease;
}

.capacity-footer {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;

  margin-top: 10px;

  color: var(--tx-text-muted);
  font-size: 10px;
}


/* ==========================================
   PRIMARY AND SECONDARY BUTTONS
========================================== */

.primary-button,
.secondary-button {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;

  width: 100%;
  min-height: 47px;

  padding: 13px 16px;

  border-radius: 10px;

  font: inherit;
  font-size: 13px;
  font-weight: 600;

  cursor: pointer;

  transition:
    background .2s ease,
    border-color .2s ease,
    transform .2s ease;
}

.primary-button {
  background: var(--tx-action);
  color: var(--tx-on-action);

  border: 1px solid var(--tx-action);
}

.primary-button:hover:not(:disabled) {
  background: var(--tx-action-hover);
}

.secondary-button {
  border: 1px solid var(--tx-border);

  background: transparent;
  color: var(--tx-text-primary);
}

.secondary-button:hover:not(:disabled) {
  background: var(--tx-surface);
  border-color: var(--tx-action);
}

.primary-button:disabled,
.secondary-button:disabled {
  opacity: .5;
  cursor: not-allowed;
}

.primary-button:focus-visible,
.secondary-button:focus-visible,
.quick-bids button:focus-visible {
  outline: 2px solid var(--tx-action);
  outline-offset: 4px;
}

.hero-primary:focus-visible,
.hero-secondary:focus-visible {
  outline: 2px solid #ffffff;
  outline-offset: 4px;
}


/* ==========================================
   PARTICIPATION AND BID FORM
========================================== */

.joined-message {
  display: flex;
  align-items: center;
  gap: 9px;

  padding: 13px;

  border-radius: 10px;

  background: rgba(48, 160, 102, .10);
  color: var(--tx-success);

  font-size: 13px;
  font-weight: 600;
}

.joined-message svg {
  flex-shrink: 0;
}

.bid-form {
  display: flex;
  flex-direction: column;
  gap: 13px;
}

.bid-label {
  color: var(--tx-text-primary);

  font-size: 13px;
  font-weight: 600;
}

.bid-input {
  width: 100%;
}

.bid-input :deep(.el-input__wrapper) {
  min-height: 46px;
  border-radius: 10px;
}

.bid-input :deep(.el-input__inner) {
  font-size: 18px;
  font-weight: 600;

  font-variant-numeric: tabular-nums;
}

.quick-bids {
  display: grid;

  grid-template-columns:
    repeat(3, minmax(0, 1fr));

  gap: 10px;
}

.quick-bids button {
  padding: 10px;

  background: var(--tx-surface);
  border: 1px solid var(--tx-border);
  border-radius: 8px;

  color: var(--tx-action);

  font: inherit;
  font-size: 12px;
  font-weight: 600;

  cursor: pointer;

  transition:
    background .2s ease,
    border-color .2s ease;
}

.quick-bids button:hover:not(:disabled) {
  border-color: var(--tx-action);

  background: var(--tx-surface-white);
}

.quick-bids button:disabled {
  opacity: .5;
  cursor: not-allowed;
}

.bid-hint,
.muted {
  color: var(--tx-text-muted);

  font-size: 12px;
  line-height: 1.7;
}


/* ==========================================
   AUCTION NOTICES
========================================== */

.auction-notice {
  display: flex;
  flex-direction: column;
  gap: 14px;

  padding: 18px;

  border-radius: 13px;

  background: var(--tx-surface);
  border: 1px solid var(--tx-border);

  font-size: 13px;
  line-height: 1.7;
}

.notice-heading {
  display: flex;
  align-items: center;
  gap: 8px;

  color: var(--tx-text-primary);
  font-weight: 600;
}

.notice-heading svg {
  color: var(--tx-action);
}

.auction-notice p {
  color: var(--tx-text-muted);

  margin: 0;

  overflow-wrap: anywhere;
}

.auction-notice label {
  color: var(--tx-text-primary);
  font-weight: 600;
}


/* ==========================================
   WINNER CHECKOUT
========================================== */

.winner-notice {
  border-color: rgba(48, 160, 102, .3);

  background:
    radial-gradient(
      ellipse at 50% 0,
      rgba(48, 160, 102, .10),
      transparent 65%
    ),
    var(--tx-surface);
}

.winner-icon {
  display: grid;
  place-items: center;

  width: 65px;
  height: 65px;

  margin: 0 auto;

  border-radius: 20px;

  background: rgba(48, 160, 102, .12);
  color: var(--tx-success);
}

.winner-notice h3 {
  text-align: center;

  color: var(--tx-text-primary);

  font-family: var(--tx-font-heading);
  font-size: 22px;

  margin: 0;
}

.winner-notice > p {
  text-align: center;
}

.checkout-deadline {
  display: flex;
  align-items: center;
  gap: 8px;

  padding: 10px;

  border-radius: 8px;

  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);

  color: var(--tx-text-primary);

  font-size: 12px;
}

.checkout-deadline svg {
  flex-shrink: 0;
  color: var(--tx-action);
}

.winner-notice :deep(.el-input__wrapper) {
  min-height: 42px;
  border-radius: 9px;
}


/* ==========================================
   AUCTION ACTIVITY
========================================== */

.activity-panel {
  margin-top: 26px;
}

.activity-header {
  display: flex;
  justify-content: space-between;
  align-items: center;

  margin-bottom: 18px;
}

.activity-header > svg {
  color: var(--tx-action);
}

.activity-header h2 {
  font-size: 25px;
}

.activity-empty {
  display: flex;
  flex-direction: column;
  align-items: center;

  padding: 30px 15px;

  color: var(--tx-text-muted);

  border: 1px dashed var(--tx-border);
  border-radius: 12px;

  font-size: 13px;
  text-align: center;
}

.activity-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 15px;

  padding: 13px 0;

  border-bottom: 1px solid var(--tx-border);

  font-size: 13px;
}

.activity-row:last-child {
  border-bottom: none;
}

.activity-event {
  display: flex;
  align-items: center;
  gap: 12px;

  min-width: 0;
}

.activity-event span {
  overflow-wrap: anywhere;
}

.activity-icon {
  display: grid;
  place-items: center;

  flex-shrink: 0;

  width: 33px;
  height: 33px;

  border-radius: 10px;

  background: var(--tx-surface);
  color: var(--tx-action);
}

.activity-row small {
  color: var(--tx-text-muted);

  white-space: nowrap;

  font-size: 11px;
}


/* ==========================================
   EMPTY AUCTION STATE
========================================== */

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;

  padding: 50px 24px;

  text-align: center;
}

.empty-icon {
  display: grid;
  place-items: center;

  width: 82px;
  height: 82px;

  margin-bottom: 16px;

  background: var(--tx-surface);
  border: 1px solid var(--tx-border);
  border-radius: 24px;

  color: var(--tx-action);
}

.empty-state h2 {
  font-size: 25px;
}

.empty-state p {
  max-width: 450px;

  color: var(--tx-text-muted);

  font-size: 14px;
  line-height: 1.8;
}

.empty-refresh {
  width: auto;

  margin-top: 10px;
}


/* ==========================================
   AUCTION RULES
========================================== */

.auction-rules {
  padding: 38px;
  margin-top: 32px;

  border: 1px solid var(--tx-border);
  border-radius: 24px;

  background: var(--tx-surface-white);
}

.rules-heading {
  text-align: center;

  margin-bottom: 30px;
}

.rules-heading h2 {
  font-size: clamp(23px, 3vw, 32px);

  margin-top: 13px;
}

.rules-heading p {
  color: var(--tx-text-muted);

  font-size: 14px;
}

.rules-grid {
  display: grid;

  grid-template-columns:
    repeat(3, minmax(0, 1fr));

  gap: 20px;
}

.rule-card {
  position: relative;

  padding: 25px;

  background: var(--tx-surface);
  border: 1px solid var(--tx-border);
  border-radius: 16px;

  transition:
    transform .2s ease,
    border-color .2s ease;
}

.rule-card:hover {
  transform: translateY(-3px);

  border-color: var(--tx-action);
}

.rule-number {
  position: absolute;

  top: 18px;
  right: 20px;

  color: var(--tx-text-muted);

  opacity: .45;

  font-size: 25px;
  font-weight: 600;
}

.rule-icon {
  display: grid;
  place-items: center;

  width: 58px;
  height: 58px;

  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
  border-radius: 16px;

  color: var(--tx-action);
}

.rule-card h3 {
  color: var(--tx-text-primary);

  font-size: 17px;

  margin: 20px 0 10px;
}

.rule-card p {
  color: var(--tx-text-muted);

  font-size: 13px;
  line-height: 1.8;

  margin: 0;
}


/* ==========================================
   DARK MODE
========================================== */

:global(html.dark) .auction-hero {
  background:
    radial-gradient(
      ellipse at 85% 15%,
      rgba(135, 180, 125, .13),
      transparent 48%
    ),
    linear-gradient(
      125deg,
      #101e18,
      #213b2e,
      #13251c
    );

  box-shadow:
    0 18px 45px rgba(0, 0, 0, .20);
}

:global(html.dark) .auction-panel {
  box-shadow:
    0 8px 25px rgba(0, 0, 0, .10);
}

:global(html.dark) .price-section {
  background:
    linear-gradient(
      135deg,
      #1b3528,
      #294b38
    );
}

:global(html.dark) .status-badge.joining,
:global(html.dark) .status-badge.bidding,
:global(html.dark) .status-badge.completed {
  color: #86d7a5;
}

:global(html.dark) .status-badge.scheduled {
  color: #9bbef5;
}

:global(html.dark) .status-badge.settling {
  color: #f2c36d;
}

:global(html.dark) .status-badge.cancelled {
  color: #f39a9a;
}

:global(html.dark) .capacity-fill {
  background:
    linear-gradient(
      90deg,
      #528969,
      #a1c68e
    );
}


/* ==========================================
   ANIMATIONS
========================================== */

@keyframes pulse {
  0%,
  100% {
    opacity: 1;
  }

  50% {
    opacity: .45;
  }
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.spinning {
  animation: spin 1s linear infinite;
}


/* ==========================================
   TABLET AND SMALL DESKTOP
========================================== */

@media (max-width: 1100px) {

  .auction-hero {
    padding: 40px;
  }

  .hero-art {
    transform: scale(.85);
  }

  .auction-grid {
    gap: 18px;
  }

  .bidding-panel {
    padding: 22px;
  }

  .rules-grid {
    gap: 14px;
  }

  .rule-card {
    padding: 20px;
  }
}


/* ==========================================
   TABLET PORTRAIT
========================================== */

@media (max-width: 850px) {

  .auction-hero {
    grid-template-columns: 1fr;

    min-height: auto;
  }

  .hero-art {
    display: none;
  }

  .hero-content {
    max-width: 100%;
  }

  .auction-grid {
    grid-template-columns: 1fr;
  }

  .rules-grid {
    grid-template-columns: 1fr;
  }
}


/* ==========================================
   MOBILE
========================================== */

@media (max-width: 600px) {

  .auction-page {
    padding: 16px 14px 40px;
  }

  .schedule-anchor,
  .auction-history-anchor,
  .auction-details,
  :deep(.request-stage) {
    scroll-margin-top: 85px;
  }

  .auction-hero {
    padding: 32px 22px;

    border-radius: 18px;

    margin-bottom: 20px;
  }

  .auction-hero h1 {
    font-size: 36px;
    letter-spacing: -.8px;
  }

  .auction-hero p {
    font-size: 13px;
  }

  .hero-eyebrow {
    font-size: 9px;
    letter-spacing: 1px;
  }

  .hero-actions {
    flex-direction: column;
  }

  .hero-primary,
  .hero-secondary {
    width: 100%;
  }

  .hero-features {
    gap: 12px;
  }

  .hero-features span {
    font-size: 10px;
  }

  .section-heading {
    align-items: flex-start;
    flex-direction: column;
  }

  .section-heading h2 {
    font-size: 25px;
  }

  .auction-details {
    margin-top: 24px;
  }

  .auction-panel {
    padding: 20px;

    border-radius: 17px;
  }

  .product-panel {
    padding: 0;
  }

  .product-content {
    padding: 20px;
  }

  .product-content h2 {
    font-size: 24px;
  }

  .image-badge {
    top: 12px;
    left: 12px;
  }

  .price-section {
    padding: 20px;
  }

  .price-section > strong {
    font-size: 34px;
  }

  .countdown-section {
    padding: 14px;
  }

  .countdown-digits {
    gap: 7px;
  }

  .countdown-unit {
    padding: 12px 4px;
  }

  .countdown-unit strong {
    font-size: 24px;
  }

  .auction-rules {
    padding: 24px 18px;
  }

  .rule-card {
    padding: 20px;
  }

  .activity-row {
    gap: 8px;
  }

  .activity-event {
    gap: 8px;
  }

  .activity-row small {
    font-size: 10px;
  }

  .empty-state {
    padding: 35px 20px;
  }
}


/* ==========================================
   EXTRA SMALL MOBILE
========================================== */

@media (max-width: 380px) {

  .auction-page {
    padding-left: 10px;
    padding-right: 10px;
  }

  .auction-hero {
    padding: 26px 18px;
  }

  .auction-hero h1 {
    font-size: 30px;
  }

  .auction-panel {
    padding: 16px;
  }

  .product-panel {
    padding: 0;
  }

  .countdown-unit strong {
    font-size: 21px;
  }

  .capacity-footer {
    flex-direction: column;
  }

  .activity-row {
    align-items: flex-start;
  }
}


/* ==========================================
   REDUCED MOTION ACCESSIBILITY
========================================== */

@media (prefers-reduced-motion: reduce) {

  .status-dot,
  .connection-dot,
  .spinning {
    animation: none;
  }

  .hero-primary,
  .hero-secondary,
  .primary-button,
  .secondary-button,
  .capacity-fill,
  .rule-card,
  .quick-bids button {
    transition: none;
  }

  .hero-primary:hover,
  .hero-secondary:hover,
  .rule-card:hover {
    transform: none;
  }
}

/* ==========================================
   AUCTION WINNER ADDRESS SELECTION
========================================== */

.winner-address-section {
  display: grid;
  gap: 16px;
  width: 100%;
  text-align: left;
}

.winner-address-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 10px;
}

.winner-address-header h3 {
  margin: 0;
  color: var(--tx-text-primary);
  font-family: var(--tx-font-body);
  font-size: 15px;
  font-weight: 600;
}

.address-text-button {
  padding: 5px 0;
  border: none;
  background: transparent;
  color: var(--tx-action);
  font-family: var(--tx-font-body);
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: color var(--tx-transition);
}

.address-text-button:hover {
  color: var(--tx-action-hover);
  text-decoration: underline;
}

.address-text-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* Address loading and empty states */

.checkout-address-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 24px 16px;
  border: 1px dashed var(--tx-border);
  border-radius: var(--tx-radius-md);
  background: var(--tx-surface-raised);
  color: var(--tx-text-muted);
  text-align: center;
  font-size: 13px;
  line-height: 1.6;
}

.checkout-address-state strong {
  color: var(--tx-text-primary);
}

.checkout-address-state svg {
  color: var(--tx-action);
}

.checkout-address-state.address-error {
  background: var(--tx-danger-soft);
  border-color: var(--tx-danger-border);
  color: var(--tx-danger);
}

.checkout-address-state.address-error svg {
  color: var(--tx-danger);
}

/* Saved address cards */

.checkout-address-list {
  display: grid;
  gap: 12px;
  max-height: 340px;
  overflow-y: auto;
  padding: 3px;
}

.checkout-address-card {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-md);
  background: var(--tx-surface-white);
  cursor: pointer;
  transition:
    background var(--tx-transition),
    border-color var(--tx-transition),
    box-shadow var(--tx-transition);
}

.checkout-address-card:hover {
  border-color: var(--tx-border-hover);
  background: var(--tx-surface-hover);
}

.checkout-address-card.selected {
  border-color: var(--tx-action);
  background: var(--tx-market-selected);
  box-shadow: 0 0 0 1px var(--tx-action);
}

.checkout-address-card input[type="radio"] {
  width: 17px;
  height: 17px;
  margin: 3px 0 0;
  flex-shrink: 0;
  accent-color: var(--tx-action);
  cursor: pointer;
}

.checkout-address-card:focus-within {
  outline: 2px solid var(--tx-action);
  outline-offset: 2px;
}

.checkout-address-content {
  display: flex;
  flex-direction: column;
  gap: 5px;
  flex: 1;
  min-width: 0;
  overflow-wrap: anywhere;
}

.checkout-recipient {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.checkout-recipient strong {
  color: var(--tx-text-primary);
  font-size: 14px;
  font-weight: 600;
}

.checkout-default-tag {
  padding: 3px 8px;
  border-radius: var(--tx-radius-full);
  background: var(--tx-success-soft);
  color: var(--tx-success);
  font-size: 10px;
  font-weight: 600;
}

.checkout-address-phone {
  color: var(--tx-text-secondary);
  font-size: 13px;
}

.checkout-address-line {
  color: var(--tx-text-muted);
  font-size: 12px;
  line-height: 1.6;
}

/* Cash on Delivery payment card */

.checkout-payment-method {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border: 1px solid var(--tx-success-border);
  border-radius: var(--tx-radius-md);
  background: var(--tx-success-soft);
}

.checkout-payment-method > svg {
  color: var(--tx-success);
  flex-shrink: 0;
}

.checkout-payment-method > div {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
  min-width: 0;
}

.checkout-payment-method strong {
  color: var(--tx-text-primary);
  font-size: 14px;
  font-weight: 600;
}

.checkout-payment-method span {
  color: var(--tx-text-secondary);
  font-size: 12px;
  line-height: 1.5;
}

/* Responsive layout */

@media (max-width: 480px) {

  .checkout-address-card {
    padding: 12px;
  }

  .checkout-payment-method {
    padding: 12px;
  }

  .winner-address-header h3 {
    font-size: 14px;
  }

  .checkout-address-list {
    max-height: 280px;
  }

}

</style>