<template>
  <el-form
    ref="formRef"
    :model="form"
    :rules="rules"
    label-position="top"
    class="product-form"
    @submit.prevent="handleSubmit"
  >

    <!-- Product information -->
    <section class="form-section">

      <div class="section-heading">

        <Package :size="24" :stroke-width="1.5" />

        <div>
          <h2>Product information</h2>
          <p>Provide accurate details about your product.</p>
        </div>

      </div>

      <el-form-item label="Product name" prop="name">

        <el-input
          v-model="form.name"
          placeholder="Enter product name"
          maxlength="150"
          show-word-limit
          size="large"
          :disabled="busy"
        />

      </el-form-item>

      <el-form-item label="Category" prop="category">

        <el-select
          v-model="form.category"
          placeholder="Select or enter a category"
          filterable
          allow-create
          default-first-option
          size="large"
          :disabled="busy"
          class="full-width"
        >

          <el-option
            v-for="category in categories"
            :key="category"
            :label="category"
            :value="category"
          />

        </el-select>

      </el-form-item>

      <el-form-item label="Description" prop="description">

        <el-input
          v-model="form.description"
          type="textarea"
          :rows="6"
          placeholder="Describe your product, its features and any important details..."
          maxlength="2000"
          show-word-limit
          resize="vertical"
          :disabled="busy"
        />

      </el-form-item>

      <ProductAiAssistant
        :key="initialProduct?.id ?? 'new-listing'"
        :product="form"
        :categories="categories"
        :disabled="busy"
        @apply="applyAiSuggestion"
      />

    </section>

    <!-- Pricing -->
    <section class="form-section">

      <div class="section-heading">

        <Tag :size="24" :stroke-width="1.5" />

        <div>
          <h2>Pricing & availability</h2>
          <p>Set your selling price and available quantity.</p>
        </div>

      </div>

      <div class="form-grid">

        <el-form-item label="Price (CNY)" prop="price">

          <el-input-number
            v-model="form.price"
            :min="0"
            :max="9999999999.99"
            :precision="2"
            :step="1"
            :controls="false"
            size="large"
            :disabled="busy"
            class="full-width"
          />

        </el-form-item>

        <el-form-item label="Stock quantity" prop="stock">

          <el-input-number
            v-model="form.stock"
            :min="0"
            :max="2147483647"
            :precision="0"
            :step="1"
            controls-position="right"
            size="large"
            :disabled="busy"
            class="full-width"
          />

        </el-form-item>

      </div>

      <div class="payment-note">

        <Truck :size="20" />

        <span>
          TetraXchange supports Cash on Delivery only.
        </span>

      </div>

    </section>

    <!-- Product image -->
    <section class="form-section">

      <div class="section-heading">

        <ImagePlus :size="24" :stroke-width="1.5" />

        <div>
          <h2>Product image</h2>
          <p>Add a clear image to help buyers discover your product.</p>
        </div>

      </div>

      <ImageUploader
        v-model="form.imageId"
        :disabled="saving"
        @uploading-change="handleUploadingChange"
      />

    </section>

    <!-- Backend error -->
    <el-alert
      v-if="error"
      :title="error"
      type="error"
      show-icon
      :closable="false"
    />

    <!-- Form actions -->
    <div class="form-actions">

      <el-button
        size="large"
        :disabled="busy"
        @click="$emit('cancel')"
      >
        Cancel
      </el-button>

      <el-button
        type="primary"
        size="large"
        native-type="submit"
        :loading="saving"
        :disabled="busy"
      >
        {{ submitLabel }}
      </el-button>

    </div>

  </el-form>
</template>

<script setup>
import {
  reactive,
  ref,
  computed,
  watch
} from 'vue'

import {
  Package,
  Tag,
  ImagePlus,
  Truck
} from 'lucide-vue-next'

import ImageUploader from '@/features/media/components/ImageUploader.vue'
import ProductAiAssistant from './ProductAiAssistant.vue'

const props = defineProps({

  initialProduct: {
    type: Object,
    default: null
  },

  saving: {
    type: Boolean,
    default: false
  },

  error: {
    type: String,
    default: null
  },

  submitLabel: {
    type: String,
    default: 'Publish Listing'
  }

})

const emit = defineEmits([
  'submit',
  'cancel',
  'dirty-change',
  'uploading-change'
])

const formRef = ref(null)
const uploading = ref(false)

const busy = computed(() =>
  props.saving || uploading.value
)

const categories = [
  'Electronics',
  'Fashion',
  'Home & Living',
  'Books & Education',
  'Sports & Outdoors',
  'Accessories',
  'Other'
]

