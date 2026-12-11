
<template>
  <section class="listing-ai">

    <div class="ai-heading">
      <div class="ai-icon">
        <Sparkles :size="22" />
      </div>

      <div>
        <h3>AI Listing Assistant</h3>
        <p>Create better listings with intelligent suggestions.</p>
      </div>
    </div>

    <div class="ai-tools">

      <button
        v-for="tool in tools"
        :key="tool.id"
        type="button"
        class="tool-button"
        :class="{ active: activeTool === tool.id }"
        :disabled="disabled || loading"
        @click="selectTool(tool.id)"
      >
        <component :is="tool.icon" :size="16" />
        {{ tool.label }}
      </button>

    </div>

    <div v-if="activeTool" class="tool-workspace">

      <p class="tool-description">
        {{ selectedTool?.description }}
      </p>

      <div
        v-if="activeTool === 'suggestPrice'"
        class="price-input"
      >
        <label>Comparable product prices (CNY)</label>

        <el-input
          v-model="comparablePrices"
          placeholder="Example: 800, 950, 1100"
          :disabled="disabled || loading"
        />

        <small>
          Optional. Enter actual comparable prices separated
          by commas for a statistical price assessment.
        </small>
      </div>

      <div class="generate-actions">

        <button
          type="button"
          class="generate-button"
          :disabled="disabled || loading"
          @click="generate"
        >
          <LoaderCircle
            v-if="loading"
            :size="16"
            class="spinning"
          />

          <Sparkles v-else :size="16" />

          {{ loading ? 'Generating...' : 'Generate suggestion' }}
        </button>

        <button
          type="button"
          class="plain-button"
          @click="dismiss"
        >
          {{ loading ? 'Cancel preview' : 'Dismiss' }}
        </button>

      </div>

      <div v-if="error" class="ai-error" role="alert">
        <AlertCircle :size="17" />
        <span>{{ error }}</span>
      </div>

      <div v-if="loading" class="loading-note">
        AI is preparing your suggestion.
        You can continue editing your listing.
      </div>

      <article v-if="result" class="suggestion-card">

        <div class="suggestion-heading">
          <Sparkles :size="18" />
          <strong>{{ selectedTool?.label }} result</strong>
        </div>

        <AiMarkdown :content="result.output" />

        <template v-if="canApply">

          <div class="apply-preview">

            <label>Review or edit before applying</label>

            <el-input
              v-model="suggestion"
              :type="
                activeTool === 'generateDescription'
                  ? 'textarea'
                  : 'text'
              "
              :rows="5"
              :maxlength="
                activeTool === 'generateDescription'
                  ? 2000
                  : activeTool === 'generateTitle'
                    ? 150
                    : 80
              "
              show-word-limit
              :disabled="disabled"
            />

          </div>

        </template>

        <p
          v-if="activeTool === 'generateTags'"
          class="advisory-note"
        >
          Tags are suggestions only. You can incorporate
          relevant keywords into your product description.
        </p>

        <p
          v-if="activeTool === 'suggestPrice'"
          class="advisory-note"
        >
          Pricing guidance is advisory. Verify comparable
          listings and enter your final price manually.
        </p>

        <p v-if="formChanged" class="advisory-note">
          Product details have changed since this suggestion
          was generated. Generate a new suggestion before
          applying it.
        </p>

        <div class="suggestion-actions">

          <button
            type="button"
            class="plain-button"
            :disabled="disabled"
            @click="copyResult"
          >
            <Check v-if="copied" :size="15" />
            <Copy v-else :size="15" />
            {{ copied ? 'Copied' : 'Copy' }}
          </button>

          <button
            type="button"
            class="plain-button"
            @click="dismiss"
          >
            Dismiss
          </button>

          <button
            v-if="canApply"
            type="button"
            class="apply-button"
            :disabled="
              disabled ||
              formChanged ||
              !validSuggestion
            "
            @click="applySuggestion"
          >
            <Check :size="16" />
            Apply suggestion
          </button>

        </div>

        <div class="result-note">
          AI-generated assistance · Review all product claims
          before publishing.
        </div>

      </article>

    </div>

  </section>
