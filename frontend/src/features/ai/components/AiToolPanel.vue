
<template>
  <section class="tool-panel">

    <!-- Available operations -->
    <div class="operation-tabs">
      <button
        v-for="item in tools"
        :key="item.id"
        class="operation-tab"
        :class="{ active: selectedId === item.id }"
        :disabled="aiStore.loading"
        @click="selectedId = item.id"
      >
        {{ translateLabel(item.title) }}
      </button>
    </div>

    <template v-if="selectedTool">

      <!-- Tool heading -->
      <header class="panel-heading">
        <div class="heading-icon">
          <Sparkles :size="25" />
        </div>

        <div>
          <h2>{{ translateLabel(selectedTool.title) }}</h2>
          <p>{{ translateLabel(selectedTool.description) }}</p>
        </div>
      </header>

      <div class="panel-body">

        <!-- Dynamic form -->
        <form class="tool-form" @submit.prevent="generate">

          <div
            v-for="field in selectedTool.fields"
            :key="field.key"
            class="form-field"
          >
            <label :for="`ai-${field.key}`">
              {{ translateLabel(field.label) }}

              <span v-if="field.required" class="required">
                *
              </span>
            </label>

            <!-- Textarea -->
            <textarea
              v-if="['textarea', 'items', 'prices'].includes(field.type)"
              :id="`ai-${field.key}`"
              v-model="form[field.key]"
              :placeholder="translateLabel(field.placeholder)"
              :required="field.required"
              :disabled="aiStore.loading"
              :rows="field.type === 'items' ? 5 : 4"
              maxlength="10000"
            />

            <!-- Category -->
            <select
              v-else-if="field.type === 'category'"
              :id="`ai-${field.key}`"
              v-model="form[field.key]"
              :disabled="aiStore.loading"
            >
              <option value="">{{ $t('batchAiAdmin.s30') }}</option>

              <option
                v-for="category in marketplaceCategories"
                :key="category"
                :value="category"
              >
                {{ $te('categoryLabels.' + category) ? $t('categoryLabels.' + category) : category }}
              </option>
            </select>

            <!-- Condition -->
            <select
              v-else-if="field.type === 'condition'"
              :id="`ai-${field.key}`"
              v-model="form[field.key]"
              :disabled="aiStore.loading"
            >
              <option value="">{{ $t('batchAiAdmin.s31') }}</option>
              <option value="New">{{ $t('batchAiAdmin.s32') }}</option>
              <option value="Like New">{{ $t('batchAiAdmin.s33') }}</option>
              <option value="Good">{{ $t('batchAiAdmin.s34') }}</option>
              <option value="Fair">{{ $t('batchAiAdmin.s35') }}</option>
              <option value="Poor">{{ $t('batchAiAdmin.s36') }}</option>
            </select>

            <!-- Language -->
            <select
              v-else-if="field.type === 'language'"
              :id="`ai-${field.key}`"
              v-model="form[field.key]"
              :required="field.required"
              :disabled="aiStore.loading"
            >
              <option value="">{{ $t('batchAiAdmin.s37') }}</option>

              <option
                v-for="language in languages"
                :key="language"
              >
                {{ language }}
              </option>
            </select>

            <!-- Image -->
            <div
              v-else-if="field.type === 'image'"
              class="image-upload"
            >
              <input
                :id="`ai-${field.key}`"
                :key="imageInputKey"
                type="file"
                accept="image/jpeg,image/png,image/webp"
                :disabled="aiStore.loading || imageReading"
                @change="selectImage"
              />

              <img
                v-if="imagePreview"
                :src="imagePreview"
                alt="Selected product image"
                class="image-preview"
              />

              <div v-else class="upload-placeholder">
                <ImagePlus :size="32" />
                <span>{{ $t('batchAiAdmin.s38') }}</span>
                <small>{{ $t('batchAiAdmin.s39') }}</small>
              </div>
            </div>

            <!-- Number -->
            <input
              v-else-if="field.type === 'number'"
              :id="`ai-${field.key}`"
              v-model="form[field.key]"
              type="number"
              min="0"
              step="0.01"
              :disabled="aiStore.loading"
              placeholder="0.00"
            />

            <!-- Standard text -->
            <input
              v-else
              :id="`ai-${field.key}`"
              v-model="form[field.key]"
              type="text"
              :required="field.required"
              :placeholder="translateLabel(field.placeholder)"
              :disabled="aiStore.loading"
              maxlength="500"
            />

            <small
              v-if="field.type === 'items'"
              class="field-hint"
            >
              {{ $t('batchAiAdmin.s40') }}
            </small>

            <small
              v-if="field.type === 'prices'"
              class="field-hint"
            >
              {{ $t('batchAiAdmin.s41') }}
            </small>

          </div>

          <div
            v-if="localError || aiStore.error"
            class="error-message"
            role="alert"
          >
            {{ localError || aiStore.error }}
          </div>

          <div class="form-actions">

            <button
              type="button"
              class="secondary-button"
              :disabled="aiStore.loading || imageReading"
              @click="resetForm"
            >
              <RotateCcw :size="16" />
              {{ $t('batchAiAdmin.s42') }}
            </button>

            <button
              type="submit"
              class="primary-button"
              :disabled="aiStore.loading || imageReading"
            >
              <LoaderCircle
                v-if="aiStore.loading"
                :size="18"
                class="spinner"
              />

              <Sparkles v-else :size="18" />

              {{ $t(aiStore.loading ? 'aiInterface.k21' : 'aiInterface.k22') }}
            </button>

          </div>

          <p class="privacy-note">
            {{ $t('batchAiAdmin.s43') }}
          </p>

        </form>

        <!-- Result -->
        <section class="result-panel">

          <header class="result-header">
            <div class="result-title">
              <Sparkles :size="18" />
              <strong>{{ $t('batchAiAdmin.s44') }}</strong>
            </div>

            <button
              v-if="aiStore.currentResult"
              class="copy-button"
              @click="copyResult"
            >
              <Check v-if="copied" :size="16" />
              <Copy v-else :size="16" />

              {{ $t(copied ? 'aiInterface.k23' : 'aiInterface.k24') }}
            </button>
          </header>

          <!-- Loading state -->
          <div
            v-if="aiStore.loading"
            class="result-placeholder"
          >
            <LoaderCircle :size="38" class="spinner" />

            <h3>{{ $t('batchAiAdmin.s45') }}</h3>

            <p>
              {{ $t('batchAiAdmin.s46') }}
            </p>
          </div>

          <!-- Actual result -->
          <div
            v-else-if="aiStore.currentResult"
            class="result-content"
          >

            <!-- Structured AI results -->
            <AiStructuredResult
            v-if="structuredResult"
            :operation="selectedId"
            :result="structuredResult"
            @search="openSearch"
            />

            <!-- Markdown and plain-text results -->
            <AiMarkdown
            v-else
            :content="aiStore.currentResult.output"
            />

            <div class="result-meta">
              <span>{{ $t('batchAiAdmin.s23') }}</span>

              <span>
                {{ aiStore.currentResult.modelName }}
              </span>
            </div>

          </div>

          <!-- Empty state -->
          <div v-else class="result-placeholder">

            <div class="placeholder-icon">
              <Sparkles :size="34" />
            </div>

            <h3>{{ $t('batchAiAdmin.s47') }}</h3>

            <p>
              {{ $t('batchAiAdmin.s48') }}
            </p>

          </div>

        </section>

      </div>

    </template>

  </section>
