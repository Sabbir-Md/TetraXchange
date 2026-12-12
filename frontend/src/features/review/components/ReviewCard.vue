<template>
  <article class="review-card">

    <div class="review-header">

      <div class="reviewer-avatar">
        {{ initials }}
      </div>

      <div class="reviewer-info">

        <strong>{{ reviewerName }}</strong>

        <span
          v-if="review.verifiedPurchase"
          class="verified-badge"
        >
          <ShieldCheck :size="14" />
          {{ $t('batchProfile.s71') }}
        </span>

      </div>

      <time class="review-date">
        {{ formattedDate }}
      </time>

    </div>

    <div v-if="product" class="review-product">

      <span>{{ $t('batchProfile.s72') }}</span>

      <router-link
        :to="{
          name: 'product-details',
          params: { id: review.productId }
        }"
      >
        {{ product.name }}
      </router-link>

    </div>

    <ReviewStars
      :model-value="Number(review.rating)"
      :size="18"
    />

    <p v-if="review.comment" class="review-comment">
      {{ review.comment }}
    </p>

    <p v-else class="rating-only">
      {{ $t('batchProfile.s73') }}
    </p>

    <div v-if="editable" class="review-footer">

      <span v-if="review.orderId" class="order-reference">
        Order #{{ review.orderId }}
      </span>

      <div class="review-actions">

        <button
          type="button"
          class="edit-button"
          :disabled="busy"
          @click="$emit('edit', review)"
        >
          <Pencil :size="15" />
          {{ $t('batchProfile.s74') }}
        </button>

        <button
          type="button"
          class="delete-button"
          :disabled="busy"
          @click="$emit('delete', review)"
        >
          <Trash2 :size="15" />
          {{ $t('batchProfile.s75') }}
        </button>

      </div>

    </div>

  </article>
</template>

<script setup>
import { computed } from 'vue'
import { ShieldCheck, Pencil, Trash2 } from 'lucide-vue-next'
import ReviewStars from './ReviewStars.vue'

const props = defineProps({
  review: {
    type: Object,
    required: true
  },
  reviewer: {
    type: Object,
    default: null
  },
  product: {
    type: Object,
    default: null
  },
  editable: {
    type: Boolean,
    default: false
  },
  busy: {
    type: Boolean,
    default: false
  }
})

defineEmits(['edit', 'delete'])

const reviewerName = computed(() => {

  if (props.reviewer?.username) {
    return props.reviewer.username
  }

  const name = [
    props.reviewer?.firstName,
    props.reviewer?.lastName
  ].filter(Boolean).join(' ')

  return name || 'Marketplace customer'
})

const initials = computed(
  () => reviewerName.value
    .split(/\s+/)
    .slice(0, 2)
    .map(name => name.charAt(0).toUpperCase())
    .join('')
)

const formattedDate = computed(() => {

  if (!props.review.createdAt) return ''

  const date = new Date(props.review.createdAt)

  if (Number.isNaN(date.getTime())) return ''

  return date.toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric'
  })
})
</script>

<style scoped>
.review-card {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 16px;
  padding: 24px;
  border: 1px solid var(--tx-border);
  border-radius: 14px;
  background: var(--tx-surface-white);
}

.review-header {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
}

.reviewer-avatar {
  width: 44px;
  height: 44px;
  flex-shrink: 0;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: var(--tx-surface);
  color: var(--tx-text-primary);
  font-weight: 600;
}

.reviewer-info {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
  gap: 5px;
  color: var(--tx-text-primary);
}

.reviewer-info strong {
  overflow-wrap: anywhere;
}

.verified-badge {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: var(--tx-success);
}

.review-date {
  color: var(--tx-text-muted);
  font-size: 12px;
}

.review-comment {
  margin: 0;
  color: var(--tx-text-primary);
  font-size: 14px;
  line-height: 1.8;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.rating-only {
  margin: 0;
  color: var(--tx-text-muted);
  font-size: 13px;
  font-style: italic;
}

.review-product {
  display: flex;
  flex-direction: column;
  gap: 5px;
  font-size: 12px;
  color: var(--tx-text-muted);
}

.review-product a {
  color: var(--tx-action);
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
}

.review-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  width: 100%;
  padding-top: 16px;
  border-top: 1px solid var(--tx-border);
}

.order-reference {
  font-size: 12px;
  color: var(--tx-text-muted);
}

.review-actions {
  display: flex;
  gap: 10px;
}

.review-actions button {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  border: 1px solid var(--tx-border);
  border-radius: 8px;
  background: transparent;
  font: inherit;
  font-size: 13px;
  cursor: pointer;
}

.edit-button {
  color: var(--tx-action);
}

.delete-button {
  color: var(--tx-danger);
}

.review-actions button:hover:not(:disabled) {
  background: var(--tx-surface-hover);
}

.review-actions button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

@media (max-width: 480px) {
  .review-card {
    padding: 16px;
  }

  .review-header {
    flex-wrap: wrap;
  }
}
</style>