</template>

<script setup>
import {
  ref,
  computed,
  watch,
  onUnmounted
} from 'vue'

import {
  Sparkles,
  FileText,
  Tags,
  Layers,
  Coins,
  LoaderCircle,
  AlertCircle,
  Copy,
  Check
} from 'lucide-vue-next'

import { ElMessage } from 'element-plus'

import { aiApi } from '@/features/ai/api/aiApi'
import AiMarkdown from '@/features/ai/components/AiMarkdown.vue'

import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'

const props = defineProps({

  product: {
    type: Object,
    required: true
  },

  categories: {
    type: Array,
    required: true
  },

  disabled: {
    type: Boolean,
    default: false
  }

})

const emit = defineEmits(['apply'])

const authStore = useAuthStore()
const accountStore = useAccountStore()

const activeTool = ref('')
const loading = ref(false)
const error = ref(null)
const result = ref(null)
const suggestion = ref('')
const comparablePrices = ref('')
const copied = ref(false)
const generatedSnapshot = ref(null)

let requestVersion = 0
let copyTimer = null
let disposed = false

const tools = [

  {
    id: 'generateTitle',
    label: 'Generate Title',
    icon: Sparkles,
    field: 'name',
    description:
      'Create a clear and attractive product title.'
  },

  {
    id: 'generateDescription',
    label: 'Generate Description',
    icon: FileText,
    field: 'description',
    description:
      'Improve your description using the product details you provide.'
  },

  {
    id: 'suggestCategory',
    label: 'Suggest Category',
    icon: Layers,
    field: 'category',
    description:
      'Find the most appropriate marketplace category.'
  },

  {
    id: 'suggestPrice',
    label: 'Price Guidance',
    icon: Coins,
    description:
      'Evaluate your asking price using product information and optional comparable prices.'
  },

  {
    id: 'generateTags',
    label: 'Generate Tags',
    icon: Tags,
    description:
      'Discover relevant keywords for your listing.'
  }

]

const selectedTool = computed(() =>
  tools.find(tool => tool.id === activeTool.value)
)

const canApply = computed(() =>
  Boolean(selectedTool.value?.field)
)

const productSnapshot = computed(() =>
  JSON.stringify({
    name: props.product.name,
    description: props.product.description,
    category: props.product.category,
    price: props.product.price,
    stock: props.product.stock,
    imageId: props.product.imageId
  })
)

const formChanged = computed(() =>
  generatedSnapshot.value !== null &&
  generatedSnapshot.value !== productSnapshot.value
)

const validSuggestion = computed(() => {

  const value = suggestion.value.trim()

  if (!value) return false

  switch (activeTool.value) {

    case 'generateTitle':
      return value.length <= 150

    case 'generateDescription':
      return value.length <= 2000

    case 'suggestCategory':
      return props.categories.includes(value)

    default:
      return false

  }

})

function resetResult() {

  requestVersion++

  loading.value = false
  error.value = null
  result.value = null
  suggestion.value = ''
  generatedSnapshot.value = null
  copied.value = false

  clearTimeout(copyTimer)

}

function selectTool(id) {

  resetResult()

  activeTool.value = id

}

function dismiss() {

  resetResult()

  activeTool.value = ''
  comparablePrices.value = ''

}

