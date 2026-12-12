
<template>
  <section class="ai-history">

    <header class="history-header">
      <div class="heading-group">
        <div class="heading-icon">
          <History :size="24" />
        </div>

        <div>
          <h2>{{ $t('batchAiAdmin.s16') }}</h2>
          <p>{{ $t('batchAiAdmin.s17') }}</p>
        </div>
      </div>

      <button
        class="secondary-button"
        :disabled="busy"
        @click="refreshHistory"
      >
        <RefreshCw
          :size="16"
          :class="{ spinning: aiStore.historyLoading }"
        />
        {{ $t('batchAiAdmin.s18') }}
      </button>
    </header>

    <div class="history-filters">

      <div class="search-field">
        <Search :size="18" />

        <input
          v-model="keyword"
          type="search"
          :placeholder="$t('batchAiAdmin.s25')"
          :aria-label="$t('batchAiAdmin.s26')"
        />
      </div>

      <select
        v-model="operationFilter"
        :aria-label="$t('batchAiAdmin.s27')"
      >
        <option value="">{{ $t('batchAiAdmin.s19') }}</option>

        <option
          v-for="(operation, key) in operations"
          :key="key"
          :value="key"
        >
          {{ operation.label }}
        </option>
      </select>

    </div>

    <div
      v-if="aiStore.historyError"
      class="history-error"
      role="alert"
    >
      <AlertCircle :size="18" />
      {{ aiStore.historyError }}
    </div>

    <div
      v-if="aiStore.historyLoading"
      class="history-state"
    >
      <LoaderCircle
        :size="30"
        class="spinning"
      />
      <p>{{ $t('batchAiAdmin.s20') }}</p>
    </div>

    <div
      v-else-if="!filteredHistory.length"
      class="history-state"
    >
      <History :size="42" />

      <h3>
        {{ aiStore.history.length
          ? 'No matching records'
          : 'No AI history yet' }}
      </h3>

      <p>
        {{ aiStore.history.length
          ? 'Try a different search or operation filter.'
          : 'Your AI-generated results will appear here.' }}
      </p>

      <button
        v-if="keyword || operationFilter"
        class="secondary-button"
        @click="clearFilters"
      >
        {{ $t('batchAiAdmin.s21') }}
      </button>
    </div>

    <div v-else class="history-workspace">

      <aside class="history-list">

        <div class="list-heading">
          {{ filteredHistory.length }} records
        </div>

        <button
          v-for="record in filteredHistory"
          :key="record.id"
          class="history-item"
          :class="{
            selected: selectedRecord?.id === record.id
          }"
          @click="selectedId = record.id"
        >
          <div class="item-heading">

            <component
              :is="getOperation(record.requestType).icon"
              :size="17"
            />

            <strong>
              {{ getOperation(record.requestType).label }}
            </strong>

          </div>

          <p class="item-preview">
            {{ getPreview(record) }}
          </p>

          <div class="item-footer">

            <span>
              {{ formatDate(record.createdAt) }}
            </span>

            <span
              class="status-dot"
              :class="statusClass(record.status)"
              :title="record.status"
            />

          </div>
        </button>

      </aside>

      <article
        v-if="selectedRecord"
        class="history-detail"
      >

        <div class="detail-header">

          <div>
            <div class="detail-title">
              <component
                :is="getOperation(
                  selectedRecord.requestType
                ).icon"
                :size="22"
              />

              <h3>
                {{ getOperation(
                  selectedRecord.requestType
                ).label }}
              </h3>
            </div>

            <span class="record-date">
              {{ formatDate(selectedRecord.createdAt) }}
            </span>
          </div>

          <div class="detail-actions">

            <button
              class="icon-button"
              :title="$t('batchAiAdmin.s28')"
              :aria-label="$t('batchAiAdmin.s28')"
              :disabled="!selectedRecord.output"
              @click="copyResult"
            >
              <Check
                v-if="copied"
                :size="18"
              />
              <Copy v-else :size="18" />
            </button>

            <button
              class="icon-button delete-button"
              :title="$t('batchAiAdmin.s29')"
              :aria-label="$t('batchAiAdmin.s29')"
              :disabled="busy"
              @click="deleteRecord"
            >
              <LoaderCircle
                v-if="
                  aiStore.historyDeletingId ===
                  selectedRecord.id
                "
                :size="18"
                class="spinning"
              />
              <Trash2 v-else :size="18" />
            </button>

          </div>

        </div>

        <div class="record-metadata">

          <span
            class="status-label"
            :class="statusClass(selectedRecord.status)"
          >
            {{ selectedRecord.status || 'UNKNOWN' }}
          </span>

          <span>Record #{{ selectedRecord.id }}</span>

        </div>

        <div class="detail-content">

          <AiStructuredResult
            v-if="structuredResult"
            :operation="getOperation(
              selectedRecord.requestType
            ).operation"
            :result="structuredResult"
            @search="openSearch"
          />

          <AiMarkdown
            v-else-if="selectedRecord.output"
            :content="selectedRecord.output"
          />

          <div v-else class="no-output">
            {{ $t('batchAiAdmin.s22') }}
          </div>

        </div>

        <footer class="detail-footer">

          <span>{{ $t('batchAiAdmin.s23') }}</span>

          <span class="model-name">
            {{ selectedRecord.modelName || 'Unknown model' }}
          </span>

        </footer>

      </article>

    </div>

    <p class="history-note">
      {{ $t('batchAiAdmin.s24') }}
    </p>

  </section>
