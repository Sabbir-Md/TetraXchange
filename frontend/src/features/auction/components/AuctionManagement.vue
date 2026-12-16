
<template>
  <section class="management">

    <!-- AUCTION SCHEDULE -->

    <section class="schedule-section">

      <div class="section-header">
        <div>
          <span class="section-eyebrow">
            {{ tr('DISCOVER & BID', '发现与竞价') }}
          </span>

          <h2>{{ tr('Auction schedule', '拍卖日程') }}</h2>

          <p>
            {{ tr(
              'Explore upcoming auctions and live bidding opportunities.',
              '探索即将开始的拍卖和实时竞价机会。'
            ) }}
          </p>
        </div>

        <el-button
          class="refresh-button"
          :loading="busy"
          @click="refreshAll"
        >
          <RefreshCw :size="16" />
          {{ tr('Refresh', '刷新') }}
        </el-button>
      </div>

      <el-alert
        v-if="error"
        :title="error"
        type="error"
        show-icon
        :closable="false"
        class="management-alert"
      />

      <el-skeleton
        v-if="busy && !upcoming.length"
        :rows="3"
        animated
      />

      <div
        v-else-if="!upcoming.length"
        class="empty-state"
      >
        <div class="empty-icon">
          <CalendarClock :size="32" />
        </div>

        <h3>
          {{ tr('No upcoming auctions', '暂无即将开始的拍卖') }}
        </h3>

        <p>
          {{ tr(
            'New auctions will appear here once they are approved and scheduled.',
            '新的拍卖将在审核通过并安排时间后显示在这里。'
          ) }}
        </p>
      </div>

      <div v-else class="schedule-grid">

        <article
          v-for="a in upcoming"
          :key="a.id"
          class="schedule-card"
        >

          <div class="card-top">
            <span class="reference-number">
              AUCTION #{{ a.id }}
            </span>

            <span
              class="status-badge"
              :class="String(a.status).toLowerCase()"
            >
              {{ status(a.status) }}
            </span>
          </div>

          <div class="schedule-product">

            <div class="schedule-image">
              <img
                v-if="productImage(a.productId)"
                :src="productImage(a.productId)"
                :alt="productName(a.productId)"
                @error="markImageFailed(a.productId)"
              />

              <Package v-else :size="32" />
            </div>

            <div>
              <h3>{{ productName(a.productId) }}</h3>

              <p>
                {{ getProduct(a.productId)?.category ||
                   tr('Auction product', '拍卖商品') }}
              </p>
            </div>

          </div>

          <div class="schedule-information">

            <div>
              <CalendarClock :size="17" />
              <span>{{ date(a.startsAt) }}</span>
            </div>

            <div>
              <Users :size="17" />

              <span>
                {{ a.joinedCount || 0 }} / {{ a.capacity }}
                {{ tr('participants', '参与者') }}
              </span>
            </div>

          </div>

          <div class="schedule-price">
            <small>
              {{ tr('Starting price', '起拍价') }}
            </small>

            <strong>{{ money(a.startingPrice) }}</strong>
          </div>

          <div class="card-actions">

            <el-button
              type="primary"
              @click="$emit('select', a.id)"
            >
              {{ tr('View auction', '查看拍卖') }}
              <ArrowRight :size="15" />
            </el-button>

            <el-button
              v-if="
                role === 'ADMIN' &&
                ['SCHEDULED', 'JOINING', 'BIDDING'].includes(a.status)
              "
              type="danger"
              plain
              :disabled="busy"
              @click="cancel(a.id)"
            >
              {{ tr('Cancel', '取消') }}
            </el-button>

          </div>

        </article>

      </div>

    </section>


    <!-- SELLER AUCTION REQUEST -->

    <section
      v-if="role === 'SELLER'"
      class="request-stage"
    >

      <!-- Decorative background -->

      <div class="background-grid"></div>
      <div class="background-orb orb-one"></div>
      <div class="background-orb orb-two"></div>

      <div class="background-gavel">
        <Gavel :size="320" :stroke-width="0.65" />
      </div>

      <!-- Section introduction -->

      <div class="request-intro">

        <div class="intro-icon">
          <Gavel :size="28" />
        </div>

        <span class="request-eyebrow">
          TETRAXCHANGE AUCTIONS
        </span>

        <h2>
          {{ tr(
            'Give your product the spotlight.',
            '让您的商品脱颖而出。'
          ) }}
        </h2>

        <p>
          {{ tr(
            'Turn your listings into exciting bidding opportunities and discover their true value.',
            '让您的商品开启精彩的竞价体验，发现其真正价值。'
          ) }}
        </p>

      </div>


      <!-- Glass request card -->

      <div class="request-glass-card">

        <div class="form-heading">

          <h2>
            {{ tr('Request an auction', '申请拍卖') }}
          </h2>

          <p>
            {{ tr(
              'Choose one of your products and submit it for approval.',
              '选择您的商品并提交管理员审核。'
            ) }}
          </p>

        </div>

        <el-alert
          v-if="productLoadError"
          :title="productLoadError"
          type="error"
          show-icon
          :closable="false"
          class="management-alert"
        />

        <el-alert
          v-if="formError"
          :title="formError"
          type="error"
          show-icon
          :closable="false"
          class="management-alert"
        />

        <el-form
          label-position="top"
          class="auction-form"
          @submit.prevent="submit"
        >

          <!-- Searchable product dropdown -->

          <el-form-item
            :label="tr('Select your product', '选择您的商品')"
            required
          >

            <el-select
              v-model="productId"
              filterable
              clearable
              :filter-method="filterProducts"
              :loading="productsLoading"
              :disabled="busy"
              :placeholder="tr(
                'Search by product name or category',
                '按商品名称或类别搜索'
              )"
              :no-data-text="tr(
                'No eligible products found',
                '未找到符合条件的商品'
              )"
              class="product-select"
              popper-class="auction-product-popper"
              size="large"
              @change="selectProduct"
              @visible-change="handleDropdownVisibility"
            >

              <el-option
                v-for="product in filteredProducts"
                :key="product.id"
                :label="product.name"
                :value="product.id"
                class="auction-product-option"
              >

                <div class="product-option">

                  <div class="option-image">

                    <img
                      v-if="productImage(product.id)"
                      :src="productImage(product.id)"
                      :alt="product.name"
                      @error="markImageFailed(product.id)"
                    />

                    <Package v-else :size="22" />

                  </div>

                  <div class="option-information">

                    <strong>{{ product.name }}</strong>

                    <small>
                      {{ product.category }} ·
                      {{ tr('Stock', '库存') }}:
                      {{ product.stock }}
                    </small>

                  </div>

                  <strong class="option-price">
                    {{ money(product.price) }}
                  </strong>

                </div>

              </el-option>

            </el-select>

            <div class="field-hint">

              <Search :size="13" />

              {{ tr(
                'Search your own in-stock products by name or category.',
                '按名称或类别搜索您有库存的商品。'
              ) }}

            </div>

          </el-form-item>


          <!-- Selected product preview -->

          <div
            v-if="selectedProduct"
            class="selected-product"
          >

            <div class="selected-image">

              <img
                v-if="productImage(selectedProduct.id)"
                :src="productImage(selectedProduct.id)"
                :alt="selectedProduct.name"
                @error="markImageFailed(selectedProduct.id)"
              />

              <Package v-else :size="32" />

            </div>

            <div class="selected-information">

              <span class="selected-label">
                <CheckCircle2 :size="14" />
                {{ tr('Selected product', '已选择商品') }}
              </span>

              <h3>{{ selectedProduct.name }}</h3>

              <p>{{ selectedProduct.category }}</p>

              <div class="selected-meta">

                <span>
                  {{ tr('Stock', '库存') }}:
                  {{ selectedProduct.stock }}
                </span>

                <strong>
                  {{ money(selectedProduct.price) }}
                </strong>

              </div>

            </div>

          </div>


          <!-- Starting price -->

          <el-form-item
            :label="tr('Starting price (CNY)', '起拍价（元）')"
            required
          >

            <el-input-number
              v-model="price"
              :min="0.01"
              :max="9999999999.99"
              :precision="2"
              :step="1"
              :disabled="busy"
              controls-position="right"
              size="large"
              class="price-input"
            />

            <div class="field-hint">

              {{ tr(
                'Set the minimum amount buyers can bid.',
                '设置买家可以出价的最低金额。'
              ) }}

            </div>

          </el-form-item>


          <!-- Seller note -->

          <el-form-item
            :label="tr('Note to administrator', '给管理员的备注')"
          >

            <el-input
              v-model="note"
              type="textarea"
              :rows="4"
              maxlength="1000"
              show-word-limit
              resize="vertical"
              :disabled="busy"
              :placeholder="tr(
                'Tell us why this product would be suitable for an auction...',
                '请说明为什么该商品适合参加拍卖……'
              )"
            />

          </el-form-item>


          <!-- Approval information -->

          <div class="approval-notice">

            <ShieldCheck :size="22" />

            <div>

              <strong>
                {{ tr('Admin approval required', '需要管理员审核') }}
              </strong>

              <p>
                {{ tr(
                  'Your request will be reviewed before an auction date and time are assigned.',
                  '您的申请将在安排拍卖日期和时间之前接受审核。'
                ) }}
              </p>

            </div>

          </div>


          <!-- Submit button -->

          <el-button
            native-type="submit"
            type="primary"
            size="large"
            class="submit-button"
            :loading="busy"
            :disabled="!selectedProduct || productsLoading"
          >

            <Send :size="18" />

            {{ tr('Submit auction request', '提交拍卖申请') }}

            <ArrowRight :size="17" />

          </el-button>

        </el-form>

      </div>

      <div class="request-footer">

        <ShieldCheck :size="15" />

        {{ tr(
          'Secure marketplace · Verified listings · Fair bidding',
          '安全市场 · 认证商品 · 公平竞价'
        ) }}

      </div>

    </section>


    <!-- SELLER AND ADMIN REQUEST HISTORY -->

    <section
      v-if="role === 'SELLER' || role === 'ADMIN'"
      class="history-section"
    >

      <div class="section-header">

        <div>

          <span class="section-eyebrow">
            {{ tr('AUCTION MANAGEMENT', '拍卖管理') }}
          </span>

          <h2>
            {{ role === 'SELLER'
              ? tr('My auction requests', '我的拍卖申请')
              : tr('Auction requests', '拍卖申请') }}
          </h2>

          <p>
            {{ role === 'SELLER'
              ? tr(
                  'Track your submissions and approval decisions.',
                  '跟踪您的申请和审核结果。'
                )
              : tr(
                  'Review seller submissions and schedule auctions.',
                  '审核卖家申请并安排拍卖。'
                ) }}
          </p>

        </div>

        <el-select
          v-model="requestFilter"
          class="request-filter"
        >

          <el-option
            :label="tr('All requests', '全部申请')"
            value="ALL"
          />

          <el-option
            v-for="s in requestStatuses"
            :key="s"
            :label="status(s)"
            :value="s"
          />

        </el-select>

      </div>

      <!-- Request statistics -->

      <div class="statistics-grid">

        <div class="statistic-card">
          <ClipboardList :size="22" />

          <div>
            <strong>{{ requests.length }}</strong>
            <span>{{ tr('Total requests', '全部申请') }}</span>
          </div>
        </div>

        <div class="statistic-card">
          <Clock3 :size="22" />

          <div>
            <strong>{{ countStatus('PENDING') }}</strong>
            <span>{{ tr('Pending', '待审核') }}</span>
          </div>
        </div>

        <div class="statistic-card">
          <CheckCircle2 :size="22" />

          <div>
            <strong>{{ countStatus('APPROVED') }}</strong>
            <span>{{ tr('Approved', '已批准') }}</span>
          </div>
        </div>

        <div class="statistic-card">
          <XCircle :size="22" />

          <div>
            <strong>{{ countStatus('REJECTED') }}</strong>
            <span>{{ tr('Rejected', '已拒绝') }}</span>
          </div>
        </div>

      </div>


      <!-- Empty request history -->

      <div
        v-if="!filteredRequests.length"
        class="empty-state"
      >

        <div class="empty-icon">
          <ClipboardList :size="32" />
        </div>

        <h3>
          {{ tr('No auction requests', '暂无拍卖申请') }}
        </h3>

        <p>
          {{ tr(
            'Requests matching your selected filter will appear here.',
            '符合所选筛选条件的申请将在这里显示。'
          ) }}
        </p>

      </div>


      <!-- Request cards -->

      <div v-else class="request-list">

        <article
          v-for="r in filteredRequests"
          :key="r.id"
          class="history-card"
        >

          <div class="card-top">

            <span class="reference-number">
              REQUEST #{{ r.id }}
            </span>

            <span
              class="status-badge"
              :class="String(r.status).toLowerCase()"
            >
              {{ status(r.status) }}
            </span>

          </div>

          <div class="history-product">

            <div class="history-image">

              <img
                v-if="productImage(r.product_id)"
                :src="productImage(r.product_id)"
                :alt="productName(r.product_id)"
                @error="markImageFailed(r.product_id)"
              />

              <Package v-else :size="28" />

            </div>

            <div class="history-information">

              <h3>{{ productName(r.product_id) }}</h3>

              <p>
                {{ tr('Product ID', '商品编号') }}:
                #{{ r.product_id }}
              </p>

              <small v-if="role === 'ADMIN'">
                {{ tr('Seller ID', '卖家编号') }}:
                #{{ r.seller_id }}
              </small>

            </div>

            <div class="history-price">

              <small>
                {{ tr('Starting price', '起拍价') }}
              </small>

              <strong>
                {{ money(r.proposed_starting_price) }}
              </strong>

            </div>

          </div>

          <div v-if="r.seller_note" class="request-note">

            <strong>
              {{ tr('Seller note', '卖家备注') }}
            </strong>

            <p>{{ r.seller_note }}</p>

          </div>

          <div v-if="r.review_note" class="request-note">

            <strong>
              {{ tr('Admin feedback', '管理员反馈') }}
            </strong>

            <p>{{ r.review_note }}</p>

          </div>

          <div class="history-footer">

            <span v-if="r.created_at">
              {{ date(r.created_at) }}
            </span>

            <div class="card-actions">

              <el-button
                v-if="r.auction_id"
                @click="$emit('select', r.auction_id)"
              >
                {{ tr('View auction', '查看拍卖') }}
              </el-button>

              <template v-if="r.status === 'PENDING'">

                <el-button
                  v-if="role === 'SELLER'"
                  type="danger"
                  plain
                  :disabled="busy"
                  @click="withdraw(r.id)"
                >
                  {{ tr('Withdraw', '撤回') }}
                </el-button>

                <template v-else>

                  <el-button
                    type="primary"
                    :disabled="busy"
                    @click="openApproval(r.id)"
                  >
                    {{ tr('Approve', '批准') }}
                  </el-button>

                  <el-button
                    type="danger"
                    plain
                    :disabled="busy"
                    @click="reject(r.id)"
                  >
                    {{ tr('Reject', '拒绝') }}
                  </el-button>

                </template>

              </template>

            </div>

          </div>

        </article>

      </div>

    </section>


    <!-- ADMIN APPROVAL DIALOG -->

    <el-dialog align-center append-to-body
      v-model="dialog"
      :title="tr('Schedule auction', '安排拍卖')"
      width="min(520px, 95vw)"
      :close-on-click-modal="false"
    >

      <p class="dialog-description">

        {{ tr(
          'Approve this request by selecting a future auction time and participant capacity.',
          '请选择未来的拍卖时间和参与人数上限以批准此申请。'
        ) }}

      </p>

      <el-alert
        v-if="approvalError"
        :title="approvalError"
        type="error"
        show-icon
        :closable="false"
        class="management-alert"
      />

      <el-form label-position="top">

        <el-form-item
          :label="tr('Start time (your local time)', '开始时间（本地时间）')"
          required
        >

          <el-date-picker
            v-model="start"
            type="datetime"
            :disabled-date="disabledDate"
            :placeholder="tr('Select date and time', '选择日期和时间')"
            style="width: 100%"
          />

        </el-form-item>

        <el-form-item
          :label="tr('Participant capacity', '参与人数上限')"
          required
        >

          <el-input-number
            v-model="capacity"
            :min="5"
            :max="10"
            :step="1"
            :precision="0"
            style="width: 100%"
          />

        </el-form-item>

        <el-form-item
          :label="tr('Approval note (optional)', '审核备注（可选）')"
        >

          <el-input
            v-model="approvalNote"
            type="textarea"
            :rows="3"
            maxlength="1000"
            show-word-limit
          />

        </el-form-item>

      </el-form>

      <template #footer>

        <el-button
          :disabled="busy"
          @click="dialog = false"
        >
          {{ tr('Cancel', '取消') }}
        </el-button>

        <el-button
          type="primary"
          :loading="busy"
          @click="approve"
        >
          {{ tr('Confirm schedule', '确认日程') }}
        </el-button>

      </template>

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
  ElMessage,
  ElMessageBox
} from 'element-plus'

