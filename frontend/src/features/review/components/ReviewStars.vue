<template>
  <div
    class="review-stars"
    :class="{ interactive }"
    :style="{ '--star-size': size + 'px' }"
    :role="interactive ? 'group' : 'img'"
    :aria-label="`${modelValue} out of 5 stars`"
  >
    <template v-for="star in 5" :key="star">

      <button
        v-if="interactive"
        type="button"
        class="star-button"
        :class="{ filled: star <= displayedRating }"
        :disabled="disabled"
        :aria-label="`Rate ${star} out of 5`"
        :aria-pressed="modelValue === star"
        @mouseenter="hoverRating = star"
        @mouseleave="hoverRating = 0"
        @click="$emit('update:modelValue', star)"
      >
        <Star />
      </button>

      <span v-else class="static-star">
        <Star class="star-empty" />

        <span
          class="star-fill"
          :style="{ width: fillPercentage(star) + '%' }"
        >
          <Star />
        </span>
      </span>

    </template>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Star } from 'lucide-vue-next'

const props = defineProps({
  modelValue: {
    type: Number,
    default: 0
  },
  interactive: {
    type: Boolean,
    default: false
  },
  disabled: {
    type: Boolean,
    default: false
  },
  size: {
    type: Number,
    default: 18
  }
})

defineEmits(['update:modelValue'])

const hoverRating = ref(0)

const displayedRating = computed(
  () => hoverRating.value || props.modelValue
)

function fillPercentage(star) {
  return Math.max(
    0,
    Math.min(100, (props.modelValue - star + 1) * 100)
  )
}
</script>

<style scoped>
.review-stars {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.star-button {
  display: inline-flex;
  padding: 3px;
  border: 0;
  background: transparent;
  cursor: pointer;
  color: var(--tx-border);
  transition: transform 0.15s ease;
}

.star-button svg,
.static-star svg {
  width: var(--star-size);
  height: var(--star-size);
  flex-shrink: 0;
}

.star-button.filled {
  color: var(--tx-primary);
}

.star-button.filled svg {
  fill: currentColor;
}

.star-button:hover:not(:disabled) {
  transform: scale(1.12);
}

.star-button:focus-visible {
  outline: 2px solid var(--tx-action);
  border-radius: 4px;
}

.star-button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.static-star {
  display: inline-flex;
  position: relative;
  width: var(--star-size);
  height: var(--star-size);
}

.star-empty {
  color: var(--tx-border);
}

.star-fill {
  position: absolute;
  inset: 0 auto 0 0;
  overflow: hidden;
  color: var(--tx-primary);
}

.star-fill svg {
  fill: currentColor;
  max-width: none;
}
</style>