</template>

<script setup>
import {
  ref,
  computed,
  watch,
  onMounted,
  onUnmounted
} from 'vue'

import { useRouter } from 'vue-router'

import {
  History,
  Search,
  RefreshCw,
  LoaderCircle,
  AlertCircle,
  Sparkles,
  FileText,
  Tags,
  Layers,
  Coins,
  GitCompare,
  ThumbsUp,
  MessageCircle,
  Image,
  Languages,
  MessageSquare,
  Star,
  ArrowLeftRight,
  ShieldCheck,
  ShieldAlert,
  Copy,
  Check,
  Trash2
} from 'lucide-vue-next'

import {
  ElMessage,
  ElMessageBox
} from 'element-plus'

import { useAiStore } from '../stores/aiStore'

import AiMarkdown from './AiMarkdown.vue'
import AiStructuredResult from './AiStructuredResult.vue'

import { marketplaceCategories } from '../config/aiTools'

import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'

const aiStore = useAiStore()
const authStore = useAuthStore()
const accountStore = useAccountStore()
const router = useRouter()

const keyword = ref('')
const operationFilter = ref('')
const selectedId = ref(null)
const copied = ref(false)

let copyTimer = null
let disposed = false

const operations = {

  GENERATE_TITLE: {
    label: 'Generate Title',
    operation: 'generateTitle',
    icon: Sparkles
  },

  GENERATE_DESCRIPTION: {
    label: 'Generate Description',
    operation: 'generateDescription',
    icon: FileText
  },

  GENERATE_TAGS: {
    label: 'Generate Tags',
    operation: 'generateTags',
    icon: Tags
  },

  SUGGEST_CATEGORY: {
    label: 'Category Suggestion',
    operation: 'suggestCategory',
    icon: Layers
  },

  SUGGEST_PRICE: {
    label: 'Price Suggestion',
    operation: 'suggestPrice',
    icon: Coins
  },

  SMART_SEARCH: {
    label: 'Smart Search',
    operation: 'smartSearch',
    icon: Search
  },

  COMPARE_PRODUCTS: {
    label: 'Compare Products',
    operation: 'compareProducts',
    icon: GitCompare
  },

  RECOMMEND: {
    label: 'Recommendations',
    operation: 'recommendProducts',
    icon: ThumbsUp
  },

  CHAT: {
    label: 'AI Chat',
    operation: 'chat',
    icon: MessageCircle
  },

  ANALYZE_IMAGE: {
    label: 'Image Analysis',
    operation: 'analyzeImage',
    icon: Image
  },

  TRANSLATE: {
    label: 'Translation',
    operation: 'translate',
    icon: Languages
  },

  SMART_REPLY: {
    label: 'Smart Reply',
    operation: 'smartReply',
    icon: MessageSquare
  },

  SUMMARIZE_REVIEWS: {
    label: 'Review Summary',
    operation: 'summarizeReviews',
    icon: Star
  },

  MATCH_TRADE: {
    label: 'Trade Matching',
    operation: 'matchTrade',
    icon: ArrowLeftRight
  },

  DETECT_SCAM: {
    label: 'Scam Detection',
    operation: 'detectScam',
    icon: ShieldAlert
  },

  MODERATE_CONTENT: {
    label: 'Content Moderation',
    operation: 'moderateContent',
    icon: ShieldCheck
  }

}