import {
  Gavel,
  Package,
  CalendarClock,
  Users,
  RefreshCw,
  ArrowRight,
  Search,
  ShieldCheck,
  Send,
  ClipboardList,
  Clock3,
  CheckCircle2,
  XCircle
} from 'lucide-vue-next'

import { auctionApi } from '../api/auctionApi'
import { productApi } from '@/features/product/api/productApi'
import { mediaApi } from '@/features/media/api/mediaApi'
import { useAuthStore } from '@/features/auth/stores/authStore'


// COMPONENT CONFIGURATION

const props = defineProps({
  role: String
})

defineEmits(['select'])

const authStore = useAuthStore()

const { locale } = useI18n()

const tr = (en, zh) =>
  locale.value === 'zh-CN' ? zh : en


// AUCTION STATE

const upcoming = ref([])
const requests = ref([])

const busy = ref(false)
const error = ref('')
const formError = ref('')
const approvalError = ref('')


// SELLER PRODUCT STATE

const sellerProducts = ref([])
const productCache = ref({})
const failedImages = ref({})

const productsLoading = ref(false)
const productLoadError = ref('')
const productSearch = ref('')

const productId = ref('')
const price = ref(1)
const note = ref('')


// ADMIN APPROVAL STATE

const dialog = ref(false)
const start = ref(null)
const capacity = ref(5)
const selected = ref(null)
const approvalNote = ref('')