</template>

<script setup>
import {
  ref,
  reactive,
  computed,
  watch,
  onUnmounted
} from 'vue'

import { useI18n } from 'vue-i18n'
import { useRouter } from 'vue-router'

import {
  Sparkles,
  LoaderCircle,
  Copy,
  Check,
  RotateCcw,
  ImagePlus,
  Search
} from 'lucide-vue-next'

import AiMarkdown from './AiMarkdown.vue'
import AiStructuredResult from './AiStructuredResult.vue'

import {
  aiTools,
  marketplaceCategories
} from '../config/aiTools'

import { useAiStore } from '../stores/aiStore'

import {
  useAuthStore
} from '@/features/auth/stores/authStore'

import {
  useAccountStore
} from '@/features/user/stores/accountStore'

const props = defineProps({
  category: {
    type: String,
    required: true
  }
})

const { t } = useI18n()
const labelKeys = {
  "AI Assistant": "aiInterface.k0",
  "Listing Assistant": "aiInterface.k1",
  "Smart Discovery": "aiInterface.k2",
  "Image Analysis": "aiInterface.k3",
  "Communication": "aiInterface.k4",
  "Trade Intelligence": "aiInterface.k5",
  "Trust & Safety": "aiInterface.k6",
  "AI History": "aiInterface.k7",
  "Find a product": "aiInterface.k8",
  "Get help choosing your next purchase": "aiInterface.k9",
  "Help me choose a second-hand laptop.": "aiInterface.k10",
  "Sell smarter": "aiInterface.k11",
  "Improve your marketplace listings": "aiInterface.k12",
  "How can I create an attractive product listing?": "aiInterface.k13",
  "Explore trading": "aiInterface.k14",
  "Discover better exchange opportunities": "aiInterface.k15",
  "How can I evaluate a fair product exchange?": "aiInterface.k16",
  "Shop safely": "aiInterface.k17",
  "Learn how to avoid marketplace scams": "aiInterface.k18",
  "What are common marketplace scam warning signs?": "aiInterface.k19",
  "You": "aiInterface.k20",
  "Generating...": "aiInterface.k21",
  "Generate": "aiInterface.k22",
  "Copied": "aiInterface.k23",
  "Copy": "aiInterface.k24",
  "Product name": "aiInterface.k25",
  "e.g. Lenovo ThinkPad T480": "aiInterface.k26",
  "Product details": "aiInterface.k27",
  "Brand, specifications, accessories and known defects": "aiInterface.k28",
  "Product condition": "aiInterface.k29",
  "Current category": "aiInterface.k30",
  "Generate Product Title": "aiInterface.k31",
  "Create a clear and attractive marketplace title.": "aiInterface.k32",
  "Generate Description": "aiInterface.k33",
  "Turn product details into a professional listing.": "aiInterface.k34",
  "Generate Search Tags": "aiInterface.k35",
  "Discover relevant keywords for your product.": "aiInterface.k36",
  "Suggest Category": "aiInterface.k37",
  "Find the best matching marketplace category.": "aiInterface.k38",
  "Suggest Price": "aiInterface.k39",
  "Evaluate your asking price using comparable listings.": "aiInterface.k40",
  "Your asking price (¥)": "aiInterface.k41",
  "Comparable prices (¥)": "aiInterface.k42",
  "e.g. 500, 650, 700, 800": "aiInterface.k43",
  "Smart Search": "aiInterface.k44",
  "Convert natural language into marketplace search filters.": "aiInterface.k45",
  "What are you looking for?": "aiInterface.k46",
  "Find a laptop under 2000 yuan": "aiInterface.k47",
  "Compare Products": "aiInterface.k48",
  "Compare specifications, prices and suitability.": "aiInterface.k49",
  "Products to compare": "aiInterface.k50",
  "Enter one product with its details per line": "aiInterface.k51",
  "Your requirements": "aiInterface.k52",
  "Budget, preferred specifications and intended use": "aiInterface.k53",
  "Product Recommendations": "aiInterface.k54",
  "Find suitable products from supplied candidates.": "aiInterface.k55",
  "Available products": "aiInterface.k56",
  "Describe your budget and preferences": "aiInterface.k57",
  "Analyze Product Image": "aiInterface.k58",
  "Identify visible product details and generate listing suggestions.": "aiInterface.k59",
  "Product image": "aiInterface.k60",
  "Translate Text": "aiInterface.k61",
  "Communicate with buyers and sellers in different languages.": "aiInterface.k62",
  "Text to translate": "aiInterface.k63",
  "Target language": "aiInterface.k64",
  "Generate Smart Reply": "aiInterface.k65",
  "Create friendly, professional and firm reply suggestions.": "aiInterface.k66",
  "Incoming message": "aiInterface.k67",
  "Listed price (¥)": "aiInterface.k68",
  "Match Trade": "aiInterface.k69",
  "Evaluate possible product exchange opportunities.": "aiInterface.k70",
  "Your product": "aiInterface.k71",
  "Your product details": "aiInterface.k72",
  "Estimated value (¥)": "aiInterface.k73",
  "Available trade candidates": "aiInterface.k74",
  "Enter one trade candidate per line": "aiInterface.k75",
  "Exchange preferences": "aiInterface.k76",
  "Summarize Reviews": "aiInterface.k77",
  "Understand customer feedback and recurring concerns.": "aiInterface.k78",
  "Customer reviews": "aiInterface.k79",
  "Enter one review per line": "aiInterface.k80",
  "Scam Detection": "aiInterface.k81",
  "Identify potential marketplace scam warning signs.": "aiInterface.k82",
  "Suspicious message or listing": "aiInterface.k83",
  "Additional context": "aiInterface.k84",
  "Content Moderation": "aiInterface.k85",
  "Assess potentially inappropriate marketplace content.": "aiInterface.k86",
  "Content to assess": "aiInterface.k87"
}
function translateLabel(value) {
  return labelKeys[value] ? t(labelKeys[value]) : value
}