function getOperation(type) {

  return operations[type] || {
    label: String(type || 'AI Activity')
      .replace(/_/g, ' '),
    operation: '',
    icon: Sparkles
  }

}

const busy = computed(() =>
  aiStore.historyLoading ||
  aiStore.historyDeletingId !== null
)

const filteredHistory = computed(() => {

  const query = keyword.value.trim().toLowerCase()

  return aiStore.history.filter(record => {

    if (
      operationFilter.value &&
      record.requestType !== operationFilter.value
    ) {
      return false
    }

    if (!query) return true

    const searchable = [
      record.id,
      record.requestType,
      getOperation(record.requestType).label,
      record.output,
      record.modelName,
      record.status
    ]
      .filter(value => value != null)
      .join(' ')
      .toLowerCase()

    return searchable.includes(query)

  })

})

const selectedRecord = computed(() =>

  filteredHistory.value.find(
    record => record.id === selectedId.value
  ) || filteredHistory.value[0] || null

)

const structuredResult = computed(() => {

  const output = selectedRecord.value?.output

  if (!output) return null

  try {

    const parsed = JSON.parse(output)

    return parsed && typeof parsed === 'object'
      ? parsed
      : null

  } catch {

    return null

  }

})

function formatDate(value) {

  if (!value) return 'Unknown date'

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) {
    return String(value)
  }

  return new Intl.DateTimeFormat('en', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  }).format(date)

}

function statusClass(status) {

  switch (String(status).toUpperCase()) {

    case 'SUCCESS':
      return 'success'

    case 'FAILED':
      return 'failed'

    case 'PENDING':
      return 'pending'

    default:
      return 'neutral'

  }

}

