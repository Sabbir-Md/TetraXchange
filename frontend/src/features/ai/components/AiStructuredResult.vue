
<template>
  <div class="structured-result">

    <!-- Scam Detection -->
    <template v-if="isScamResult">

      <div class="assessment-heading">
        <ShieldAlert :size="23" />
        <h3>Scam Risk Assessment</h3>
      </div>

      <div class="status-row">
        <span>Detected risk level</span>

        <span
          class="status-badge"
          :class="riskClass"
        >
          {{ riskLevel }} RISK
        </span>
      </div>

      <section class="assessment-section">

        <h4>
          <AlertTriangle :size="17" />
          Warning Indicators
        </h4>

        <div
          v-if="result.indicators.length"
          class="indicator-list"
        >
          <div
            v-for="(indicator, index) in result.indicators"
            :key="index"
            class="indicator-item"
          >
            <AlertCircle
              :size="17"
              class="warning-icon"
            />

            <span>{{ indicator }}</span>
          </div>
        </div>

        <p v-else class="muted">
          No specific warning indicators identified.
        </p>

      </section>

      <section class="assessment-section">

        <h4>
          <Lightbulb :size="17" />
          Recommended Action
        </h4>

        <p class="recommendation">
          {{ result.recommendation }}
        </p>

      </section>

      <div class="assessment-note">
        <Info :size="16" />

        <span>
          This is an AI-generated risk assessment,
          not a definitive fraud determination.
          Always follow TetraXchange's Cash-on-Delivery policy.
        </span>
      </div>

    </template>

    <!-- Content Moderation -->
    <template v-else-if="isModerationResult">

      <div class="assessment-heading">
        <ShieldCheck :size="23" />
        <h3>Content Moderation Report</h3>
      </div>

      <div class="status-row">

        <span>Moderation status</span>

        <span
          class="status-badge"
          :class="result.flagged ? 'danger' : 'success'"
        >
          <AlertTriangle
            v-if="result.flagged"
            :size="14"
          />

          <CheckCircle2 v-else :size="14" />

          {{ result.flagged ? 'Flagged' : 'Not flagged' }}
        </span>

      </div>

      <section class="assessment-section">

        <h4>
          <ClipboardList :size="17" />
          Detected Issues
        </h4>

        <div
          v-if="result.reasons.length"
          class="indicator-list"
        >
          <div
            v-for="(reason, index) in result.reasons"
            :key="index"
            class="indicator-item"
          >
            <AlertCircle
              :size="17"
              class="warning-icon"
            />

            <span>{{ reason }}</span>
          </div>
        </div>

        <p v-else class="muted">
          No policy violations identified by the AI model.
        </p>

      </section>

      <section class="assessment-section">

        <h4>
          <Lightbulb :size="17" />
          Recommendation
        </h4>

        <p class="recommendation">
          {{ result.recommendation }}
        </p>

      </section>

      <div class="assessment-note">
        <Info :size="16" />

        <span>
          AI moderation may produce incorrect assessments.
          Human review may still be necessary.
        </span>
      </div>

    </template>

    <!-- Smart Search -->
    <template v-else-if="operation === 'smartSearch'">

      <div class="assessment-heading">
        <Search :size="23" />
        <h3>Extracted Search Filters</h3>
      </div>

      <div class="filter-grid">

        <div
          v-for="(value, key) in result"
          :key="key"
          class="filter-card"
        >
          <span>{{ filterLabels[key] || key }}</span>

          <strong>
            {{ formatFilter(key, value) }}
          </strong>
        </div>

      </div>

      <button
        type="button"
        class="marketplace-button"
        @click="$emit('search')"
      >
        <Search :size="17" />
        Search Marketplace
      </button>

      <div class="assessment-note">
        <Info :size="16" />

        <span>
          Keyword and category filters are currently applied
          to marketplace searches. Price, condition and
          sorting filters are displayed for reference only.
        </span>
      </div>

    </template>

    <!-- Generic structured result -->
    <template v-else>

      <div class="assessment-heading">
        <ClipboardList :size="23" />
        <h3>Analysis Result</h3>
      </div>

      <div
        v-for="(value, key) in result"
        :key="key"
        class="generic-field"
      >
        <h4>{{ formatLabel(key) }}</h4>

        <ul v-if="Array.isArray(value)">
          <li
            v-for="(item, index) in value"
            :key="index"
          >
            {{ formatValue(item) }}
          </li>
        </ul>

        <p v-else>{{ formatValue(value) }}</p>
      </div>

    </template>

  </div>
</template>

<script setup>
import { computed } from 'vue'

import {
  ShieldAlert,
  ShieldCheck,
  AlertTriangle,
  AlertCircle,
  CheckCircle2,
  ClipboardList,
  Lightbulb,
  Info,
  Search
} from 'lucide-vue-next'

const props = defineProps({
  operation: {
    type: String,
    required: true
  },

  result: {
    type: [Object, Array],
    required: true
  }
})

defineEmits(['search'])

const isScamResult = computed(() => {
  return (
    props.operation === 'detectScam' &&
    typeof props.result.riskLevel === 'string' &&
    Array.isArray(props.result.indicators) &&
    typeof props.result.recommendation === 'string'
  )
})

