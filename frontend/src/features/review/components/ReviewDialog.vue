
<template>
  <el-dialog
    :model-value="modelValue"
    :title="editing ? 'Edit your review' : 'Write a review'"
    width="520px"
    class="tx-review-dialog"
    modal-class="tx-review-overlay"
    append-to-body
    align-center
    :lock-scroll="true"
    :close-on-click-modal="!reviewStore.saving"
    :close-on-press-escape="!reviewStore.saving"
    :show-close="!reviewStore.saving"
    @update:model-value="closeDialog"
  >

    <div class="dialog-content">

      <!-- Purchase information -->

      <div class="purchase-information">

        <div class="purchase-icon">
          <PackageCheck :size="25" />
        </div>

        <div class="purchase-details">

          <strong>
            {{ product?.name || `Product #${productId || ''}` }}
          </strong>

          <p>Order #{{ orderId }}</p>

        </div>

      </div>

      <!-- Star rating -->

      <div class="rating-input">

        <h3>How was your experience?</h3>

        <p class="rating-hint">
          Share your experience with the marketplace community.
        </p>

        <ReviewStars
          v-model="rating"
          interactive
          :size="34"
          :disabled="reviewStore.saving"
        />

        <span
          class="rating-description"
          aria-live="polite"
        >
          {{ ratingLabels[rating] }}
        </span>

      </div>

      <!-- Written feedback -->

      <div class="comment-input">

        <label for="review-comment">
          Written feedback
          <span>(optional)</span>
        </label>

        <el-input
          id="review-comment"
          v-model="comment"
          type="textarea"
          :rows="4"
          maxlength="2000"
          show-word-limit
          resize="vertical"
          :disabled="reviewStore.saving"
          placeholder="Tell other customers about your experience..."
        />

      </div>

      <!-- Verified purchase notice -->

      <div class="verified-notice">

        <ShieldCheck :size="21" />

        <span>
          Your review will be marked as a verified purchase.
        </span>

      </div>

      <!-- Error message -->

      <el-alert
        v-if="error"
        :title="error"
        type="error"
        :closable="false"
        show-icon
      />

    </div>

    <!-- Dialog footer -->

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

          <LoaderCircle
            v-if="reviewStore.saving"
            :size="17"
            class="saving-spinner"
          />

          {{
            reviewStore.saving
              ? 'Saving...'
              : editing
                ? 'Save changes'
                : 'Submit review'
          }}

        </button>

      </div>

    </template>

  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'

import {
  PackageCheck,
  ShieldCheck,
  LoaderCircle
} from 'lucide-vue-next'

import { useReviewStore } from '../stores/reviewStore'
import { useAuthStore } from '@/features/auth/stores/authStore'
import ReviewStars from './ReviewStars.vue'

// ==========================================
// PROPERTIES
// ==========================================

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

// ==========================================
// STORES AND STATE
// ==========================================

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

// ==========================================
// COMPUTED PROPERTIES
// ==========================================

const editing = computed(() =>
  Boolean(props.review?.id)
)

const orderId = computed(() =>
  props.review?.orderId || props.order?.id
)

const productId = computed(() =>
  props.review?.productId || props.order?.productId
)

const canSubmit = computed(() => {

  const validAccount =
    authStore.isBuyer || authStore.isSeller

  const validPurchase =
    editing.value ||
    props.order?.status === 'COMPLETED'

  return Boolean(
    authStore.isAuthenticated &&
    validAccount &&
    validPurchase &&
    orderId.value &&
    Number.isInteger(rating.value) &&
    rating.value >= 1 &&
    rating.value <= 5 &&
    comment.value.length <= 2000
  )

})

// ==========================================
// WATCHERS
// ==========================================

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

// ==========================================
// CLOSE DIALOG
// ==========================================

function closeDialog(value) {

  if (reviewStore.saving) return

  emit('update:modelValue', value)

}

// ==========================================
// SUBMIT OR UPDATE REVIEW
// ==========================================

async function submitReview() {

  if (
    !canSubmit.value ||
    reviewStore.busy
  ) return

  const session = authStore.sessionVersion
  const isEditing = editing.value

  error.value = ''

  try {

    const payload = {
      rating: rating.value,
      comment: comment.value
    }

    let result

    if (isEditing) {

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
      session !== authStore.sessionVersion
    ) return

    if (!result) {

      error.value =
        reviewStore.error ||
        'Unable to save your review. Please try again.'

      return

    }

    ElMessage.success(
      isEditing
        ? 'Review updated successfully.'
        : 'Thank you for sharing your feedback!'
    )

    emit('saved', result)
    emit('update:modelValue', false)

  } catch (err) {

    if (
      session !== authStore.sessionVersion
    ) return

    const status =
      err.response?.status || err.status

    error.value = status === 409
      ? 'This order may already have a review. Refresh your reviews and try again.'
      : err.message || 'Unable to save review.'

  }

}
</script>

