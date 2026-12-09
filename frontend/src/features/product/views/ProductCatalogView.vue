<template>
  <div class="catalog-page">

    <!-- Breadcrumb -->
    <nav class="breadcrumb" aria-label="Breadcrumb">

      <router-link :to="{ name: 'home' }">
        Home
      </router-link>

      <ChevronRight :size="15" />

      <span>Marketplace</span>

    </nav>

    <!-- Page heading -->
    <header class="catalog-heading">

      <span class="catalog-eyebrow">
        Find something worth keeping
      </span>

      <h1>Explore Marketplace</h1>

      <p>
        Discover products from the TetraXchange community.
      </p>

    </header>

    <!-- Filters -->
    <ProductFilters
      :initial-keyword="filters.keyword"
      :initial-category="filters.category"
      @search="applyFilters"
      @reset="resetFilters"
    />

    <!-- Catalog toolbar -->
    <div class="catalog-toolbar">

      <div class="result-summary">

        <strong v-if="productStore.loading">
          Loading products...
        </strong>

        <strong v-else-if="productStore.error">
          Products unavailable
        </strong>

        <strong v-else>
          {{ productStore.total }}
          {{ productStore.total === 1 ? 'product' : 'products' }}
          found
        </strong>

        <div
          v-if="filters.keyword || filters.category"
          class="active-filters"
        >

          <el-tag
            v-if="filters.keyword"
            closable
            @close="removeKeyword"
          >
            Search: {{ filters.keyword }}
          </el-tag>

          <el-tag
            v-if="filters.category"
            closable
            @close="removeCategory"
          >
            {{ filters.category }}
          </el-tag>

        </div>

      </div>

      <div class="page-size">

        <label>Show:</label>

        <el-select
          :model-value="filters.size"
          aria-label="Products per page"
          @change="changePageSize"
        >
          <el-option :value="12" label="12 per page" />
          <el-option :value="20" label="20 per page" />
          <el-option :value="40" label="40 per page" />
        </el-select>

      </div>

    </div>

    <!-- Product results -->
    <ProductGrid
      :products="productStore.products"
      :loading="productStore.loading"
      :error="productStore.error"
      :skeleton-count="8"
      empty-title="No products found"
      empty-description="Try another keyword or category, or check back later for new listings."
      @retry="loadProducts"
    >
      <template #empty-action>

        <el-button
          v-if="filters.keyword || filters.category"
          type="primary"
          @click="resetFilters"
        >
          Clear Filters
        </el-button>

        <router-link
          v-else
          :to="{ name: 'home' }"
          class="back-link"
        >
          Back to Home
        </router-link>

      </template>
    </ProductGrid>

    <!-- Pagination -->
    <div
      v-if="
        !productStore.loading &&
        !productStore.error &&
        productStore.total > productStore.size
      "
      class="catalog-pagination"
    >

      <el-pagination
        background
        layout="prev, pager, next"
        :current-page="productStore.page"
        :page-size="productStore.size"
        :total="productStore.total"
        :pager-count="5"
        @current-change="changePage"
      />

    </div>

  </div>
</template>

<script setup>
import { computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ChevronRight } from 'lucide-vue-next'

import { useProductStore } from '../stores/productStore'
import ProductFilters from '../components/ProductFilters.vue'
import ProductGrid from '../components/ProductGrid.vue'

const route = useRoute()
const router = useRouter()
const productStore = useProductStore()

function readText(value, maxLength) {

  return typeof value === 'string'
    ? value.trim().slice(0, maxLength)
    : ''

}

const filters = computed(() => {

  const requestedPage = Number(route.query.page)
  const requestedSize = Number(route.query.size)

  return {
    keyword: readText(route.query.q, 150),

    category: readText(route.query.category, 80),

    page:
      Number.isInteger(requestedPage) &&
      requestedPage >= 1 &&
      requestedPage <= 10000
        ? requestedPage
        : 1,

    size: [12, 20, 40].includes(requestedSize)
      ? requestedSize
      : 20
  }

})

async function loadProducts() {

  const requested = { ...filters.value }

  const success = await productStore.fetchProducts(requested)

  if (!success || route.name !== 'product-catalog') {
    return
  }

  if (
    requested.keyword !== filters.value.keyword ||
    requested.category !== filters.value.category ||
    requested.page !== filters.value.page ||
    requested.size !== filters.value.size
  ) {
    return
  }

  const lastPage = Math.max(1, productStore.totalPages)

  if (requested.page > lastPage) {
    updateQuery({ page: lastPage }, true)
  }

}

function updateQuery(changes, replace = false) {

  const next = {
    ...filters.value,
    ...changes
  }

  const query = {}

  if (next.keyword) {
    query.q = next.keyword
  }

  if (next.category) {
    query.category = next.category
  }

  if (next.page > 1) {
    query.page = String(next.page)
  }

  if (next.size !== 20) {
    query.size = String(next.size)
  }

  const destination = {
    name: 'product-catalog',
    query
  }

  return replace
    ? router.replace(destination)
    : router.push(destination)

}

function applyFilters(values) {

  updateQuery({
    keyword: values.keyword,
    category: values.category,
    page: 1
  })

}

function resetFilters() {

  updateQuery({
    keyword: '',
    category: '',
    page: 1
  })

}

function removeKeyword() {
  updateQuery({ keyword: '', page: 1 })
}

function removeCategory() {
  updateQuery({ category: '', page: 1 })
}

function changePage(page) {
  updateQuery({ page })
}

function changePageSize(size) {
  updateQuery({ size, page: 1 })
}

watch(
  () => [
    route.name,
    filters.value.keyword,
    filters.value.category,
    filters.value.page,
    filters.value.size
  ],
  () => {
    if (route.name === 'product-catalog') {
      loadProducts()
    }
  },
  { immediate: true }
)
</script>

<style scoped>
.catalog-page {
  max-width: var(--tx-container-width, 1440px);
  min-height: 70vh;
  margin: 0 auto;
  padding: 32px 32px 64px;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 30px;
  color: var(--tx-text-muted);
  font-size: 13px;
}

.breadcrumb a {
  color: var(--tx-text-muted);
  text-decoration: none;
}

.breadcrumb a:hover {
  color: var(--tx-action);
}

.catalog-heading {
  margin-bottom: 32px;
}

.catalog-eyebrow {
  color: var(--tx-accent);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 1.5px;
  text-transform: uppercase;
}

.catalog-heading h1 {
  margin: 12px 0;
  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: clamp(32px, 4vw, 48px);
  font-weight: 600;
}

.catalog-heading p {
  margin: 0;
  color: var(--tx-text-muted);
  font-size: 15px;
  line-height: 1.7;
}

.catalog-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 20px;
  margin: 28px 0 24px;
}

.result-summary {
  display: flex;
  flex-direction: column;
  gap: 12px;
  color: var(--tx-text-primary);
  font-size: 14px;
}

.active-filters {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.page-size {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--tx-text-muted);
  font-size: 13px;
}

.page-size :deep(.el-select) {
  width: 145px;
}

.catalog-pagination {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}

.back-link {
  color: var(--tx-action);
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
}

@media (max-width: 600px) {
  .catalog-page {
    padding: 24px 16px 40px;
  }

  .catalog-toolbar {
    align-items: flex-start;
  }
}
</style>