// REQUEST FILTERING

const requestFilter = ref('ALL')

const requestStatuses = [
  'PENDING',
  'APPROVED',
  'REJECTED',
  'WITHDRAWN'
]

let productRequestVersion = 0
let loadVersion = 0
let disposed = false


// LOCALIZATION

function status(value) {

  return {

    PENDING: tr('Pending', '待审核'),
    APPROVED: tr('Approved', '已批准'),
    REJECTED: tr('Rejected', '已拒绝'),
    WITHDRAWN: tr('Withdrawn', '已撤回'),

    SCHEDULED: tr('Scheduled', '已安排'),
    JOINING: tr('Joining', '报名中'),
    BIDDING: tr('Live bidding', '竞价中'),

    CANCELLED: tr('Cancelled', '已取消'),
    SETTLING: tr('Awaiting checkout', '待结算'),
    COMPLETED: tr('Completed', '已完成')

  }[value] || value

}

function money(value) {

  if (value === null || value === undefined) {
    return '—'
  }

  return new Intl.NumberFormat(locale.value, {
    style: 'currency',
    currency: 'CNY'
  }).format(Number(value))

}

function date(value) {

  if (!value) return '—'

  const raw = String(value)

  // Backend timestamps without an offset are stored in UTC.
  const normalized = /^\d{4}-\d{2}-\d{2}[T ]\d{2}:\d{2}/.test(raw)
    && !/(Z|[+-]\d{2}:?\d{2})$/i.test(raw)
    ? raw.replace(' ', 'T') + 'Z'
    : raw

  const parsed = new Date(normalized)

  if (Number.isNaN(parsed.getTime())) {
    return '—'
  }

  return parsed.toLocaleString(locale.value)

}


