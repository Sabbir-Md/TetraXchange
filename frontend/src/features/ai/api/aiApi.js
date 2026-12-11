import apiClient from '@/services/api/client'

const AI_CONFIG = {
  timeout: 270000
}

const post = (endpoint, request) =>
  apiClient.post(`/ai/${endpoint}`, request, AI_CONFIG)

export const aiApi = {

  generateTitle: request => post('GenerateTitle', request),

  generateDescription: request => post('GenerateDescription', request),

  generateTags: request => post('GenerateTags', request),

  suggestCategory: request => post('SuggestCategory', request),

  suggestPrice: request => post('SuggestPrice', request),

  smartSearch: request => post('SmartSearch', request),

  compareProducts: request => post('CompareProducts', request),

  recommendProducts: request => post('Recommend', request),

  chat: request => post('Chat', request),

  analyzeImage: request => post('AnalyzeImage', request),

  translate: request => post('Translate', request),

  smartReply: request => post('SmartReply', request),

  summarizeReviews: request => post('SummarizeReviews', request),

  matchTrade: request => post('MatchTrade', request),

  detectScam: request => post('DetectScam', request),

  moderateContent: request => post('ModerateContent', request),

  getHistory(id, userId) {
    return apiClient.get(`/ai/history/Find/${id}`, {
      params: { userId }
    })
  },

  getAllHistory(userId) {
    return apiClient.get('/ai/history/FindAll', {
      params: { userId }
    })
  },

  deleteHistory(id, userId) {
    return apiClient.delete(`/ai/history/Delete/${id}`, {
      params: { userId }
    })
  }

}