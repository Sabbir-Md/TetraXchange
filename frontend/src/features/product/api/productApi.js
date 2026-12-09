import apiClient from '@/services/api/client'

export const productApi = {

  // Public product catalog
  getProducts({
    keyword = '',
    category = '',
    page = 1,
    size = 20
  } = {}) {

    const params = {
      page,
      size
    }

    if (keyword.trim()) {
      params.q = keyword.trim()
    }

    if (category.trim()) {
      params.category = category.trim()
    }

    return apiClient.get('/product/FindAll', {
      params
    })
  },

  // Public product details
  getProductById(id) {
    return apiClient.get(`/product/Find/${id}`)
  },

  // Authenticated seller listings
  getMyListings({
    page = 1,
    size = 20
  } = {}) {

    return apiClient.get('/product/MyListings', {
      params: {
        page,
        size
      }
    })
  },

  // Create a product
  createProduct(product) {
    return apiClient.post('/product', product)
  },

  // Update an owned product
  updateProduct(id, product) {
    return apiClient.put(`/product/${id}`, product)
  },

  // Delete an owned product
  deleteProduct(id) {
    return apiClient.delete(`/product/${id}`)
  }

}