// PRODUCT INFORMATION

function getProduct(id) {

  return productCache.value[String(id)] ||
    sellerProducts.value.find(
      p => String(p.id) === String(id)
    ) ||
    null

}

function productName(id) {

  return getProduct(id)?.name ||
    `${tr('Product', '商品')} #${id}`

}

function productImage(id) {

  const product = getProduct(id)

  if (!product?.imageId || failedImages.value[String(id)]) {
    return null
  }

  return mediaApi.getImageUrl(product.imageId)

}

function markImageFailed(id) {

  failedImages.value[String(id)] = true

}

async function loadProductDetails(ids) {

  const uniqueIds = [...new Set(ids)]
    .filter(id => id != null && !getProduct(id))

  // Limit concurrent product detail requests.
  for (let i = 0; i < uniqueIds.length; i += 6) {

    if (disposed) return

    const batch = uniqueIds.slice(i, i + 6)

    await Promise.allSettled(

      batch.map(async id => {

        const product = await productApi.getProductById(id)

        if (!disposed && product) {
          productCache.value[String(id)] = product
        }

      })

    )

  }

}


// ELIGIBLE SELLER PRODUCTS

const eligibleProducts = computed(() => {

  const blockedIds = new Set()

  const activeAuctionIds = new Set(
    upcoming.value.map(a => String(a.id))
  )

  requests.value.forEach(request => {

    if (
      request.status === 'PENDING' ||
      (
        request.status === 'APPROVED' &&
        activeAuctionIds.has(String(request.auction_id))
      )
    ) {
      blockedIds.add(String(request.product_id))
    }

  })

  return sellerProducts.value.filter(product =>

    Number(product.stock) > 0 &&
    Number(product.price) > 0 &&
    !blockedIds.has(String(product.id))

  )

})


// SEARCH BY PRODUCT NAME OR CATEGORY

const filteredProducts = computed(() => {

  const keyword = productSearch.value
    .trim()
    .toLowerCase()

  return eligibleProducts.value.filter(product => {

    const name = String(product.name || '').toLowerCase()

    const category = String(product.category || '')
      .toLowerCase()

    return name.includes(keyword) ||
      category.includes(keyword)

  })

})

const selectedProduct = computed(() =>

  eligibleProducts.value.find(
    product => String(product.id) === String(productId.value)
  ) || null

)

function filterProducts(query) {

  productSearch.value = query || ''

}

function handleDropdownVisibility(visible) {

  if (!visible) {
    productSearch.value = ''
  }

}

function selectProduct(id) {

  productSearch.value = ''
  formError.value = ''

  const product = eligibleProducts.value.find(
    item => String(item.id) === String(id)
  )

  if (product) {
    price.value = Number(product.price)
  } else {
    price.value = 1
  }

}


// LOAD ALL SELLER LISTINGS

async function loadSellerProducts() {

  const version = ++productRequestVersion
  const session = authStore.sessionVersion

  const isCurrent = () =>
    !disposed &&
    version === productRequestVersion &&
    session === authStore.sessionVersion &&
    props.role === 'SELLER'

  productLoadError.value = ''

  if (props.role !== 'SELLER') {

    sellerProducts.value = []
    productId.value = ''
    productsLoading.value = false

    return

  }

  productsLoading.value = true

  try {

    const items = []
    const seenIds = new Set()

    let page = 1
    const size = 20

    while (true) {

      const result = await productApi.getMyListings({
        page,
        size
      })

      if (!isCurrent()) return

      if (!Array.isArray(result?.items)) {
        throw new Error(
          tr('Invalid product response', '无效的商品响应')
        )
      }

      let added = 0

      for (const product of result.items) {

        const key = String(product.id)

        if (!seenIds.has(key)) {

          seenIds.add(key)
          items.push(product)
          added++

        }

      }

      const total = Number(result.total)

      if (
        result.items.length === 0 ||
        added === 0 ||
        (Number.isFinite(total) && items.length >= total) ||
        (!Number.isFinite(total) && result.items.length < size)
      ) {
        break
      }

      page++

    }

    if (!isCurrent()) return

    sellerProducts.value = items

    items.forEach(product => {

      productCache.value[String(product.id)] = product

    })

    if (
      productId.value &&
      !items.some(p => String(p.id) === String(productId.value))
    ) {
      productId.value = ''
    }

  } catch (err) {

    if (!isCurrent()) return

    sellerProducts.value = []
    productId.value = ''

    productLoadError.value = err.message ||
      tr('Unable to load your products', '无法加载您的商品')

  } finally {

    if (version === productRequestVersion) {
      productsLoading.value = false
    }

  }

}


