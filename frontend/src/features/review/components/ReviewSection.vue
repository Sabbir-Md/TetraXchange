<template>
  <section class="review-section">

    <div class="section-heading">
      <div>
        <span class="eyebrow">{{ $t('batchProfile.s76') }}</span>

        <h2>{{ title }}</h2>

        <p>{{ $t('batchProfile.s77') }}</p>
      </div>

      <button
        type="button"
        class="refresh-button"
        :disabled="loading"
        @click="loadReviews"
      >
        <RefreshCw :size="17" />
        {{ $t('batchProfile.s78') }}
      </button>
    </div>

    <div v-if="loading" class="loading-state">
      <el-skeleton :rows="5" animated />
    </div>

    <div v-else-if="error" class="error-state">
      <AlertCircle :size="24" />

      <p>{{ error }}</p>

      <button type="button" @click="loadReviews">
        {{ $t('batchProfile.s79') }}
      </button>
    </div>

    <template v-else>

      <ReviewSummary
        v-if="summary"
        :summary="summary"
      />

      <div v-if="reviews.length" class="review-toolbar">

        <span>
          Showing {{ filteredReviews.length }}
          of {{ reviews.length }} loaded reviews
        </span>

        <select v-model="ratingFilter">
          <option :value="0">{{ $t('batchProfile.s80') }}</option>

          <option
            v-for="star in [5, 4, 3, 2, 1]"
            :key="star"
            :value="star"
          >
            {{ star }} {{ star === 1 ? 'star' : 'stars' }}
          </option>
        </select>

      </div>

      <div v-if="filteredReviews.length" class="review-list">

        <ReviewCard
          v-for="review in filteredReviews"
          :key="review.id"
          :review="review"
          :reviewer="reviewers[review.reviewerId]"
        />

      </div>

      <div v-else class="empty-state">

        <MessageSquare :size="34" />

        <h3>
          {{ reviews.length
            ? 'No matching reviews'
            : 'No reviews yet' }}
        </h3>

        <p>
          {{ reviews.length
            ? 'Try selecting a different rating.'
            : 'Verified customer feedback will appear here.' }}
        </p>

      </div>

    </template>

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
  RefreshCw,
  AlertCircle,
  MessageSquare
} from 'lucide-vue-next'

import { reviewApi } from '../api/reviewApi'
import { useReviewStore } from '../stores/reviewStore'
import { userApi } from '@/features/user/api/userApi'

import ReviewSummary from './ReviewSummary.vue'
import ReviewCard from './ReviewCard.vue'

const props = defineProps({
  productId: {
    type: [Number, String],
    default: null
  },
  sellerId: {
    type: [Number, String],
    default: null
  },
  title: {
    type: String,
    default: 'Customer reviews'
  }
})

const reviewStore = useReviewStore()

const reviews = ref([])
const summary = ref(null)
const reviewers = ref({})
const loading = ref(false)
const error = ref('')
const ratingFilter = ref(0)

let requestVersion = 0

const filteredReviews = computed(() => {

  if (!ratingFilter.value) return reviews.value

  return reviews.value.filter(
    review => review.rating === ratingFilter.value
  )
})

async function loadReviews() {

  const version = ++requestVersion

  loading.value = true
  error.value = ''
  reviews.value = []
  summary.value = null
  reviewers.value = {}

  try {

    let result
    let ratingSummary = null

    if (props.productId) {

      const responses = await Promise.all([
        reviewApi.getProductReviews(props.productId),
        reviewApi.getProductSummary(props.productId)
      ])

      result = responses[0]
      ratingSummary = responses[1]

    } else if (props.sellerId) {

      result = await reviewApi.getSellerReviews(
        props.sellerId
      )

    } else {

      return
    }

    if (version !== requestVersion) return

    if (!Array.isArray(result)) {
      throw new Error('Invalid review list response.')
    }

    reviews.value = result
    summary.value = ratingSummary

    const reviewerIds = [
      ...new Set(result.map(review => review.reviewerId))
    ].filter(Boolean)

    // Limit simultaneous User Service requests.
    for (let index = 0; index < reviewerIds.length; index += 5) {

      if (version !== requestVersion) return

      const batch = reviewerIds.slice(index, index + 5)

      const profiles = await Promise.allSettled(
        batch.map(id => userApi.getUserById(id))
      )

      if (version !== requestVersion) return

      profiles.forEach((profile, i) => {

        if (profile.status === 'fulfilled') {
          reviewers.value[batch[i]] = profile.value
        }
      })
    }

  } catch (err) {

    if (version === requestVersion) {
      error.value =
        err.message || 'Unable to load reviews.'
    }

  } finally {

    if (version === requestVersion) {
      loading.value = false
    }
  }
}

watch(
  () => [
    props.productId,
    props.sellerId,
    reviewStore.revision
  ],
  () => {
    ratingFilter.value = 0
    loadReviews()
  },
  { immediate: true }
)

onBeforeUnmount(() => {
  requestVersion++
})
</script>

<style scoped>
.review-section {
  display: flex;
  flex-direction: column;
  gap: 24px;
  color: var(--tx-text-primary);
}

.section-heading {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

.eyebrow {
  color: var(--tx-action);
  text-transform: uppercase;
  letter-spacing: 1.5px;
  font-size: 11px;
  font-weight: 600;
}

.section-heading h2 {
  font-family: var(--tx-font-heading);
  font-size: 30px;
  margin: 8px 0;
}

.section-heading p {
  margin: 0;
  font-size: 14px;
  color: var(--tx-text-muted);
}

.refresh-button {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  border: 1px solid var(--tx-border);
  border-radius: 8px;
  background: var(--tx-surface-white);
  color: var(--tx-text-primary);
  padding: 10px 14px;
  cursor: pointer;
}

.refresh-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.review-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  color: var(--tx-text-muted);
  font-size: 13px;
}

.review-toolbar select {
  padding: 10px 14px;
  border: 1px solid var(--tx-border);
  border-radius: 8px;
  color: var(--tx-text-primary);
  background: var(--tx-input-background);
}

.review-list {
  display: grid;
  gap: 16px;
}

.loading-state,
.empty-state,
.error-state {
  padding: 40px 24px;
  border: 1px solid var(--tx-border);
  border-radius: 14px;
  background: var(--tx-surface-white);
}

.empty-state,
.error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  gap: 12px;
  color: var(--tx-text-muted);
}

.empty-state h3,
.empty-state p,
.error-state p {
  margin: 0;
}

.empty-state svg {
  color: var(--tx-accent);
}

.error-state svg {
  color: var(--tx-danger);
}

.error-state button {
  padding: 10px 18px;
  border: 0;
  border-radius: 8px;
  background: var(--tx-action);
  color: var(--tx-on-action);
  cursor: pointer;
}
</style>