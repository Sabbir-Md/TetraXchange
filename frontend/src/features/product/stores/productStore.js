import { defineStore } from 'pinia'
import { productApi } from '../api/productApi'
import { searchApi } from '@/features/search/api/searchApi'

export const useProductStore = defineStore('product', {

  state: () => ({

    // Product catalog
    products: [],
    total: 0,
    page: 1,
    size: 20,
    keyword: '',
    category: '',

    // Product details
    selectedProduct: null,

    // Request states
    loading: false,
    detailLoading: false,
    error: null,
    detailError: null,

    // Prevent stale responses
    catalogRequestVersion: 0,
    detailRequestVersion: 0

  }),

  getters: {

    totalPages: state =>
      Math.ceil(state.total / state.size),

    hasProducts: state =>
      state.products.length > 0,

    hasNextPage: state =>
      state.page * state.size < state.total,

    hasPreviousPage: state =>
      state.page > 1

  },

  actions: {

async fetchProducts(options = {}) {

  const version = ++this.catalogRequestVersion

  const filters = {
    keyword: options.keyword ?? this.keyword,
    category: options.category ?? this.category,
    page: options.page ?? this.page,
    size: options.size ?? this.size
  }

  this.keyword = filters.keyword
  this.category = filters.category
  this.page = filters.page
  this.size = filters.size

  this.loading = true
  this.error = null

  try {

    // Use Search Service for keyword-based searches.
    // Use Product Service for normal catalog browsing.
    const result = filters.keyword.trim()
      ? await searchApi.searchProducts(filters)
      : await productApi.getProducts(filters)

    if (version !== this.catalogRequestVersion) {
      return false
    }

    if (!Array.isArray(result?.items)) {
      throw new Error('Invalid product catalog response')
    }

    this.products = result.items
    this.total = result.total
    this.page = result.page
    this.size = result.size

    return true

  } catch (error) {

    if (version !== this.catalogRequestVersion) {
      return false
    }

    this.products = []
    this.total = 0
    this.error = error.message || 'Unable to load products'

    return false

  } finally {

    if (version === this.catalogRequestVersion) {
      this.loading = false
    }

  }

},

    async fetchProductById(id) {

      const version = ++this.detailRequestVersion

      this.detailLoading = true
      this.detailError = null
      this.selectedProduct = null

      try {

        const product = await productApi.getProductById(id)

        if (version !== this.detailRequestVersion) {
          return false
        }

        if (!product?.id) {
          throw new Error('Invalid product response')
        }

        this.selectedProduct = product

        return true

      } catch (error) {

        if (version !== this.detailRequestVersion) {
          return false
        }

        this.detailError =
          error.message || 'Unable to load product'

        return false

      } finally {

        if (version === this.detailRequestVersion) {
          this.detailLoading = false
        }

      }

    },

    searchProducts(keyword) {

      return this.fetchProducts({
        keyword,
        page: 1
      })

    },

    filterByCategory(category) {

      return this.fetchProducts({
        category,
        page: 1
      })

    },

    changePage(page) {

      return this.fetchProducts({
        page
      })

    },

    resetFilters() {

      return this.fetchProducts({
        keyword: '',
        category: '',
        page: 1
      })

    },

    clearSelectedProduct() {

      this.detailRequestVersion++

      this.selectedProduct = null
      this.detailLoading = false
      this.detailError = null

    }

  }

})