// REQUEST STATISTICS AND FILTERS

const filteredRequests = computed(() => {

  if (requestFilter.value === 'ALL') {
    return requests.value
  }

  return requests.value.filter(
    request => request.status === requestFilter.value
  )

})

function countStatus(value) {

  return requests.value.filter(
    request => request.status === value
  ).length

}


// LOAD AUCTION INFORMATION

async function load() {

  const version = ++loadVersion
  const session = authStore.sessionVersion
  const role = props.role

  const isCurrent = () =>
    !disposed &&
    version === loadVersion &&
    session === authStore.sessionVersion &&
    role === props.role

  busy.value = true
  error.value = ''

  try {

    const [auctionResult, requestResult] = await Promise.all([

      auctionApi.upcoming(),

      role === 'SELLER'
        ? auctionApi.mine()
        : role === 'ADMIN'
          ? auctionApi.adminRequests()
          : Promise.resolve([])

    ])

    if (!isCurrent()) return

    upcoming.value = Array.isArray(auctionResult)
      ? auctionResult
      : []

    requests.value = Array.isArray(requestResult)
      ? requestResult
      : []

    const ids = [

      ...upcoming.value.map(a => a.productId),

      ...requests.value.map(r => r.product_id)

    ]

    // Product details are optional presentation data.
    loadProductDetails(ids)

  } catch (err) {

    if (!isCurrent()) return

    error.value = err.message ||
      tr('Unable to load auctions', '无法加载拍卖信息')

  } finally {

    if (version === loadVersion) {
      busy.value = false
    }

  }

}

async function refreshAll() {

  await Promise.all([

    load(),

    loadSellerProducts()

  ])

}


// EXECUTE AUCTION ACTION

async function act(fn, successMessage, errorTarget = error) {

  if (busy.value) return false

  const session = authStore.sessionVersion

  busy.value = true
  errorTarget.value = ''

  try {

    await fn()

    if (disposed || session !== authStore.sessionVersion) {
      return false
    }

    if (successMessage) {
      ElMessage.success(successMessage)
    }

    await refreshAll()

    return true

  } catch (err) {

    if (!disposed && session === authStore.sessionVersion) {

      errorTarget.value = err.message ||
        tr('Operation failed', '操作失败')

      ElMessage.error(errorTarget.value)

    }

    return false

  } finally {

    if (session === authStore.sessionVersion) {
      busy.value = false
    }

  }

}


// SUBMIT SELLER REQUEST

async function submit() {

  formError.value = ''

  const id = Number(productId.value)
  const amount = Number(price.value)

  if (
    !selectedProduct.value ||
    !Number.isSafeInteger(id) ||
    id <= 0
  ) {

    formError.value = tr(
      'Please select an eligible product.',
      '请选择符合条件的商品。'
    )

    return

  }

  if (
    !Number.isFinite(amount) ||
    amount < 0.01 ||
    amount > 9999999999.99
  ) {

    formError.value = tr(
      'Please enter a valid starting price.',
      '请输入有效的起拍价。'
    )

    return

  }

  const successful = await act(

    () => auctionApi.submit({

      productId: id,
      startingPrice: Number(amount.toFixed(2)),
      note: note.value.trim()

    }),

    tr(
      'Auction request submitted successfully!',
      '拍卖申请提交成功！'
    ),

    formError

  )

  if (successful) {

    productId.value = ''
    productSearch.value = ''
    price.value = 1
    note.value = ''

  }

}


// WITHDRAW SELLER REQUEST

async function withdraw(id) {

  try {

    await ElMessageBox.confirm(

      tr(
        'Are you sure you want to withdraw this auction request?',
        '您确定要撤回此拍卖申请吗？'
      ),

      tr('Withdraw request', '撤回申请'),

      {
        type: 'warning',
        confirmButtonText: tr('Withdraw', '撤回'),
        cancelButtonText: tr('Cancel', '取消')
      }

    )

  } catch {

    return

  }

  await act(

    () => auctionApi.withdraw(id),

    tr('Request withdrawn successfully', '申请已成功撤回')

  )

}


// ADMIN APPROVAL

function openApproval(id) {

  selected.value = id
  start.value = null
  capacity.value = 5
  approvalNote.value = ''
  approvalError.value = ''

  dialog.value = true

}

function disabledDate(value) {

  const today = new Date()

  today.setHours(0, 0, 0, 0)

  return value.getTime() < today.getTime()

}

async function approve() {

  approvalError.value = ''

  const selectedDate = new Date(start.value)

  if (
    !start.value ||
    Number.isNaN(selectedDate.getTime()) ||
    selectedDate.getTime() <= Date.now()
  ) {

    approvalError.value = tr(
      'Choose a future auction time.',
      '请选择未来的拍卖时间。'
    )

    return

  }

  if (
    !Number.isInteger(capacity.value) ||
    capacity.value < 5 ||
    capacity.value > 10
  ) {

    approvalError.value = tr(
      'Participant capacity must be between 5 and 10.',
      '参与人数必须在5至10人之间。'
    )

    return

  }

  const successful = await act(

    () => auctionApi.approve(selected.value, {

      startsAt: selectedDate.toISOString(),
      capacity: capacity.value,
      note: approvalNote.value.trim()

    }),

    tr(
      'Auction approved and scheduled successfully!',
      '拍卖已成功批准并安排！'
    ),

    approvalError

  )

  if (successful) {
    dialog.value = false
  }

}