function getPreview(record) {

  if (!record.output) {
    return 'No generated output'
  }

  return String(record.output)
    .replace(/[#*`]/g, '')
    .replace(/\s+/g, ' ')
    .trim()
    .slice(0, 120)

}

function clearFilters() {

  keyword.value = ''
  operationFilter.value = ''

}

function resetCopyState() {

  copied.value = false

  clearTimeout(copyTimer)

}

async function refreshHistory() {

  if (
    !authStore.isAuthenticated ||
    !accountStore.userId ||
    busy.value
  ) {
    return
  }

  await aiStore.fetchHistory(accountStore.userId)

}

async function copyResult() {

  const output = selectedRecord.value?.output

  if (!output) return

  const session = authStore.sessionVersion
  const recordId = selectedRecord.value.id

  try {

    await navigator.clipboard.writeText(output)

    if (
      disposed ||
      session !== authStore.sessionVersion ||
      recordId !== selectedRecord.value?.id
    ) {
      return
    }

    resetCopyState()

    copied.value = true

    copyTimer = setTimeout(() => {
      copied.value = false
    }, 2000)

    ElMessage.success('Result copied')

  } catch {

    if (
      !disposed &&
      session === authStore.sessionVersion
    ) {
      ElMessage.error('Unable to copy result')
    }

  }

}

async function deleteRecord() {

  const record = selectedRecord.value
  const userId = accountStore.userId
  const session = authStore.sessionVersion

  if (!record || !userId || busy.value) return

  try {

    await ElMessageBox.confirm(
      'This AI history record will be permanently deleted.',
      'Delete AI history?',
      {
        confirmButtonText: 'Delete',
        cancelButtonText: 'Cancel',
        type: 'warning'
      }
    )

  } catch {

    return

  }

  if (
    disposed ||
    session !== authStore.sessionVersion ||
    userId !== accountStore.userId ||
    !authStore.isAuthenticated ||
    busy.value
  ) {
    return
  }

  const success = await aiStore.removeHistory(
    record.id,
    userId
  )

  if (
    disposed ||
    session !== authStore.sessionVersion
  ) {
    return
  }

  if (success) {

    if (selectedId.value === record.id) {
      selectedId.value = null
    }

    ElMessage.success('History record deleted')

  } else {

    ElMessage.error(
      aiStore.historyError || 'Unable to delete record'
    )

  }

}

function openSearch() {

  const filters = structuredResult.value

  if (!filters) return

  const query = {}

  if (
    typeof filters.keyword === 'string' &&
    filters.keyword.trim()
  ) {
    query.q = filters.keyword.trim()
  }

  if (
    marketplaceCategories.includes(filters.category)
  ) {
    query.category = filters.category
  }

  router.push({
    name: 'product-catalog',
    query
  })

}

watch(
  () => selectedRecord.value?.id,
  resetCopyState
)

watch(
  () => authStore.sessionVersion,
  () => {

    selectedId.value = null

    clearFilters()
    resetCopyState()

  },
  { flush: 'sync' }
)

onMounted(refreshHistory)

onUnmounted(() => {

  disposed = true

  clearTimeout(copyTimer)

})
</script>

<style scoped>
.ai-history {
  min-width: 0;
  color: var(--tx-text-primary);
}

.history-header,
.heading-group,
.detail-header,
.detail-title,
.detail-actions,
.record-metadata,
.detail-footer,
.item-heading,
.item-footer {
  display: flex;
  align-items: center;
}

.history-header {
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 24px;
}

.heading-group {
  gap: 14px;
}

.heading-icon {
  width: 48px;
  height: 48px;
  flex-shrink: 0;
  display: grid;
  place-items: center;
  border-radius: 14px;
  background: var(--tx-surface);
  color: var(--tx-action);
}

.history-header h2 {
  margin: 0 0 5px;
  font-family: var(--tx-font-heading);
  font-size: 25px;
}

.history-header p {
  margin: 0;
  font-size: 13px;
  color: var(--tx-text-muted);
}

.secondary-button,
.icon-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border: 1px solid var(--tx-border);
  border-radius: 9px;
  background: var(--tx-surface-white);
  color: var(--tx-text-primary);
  cursor: pointer;
  transition: background 0.2s;
}

.secondary-button {
  padding: 10px 14px;
  font-size: 13px;
  font-weight: 500;
}

.secondary-button:hover,
.icon-button:hover {
  background: var(--tx-surface-hover);
}

button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.history-filters {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.search-field {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 14px;
  background: var(--tx-input-background);
  border: 1px solid var(--tx-border);
  border-radius: 10px;
  color: var(--tx-text-muted);
}

.search-field input {
  width: 100%;
  min-width: 0;
  padding: 13px 0;
  background: transparent;
  border: none;
  outline: none;
  font: inherit;
  font-size: 13px;
  color: var(--tx-text-primary);
}

.search-field:focus-within {
  border-color: var(--tx-primary);
}

.history-filters select {
  max-width: 210px;
  padding: 10px 14px;
  border: 1px solid var(--tx-border);
  border-radius: 10px;
  background: var(--tx-input-background);
  color: var(--tx-text-primary);
  font: inherit;
  font-size: 13px;
}

.history-workspace {
  display: grid;
  grid-template-columns: minmax(220px, 300px)
    minmax(0, 1fr);
  align-items: start;
  gap: 20px;
}

.history-list {
  max-height: 650px;
  overflow-y: auto;
  padding: 12px;
  border: 1px solid var(--tx-border);
  border-radius: 14px;
  background: var(--tx-surface-white);
  scrollbar-width: thin;
}

.list-heading {
  padding: 4px 5px 12px;
  font-size: 12px;
  color: var(--tx-text-muted);
}

.history-item {
  display: block;
  width: 100%;
  margin-bottom: 8px;
  padding: 13px;
  text-align: left;
  border: 1px solid var(--tx-border);
  border-radius: 10px;
  background: var(--tx-surface-white);
  color: var(--tx-text-primary);
  cursor: pointer;
  transition: background 0.2s, border-color 0.2s;
}

.history-item:last-child {
  margin-bottom: 0;
}

.history-item:hover {
  background: var(--tx-surface-hover);
}

.history-item.selected {
  border-color: var(--tx-primary);
  background: var(--tx-surface);
}

.item-heading {
  gap: 8px;
  font-size: 13px;
}

.item-heading svg {
  flex-shrink: 0;
  color: var(--tx-accent);
}

.item-preview {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin: 9px 0;
  font-size: 12px;
  line-height: 1.6;
  overflow-wrap: anywhere;
  color: var(--tx-text-muted);
}

.item-footer {
  justify-content: space-between;
  gap: 8px;
  font-size: 10px;
  color: var(--tx-text-muted);
}

.status-dot {
  width: 8px;
  height: 8px;
  flex-shrink: 0;
  border-radius: 50%;
  background: currentColor;
}

.history-detail {
  min-width: 0;
  border: 1px solid var(--tx-border);
  border-radius: 14px;
  background: var(--tx-surface-white);
}

.detail-header {
  justify-content: space-between;
  gap: 12px;
  padding: 22px 22px 14px;
}

.detail-title {
  gap: 10px;
}

.detail-title svg {
  flex-shrink: 0;
  color: var(--tx-accent);
}

.detail-title h3 {
  margin: 0;
  font-family: var(--tx-font-heading);
  font-size: 20px;
}

.record-date {
  display: block;
  margin-top: 7px;
  font-size: 12px;
  color: var(--tx-text-muted);
}

.detail-actions {
  gap: 8px;
}

.icon-button {
  width: 36px;
  height: 36px;
  flex-shrink: 0;
}

.delete-button {
  color: var(--tx-danger);
}

.record-metadata {
  gap: 12px;
  padding: 0 22px 16px;
  font-size: 11px;
  color: var(--tx-text-muted);
}

.status-label {
  padding: 5px 9px;
  border-radius: 6px;
  background: var(--tx-surface-raised);
  font-size: 10px;
  font-weight: 600;
}

.success {
  color: var(--tx-success);
}

.failed {
  color: var(--tx-danger);
}

.pending {
  color: var(--tx-warning);
}

.neutral {
  color: var(--tx-text-muted);
}

.detail-content {
  min-height: 240px;
  padding: 22px;
  border-top: 1px solid var(--tx-border);
  border-bottom: 1px solid var(--tx-border);
  overflow-wrap: anywhere;
}

.detail-footer {
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
  padding: 15px 22px;
  font-size: 11px;
  color: var(--tx-text-muted);
}

.model-name {
  overflow-wrap: anywhere;
}

.history-state {
  display: flex;
  min-height: 300px;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 30px;
  text-align: center;
  border: 1px solid var(--tx-border);
  border-radius: 14px;
  background: var(--tx-surface-white);
  color: var(--tx-text-muted);
}

.history-state svg {
  color: var(--tx-accent);
}

.history-state h3,
.history-state p {
  margin: 0;
}

.history-state h3 {
  color: var(--tx-text-primary);
}

.history-state p,
.no-output {
  font-size: 13px;
  color: var(--tx-text-muted);
}

.history-error {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px;
  margin-bottom: 16px;
  border: 1px solid var(--tx-danger);
  border-radius: 9px;
  font-size: 13px;
  color: var(--tx-danger);
}

.history-note {
  margin-top: 15px;
  font-size: 11px;
  color: var(--tx-text-muted);
}

.spinning {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 1100px) {
  .history-workspace {
    grid-template-columns: 1fr;
  }

  .history-list {
    max-height: 300px;
  }
}

@media (max-width: 600px) {
  .history-header {
    align-items: flex-start;
    flex-wrap: wrap;
  }

  .history-filters {
    flex-direction: column;
  }

  .history-filters select {
    max-width: none;
    width: 100%;
  }

  .detail-header,
  .detail-content {
    padding: 16px;
  }

  .record-metadata {
    padding: 0 16px 16px;
  }

  .detail-footer {
    padding: 14px 16px;
  }

  .detail-title h3 {
    font-size: 17px;
  }
}
</style>