const router = useRouter()

const aiStore = useAiStore()
const authStore = useAuthStore()
const accountStore = useAccountStore()

const selectedId = ref('')
const form = reactive({})

const localError = ref('')
const copied = ref(false)

const imagePreview = ref('')
const imageBase64 = ref('')
const imageMimeType = ref('')
const imageReading = ref(false)
const imageInputKey = ref(0)

let imageVersion = 0
let copyTimer = null

const languages = [
  'English',
  'Chinese (Simplified)',
  'Chinese (Traditional)',
  'Bengali',
  'Japanese',
  'Korean',
  'Hindi',
  'Arabic',
  'French',
  'German',
  'Spanish',
  'Russian'
]

const filterLabels = {
  keyword: 'Keyword',
  category: 'Category',
  condition: 'Condition',
  minPrice: 'Minimum price',
  maxPrice: 'Maximum price',
  sortBy: 'Sort by'
}

const tools = computed(() => {
  return aiTools[props.category] || []
})

const selectedTool = computed(() => {
  return tools.value.find(
    item => item.id === selectedId.value
  )
})

const structuredResult = computed(() => {
  const output = aiStore.currentResult?.output

  if (!output) return null

  try {
    const result = JSON.parse(output)

    return result && typeof result === 'object'
      ? result
      : null
  } catch {
    return null
  }
})