// REJECTION AND CANCELLATION REASON

async function reason(title) {

  try {

    const result = await ElMessageBox.prompt(

      tr(
        'Please provide a reason.',
        '请提供原因。'
      ),

      title,

      {

        inputType: 'textarea',

        confirmButtonText: tr('Confirm', '确认'),

        cancelButtonText: tr('Cancel', '取消'),

        inputValidator: value => {

          if (!value?.trim()) {

            return tr(
              'A reason is required.',
              '必须填写原因。'
            )

          }

          if (value.length > 1000) {

            return tr(
              'Maximum 1000 characters.',
              '最多1000个字符。'
            )

          }

          return true

        }

      }

    )

    return result.value.trim()

  } catch {

    return null

  }

}


// ADMIN REJECTION

async function reject(id) {

  const value = await reason(
    tr('Reject auction request', '拒绝拍卖申请')
  )

  if (!value) return

  await act(

    () => auctionApi.reject(id, value),

    tr('Auction request rejected', '拍卖申请已拒绝')

  )

}


// ADMIN CANCELLATION

async function cancel(id) {

  const value = await reason(
    tr('Cancel auction', '取消拍卖')
  )

  if (!value) return

  await act(

    () => auctionApi.cancel(id, value),

    tr('Auction cancelled successfully', '拍卖已成功取消')

  )

}


// COMPONENT LIFECYCLE

onMounted(refreshAll)

watch(

  () => [props.role, authStore.sessionVersion],

  () => {

    upcoming.value = []
    requests.value = []
    sellerProducts.value = []

    productCache.value = {}
    failedImages.value = {}

    productId.value = ''
    productSearch.value = ''
    requestFilter.value = 'ALL'

    price.value = 1
    note.value = ''

    dialog.value = false
    formError.value = ''
    approvalError.value = ''

    refreshAll()

  }

)

onBeforeUnmount(() => {

  disposed = true

  productRequestVersion++
  loadVersion++

})

</script>


<style scoped>

/* MAIN CONTAINER */

.management {
  display: flex;
  flex-direction: column;
  gap: 30px;
  margin: 24px 0 40px;
  color: var(--tx-text-primary);
}

.schedule-section,
.history-section {
  padding: 30px;
  border: 1px solid var(--tx-border);
  border-radius: 22px;
  background: var(--tx-surface-white);
}


/* SECTION HEADINGS */

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 26px;
}

.section-eyebrow {
  color: var(--tx-action);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 2.5px;
}

.section-header h2 {
  font-family: var(--tx-font-heading);
  color: var(--tx-text-primary);
  font-size: 28px;
  margin: 10px 0 8px;
}

.section-header p {
  color: var(--tx-text-muted);
  font-size: 14px;
  line-height: 1.7;
  margin: 0;
}

.refresh-button {
  border-radius: 10px;
}

.refresh-button :deep(span) {
  display: flex;
  align-items: center;
  gap: 8px;
}

.management-alert {
  margin-bottom: 20px;
}


/* EMPTY STATES */

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 42px 20px;
  text-align: center;
  border: 1px dashed var(--tx-border);
  border-radius: 16px;
  background: var(--tx-surface);
}

.empty-icon {
  width: 68px;
  height: 68px;
  display: grid;
  place-items: center;
  border-radius: 20px;
  color: var(--tx-action);
  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
  margin-bottom: 14px;
}

.empty-state h3 {
  color: var(--tx-text-primary);
  margin: 6px 0;
  font-size: 18px;
}

.empty-state p {
  color: var(--tx-text-muted);
  font-size: 14px;
  line-height: 1.7;
  max-width: 420px;
  margin: 6px 0;
}


/* UPCOMING AUCTION CARDS */

.schedule-grid {
  display: grid;
  grid-template-columns: repeat(
    auto-fit,
    minmax(min(100%, 300px), 1fr)
  );
  gap: 20px;
}

.schedule-card,
.history-card {
  padding: 22px;
  border: 1px solid var(--tx-border);
  border-radius: 16px;
  background: var(--tx-surface-white);
  transition:
    border-color .2s,
    box-shadow .2s,
    transform .2s;
}

.schedule-card:hover,
.history-card:hover {
  border-color: var(--tx-action);
  box-shadow: 0 8px 24px rgba(0, 0, 0, .05);
}

.card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.reference-number {
  color: var(--tx-text-muted);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 1.5px;
}

.schedule-product,
.history-product {
  display: flex;
  align-items: center;
  gap: 16px;
}

.schedule-image,
.history-image {
  display: grid;
  place-items: center;
  flex-shrink: 0;
  width: 76px;
  height: 76px;
  border-radius: 12px;
  overflow: hidden;
  background: var(--tx-surface);
  color: var(--tx-text-muted);
  border: 1px solid var(--tx-border);
}

.schedule-image img,
.history-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.schedule-product h3,
.history-product h3 {
  color: var(--tx-text-primary);
  font-size: 17px;
  margin: 0 0 6px;
  overflow-wrap: anywhere;
}

.schedule-product p,
.history-product p {
  color: var(--tx-text-muted);
  font-size: 13px;
  margin: 0;
}

.schedule-information {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin: 24px 0;
}

.schedule-information > div {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--tx-text-muted);
  font-size: 13px;
}

.schedule-information svg {
  color: var(--tx-action);
}

.schedule-price {
  padding: 16px;
  border-radius: 12px;
  background: var(--tx-surface);
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 18px;
}

.schedule-price small {
  color: var(--tx-text-muted);
  font-size: 12px;
}

.schedule-price strong {
  font-size: 26px;
  color: var(--tx-action);
  font-variant-numeric: tabular-nums;
}

.card-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.card-actions .el-button {
  margin-left: 0;
}

.card-actions :deep(.el-button span) {
  display: flex;
  align-items: center;
  gap: 8px;
}


/* STATUS BADGES */

