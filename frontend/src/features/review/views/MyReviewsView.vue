<template>
  <main class="my-reviews-page">

    <header class="page-heading">

      <div>
        <span class="eyebrow">
          {{ $t('batchAccount.s78') }}
        </span>

        <h1>{{ $t('batchAccount.s79') }}</h1>

        <p>
          {{ $t('batchAccount.s80') }}
        </p>
      </div>

      <router-link
        :to="{ name: 'my-orders', query: { tab: 'purchases' } }"
        class="orders-link"
      >
        <ShoppingBag :size="18" />
        {{ $t('batchAccount.s81') }}
      </router-link>

    </header>

    <div class="statistics">

      <div class="stat-card">
        <MessageSquare :size="24" />
        <strong>{{ reviewStore.totalReviews }}</strong>
        <span>{{ $t('batchAccount.s82') }}</span>
      </div>

      <div class="stat-card">
        <Star :size="24" />
        <strong>{{ reviewStore.averageRating.toFixed(1) }}</strong>
        <span>{{ $t('batchAccount.s83') }}</span>
      </div>

      <div class="stat-card">
        <ShieldCheck :size="24" />
        <strong>{{ verifiedCount }}</strong>
        <span>{{ $t('batchAccount.s84') }}</span>
      </div>

    </div>

    <div class="review-toolbar">

      <div class="search-field">
        <Search :size="19" />

        <input
          v-model="keyword"
          type="search"
          :placeholder="$t('batchAccount.s89')"
          :aria-label="$t('batchAccount.s90')"
        />
      </div>

      <select v-model="ratingFilter" :aria-label="$t('batchAccount.s91')">
        <option :value="0">{{ $t('batchAccount.s85') }}</option>

        <option
          v-for="star in [5, 4, 3, 2, 1]"
          :key="star"
          :value="star"
        >
          {{ star }} {{ star === 1 ? 'star' : 'stars' }}
        </option>
      </select>

      <button
        type="button"
        class="refresh-button"
        :disabled="reviewStore.loading"
        @click="loadReviews"
      >
        <RefreshCw :size="18" />
        {{ $t('batchAccount.s3') }}
      </button>

    </div>

    <div v-if="reviewStore.loading" class="state-panel">
      <el-skeleton :rows="6" animated />
    </div>

    <div v-else-if="loadError" class="state-panel empty-state">
      <AlertCircle :size="36" />

      <h3>{{ $t('batchAccount.s86') }}</h3>

      <p>{{ loadError }}</p>

      <button
        type="button"
        class="primary-button"
        @click="loadReviews"
      >
        {{ $t('batchAccount.s87') }}
      </button>
    </div>

    <div v-else-if="filteredReviews.length" class="reviews-list">

      <ReviewCard
        v-for="review in filteredReviews"
        :key="review.id"
        :review="review"
        :reviewer="{ username: authStore.username }"
        :product="products[review.productId]"
        :editable="true"
        :busy="reviewStore.busy"
        @edit="openEditDialog"
        @delete="confirmDelete"
      />

    </div>

    <div v-else class="state-panel empty-state">

      <MessageSquare :size="42" />

      <h3>
        {{ reviewStore.myReviews.length
          ? 'No matching reviews'
          : 'You have not written any reviews yet' }}
      </h3>

      <p>
        {{ reviewStore.myReviews.length
          ? 'Try changing your search or rating filter.'
          : 'You can review products after completing your purchases.' }}
      </p>

      <router-link
        v-if="!reviewStore.myReviews.length"
        :to="{ name: 'my-orders', query: { tab: 'purchases' } }"
        class="primary-button"
      >
        {{ $t('batchAccount.s88') }}
      </router-link>

    </div>

    <ReviewDialog
      v-model="dialogVisible"
      :review="selectedReview"
      :product="products[selectedReview?.productId]"
      @saved="handleSaved"
    />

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

import { ElMessage, ElMessageBox } from 'element-plus'

import {
  ShoppingBag,
  MessageSquare,
  Star,
  ShieldCheck,
  Search,
  RefreshCw,
  AlertCircle
} from 'lucide-vue-next'

import { useAuthStore } from '@/features/auth/stores/authStore'
import { productApi } from '@/features/product/api/productApi'
import { useReviewStore } from '../stores/reviewStore'

import ReviewCard from '../components/ReviewCard.vue'
import ReviewDialog from '../components/ReviewDialog.vue'

const authStore = useAuthStore()
const reviewStore = useReviewStore()

const keyword = ref('')
const ratingFilter = ref(0)
const products = ref({})
const loadError = ref('')
const dialogVisible = ref(false)
const selectedReview = ref(null)

let requestVersion = 0

const verifiedCount = computed(
  () => reviewStore.myReviews.filter(
    review => review.verifiedPurchase
  ).length
)

const filteredReviews = computed(() => {

  const query = keyword.value.trim().toLowerCase()

  return reviewStore.myReviews.filter(review => {

    const product = products.value[review.productId]

    const searchableText = [
      product?.name,
      review.comment,
      `order #${review.orderId}`,
      `product #${review.productId}`
    ].filter(Boolean).join(' ').toLowerCase()

    const matchesKeyword =
      !query || searchableText.includes(query)

    const matchesRating =
      !ratingFilter.value ||
      review.rating === ratingFilter.value

    return matchesKeyword && matchesRating
  })
})