<style scoped>
/* ==========================================
   DIALOG CONTENT
========================================== */

.dialog-content {
  display: flex;
  flex-direction: column;
  gap: 20px;

  color: var(--tx-text-primary, #17382e);
}

/* ==========================================
   PURCHASE INFORMATION
========================================== */

.purchase-information {
  display: flex;
  align-items: center;
  gap: 13px;

  padding: 14px;

  background: #edf0e7;
  border: 1px solid #d9e0d3;
  border-radius: 12px;
}

.purchase-icon {
  display: grid;
  place-items: center;

  width: 46px;
  height: 46px;

  flex-shrink: 0;

  background: #dfe7d8;
  color: #17382e;

  border-radius: 10px;
}

.purchase-details {
  min-width: 0;
}

.purchase-details strong {
  display: block;

  font-size: 15px;
  font-weight: 700;

  color: #17382e;
  overflow-wrap: anywhere;
}

.purchase-information p {
  margin: 5px 0 0;

  font-size: 12px;
  color: #637363;
}

/* ==========================================
   RATING SECTION
========================================== */

.rating-input {
  display: flex;
  flex-direction: column;
  align-items: center;

  gap: 10px;
  padding: 4px 0;

  text-align: center;
}

.rating-input h3 {
  margin: 0;

  font-size: 18px;
  font-weight: 600;
  color: #17382e;
}

.rating-hint {
  margin: 0 0 4px;

  font-size: 12px;
  line-height: 1.6;
  color: #637363;
}

.rating-description {
  min-height: 20px;

  font-size: 13px;
  font-weight: 600;

  color: var(--tx-action, #b44f35);
}

/* ==========================================
   WRITTEN FEEDBACK
========================================== */

.comment-input {
  display: flex;
  flex-direction: column;
  gap: 9px;
}

.comment-input label {
  font-size: 14px;
  font-weight: 600;
  color: #17382e;
}

.comment-input label span {
  font-weight: 400;
  color: #637363;
}

.comment-input :deep(.el-textarea__inner) {
  min-height: 110px !important;
  max-height: 220px;

  padding: 12px 14px 24px;

  background: #f8f9f4;
  color: #17382e;

  font-family: inherit;
  font-size: 14px;
  line-height: 1.6;

  border-radius: 10px;

  box-shadow:
    0 0 0 1px #cbd5c5 inset;

  transition:
    background 0.2s ease,
    box-shadow 0.2s ease;
}

.comment-input :deep(.el-textarea__inner:hover) {
  box-shadow:
    0 0 0 1px #a8b9a1 inset;
}

.comment-input :deep(.el-textarea__inner:focus) {
  background: #fffef8;

  box-shadow:
    0 0 0 1px #38664b inset;
}

.comment-input :deep(.el-textarea__inner::placeholder) {
  color: #7b8779;
}

.comment-input :deep(.el-input__count) {
  background: transparent;
  color: #637363;
  font-size: 11px;
}

/* ==========================================
   VERIFIED PURCHASE NOTICE
========================================== */

.verified-notice {
  display: flex;
  align-items: center;
  gap: 10px;

  padding: 13px;

  background: #edf0e7;
  border: 1px solid #d9e0d3;
  border-radius: 10px;

  color: #38664b;

  font-size: 12px;
  line-height: 1.6;
}

.verified-notice svg {
  flex-shrink: 0;
}

/* ==========================================
   FOOTER BUTTONS
========================================== */

.dialog-actions {
  display: flex;
  justify-content: flex-end;
  align-items: center;

  gap: 10px;
}

.dialog-actions button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;

  min-height: 43px;
  padding: 11px 20px;

  border-radius: 9px;

  font-family: inherit;
  font-size: 13px;
  font-weight: 600;

  cursor: pointer;

  transition:
    background 0.2s ease,
    border-color 0.2s ease,
    transform 0.2s ease;
}

.cancel-button {
  border: 1px solid #cbd5c5;

  background: transparent;
  color: #17382e;
}

.cancel-button:hover:not(:disabled) {
  background: #edf0e7;
  border-color: #a8b9a1;
}

.submit-button {
  min-width: 145px;

  border: 1px solid #17382e;

  background: #17382e;
  color: #ffffff;
}

.submit-button:hover:not(:disabled) {
  background: #285344;
  border-color: #285344;

  transform: translateY(-1px);
}

.dialog-actions button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}

.dialog-actions button:focus-visible {
  outline: 2px solid #38664b;
  outline-offset: 3px;
}

/* ==========================================
   LOADING ANIMATION
========================================== */

.saving-spinner {
  animation: review-spin 0.8s linear infinite;
}

@keyframes review-spin {
  to {
    transform: rotate(360deg);
  }
}

/* ==========================================
   MOBILE RESPONSIVENESS
========================================== */