const searchFilters = computed(() => {
  if (selectedId.value !== 'smartSearch') {
    return null
  }

  return structuredResult.value
})

function resetForm() {
  Object.keys(form).forEach(key => {
    delete form[key]
  })

  selectedTool.value?.fields.forEach(field => {
    form[field.key] = ''
  })

  imageVersion++
  imageInputKey.value++

  imagePreview.value = ''
  imageBase64.value = ''
  imageMimeType.value = ''
  imageReading.value = false

  localError.value = ''
  copied.value = false

  clearTimeout(copyTimer)

  aiStore.clearResult()
}

watch(
  () => props.category,
  () => {
    selectedId.value = tools.value[0]?.id || ''
    resetForm()
  },
  { immediate: true }
)

watch(selectedId, resetForm)

watch(
  () => authStore.sessionVersion,
  resetForm,
  { flush: 'sync' }
)

function selectImage(event) {
  const version = ++imageVersion
  const file = event.target.files?.[0]

  localError.value = ''
  imagePreview.value = ''
  imageBase64.value = ''
  imageMimeType.value = ''
  imageReading.value = false

  if (!file) return

  if (![
    'image/jpeg',
    'image/png',
    'image/webp'
  ].includes(file.type)) {
    localError.value = 'Select a JPEG, PNG or WebP image.'
    event.target.value = ''
    return
  }

  if (!file.size || file.size > 5 * 1024 * 1024) {
    localError.value = 'Image must be between 1 byte and 5 MB.'
    event.target.value = ''
    return
  }

  imageReading.value = true

  const reader = new FileReader()

  reader.onload = () => {
    if (version !== imageVersion) return

    imagePreview.value = String(reader.result)
    imageBase64.value = imagePreview.value.split(',')[1]
    imageMimeType.value = file.type
    imageReading.value = false
  }

  reader.onerror = () => {
    if (version !== imageVersion) return

    localError.value = 'Unable to read the image.'
    imageReading.value = false
  }

  reader.readAsDataURL(file)
}