async function loadReviews() {

  const version = ++requestVersion
  const session = authStore.sessionVersion

  loadError.value = ''
  products.value = {}

  try {

    const reviews = await reviewStore.fetchMyReviews()

    if (
      version !== requestVersion ||
      session !== authStore.sessionVersion
    ) return

    const productIds = [
      ...new Set(reviews.map(review => review.productId))
    ].filter(Boolean)

    for (let index = 0; index < productIds.length; index += 5) {

      if (
        version !== requestVersion ||
        session !== authStore.sessionVersion
      ) return

      const batch = productIds.slice(index, index + 5)

      const results = await Promise.allSettled(
        batch.map(id => productApi.getProductById(id))
      )

      if (
        version !== requestVersion ||
        session !== authStore.sessionVersion
      ) return

      results.forEach((result, i) => {

        if (result.status === 'fulfilled') {
          products.value[batch[i]] = result.value
        }
      })
    }

  } catch (error) {

    if (
      version === requestVersion &&
      session === authStore.sessionVersion
    ) {
      loadError.value =
        error.message || 'Unable to load reviews.'
    }
  }
}

function openEditDialog(review) {

  if (reviewStore.busy) return

  selectedReview.value = review
  dialogVisible.value = true
}

function handleSaved() {
  selectedReview.value = null
  dialogVisible.value = false
}

async function confirmDelete(review) {

  if (reviewStore.busy) return

  const session = authStore.sessionVersion

  try {

    await ElMessageBox.confirm(
      'Your review will be removed and the product rating will be recalculated.',
      'Delete this review?',
      {
        confirmButtonText: 'Delete review',
        cancelButtonText: 'Cancel',
        type: 'warning'
      }
    )

  } catch {
    return
  }

  if (session !== authStore.sessionVersion) return

  try {

    const deleted = await reviewStore.deleteReview(review.id)

    if (
      deleted &&
      session === authStore.sessionVersion
    ) {
      ElMessage.success('Review deleted successfully.')
    }

  } catch (error) {

    if (session === authStore.sessionVersion) {
      ElMessage.error(
        error.message || 'Unable to delete review.'
      )
    }
  }
}

watch(
  () => authStore.sessionVersion,
  () => {
    requestVersion++
    products.value = {}
    selectedReview.value = null
    dialogVisible.value = false
    loadError.value = ''
  }
)

onMounted(loadReviews)

onBeforeUnmount(() => {
  requestVersion++
})
</script>

<style scoped>
.my-reviews-page {
  max-width: 1180px;
  margin: 0 auto;
  padding: 48px 24px 80px;
  display: flex;
  flex-direction: column;
  gap: 28px;
  color: var(--tx-text-primary);
}

.page-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 20px;
}

.eyebrow {
  color: var(--tx-action);
  text-transform: uppercase;
  letter-spacing: 1.6px;
  font-size: 11px;
  font-weight: 600;
}

.page-heading h1 {
  font-family: var(--tx-font-heading);
  font-size: clamp(32px, 5vw, 46px);
  margin: 10px 0;
}

.page-heading p {
  color: var(--tx-text-muted);
  font-size: 14px;
  margin: 0;
  line-height: 1.7;
}

.orders-link,
.primary-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 18px;
  border: 0;
  border-radius: 9px;
  background: var(--tx-action);
  color: var(--tx-on-action);
  text-decoration: none;
  font: inherit;
  font-size: 14px;
  cursor: pointer;
}

.statistics {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
}

.stat-card {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 24px;
  border: 1px solid var(--tx-border);
  border-radius: 14px;
  background: var(--tx-surface-white);
}

.stat-card svg {
  color: var(--tx-accent);
}

.stat-card strong {
  font-family: var(--tx-font-heading);
  font-size: 32px;
}

.stat-card span {
  font-size: 13px;
  color: var(--tx-text-muted);
}

.review-toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.search-field {
  display: flex;
  align-items: center;
  flex: 1;
  min-width: 200px;
  gap: 10px;
  padding: 12px 16px;
  border: 1px solid var(--tx-border);
  border-radius: 9px;
  background: var(--tx-input-background);
  color: var(--tx-text-muted);
}

.search-field input {
  width: 100%;
  border: 0;
  outline: none;
  background: transparent;
  color: var(--tx-text-primary);
  font: inherit;
  font-size: 14px;
}

.search-field:focus-within {
  border-color: var(--tx-action);
}

.review-toolbar select,
.refresh-button {
  padding: 12px 16px;
  border: 1px solid var(--tx-border);
  border-radius: 9px;
  background: var(--tx-surface-white);
  color: var(--tx-text-primary);
  font: inherit;
  font-size: 13px;
}

.refresh-button {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.refresh-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.reviews-list {
  display: grid;
  gap: 18px;
}

.state-panel {
  padding: 48px 24px;
  border: 1px solid var(--tx-border);
  border-radius: 16px;
  background: var(--tx-surface-white);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  gap: 16px;
}

.empty-state svg {
  color: var(--tx-accent);
}

.empty-state h3 {
  margin: 0;
  font-family: var(--tx-font-heading);
  font-size: 23px;
}

.empty-state p {
  margin: 0;
  color: var(--tx-text-muted);
  line-height: 1.7;
}

@media (max-width: 650px) {
  .my-reviews-page {
    padding: 28px 16px 48px;
  }

  .statistics {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .stat-card {
    padding: 18px;
  }
}
</style>