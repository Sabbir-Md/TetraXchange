import client from '@/services/api/client'

export const reviewApi = {
  createReview({ orderId, rating, comment = '' }) {
    return client.post('/reviews', {
      orderId,
      rating,
      comment: comment.trim() || null
    })
  },

  getReviewById(id) {
    return client.get(`/reviews/Find/${id}`)
  },

  getProductReviews(productId) {
    return client.get(`/reviews/Product/${productId}`)
  },

  getProductSummary(productId) {
    return client.get(`/reviews/Product/${productId}/Summary`)
  },

  getSellerReviews(sellerId) {
    return client.get(`/reviews/Seller/${sellerId}`)
  },

  getMyReviews() {
    return client.get('/reviews/MyReviews')
  },

  updateReview(id, { rating, comment = '' }) {
    return client.put(`/reviews/${id}`, {
      rating,
      comment: comment.trim() || null
    })
  },

  deleteReview(id) {
    return client.delete(`/reviews/${id}`)
  }
}