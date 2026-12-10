<template>
  <el-dialog
    :model-value="modelValue"
    :title="editing ? 'Edit your review' : 'Write a review'"
    width="520px"
    class="tx-review-dialog"
    :close-on-click-modal="!reviewStore.saving"
    :close-on-press-escape="!reviewStore.saving"
    :show-close="!reviewStore.saving"
    @update:model-value="closeDialog"
  >

    <div class="dialog-content">

      <div class="purchase-information">

        <div class="purchase-icon">
          <PackageCheck :size="25" />
        </div>

        <div>
          <strong>
            {{ product?.name || `Product #${productId || ''}` }}
          </strong>

          <p>Order #{{ orderId }}</p>
        </div>

      </div>

      <div class="rating-input">

        <h3>How was your experience?</h3>

        <ReviewStars
          v-model="rating"
          interactive
          :size="36"
          :disabled="reviewStore.saving"
        />

        <span class="rating-description">
          {{ ratingLabels[rating] }}
        </span>

      </div>

      <div class="comment-input">

        <label for="review-comment">
          Written feedback
          <span>(optional)</span>
        </label>

        <el-input
          id="review-comment"
          v-model="comment"
          type="textarea"
          :rows="5"
          maxlength="2000"
          show-word-limit
          resize="vertical"
          :disabled="reviewStore.saving"
          placeholder="Tell other customers about your experience..."
        />

      </div>

      <div class="verified-notice">
        <ShieldCheck :size="20" />

        <span>
          Your review will be marked as a verified purchase.
        </span>
      </div>

      <el-alert
        v-if="error"
        :title="error"
        type="error"
        :closable="false"
        show-icon
      />

    </div>

    <template #footer>

      <div class="dialog-actions">

        <button
          type="button"
          class="cancel-button"
          :disabled="reviewStore.saving"
          @click="closeDialog(false)"
        >
          Cancel
        </button>

        <button
          type="button"
          class="submit-button"
          :disabled="!canSubmit || reviewStore.busy"
          @click="submitReview"
        >
          {{ reviewStore.saving
            ? 'Saving...'
            : editing
              ? 'Save changes'
              : 'Submit review' }}
        </button>

      </div>

    </template>

  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { PackageCheck, ShieldCheck } from 'lucide-vue-next'

import { useReviewStore } from '../stores/reviewStore'
import { useAuthStore } from '@/features/auth/stores/authStore'
import ReviewStars from './ReviewStars.vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  order: {
    type: Object,
    default: null
  },
  review: {
    type: Object,
    default: null
  },
  product: {
    type: Object,
    default: null
  }
})

const emit = defineEmits([
  'update:modelValue',
  'saved'
])

const reviewStore = useReviewStore()
const authStore = useAuthStore()

const rating = ref(0)
const comment = ref('')
const error = ref('')

const ratingLabels = [
  'Select a rating',
  'Very poor',
  'Poor',
  'Average',
  'Good',
  'Excellent'
]

const editing = computed(
  () => Boolean(props.review?.id)
)

const orderId = computed(
  () => props.review?.orderId || props.order?.id
)

const productId = computed(
  () => props.review?.productId || props.order?.productId
)

const canSubmit = computed(() => {

  const validAccount =
    authStore.isBuyer || authStore.isSeller

  const validPurchase =
    editing.value || props.order?.status === 'COMPLETED'

  return Boolean(
    validAccount &&
    validPurchase &&
    orderId.value &&
    Number.isInteger(rating.value) &&
    rating.value >= 1 &&
    rating.value <= 5 &&
    comment.value.length <= 2000
  )
})

watch(
  () => props.modelValue,
  open => {

    if (open) {
      rating.value = props.review?.rating || 0
      comment.value = props.review?.comment || ''
      error.value = ''
    }
  },
  { immediate: true }
)

watch(
  () => authStore.sessionVersion,
  () => {
    rating.value = 0
    comment.value = ''
    error.value = ''
    emit('update:modelValue', false)
  }
)

function closeDialog(value) {

  if (reviewStore.saving) return

  emit('update:modelValue', value)
}

async function submitReview() {

  if (!canSubmit.value || reviewStore.busy) return

  const session = authStore.sessionVersion

  error.value = ''

  try {

    const payload = {
      rating: rating.value,
      comment: comment.value
    }

    let result

    if (editing.value) {

      result = await reviewStore.updateReview(
        props.review.id,
        payload
      )

    } else {

      result = await reviewStore.createReview({
        orderId: orderId.value,
        ...payload
      })
    }

    if (
      !result ||
      session !== authStore.sessionVersion
    ) return

    ElMessage.success(
      editing.value
        ? 'Review updated successfully.'
        : 'Thank you for sharing your feedback!'
    )

    emit('saved', result)
    emit('update:modelValue', false)

  } catch (err) {

    if (session !== authStore.sessionVersion) return

    error.value = err.status === 409
      ? 'This order may already have a review. Refresh your reviews and try again.'
      : err.message || 'Unable to save review.'
  }
}
</script>

<style scoped>
.dialog-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
  color: var(--tx-text-primary);
}

.purchase-information {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px;
  border-radius: 12px;
  background: var(--tx-surface-raised);
}

.purchase-icon {
  width: 46px;
  height: 46px;
  display: grid;
  place-items: center;
  border-radius: 10px;
  background: var(--tx-surface);
  color: var(--tx-accent);
}

.purchase-information p {
  margin: 6px 0 0;
  font-size: 12px;
  color: var(--tx-text-muted);
}

.rating-input {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  text-align: center;
}

.rating-input h3 {
  margin: 0;
  font-size: 17px;
  font-weight: 500;
}

.rating-description {
  color: var(--tx-action);
  font-weight: 600;
  font-size: 14px;
}

.comment-input {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.comment-input label {
  font-weight: 500;
}

.comment-input label span {
  font-weight: 400;
  color: var(--tx-text-muted);
}

.comment-input :deep(.el-textarea__inner) {
  background: var(--tx-input-background);
  color: var(--tx-text-primary);
  box-shadow: 0 0 0 1px var(--tx-border) inset;
}

.verified-notice {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px;
  border-radius: 10px;
  background: var(--tx-surface-raised);
  color: var(--tx-accent);
  font-size: 13px;
  line-height: 1.6;
}

.verified-notice svg {
  flex-shrink: 0;
}

.dialog-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.dialog-actions button {
  padding: 11px 20px;
  border-radius: 8px;
  font: inherit;
  font-weight: 500;
  cursor: pointer;
}

.cancel-button {
  border: 1px solid var(--tx-border);
  background: transparent;
  color: var(--tx-text-primary);
}

.submit-button {
  border: 1px solid var(--tx-action);
  background: var(--tx-action);
  color: var(--tx-on-action);
}

.submit-button:hover:not(:disabled) {
  background: var(--tx-action-hover);
}

.dialog-actions button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>

<style>
.tx-review-dialog {
  --el-dialog-bg-color: var(--tx-surface-white);
  --el-dialog-border-radius: 16px;
  max-width: calc(100vw - 32px);
}

.tx-review-dialog .el-dialog__title {
  font-family: var(--tx-font-heading);
  color: var(--tx-text-primary);
}
</style>