function buildPayload() {
  const tool = selectedTool.value

  if (!tool) {
    throw new Error('Select an AI operation.')
  }

  if (
    !authStore.isAuthenticated ||
    !accountStore.userId
  ) {
    throw new Error('Please sign in with a completed profile.')
  }

  const payload = {
    ...tool.fixedPayload,
    userId: accountStore.userId
  }

  for (const field of tool.fields) {

    if (field.type === 'image') {

      if (!imageBase64.value) {
        throw new Error('Please select a product image.')
      }

      payload.imageBase64 = imageBase64.value
      payload.imageMimeType = imageMimeType.value

      continue
    }

    const value = String(form[field.key] ?? '').trim()

    if (field.required && !value) {
      throw new Error(`${field.label} is required.`)
    }

    if (!value) continue

    if (field.type === 'items') {

      const items = value
        .split(/\r?\n/)
        .map(item => item.trim())
        .filter(Boolean)

      if (items.length < (tool.minItems || 1)) {
        throw new Error(
          `Provide at least ${tool.minItems || 1} item(s).`
        )
      }

      payload[field.key] = items

    } else if (field.type === 'prices') {

      const values = value
        .split(/[,\n]/)
        .map(item => item.trim())
        .filter(Boolean)

      const prices = values.map(Number)

      if (
        !prices.length ||
        prices.some(price =>
          !Number.isFinite(price) || price < 0
        )
      ) {
        throw new Error('Enter valid non-negative prices.')
      }

      payload[field.key] = prices

    } else if (field.type === 'number') {

      const number = Number(value)

      if (!Number.isFinite(number) || number < 0) {
        throw new Error(`${field.label} must be a valid price.`)
      }

      payload[field.key] = number

    } else {

      payload[field.key] = value

    }
  }

  return payload
}

async function generate() {
  if (aiStore.loading || imageReading.value) return

  localError.value = ''
  copied.value = false

  try {
    const payload = buildPayload()

    await aiStore.execute(
      selectedId.value,
      payload
    )
  } catch (error) {
    localError.value =
      error.message || 'Unable to process request.'
  }
}

async function copyResult() {
  const output = aiStore.currentResult?.output

  if (!output) return

  try {
    await navigator.clipboard.writeText(output)

    copied.value = true

    clearTimeout(copyTimer)

    copyTimer = setTimeout(() => {
      copied.value = false
    }, 2000)
  } catch {
    localError.value = 'Unable to copy the result.'
  }
}

function openSearch() {
  const filters = searchFilters.value

  if (!filters) return

  const query = {}

  if (typeof filters.keyword === 'string') {
    query.q = filters.keyword
  }

  if (marketplaceCategories.includes(filters.category)) {
    query.category = filters.category
  }

  router.push({
    name: 'product-catalog',
    query
  })
}

onUnmounted(() => {
  imageVersion++
  clearTimeout(copyTimer)
})
</script>

<style scoped>
.tool-panel {
  min-width: 0;
  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
  border-radius: 20px;
  overflow: hidden;
}

.operation-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 18px 22px;
  border-bottom: 1px solid var(--tx-border);
}

.operation-tab {
  padding: 9px 14px;
  border: 1px solid var(--tx-border);
  border-radius: 8px;
  background: transparent;
  color: var(--tx-text-muted);
  font: inherit;
  font-size: 12px;
  cursor: pointer;
}

.operation-tab.active {
  background: var(--tx-accent);
  border-color: var(--tx-accent);
  color: white;
}

.panel-heading {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 24px;
  border-bottom: 1px solid var(--tx-border);
}

.heading-icon,
.placeholder-icon {
  display: grid;
  place-items: center;
  flex-shrink: 0;
  background: var(--tx-surface);
  color: var(--tx-action);
  border-radius: 14px;
}