.status-badge {
  display: inline-flex;
  align-items: center;
  padding: 6px 11px;
  border-radius: 30px;
  font-size: 11px;
  font-weight: 600;
  background: var(--tx-surface);
  color: var(--tx-text-muted);
}

.status-badge.pending,
.status-badge.settling {
  background: rgba(217, 158, 45, .14);
  color: #a66d13;
}

.status-badge.approved,
.status-badge.completed {
  background: rgba(48, 160, 102, .13);
  color: #238451;
}

.status-badge.rejected,
.status-badge.cancelled {
  background: rgba(220, 70, 70, .12);
  color: #c44848;
}

.status-badge.scheduled {
  background: rgba(74, 125, 195, .13);
  color: #4979b9;
}

.status-badge.joining,
.status-badge.bidding {
  background: rgba(48, 160, 102, .15);
  color: #238451;
}

:global(html.dark) .status-badge.pending,
:global(html.dark) .status-badge.settling {
  color: #f2c36d;
}

:global(html.dark) .status-badge.approved,
:global(html.dark) .status-badge.completed,
:global(html.dark) .status-badge.joining,
:global(html.dark) .status-badge.bidding {
  color: #86d7a5;
}

:global(html.dark) .status-badge.rejected,
:global(html.dark) .status-badge.cancelled {
  color: #f39a9a;
}

:global(html.dark) .status-badge.scheduled {
  color: #9bbef5;
}


/* SELLER REQUEST BACKGROUND */

.request-stage {
  position: relative;
  isolation: isolate;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 28px 30px;
  border-radius: 26px;

  background:
    radial-gradient(
      ellipse at 5% 10%,
      rgba(168, 202, 161, .25),
      transparent 45%
    ),
    radial-gradient(
      ellipse at 95% 90%,
      rgba(204, 182, 122, .18),
      transparent 45%
    ),
    linear-gradient(
      135deg,
      #102e25 0%,
      #315b49 50%,
      #17372d 100%
    );
}

.background-grid {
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

  background-size: 45px 45px;
}

.background-orb {
  position: absolute;
  z-index: -1;
  pointer-events: none;
  border-radius: 50%;
  filter: blur(65px);
}

.orb-one {
  width: 340px;
  height: 340px;
  top: -120px;
  left: -100px;
  background: rgba(163, 205, 151, .19);
}

.orb-two {
  width: 380px;
  height: 380px;
  bottom: -150px;
  right: -100px;
  background: rgba(205, 185, 133, .16);
}

.background-gavel {
  position: absolute;
  right: -65px;
  top: 22%;
  color: rgba(255, 255, 255, .045);
  transform: rotate(-18deg);
  pointer-events: none;
  z-index: -1;
}


/* REQUEST INTRODUCTION */

.request-intro {
  text-align: center;
  max-width: 650px;
  margin-bottom: 34px;
}

.intro-icon {
  width: 62px;
  height: 62px;
  display: grid;
  place-items: center;
  margin: 0 auto 20px;
  border: 1px solid rgba(255, 255, 255, .22);
  border-radius: 18px;
  background: rgba(255, 255, 255, .09);
  backdrop-filter: blur(10px);
  color: #e2eedf;
}

.request-eyebrow {
  color: #c8dfcc;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 3px;
}

.request-intro h2 {
  color: #ffffff;
  font-family: var(--tx-font-heading);
  font-size: clamp(26px, 4vw, 42px);
  line-height: 1.25;
  margin: 16px 0;
}

.request-intro p {
  color: #d3e3d8;
  font-size: 14px;
  line-height: 1.8;
  max-width: 490px;
  margin: 0 auto;
}


/* GLASS EFFECT FORM */

.request-glass-card {
  width: 100%;
  max-width: 580px;
  box-sizing: border-box;
  padding: 36px;

  background: var(--tx-surface-white);

  background: color-mix(
    in srgb,
    var(--tx-surface-white) 91%,
    transparent
  );

  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);

  border: 1px solid rgba(255, 255, 255, .28);
  border-radius: 24px;

  box-shadow:
    0 24px 70px rgba(0, 0, 0, .23),
    inset 0 1px 0 rgba(255, 255, 255, .12);

  color: var(--tx-text-primary);
}

.form-heading {
  text-align: center;
  margin-bottom: 30px;
}

.form-heading h2 {
  font-family: var(--tx-font-heading);
  color: var(--tx-text-primary);
  font-size: 28px;
  margin: 0 0 12px;
}

.form-heading p {
  color: var(--tx-text-muted);
  font-size: 14px;
  line-height: 1.7;
  margin: 0;
}

.auction-form {
  width: 100%;
}

.auction-form :deep(.el-form-item) {
  margin-bottom: 24px;
}

.auction-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: var(--tx-text-primary);
}

.auction-form :deep(.el-input__wrapper),
.auction-form :deep(.el-select__wrapper),
.auction-form :deep(.el-textarea__inner) {
  border-radius: 10px;
}

.field-hint {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 8px;
  font-size: 12px;
  color: var(--tx-text-muted);
  line-height: 1.6;
}


/* SEARCHABLE PRODUCT DROPDOWN */

.product-select,
.price-input {
  width: 100%;
}

.product-option {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
}

.auction-product-option {
  height: auto !important;
  min-height: 68px;
  padding-top: 8px;
  padding-bottom: 8px;
  line-height: 1.4;
}

.option-image {
  width: 44px;
  height: 44px;
  flex-shrink: 0;
  display: grid;
  place-items: center;
  overflow: hidden;
  border-radius: 8px;
  background: var(--tx-surface);
  color: var(--tx-text-muted);
}

.option-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.option-information {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
  gap: 5px;
}