function buildPayload() {

  if (
    !authStore.isAuthenticated ||
    !accountStore.userId
  ) {
    throw new Error('Please sign in and complete your profile.')
  }

  const title = String(
    props.product.name || ''
  ).trim()

  const description = String(
    props.product.description || ''
  ).trim()

  const category = String(
    props.product.category || ''
  ).trim()

  if (!title) {
    throw new Error(
      'Enter a product name before requesting AI assistance.'
    )
  }

  const payload = {
    userId: accountStore.userId,
    title
  }

  if (description) {
    payload.description = description
  }

  if (category) {
    payload.category = category
  }

  if (activeTool.value === 'suggestCategory') {
    payload.items = [...props.categories]
  }

  if (activeTool.value === 'suggestPrice') {

    const price = props.product.price

    if (
      typeof price === 'number' &&
      Number.isFinite(price) &&
      price >= 0
    ) {
      payload.price = price
    }

    const rawPrices = comparablePrices.value.trim()

    if (rawPrices) {

      const parts = rawPrices
        .split(/[,\n]/)
        .map(value => value.trim())

      const prices = parts.map(Number)

      if (
        parts.some(value => !value) ||
        prices.some(value =>
          !Number.isFinite(value) ||
          value < 0 ||
          value > 9999999999.99
        )
      ) {
        throw new Error(
          'Enter valid non-negative comparable prices.'
        )
      }

      payload.comparablePrices = prices

    }

  }

  return payload

}

