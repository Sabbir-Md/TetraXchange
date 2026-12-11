<template>
  <div class="review-summary">

    <div class="rating-overview">

      <strong class="average-rating">
        {{ average.toFixed(1) }}
      </strong>

      <ReviewStars
        :model-value="average"
        :size="22"
      />

      <span class="review-count">
        {{ total }} {{ total === 1 ? 'review' : 'reviews' }}
      </span>

    </div>

    <div class="rating-distribution">

      <div
        v-for="item in distribution"
        :key="item.star"
        class="distribution-row"
      >
        <span class="star-label">
          {{ item.star }} ★
        </span>

        <div
          class="distribution-track"
          role="progressbar"
          :aria-label="`${item.star} star reviews`"
          :aria-valuenow="item.percentage"
          :aria-valuemin="0"
          :aria-valuemax="100"
        >
          <div
            class="distribution-fill"
            :style="{ width: item.percentage + '%' }"
          />
        </div>

        <span class="distribution-count">
          {{ item.count }}
        </span>
      </div>

    </div>

  </div>
</template>

<script setup>
import { computed } from 'vue'
import ReviewStars from './ReviewStars.vue'

const props = defineProps({
  summary: {
    type: Object,
    default: () => ({})
  }
})

const average = computed(
  () => Number(props.summary?.averageRating || 0)
)

const total = computed(
  () => Number(props.summary?.totalReviews || 0)
)

const distribution = computed(() => {

  const values = [
    props.summary?.fiveStar,
    props.summary?.fourStar,
    props.summary?.threeStar,
    props.summary?.twoStar,
    props.summary?.oneStar
  ]

  return values.map((value, index) => {

    const count = Number(value || 0)

    return {
      star: 5 - index,
      count,
      percentage: total.value
        ? Math.round(count / total.value * 100)
        : 0
    }
  })
})
</script>

<style scoped>
.review-summary {
  display: grid;
  grid-template-columns: 180px 1fr;
  align-items: center;
  gap: 32px;
  padding: 28px;
  border: 1px solid var(--tx-border);
  border-radius: 16px;
  background: var(--tx-surface-white);
}

.rating-overview {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.average-rating {
  font-family: var(--tx-font-heading);
  font-size: 52px;
  line-height: 1;
  color: var(--tx-text-primary);
}

.review-count {
  color: var(--tx-text-muted);
  font-size: 13px;
}

.rating-distribution {
  display: grid;
  gap: 12px;
}

.distribution-row {
  display: grid;
  grid-template-columns: 34px 1fr 32px;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: var(--tx-text-primary);
}

.distribution-track {
  height: 9px;
  background: var(--tx-surface);
  border-radius: 20px;
  overflow: hidden;
}

.distribution-fill {
  height: 100%;
  background: var(--tx-accent);
  border-radius: inherit;
  transition: width 0.3s ease;
}

.distribution-count {
  text-align: right;
  color: var(--tx-text-muted);
}

@media (max-width: 600px) {
  .review-summary {
    grid-template-columns: 1fr;
    gap: 24px;
    padding: 20px;
  }
}
</style>