<template>
  <form class="product-filters" @submit.prevent="applyFilters">

    <div class="filter-field search-field">
      <label for="product-search">{{ $t('batchAuthMarket.s50') }}</label>

      <el-input
        id="product-search"
        v-model="keyword"
        :placeholder="$t('batchAuthMarket.s51')"
        clearable
        maxlength="150"
        size="large"
      >
        <template #prefix>
          <Search :size="18" />
        </template>
      </el-input>
    </div>

    <div class="filter-field category-field">
      <label for="product-category">{{ $t('batchAuthMarket.s52') }}</label>

      <el-select
        id="product-category"
        v-model="category"
        :placeholder="$t('batchAuthMarket.s53')"
        size="large"
        filterable
        allow-create
        clearable
      >
        <el-option
          :label="$t('batchAuthMarket.s53')"
          value=""
        />

        <el-option
          v-for="item in categories"
          :key="item"
          :label="$te('categoryLabels.' + item) ? $t('categoryLabels.' + item) : item"
          :value="item"
        />
      </el-select>
    </div>

    <div class="filter-actions">

      <el-button
        type="primary"
        size="large"
        native-type="submit"
      >
        <Search :size="17" />
        {{ $t('batchAuthMarket.s54') }}
      </el-button>

      <el-button
        size="large"
        @click="resetFilters"
      >
        <RotateCcw :size="17" />
        {{ $t('batchAuthMarket.s55') }}
      </el-button>

    </div>

  </form>
</template>

<script setup>
import { ref, watch } from 'vue'
import { Search, RotateCcw } from 'lucide-vue-next'

const props = defineProps({
  initialKeyword: {
    type: String,
    default: ''
  },

  initialCategory: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['search', 'reset'])

const keyword = ref(props.initialKeyword)
const category = ref(props.initialCategory)

const categories = [
  'Electronics',
  'Fashion',
  'Home & Living',
  'Books & Education',
  'Sports & Outdoors',
  'Accessories',
  'Other'
]

watch(
  () => props.initialKeyword,
  value => {
    keyword.value = value
  }
)

watch(
  () => props.initialCategory,
  value => {
    category.value = value
  }
)

function applyFilters() {
  emit('search', {
    keyword: keyword.value.trim(),
    category: (category.value || '').trim()
  })
}

function resetFilters() {
  keyword.value = ''
  category.value = ''

  emit('reset')
}
</script>

<style scoped>
.product-filters {
  display: flex;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 20px;
  padding: 24px;
  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
}

.filter-field {
  display: flex;
  flex-direction: column;
  gap: 9px;
}

.filter-field label {
  color: var(--tx-text-primary);
  font-size: 13px;
  font-weight: 600;
}

.search-field {
  flex: 2;
  min-width: 220px;
}

.category-field {
  flex: 1;
  min-width: 180px;
}

.category-field :deep(.el-select) {
  width: 100%;
}

.filter-actions {
  display: flex;
  gap: 10px;
}

.filter-actions :deep(.el-button) {
  margin: 0;
}

.filter-actions :deep(.el-button span) {
  display: flex;
  align-items: center;
  gap: 8px;
}

@media (max-width: 768px) {
  .product-filters {
    padding: 18px;
    gap: 16px;
  }

  .search-field,
  .category-field {
    flex: 1 1 100%;
    min-width: 0;
  }

  .filter-actions {
    width: 100%;
  }

  .filter-actions :deep(.el-button) {
    flex: 1;
  }
}
</style>