@media (max-width: 600px) {

  .dialog-content {
    gap: 15px;
  }

  .purchase-information {
    padding: 12px;
  }

  .rating-input h3 {
    font-size: 16px;
  }

  .rating-hint {
    font-size: 11px;
  }

  .dialog-actions button {
    flex: 1;
    min-width: 0;
    padding: 10px 12px;
  }

}

@media (prefers-reduced-motion: reduce) {

  .saving-spinner {
    animation: none;
  }

  .dialog-actions button,
  .comment-input :deep(.el-textarea__inner) {
    transition: none;
  }

}
</style>

<style>
/* ==========================================
   GLOBAL REVIEW DIALOG POSITIONING

   These styles must remain non-scoped
   because the dialog is appended to body.
========================================== */

.tx-review-overlay.el-overlay {
  position: fixed !important;
  inset: 0 !important;

  background: rgba(15, 35, 27, 0.48);

  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
}

/* Full viewport dialog wrapper */

.tx-review-overlay .el-overlay-dialog {
  position: fixed !important;
  inset: 0 !important;

  display: flex !important;
  align-items: center;
  justify-content: center;

  width: 100%;
  height: 100%;

  padding: 20px;

  box-sizing: border-box;
  overflow: auto;
}

/* ==========================================
   MAIN DIALOG CONTAINER
========================================== */

.el-dialog.tx-review-dialog {
  --el-dialog-bg-color: #fffef8;
  --el-dialog-border-radius: 18px;

  position: relative !important;

  top: auto !important;
  right: auto !important;
  bottom: auto !important;
  left: auto !important;

  transform: none !important;

  width: 520px !important;
  max-width: 100%;

  max-height: calc(100vh - 40px);
  max-height: calc(100dvh - 40px);

  margin: auto !important;
  padding: 24px;

  display: flex;
  flex-direction: column;

  box-sizing: border-box;
  overflow: hidden;

  background: #fffef8;

  border: 1px solid #d2dacb;
  border-radius: 18px;

  box-shadow:
    0 24px 80px rgba(15, 35, 27, 0.24);
}

/* ==========================================
   DIALOG HEADER
========================================== */

.tx-review-dialog .el-dialog__header {
  flex-shrink: 0;

  margin: 0;
  padding: 0 35px 17px 0;

  border-bottom: 1px solid #dce2d7;
}

.tx-review-dialog .el-dialog__title {
  font-family:
    var(--tx-font-heading, Georgia, serif);

  font-size: 28px;
  font-weight: 700;
  line-height: 1.2;

  color: #17382e;
}

/* ==========================================
   CLOSE BUTTON
========================================== */

.tx-review-dialog .el-dialog__headerbtn {
  top: 18px;
  right: 18px;

  width: 34px;
  height: 34px;

  border-radius: 50%;

  transition: background 0.2s ease;
}

.tx-review-dialog .el-dialog__headerbtn:hover {
  background: #edf0e7;
}

.tx-review-dialog .el-dialog__headerbtn
.el-dialog__close {
  color: #17382e;
  font-size: 20px;
}

/* ==========================================
   SCROLLABLE DIALOG BODY
========================================== */

.tx-review-dialog .el-dialog__body {
  flex: 1 1 auto;

  min-height: 0;
  min-width: 0;

  padding: 20px 0;

  overflow-x: hidden;
  overflow-y: auto;

  overscroll-behavior: contain;

  scrollbar-width: thin;
  scrollbar-color: #b5c3b1 transparent;
}

.tx-review-dialog .el-dialog__body::-webkit-scrollbar {
  width: 5px;
}

.tx-review-dialog .el-dialog__body::-webkit-scrollbar-thumb {
  background: #b5c3b1;
  border-radius: 10px;
}

.tx-review-dialog .el-dialog__body::-webkit-scrollbar-track {
  background: transparent;
}

/* ==========================================
   FIXED DIALOG FOOTER
========================================== */

.tx-review-dialog .el-dialog__footer {
  flex-shrink: 0;

  margin: 0;
  padding: 16px 0 0;

  border-top: 1px solid #dce2d7;
}

/* ==========================================
   MOBILE DIALOG
========================================== */

@media (max-width: 600px) {

  .tx-review-overlay .el-overlay-dialog {
    padding: 12px;
  }

  .el-dialog.tx-review-dialog {
    width: 100% !important;

    max-height: calc(100vh - 24px);
    max-height: calc(100dvh - 24px);

    padding: 18px;
    border-radius: 14px;
  }

  .tx-review-dialog .el-dialog__title {
    font-size: 24px;
  }

  .tx-review-dialog .el-dialog__header {
    padding-bottom: 14px;
  }

  .tx-review-dialog .el-dialog__body {
    padding: 15px 0;
  }

  .tx-review-dialog .el-dialog__footer {
    padding-top: 14px;
  }

  .tx-review-dialog .el-dialog__headerbtn {
    top: 12px;
    right: 12px;
  }

}

@media (prefers-reduced-motion: reduce) {

  .tx-review-dialog .el-dialog__headerbtn {
    transition: none;
  }

}
</style>