function prepareSuggestion(output, operation) {

  const text = output.trim()

  if (operation === 'suggestCategory') {

    const normalized = text
      .replace(/[*`"']/g, '')
      .trim()
      .toLowerCase()

    return props.categories.find(
      category => category.toLowerCase() === normalized
    ) || ''

  }

  if (operation === 'generateTitle') {

    const cleaned = text
      .replace(/^\s*#{1,6}\s+/, '')
      .replace(/^\*\*(.*?)\*\*$/, '$1')
      .replace(/^["']|["']$/g, '')
      .trim()

    return cleaned.length <= 150 &&
      !cleaned.includes('\n')
      ? cleaned
      : ''

  }

  if (operation === 'generateDescription') {

    return text.length <= 2000 ? text : ''

  }

  return ''

}

async function generate() {

  if (
    loading.value ||
    props.disabled ||
    !selectedTool.value
  ) {
    return
  }

  resetResult()

  let payload

  try {

    payload = buildPayload()

  } catch (exception) {

    error.value = exception.message

    return

  }

  const version = ++requestVersion
  const session = authStore.sessionVersion
  const operation = activeTool.value
  const snapshot = productSnapshot.value

  loading.value = true

  try {

    const response = await aiApi[operation](payload)

    if (
      disposed ||
      version !== requestVersion ||
      session !== authStore.sessionVersion
    ) {
      return
    }

    if (
      typeof response?.output !== 'string' ||
      !response.output.trim()
    ) {
      throw new Error('AI returned an empty suggestion.')
    }

    result.value = response

    generatedSnapshot.value = snapshot

    suggestion.value = prepareSuggestion(
      response.output,
      operation
    )

  } catch (exception) {

    if (
      !disposed &&
      version === requestVersion &&
      session === authStore.sessionVersion
    ) {

      error.value =
        exception.message || 'Unable to generate suggestion.'

    }

  } finally {

    if (
      !disposed &&
      version === requestVersion
    ) {
      loading.value = false
    }

  }

}

function applySuggestion() {

  if (
    props.disabled ||
    !authStore.isAuthenticated ||
    !accountStore.userId ||
    formChanged.value ||
    !validSuggestion.value ||
    !selectedTool.value?.field
  ) {
    return
  }

  emit('apply', {
    field: selectedTool.value.field,
    value: suggestion.value.trim()
  })

  ElMessage.success('AI suggestion applied')

  dismiss()

}

async function copyResult() {

  if (!result.value?.output) return

  const version = requestVersion
  const session = authStore.sessionVersion

  try {

    await navigator.clipboard.writeText(
      result.value.output
    )

    if (
      disposed ||
      version !== requestVersion ||
      session !== authStore.sessionVersion
    ) {
      return
    }

    copied.value = true

    clearTimeout(copyTimer)

    copyTimer = setTimeout(() => {
      copied.value = false
    }, 2000)

    ElMessage.success('Suggestion copied')

  } catch {

    if (
      !disposed &&
      version === requestVersion &&
      session === authStore.sessionVersion
    ) {
      ElMessage.error('Unable to copy suggestion')
    }

  }

}

watch(
  () => authStore.sessionVersion,
  dismiss,
  { flush: 'sync' }
)

watch(
  () => accountStore.userId,
  dismiss,
  { flush: 'sync' }
)

onUnmounted(() => {

  disposed = true

  requestVersion++

  clearTimeout(copyTimer)

})
</script>

<style scoped>
.listing-ai {
  margin-top: 24px;
  padding: 22px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  background: var(--tx-surface-raised);
  color: var(--tx-text-primary);
}

.ai-heading {
  display: flex;
  align-items: center;
  gap: 13px;
  margin-bottom: 18px;
}

.ai-icon {
  width: 42px;
  height: 42px;
  display: grid;
  place-items: center;
  flex-shrink: 0;
  border-radius: 12px;
  background: var(--tx-surface);
  color: var(--tx-accent);
}

.ai-heading h3 {
  margin: 0 0 5px;
  font-family: var(--tx-font-heading);
  font-size: 20px;
  color: var(--tx-text-primary);
}

.ai-heading p {
  margin: 0;
  font-size: 12px;
  line-height: 1.6;
  color: var(--tx-text-muted);
}

.ai-tools {
  display: flex;
  flex-wrap: wrap;
  gap: 9px;
}

.tool-button,
.generate-button,
.plain-button,
.apply-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 7px;
  padding: 10px 13px;
  border: 1px solid var(--tx-border);
  border-radius: 8px;
  font: inherit;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
}

.tool-button,
.plain-button {
  background: var(--tx-surface-white);
  color: var(--tx-text-primary);
}

.tool-button:hover,
.plain-button:hover {
  background: var(--tx-surface-hover);
}

.tool-button.active {
  background: var(--tx-surface);
  border-color: var(--tx-primary);
  color: var(--tx-action);
}

.generate-button,
.apply-button {
  background: var(--tx-accent);
  border-color: var(--tx-accent);
  color: var(--tx-on-action);
}

.generate-button:hover,
.apply-button:hover {
  background: var(--tx-accent-hover);
}

button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.tool-workspace {
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px solid var(--tx-border);
}

.tool-description {
  margin: 0 0 15px;
  font-size: 13px;
  line-height: 1.6;
  color: var(--tx-text-muted);
}

.price-input,
.apply-preview {
  display: flex;
  flex-direction: column;
  gap: 9px;
  margin-bottom: 16px;
}

.price-input label,
.apply-preview label {
  font-size: 12px;
  font-weight: 600;
}

.price-input small {
  font-size: 11px;
  line-height: 1.6;
  color: var(--tx-text-muted);
}

.generate-actions,
.suggestion-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 9px;
}

.suggestion-card {
  margin-top: 18px;
  padding: 20px;
  border: 1px solid var(--tx-border);
  border-radius: 12px;
  background: var(--tx-surface-white);
  overflow-wrap: anywhere;
}

.suggestion-heading {
  display: flex;
  align-items: center;
  gap: 9px;
  margin-bottom: 16px;
  color: var(--tx-accent);
  font-size: 14px;
}

.apply-preview {
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px solid var(--tx-border);
}

.suggestion-actions {
  justify-content: flex-end;
  margin-top: 16px;
}

.advisory-note {
  padding: 12px;
  border-radius: 8px;
  background: var(--tx-surface-raised);
  color: var(--tx-text-muted);
  font-size: 12px;
  line-height: 1.6;
}

.result-note,
.loading-note {
  margin-top: 14px;
  font-size: 11px;
  line-height: 1.6;
  color: var(--tx-text-muted);
}

.ai-error {
  display: flex;
  align-items: center;
  gap: 9px;
  margin-top: 14px;
  color: var(--tx-danger);
  font-size: 12px;
}

.spinning {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 600px) {
  .listing-ai {
    padding: 16px;
  }

  .suggestion-card {
    padding: 15px;
  }

  .tool-button {
    flex: 1 1 130px;
  }
}
</style>
