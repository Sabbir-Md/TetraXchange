import { defineStore } from 'pinia'
import { tradeApi } from '../api/tradeApi'
import { useAuthStore } from '@/features/auth/stores/authStore'

export const useTradeStore = defineStore('trade', {

    state: () => ({
        trades: [],
        loading: false,
        creating: false,
        updatingId: null,
        error: '',
        requestVersion: 0,
        mutationVersion: 0
    }),

    getters: {

        totalTrades: state => state.trades.length,

        pendingTrades: state =>
            state.trades.filter(
                trade => trade.status === 'PENDING'
            ).length,

        activeTrades: state =>
            state.trades.filter(
                trade => ['PENDING', 'ACCEPTED']
                    .includes(trade.status)
            ).length,

        completedTrades: state =>
            state.trades.filter(
                trade => trade.status === 'COMPLETED'
            ).length,

        busy: state =>
            state.creating || state.updatingId !== null
    },

    actions: {

        async fetchTrades(type = 'all') {

            const authStore = useAuthStore()

            if (!authStore.isAuthenticated) {
                this.resetSession()
                return []
            }

            const version = ++this.requestVersion
            const session = authStore.sessionVersion

            this.loading = true
            this.error = ''

            try {

                let result

                switch (type) {

                    case 'incoming':
                        result = await tradeApi.getIncomingTrades()
                        break

                    case 'outgoing':
                        result = await tradeApi.getOutgoingTrades()
                        break

                    default:
                        result = await tradeApi.getMyTrades()
                }

                if (
                    version !== this.requestVersion ||
                    session !== authStore.sessionVersion
                ) {
                    return []
                }

                if (!Array.isArray(result)) {
                    throw new Error(
                        'Invalid trade list response.'
                    )
                }

                this.trades = result

                return result

            } catch (error) {

                if (
                    version === this.requestVersion &&
                    session === authStore.sessionVersion
                ) {
                    this.error =
                        error.message || 'Unable to load trades.'
                }

                throw error

            } finally {

                if (
                    version === this.requestVersion &&
                    session === authStore.sessionVersion
                ) {
                    this.loading = false
                }
            }
        },

        async createTrade(payload) {

            const authStore = useAuthStore()

            if (!authStore.isAuthenticated) {
                throw new Error('Please sign in first.')
            }

            if (this.busy) {
                throw new Error(
                    'Another trade operation is in progress.'
                )
            }

            const version = ++this.mutationVersion
            const session = authStore.sessionVersion

            this.creating = true
            this.error = ''

            try {

                const result =
                    await tradeApi.createTrade(payload)

                if (
                    version !== this.mutationVersion ||
                    session !== authStore.sessionVersion
                ) {
                    return null
                }

                if (!result?.id) {
                    throw new Error('Invalid trade response.')
                }

                return result

            } catch (error) {

                if (
                    version === this.mutationVersion &&
                    session === authStore.sessionVersion
                ) {
                    this.error =
                        error.message || 'Unable to create trade.'
                }

                throw error

            } finally {

                if (
                    version === this.mutationVersion &&
                    session === authStore.sessionVersion
                ) {
                    this.creating = false
                }
            }
        },

        async updateStatus(id, status) {

            return this.performMutation(
                id,
                () => tradeApi.updateStatus(id, status)
            )
        },

        async confirmReceipt(id) {

            return this.performMutation(
                id,
                () => tradeApi.confirmReceipt(id)
            )
        },

        async performMutation(id, operation) {

            const authStore = useAuthStore()

            if (!authStore.isAuthenticated) {
                throw new Error('Please sign in first.')
            }

            if (this.busy) {
                throw new Error(
                    'Another trade operation is in progress.'
                )
            }

            const version = ++this.mutationVersion
            const session = authStore.sessionVersion

            this.updatingId = id
            this.error = ''

            try {

                const result = await operation()

                if (
                    version !== this.mutationVersion ||
                    session !== authStore.sessionVersion
                ) {
                    return null
                }

                if (!result?.id || result.id !== id) {
                    throw new Error('Invalid trade response.')
                }

                // Invalidate an older list request so it
                // cannot overwrite the updated trade.
                this.requestVersion++
                this.loading = false

                const index = this.trades.findIndex(
                    trade => trade.id === id
                )

                if (index !== -1) {
                    this.trades[index] = result
                }

                return result

            } catch (error) {

                if (
                    version === this.mutationVersion &&
                    session === authStore.sessionVersion
                ) {
                    this.error =
                        error.message || 'Unable to update trade.'
                }

                throw error

            } finally {

                if (
                    version === this.mutationVersion &&
                    session === authStore.sessionVersion
                ) {
                    this.updatingId = null
                }
            }
        },

        resetSession() {

            const requestVersion = this.requestVersion + 1
            const mutationVersion = this.mutationVersion + 1

            this.$reset()

            this.requestVersion = requestVersion
            this.mutationVersion = mutationVersion
        }
    }
})