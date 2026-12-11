import apiClient from '@/services/api/client'

export const searchApi = {

  searchProducts({
    keyword = '',
    category = '',
    page = 1,
    size = 20
  } = {}) {

    const query = keyword.trim()

    if (!query) {
      throw new Error('Please enter a search keyword')
    }

    const params = {
      q: query,
      page,
      size
    }

    if (category.trim()) {
      params.category = category.trim()
    }

    return apiClient.get('/search/products', {
      params
    })

  }

}