
import { defineStore } from 'pinia'
import { orderApi } from '../api/orderApi'
import { useAuthStore } from '@/features/auth/stores/authStore'

export const useOrderStore = defineStore('order', {

    state: () => ({
        orders: [],
        loading: false,
        creating: false,
        updatingId: null,
        error: null,
        requestVersion: 0,
        mutationVersion: 0
    }),

    getters: {

        totalOrders: state => state.orders.length,

        activeOrders: state => state.orders.filter(order =>
            ['PENDING', 'PROCESSING', 'SHIPPED']
                .includes(order.status)
        ).length,

        completedOrders: state => state.orders.filter(order =>
            order.status === 'COMPLETED'
        ).length

    },

    actions: {

        async fetchOrders(type = 'purchases') {

            const auth = useAuthStore()

            if (!auth.isAuthenticated) {
                this.resetSession()
                return
            }

            const session = auth.sessionVersion
            const version = ++this.requestVersion

            this.loading = true
            this.error = null
            this.orders = []

            try {

                const result = type === 'sales'
                    ? await orderApi.getSales()
                    : await orderApi.getPurchases()

                if (
                    version !== this.requestVersion ||
                    session !== auth.sessionVersion
                ) return

                if (!Array.isArray(result)) {
                    throw new Error('Invalid order response')
                }

                this.orders = result

            } catch (error) {

                if (
                    version === this.requestVersion &&
                    session === auth.sessionVersion
                ) {
                    this.error =
                        error.message || 'Unable to load orders'
                }

            } finally {

                if (
                    version === this.requestVersion &&
                    session === auth.sessionVersion
                ) {
                    this.loading = false
                }

            }
        },

        async createOrder(productId, addressId) {

            const auth = useAuthStore()

            if (
                !auth.isAuthenticated ||
                this.creating ||
                this.updatingId !== null
            ) {
                return null
            }

            const session = auth.sessionVersion
            const version = ++this.mutationVersion

            this.creating = true
            this.error = null

            try {

                const result = await orderApi.createOrder(productId, addressId)

                if (
                    version !== this.mutationVersion ||
                    session !== auth.sessionVersion
                ) return null

                if (!result?.id) {
                    throw new Error('Invalid order response')
                }

                return result

            } catch (error) {

                if (
                    version === this.mutationVersion &&
                    session === auth.sessionVersion
                ) {
                    this.error =
                        error.message || 'Unable to place order'
                }

                return null

            } finally {

                if (
                    version === this.mutationVersion &&
                    session === auth.sessionVersion
                ) {
                    this.creating = false
                }

            }
        },

        async updateStatus(id, status) {

            const auth = useAuthStore()

            if (
                !auth.isAuthenticated ||
                this.updatingId !== null ||
                this.creating
            ) return null

            const session = auth.sessionVersion
            const version = ++this.mutationVersion

            this.updatingId = id
            this.error = null

            try {

                const result = await orderApi.updateStatus(id, status)

                if (
                    version !== this.mutationVersion ||
                    session !== auth.sessionVersion
                ) return null

                if (!result?.id) {
                    throw new Error('Invalid order response')
                }

                this.orders = this.orders.map(order =>
                    order.id === id ? result : order
                )

                return result

            } catch (error) {

                if (
                    version === this.mutationVersion &&
                    session === auth.sessionVersion
                ) {
                    this.error =
                        error.message || 'Unable to update order'
                }

                return null

            } finally {

                if (
                    version === this.mutationVersion &&
                    session === auth.sessionVersion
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