.heading-icon {
  width: 50px;
  height: 50px;
}

.panel-heading h2 {
  margin: 0 0 7px;
  font-size: 20px;
  color: var(--tx-text-primary);
}

.panel-heading p {
  margin: 0;
  font-size: 13px;
  line-height: 1.6;
  color: var(--tx-text-muted);
}

.panel-body {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  gap: 24px;
  padding: 24px;
}

.tool-form {
  min-width: 0;
}

.form-field {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 18px;
}

.form-field label {
  font-size: 13px;
  font-weight: 600;
  color: var(--tx-text-primary);
}

.required {
  color: var(--tx-danger);
}

.form-field input,
.form-field textarea,
.form-field select {
  width: 100%;
  box-sizing: border-box;
  padding: 12px 14px;
  border: 1px solid var(--tx-border);
  border-radius: 10px;
  background: var(--tx-input-background);
  color: var(--tx-text-primary);
  font: inherit;
  font-size: 13px;
  outline: none;
}

.form-field textarea {
  resize: vertical;
  min-height: 90px;
  line-height: 1.7;
}

.form-field input:focus,
.form-field textarea:focus,
.form-field select:focus {
  border-color: var(--tx-primary);
}

.field-hint,
.privacy-note {
  font-size: 11px;
  line-height: 1.6;
  color: var(--tx-text-muted);
}

.image-upload {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 14px;
  border: 1px dashed var(--tx-border);
  border-radius: 14px;
  background: var(--tx-background);
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 36px 12px;
  color: var(--tx-accent);
  font-size: 13px;
  text-align: center;
}

.upload-placeholder small {
  color: var(--tx-text-muted);
}

.image-preview {
  width: 100%;
  max-height: 280px;
  object-fit: contain;
  border-radius: 10px;
}

.form-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 24px;
}

.primary-button,
.secondary-button,
.copy-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 18px;
  border-radius: 10px;
  font: inherit;
  font-size: 13px;
  cursor: pointer;
}

.primary-button {
  background: var(--tx-action);
  border: 1px solid var(--tx-action);
  color: var(--tx-on-action);
}

.primary-button:not(:disabled):hover {
  background: var(--tx-action-hover);
}

.secondary-button,
.copy-button {
  background: transparent;
  border: 1px solid var(--tx-border);
  color: var(--tx-text-primary);
}

.copy-button {
  padding: 7px 10px;
  font-size: 11px;
}

button:disabled {
  opacity: .55;
  cursor: not-allowed;
}

.error-message {
  padding: 12px;
  margin-bottom: 14px;
  border-radius: 8px;
  color: var(--tx-danger);
  background: var(--tx-background);
  font-size: 13px;
}

.result-panel {
  display: flex;
  flex-direction: column;
  min-width: 0;
  min-height: 360px;
  border: 1px solid var(--tx-border);
  border-radius: 14px;
  background: var(--tx-background);
  overflow: hidden;
}

.result-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 16px;
  border-bottom: 1px solid var(--tx-border);
}

.result-title {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--tx-accent);
  font-size: 14px;
}

.result-placeholder {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14px;
  padding: 36px 22px;
  color: var(--tx-accent);
  text-align: center;
}

.placeholder-icon {
  width: 68px;
  height: 68px;
}

.result-placeholder h3 {
  margin: 0;
  font-size: 16px;
  color: var(--tx-text-primary);
}

.result-placeholder p {
  margin: 0;
  font-size: 13px;
  line-height: 1.7;
  color: var(--tx-text-muted);
}

.result-content {
  padding: 20px;
  overflow-wrap: anywhere;
}

.result-meta {
  display: flex;
  flex-direction: column;
  gap: 5px;
  margin-top: 24px;
  padding-top: 12px;
  border-top: 1px solid var(--tx-border);
  font-size: 10px;
  color: var(--tx-text-muted);
}

.spinner {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 1100px) {
  .panel-body {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .panel-body,
  .panel-heading,
  .operation-tabs {
    padding: 14px;
  }
}
</style>
