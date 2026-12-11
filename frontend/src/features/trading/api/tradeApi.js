import apiClient from '@/services/api/client'

export const tradeApi = {

    createTrade({
        offeredProductId,
        requestedProductId,
        message = ''
    }) {
        return apiClient.post('/trades', {
            offeredProductId,
            requestedProductId,
            message: message.trim() || null
        })
    },

    getMyTrades() {
        return apiClient.get('/trades/MyTrades')
    },

    getIncomingTrades() {
        return apiClient.get('/trades/Incoming')
    },

    getOutgoingTrades() {
        return apiClient.get('/trades/Outgoing')
    },

    getTradeById(id) {
        return apiClient.get(`/trades/Find/${id}`)
    },

    updateStatus(id, status) {
        return apiClient.put(`/trades/${id}/status`, {
            status
        })
    },

    confirmReceipt(id) {
        return apiClient.put(`/trades/${id}/confirm`)
    }

}