.option-information strong {
  color: var(--tx-text-primary);
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.option-information small {
  color: var(--tx-text-muted);
  font-size: 11px;
}

.option-price {
  color: var(--tx-action);
  font-size: 13px;
  flex-shrink: 0;
}


/* SELECTED PRODUCT PREVIEW */

.selected-product {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  margin-bottom: 26px;
  border: 1px solid var(--tx-border);
  border-radius: 14px;
  background: var(--tx-surface);
}

.selected-image {
  display: grid;
  place-items: center;
  width: 84px;
  height: 84px;
  flex-shrink: 0;
  border-radius: 12px;
  overflow: hidden;
  color: var(--tx-text-muted);
  background: var(--tx-surface-white);
}

.selected-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.selected-information {
  flex: 1;
  min-width: 0;
}

.selected-label {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 11px;
  font-weight: 600;
  color: var(--tx-success);
}

.selected-information h3 {
  color: var(--tx-text-primary);
  font-size: 16px;
  margin: 7px 0;
  overflow-wrap: anywhere;
}

.selected-information p {
  color: var(--tx-text-muted);
  font-size: 12px;
  margin: 4px 0;
}

.selected-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
  font-size: 12px;
  margin-top: 8px;
}

.selected-meta span {
  color: var(--tx-text-muted);
}

.selected-meta strong {
  color: var(--tx-action);
}


/* APPROVAL INFORMATION */

.approval-notice {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  margin-bottom: 24px;
  border-radius: 12px;
  background: var(--tx-surface);
  border: 1px solid var(--tx-border);
}

.approval-notice svg {
  color: var(--tx-action);
  flex-shrink: 0;
}

.approval-notice strong {
  color: var(--tx-text-primary);
  font-size: 13px;
}

.approval-notice p {
  color: var(--tx-text-muted);
  font-size: 12px;
  line-height: 1.7;
  margin: 6px 0 0;
}


/* SUBMIT BUTTON */

.submit-button {
  width: 100%;
  min-height: 50px;
  border-radius: 11px;
  font-weight: 600;
  background: var(--tx-action);
  border-color: var(--tx-action);
  color: var(--tx-on-action);
}

.submit-button:not(.is-disabled):hover {
  background: var(--tx-action-hover);
  border-color: var(--tx-action-hover);
}

.submit-button :deep(span) {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.request-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #c8dace;
  font-size: 11px;
  text-align: center;
  margin-top: 28px;
}


/* REQUEST HISTORY STATISTICS */

.request-filter {
  width: 165px;
  flex-shrink: 0;
}

.statistics-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 28px;
}

.statistic-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px;
  border: 1px solid var(--tx-border);
  border-radius: 14px;
  background: var(--tx-surface);
}

.statistic-card svg {
  color: var(--tx-action);
  flex-shrink: 0;
}

.statistic-card > div {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.statistic-card strong {
  color: var(--tx-text-primary);
  font-size: 25px;
  font-variant-numeric: tabular-nums;
}

.statistic-card span {
  color: var(--tx-text-muted);
  font-size: 12px;
}


/* REQUEST HISTORY CARDS */

.request-list {
  display: grid;
  gap: 16px;
}

.history-information {
  flex: 1;
  min-width: 0;
}

.history-information small {
  display: block;
  margin-top: 5px;
  color: var(--tx-text-muted);
}

.history-price {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 7px;
}

.history-price small {
  color: var(--tx-text-muted);
  font-size: 11px;
}

.history-price strong {
  color: var(--tx-action);
  font-size: 22px;
}

.request-note {
  margin-top: 16px;
  padding: 14px;
  border-radius: 10px;
  background: var(--tx-surface);
}

.request-note strong {
  font-size: 12px;
  color: var(--tx-text-primary);
}

.request-note p {
  font-size: 13px;
  color: var(--tx-text-muted);
  line-height: 1.7;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  margin: 6px 0 0;
}

.history-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 14px;
  padding-top: 18px;
  margin-top: 18px;
  border-top: 1px solid var(--tx-border);
}

.history-footer > span {
  color: var(--tx-text-muted);
  font-size: 12px;
}


/* ADMIN DIALOG */

.dialog-description {
  color: var(--tx-text-muted);
  font-size: 14px;
  line-height: 1.7;
  margin: 0 0 24px;
}


/* DARK THEME */

:global(html.dark) .request-glass-card {
  background: color-mix(
    in srgb,
    var(--tx-surface-white) 90%,
    transparent
  );

  border-color: rgba(255, 255, 255, .12);
}

:global(html.dark) .request-stage {
  background:
    radial-gradient(
      ellipse at 10% 10%,
      rgba(112, 170, 132, .16),
      transparent 45%
    ),
    radial-gradient(
      ellipse at 90% 90%,
      rgba(178, 155, 98, .10),
      transparent 45%
    ),
    linear-gradient(
      135deg,
      #101e19,
      #203a2e,
      #111f19
    );
}


/* RESPONSIVE DESIGN */

@media (max-width: 1000px) {

  .statistics-grid {
    grid-template-columns: repeat(2, 1fr);
  }

}

@media (max-width: 600px) {

  .management {
    gap: 20px;
  }

  .schedule-section,
  .history-section {
    padding: 18px;
    border-radius: 16px;
  }

  .section-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .section-header h2 {
    font-size: 23px;
  }

  .request-stage {
    padding: 36px 14px 24px;
    border-radius: 18px;
  }

  .request-glass-card {
    padding: 22px 18px;
    border-radius: 18px;
  }

  .form-heading h2 {
    font-size: 23px;
  }

  .request-intro {
    margin-bottom: 24px;
  }

  .statistics-grid {
    gap: 10px;
  }

  .statistic-card {
    padding: 14px 10px;
    gap: 8px;
  }

  .statistic-card strong {
    font-size: 20px;
  }

  .statistic-card span {
    font-size: 11px;
  }

  .history-card,
  .schedule-card {
    padding: 16px;
  }

  .history-product {
    flex-wrap: wrap;
  }

  .history-price {
    width: 100%;
    align-items: flex-start;
    padding-top: 10px;
  }

  .history-footer {
    align-items: flex-start;
    flex-direction: column;
  }

  .selected-image {
    width: 64px;
    height: 64px;
  }

  .request-filter {
    width: 100%;
  }

  .background-gavel {
    display: none;
  }

}

@media (prefers-reduced-motion: reduce) {

  .schedule-card,
  .history-card {
    transition: none;
  }

}

</style>