function createForm(product) {

  return {

    name: product?.name ?? '',

    description: product?.description ?? '',

    category: product?.category ?? '',

    price:
      product?.price != null
        ? Number(product.price)
        : null,

    stock:
      product?.stock != null
        ? Number(product.stock)
        : 1,

    imageId: product?.imageId ?? null

  }

}

const form = reactive(
  createForm(props.initialProduct)
)

const original = ref(
  JSON.stringify(createForm(props.initialProduct))
)

const isDirty = computed(() =>
  JSON.stringify(form) !== original.value
)

watch(isDirty, value => {
  emit('dirty-change', value)
})

watch(
  () => props.initialProduct,
  product => {

    const values = createForm(product)

    Object.assign(form, values)

    original.value = JSON.stringify(values)

    formRef.value?.clearValidate()

  }
)

function validateName(rule, value, callback) {

  if (
    typeof value !== 'string' ||
    !value.trim()
  ) {

    callback(new Error('Product name is required'))

  } else if (value.trim().length > 150) {

    callback(new Error('Maximum 150 characters'))

  } else {

    callback()

  }

}

function validateCategory(rule, value, callback) {

  if (
    typeof value !== 'string' ||
    !value.trim()
  ) {

    callback(new Error('Category is required'))

  } else if (value.trim().length > 80) {

    callback(new Error('Maximum 80 characters'))

  } else {

    callback()

  }

}

function validatePrice(rule, value, callback) {

  if (
    typeof value !== 'number' ||
    !Number.isFinite(value) ||
    value < 0 ||
    value > 9999999999.99
  ) {

    callback(new Error('Enter a valid non-negative price'))

  } else {

    callback()

  }

}

function validateStock(rule, value, callback) {

  if (
    !Number.isInteger(value) ||
    value < 0 ||
    value > 2147483647
  ) {

    callback(new Error('Enter a valid stock quantity'))

  } else {

    callback()

  }

}

const rules = {

  name: [
    {
      required: true,
      validator: validateName,
      trigger: 'blur'
    }
  ],

  category: [
    {
      required: true,
      validator: validateCategory,
      trigger: 'change'
    }
  ],

  description: [
    {
      max: 2000,
      message: 'Maximum 2000 characters',
      trigger: 'blur'
    }
  ],

  price: [
    {
      required: true,
      validator: validatePrice,
      trigger: 'change'
    }
  ],

  stock: [
    {
      required: true,
      validator: validateStock,
      trigger: 'change'
    }
  ]

}

function handleUploadingChange(value) {

  uploading.value = value

  emit('uploading-change', value)

}
function handleAiSuggestion(suggestion) {

  if (busy.value || !suggestion) return

  const { field, value } = suggestion

  if (typeof value !== 'string') return

  const text = value.trim()

  switch (field) {

    case 'name':

      if (!text || text.length > 150) return

      form.name = text

      break

    case 'description':

      if (!text || text.length > 2000) return

      form.description = text

      break

    case 'category':

      if (!categories.includes(text)) return

      form.category = text

      break

    default:

      return

  }

  formRef.value
    ?.validateField(field)
    .catch(() => {})

}

async function handleSubmit() {

  if (busy.value || !formRef.value) return

  const valid = await formRef.value
    .validate()
    .catch(() => false)

  if (!valid || busy.value) return

  const request = {

    name: form.name.trim(),

    description: form.description.trim(),

    category: form.category.trim(),

    price: Number(form.price.toFixed(2)),

    stock: form.stock,

    imageId: form.imageId || null

  }

  emit('submit', request)

}

function markSaved() {

  original.value = JSON.stringify(form)

}

defineExpose({
  markSaved
})
</script>

<style scoped>
.product-form {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.form-section {
  padding: 30px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  background: var(--tx-surface-white);
}

.section-heading {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  margin-bottom: 28px;
  color: var(--tx-accent);
}

.section-heading h2 {
  margin: 0 0 7px;
  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: 24px;
  font-weight: 600;
}

.section-heading p {
  margin: 0;
  color: var(--tx-text-muted);
  font-size: 13px;
  line-height: 1.6;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

.full-width {
  width: 100%;
}

.payment-note {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border-radius: var(--tx-radius-md);
  background: var(--tx-surface);
  color: var(--tx-accent);
  font-size: 13px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.form-actions :deep(.el-button) {
  min-width: 120px;
  margin: 0;
}

.product-form :deep(.el-form-item__label) {
  color: var(--tx-text-primary);
  font-weight: 600;
}

@media (max-width: 600px) {
  .form-section {
    padding: 20px;
  }

  .form-grid {
    grid-template-columns: 1fr;
    gap: 0;
  }

  .form-actions :deep(.el-button) {
    flex: 1;
    min-width: 0;
  }
}
</style>