const isModerationResult = computed(() => {
  return (
    props.operation === 'moderateContent' &&
    typeof props.result.flagged === 'boolean' &&
    Array.isArray(props.result.reasons) &&
    typeof props.result.recommendation === 'string'
  )
})

const riskLevel = computed(() => {
  return String(
    props.result.riskLevel || 'UNKNOWN'
  ).toUpperCase()
})

const riskClass = computed(() => {
  switch (riskLevel.value) {
    case 'HIGH':
    case 'CRITICAL':
      return 'danger'

    case 'MEDIUM':
    case 'MODERATE':
      return 'warning'

    case 'LOW':
      return 'success'

    default:
      return 'neutral'
  }
})

const filterLabels = {
  keyword: 'Keyword',
  category: 'Category',
  condition: 'Condition',
  minPrice: 'Minimum Price',
  maxPrice: 'Maximum Price',
  sortBy: 'Sort By'
}

const sortLabels = {
  RELEVANCE: 'Relevance',
  PRICE_ASC: 'Price: Low to High',
  PRICE_DESC: 'Price: High to Low',
  NEWEST: 'Newest First',
  OLDEST: 'Oldest First'
}

function formatFilter(key, value) {
  if (
    value === null ||
    value === undefined ||
    value === ''
  ) {
    return 'Not specified'
  }

  if (
    ['minPrice', 'maxPrice'].includes(key) &&
    typeof value === 'number'
  ) {
    return `¥${value.toLocaleString()}`
  }

  if (key === 'sortBy') {
    return sortLabels[value] || value
  }

  return formatValue(value)
}

function formatLabel(key) {
  return String(key)
    .replace(/([a-z])([A-Z])/g, '$1 $2')
    .replace(/[_-]/g, ' ')
    .replace(/^./, char => char.toUpperCase())
}

function formatValue(value) {
  if (value === null || value === undefined) {
    return 'Not specified'
  }

  if (typeof value === 'boolean') {
    return value ? 'Yes' : 'No'
  }

  if (typeof value === 'object') {
    return JSON.stringify(value, null, 2)
  }

  return String(value)
}
</script>

<style scoped>
.structured-result {
  display: flex;
  flex-direction: column;
  gap: 20px;
  color: var(--tx-text-primary);
  font-size: 13px;
  line-height: 1.75;
}

.assessment-heading {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--tx-accent);
}

.assessment-heading h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 650;
  color: var(--tx-text-primary);
}

.status-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  padding: 16px 0;
  border-top: 1px solid var(--tx-border);
  border-bottom: 1px solid var(--tx-border);
}

.status-row > span:first-child {
  font-weight: 600;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border: 1px solid currentColor;
  border-radius: 20px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: .3px;
}

.status-badge.danger {
  background: #F9E8E5;
  color: var(--tx-danger);
}

.status-badge.warning {
  background: #F7ECD7;
  color: var(--tx-warning);
}

.status-badge.success {
  background: #E7EFE1;
  color: var(--tx-success);
}

.status-badge.neutral {
  background: var(--tx-surface);
  color: var(--tx-text-muted);
}

.assessment-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.assessment-section h4,
.generic-field h4 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
  font-size: 14px;
  font-weight: 650;
  color: var(--tx-text-primary);
}

.assessment-section h4 svg {
  color: var(--tx-accent);
}

.indicator-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.indicator-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 14px;
  border: 1px solid var(--tx-border);
  border-radius: 10px;
  background: var(--tx-surface-white);
}

.warning-icon {
  flex-shrink: 0;
  margin-top: 3px;
  color: var(--tx-warning);
}

.recommendation {
  margin: 0;
  padding: 15px;
  border-left: 3px solid var(--tx-accent);
  border-radius: 0 10px 10px 0;
  background: var(--tx-surface);
}

.muted {
  margin: 0;
  color: var(--tx-text-muted);
}

.assessment-note {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding-top: 16px;
  border-top: 1px solid var(--tx-border);
  color: var(--tx-text-muted);
  font-size: 11px;
  line-height: 1.7;
}

.assessment-note svg {
  flex-shrink: 0;
  margin-top: 2px;
}

.filter-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.filter-card {
  display: flex;
  flex-direction: column;
  gap: 7px;
  padding: 14px;
  border: 1px solid var(--tx-border);
  border-radius: 10px;
  background: var(--tx-surface-white);
}

.filter-card span {
  font-size: 11px;
  color: var(--tx-text-muted);
}

.filter-card strong {
  font-size: 14px;
  overflow-wrap: anywhere;
}

.marketplace-button {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 9px;
  width: 100%;
  padding: 13px;
  border: none;
  border-radius: 10px;
  background: var(--tx-action);
  color: var(--tx-on-action);
  font: inherit;
  cursor: pointer;
}

.marketplace-button:hover {
  background: var(--tx-action-hover);
}

.generic-field {
  padding-bottom: 14px;
  border-bottom: 1px solid var(--tx-border);
}

.generic-field p {
  margin: 8px 0 0;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.generic-field ul {
  margin: 8px 0 0;
  padding-left: 20px;
  list-style-type: disc;
}

.generic-field li {
  margin-bottom: 6px;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

@media (max-width: 480px) {
  .filter-grid {
    grid-template-columns: 1fr;
  }
}
</style>