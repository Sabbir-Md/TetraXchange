<script setup>
import {
    computed,
    onMounted,
    onBeforeUnmount,
    ref,
    watch
} from 'vue'

import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

import {
    ArrowLeftRight,
    ArrowDownLeft,
    ArrowUpRight,
    CheckCircle2,
    Clock,
    RefreshCw,
    Search,
    Package
} from 'lucide-vue-next'

import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'
import { productApi } from '@/features/product/api/productApi'

import { useTradeStore } from '../stores/tradeStore'
import TradeCard from '../components/TradeCard.vue'

const route = useRoute()
const router = useRouter()

const authStore = useAuthStore()
const accountStore = useAccountStore()
const tradeStore = useTradeStore()

const activeTab = ref('all')
const keyword = ref('')
const statusFilter = ref('')
const productCache = ref({})
const productsLoading = ref(false)
const actionPending = ref(false)

let productRequestVersion = 0

const tabs = [
    {
        value: 'all',
        label: 'All trades',
        icon: ArrowLeftRight
    },
    {
        value: 'incoming',
        label: 'Incoming',
        icon: ArrowDownLeft
    },
    {
        value: 'outgoing',
        label: 'Outgoing',
        icon: ArrowUpRight
    }
]

const statuses = [
    { value: '', label: 'All statuses' },
    { value: 'PENDING', label: 'Pending' },
    { value: 'ACCEPTED', label: 'Accepted' },
    { value: 'COMPLETED', label: 'Completed' },
    { value: 'REJECTED', label: 'Rejected' },
    { value: 'CANCELLED', label: 'Cancelled' }
]

const statistics = computed(() => [
    {
        label: 'Total trades',
        value: tradeStore.totalTrades,
        icon: ArrowLeftRight,
        color: 'primary'
    },
    {
        label: 'Pending proposals',
        value: tradeStore.pendingTrades,
        icon: Clock,
        color: 'warning'
    },
    {
        label: 'Active exchanges',
        value: tradeStore.trades.filter(
            trade => trade.status === 'ACCEPTED'
        ).length,
        icon: Package,
        color: 'info'
    },
    {
        label: 'Completed trades',
        value: tradeStore.completedTrades,
        icon: CheckCircle2,
        color: 'success'
    }
])

const filteredTrades = computed(() => {
    const query = keyword.value.trim().toLowerCase()
    const userId = String(accountStore.userId)

    return tradeStore.trades.filter(trade => {

        if (
            activeTab.value === 'incoming' &&
            String(trade.recipientId) !== userId
        ) {
            return false
        }

        if (
            activeTab.value === 'outgoing' &&
            String(trade.requesterId) !== userId
        ) {
            return false
        }

        if (
            statusFilter.value &&
            trade.status !== statusFilter.value
        ) {
            return false
        }

        if (!query) return true

        const offered =
            productCache.value[trade.offeredProductId]

        const requested =
            productCache.value[trade.requestedProductId]

        const searchable = [
            trade.id,
            trade.offeredProductId,
            trade.requestedProductId,
            trade.status,
            trade.message,
            offered?.name,
            requested?.name
        ]
            .filter(value => value != null)
            .join(' ')
            .toLowerCase()

        return searchable.includes(query)
    })
})

const busy = computed(() =>
    tradeStore.busy || actionPending.value
)

async function loadProductDetails(trades) {
    const version = ++productRequestVersion
    const session = authStore.sessionVersion

    const ids = [
        ...new Set(
            trades.flatMap(trade => [
                trade.offeredProductId,
                trade.requestedProductId
            ])
        )
    ].filter(id => id != null)

    const nextCache = {}

    productsLoading.value = true

    try {
        // Limit concurrent product requests.
        for (let index = 0; index < ids.length; index += 5) {
            const batch = ids.slice(index, index + 5)

            const results = await Promise.allSettled(
                batch.map(id =>
                    productApi.getProductById(id)
                )
            )

            if (
                version !== productRequestVersion ||
                session !== authStore.sessionVersion
            ) {
                return
            }

            results.forEach((result, position) => {
                if (
                    result.status === 'fulfilled' &&
                    result.value?.id != null &&
                    String(result.value.id) ===
                        String(batch[position])
                ) {
                    nextCache[batch[position]] = result.value
                }
            })

            productCache.value = { ...nextCache }
        }

    } finally {
        if (version === productRequestVersion) {
            productsLoading.value = false
        }
    }
}

async function loadTrades() {
    const session = authStore.sessionVersion

    productRequestVersion++
    productsLoading.value = false

    try {
        const result = await tradeStore.fetchTrades('all')

        if (
            session !== authStore.sessionVersion ||
            !authStore.isAuthenticated
        ) {
            return
        }

        await loadProductDetails(result)

    } catch {
        // The store exposes the request error to the page.
    }
}

function synchronizeTab(value) {
    activeTab.value = tabs.some(
        tab => tab.value === value
    ) ? value : 'all'
}

function selectTab(tab) {
    activeTab.value = tab

    router.replace({
        query: {
            ...route.query,
            tab: tab === 'all' ? undefined : tab
        }
    })
}

watch(
    () => route.query.tab,
    synchronizeTab,
    { immediate: true }
)

async function handleStatusUpdate({ id, status }) {
    if (busy.value) return

    const session = authStore.sessionVersion

    const messages = {
        ACCEPTED: {
            title: 'Accept trade',
            message: 'Accept this product exchange proposal?'
        },
        REJECTED: {
            title: 'Reject trade',
            message: 'Reject this exchange proposal?'
        },
        CANCELLED: {
            title: 'Cancel proposal',
            message: 'Cancel your exchange proposal?'
        }
    }

    const action = messages[status]

    if (!action) return

    actionPending.value = true

    try {
        try {
            await ElMessageBox.confirm(
                action.message,
                action.title,
                {
                    confirmButtonText: 'Confirm',
                    cancelButtonText: 'Go back',
                    type: 'warning'
                }
            )
        } catch {
            return
        }

        if (session !== authStore.sessionVersion) {
            return
        }

        const result = await tradeStore.updateStatus(
            id,
            status
        )

        if (
            session === authStore.sessionVersion &&
            result
        ) {
            ElMessage.success('Trade updated successfully.')
        }

    } catch (error) {
        if (session === authStore.sessionVersion) {
            ElMessage.error(
                error.message || 'Unable to update trade.'
            )
        }
    } finally {
        if (session === authStore.sessionVersion) {
            actionPending.value = false
        }
    }
}

async function handleConfirmReceipt(id) {
    if (busy.value) return

    const session = authStore.sessionVersion

    actionPending.value = true

    try {
        try {
            await ElMessageBox.confirm(
                'Only confirm after you have physically received the exchanged product. Continue?',
                'Confirm product receipt',
                {
                    confirmButtonText: 'Confirm receipt',
                    cancelButtonText: 'Go back',
                    type: 'warning'
                }
            )
        } catch {
            return
        }

        if (session !== authStore.sessionVersion) {
            return
        }

        const result = await tradeStore.confirmReceipt(id)

        if (
            session === authStore.sessionVersion &&
            result
        ) {
            ElMessage.success(
                result.status === 'COMPLETED'
                    ? 'Exchange completed successfully!'
                    : 'Receipt confirmed successfully.'
            )
        }

    } catch (error) {
        if (session === authStore.sessionVersion) {
            ElMessage.error(
                error.message || 'Unable to confirm receipt.'
            )
        }
    } finally {
        if (session === authStore.sessionVersion) {
            actionPending.value = false
        }
    }
}

function clearFilters() {
    keyword.value = ''
    statusFilter.value = ''
    selectTab('all')
}

watch(
    () => authStore.sessionVersion,
    () => {
        productRequestVersion++
        productCache.value = {}
        productsLoading.value = false
        actionPending.value = false
        keyword.value = ''
        statusFilter.value = ''
    }
)

onMounted(loadTrades)

onBeforeUnmount(() => {
    productRequestVersion++
})
</script>

<template>
    <main class="trades-page">

        <section class="trades-heading">
            <div>
                <div class="eyebrow">
                    <ArrowLeftRight :size="16" />
                    {{ $t('batchTrade.s0') }}
                </div>

                <h1>{{ $t('batchTrade.s1') }}</h1>

                <p>
                    {{ $t('batchTrade.s2') }}
                </p>
            </div>

            <button
                class="refresh-button"
                :disabled="tradeStore.loading || busy"
                @click="loadTrades"
            >
                <RefreshCw
                    :size="17"
                    :class="{
                        spinning: tradeStore.loading
                    }"
                />
                {{ $t('batchTrade.s3') }}
            </button>
        </section>

        <section class="trade-statistics">
            <div
                v-for="stat in statistics"
                :key="stat.label"
                class="stat-card"
            >
                <div
                    class="stat-icon"
                    :class="stat.color"
                >
                    <component
                        :is="stat.icon"
                        :size="23"
                    />
                </div>

                <div>
                    <span class="stat-label">
                        {{ $te('tradeLabels.' + stat.label) ? $t('tradeLabels.' + stat.label) : stat.label }}
                    </span>

                    <strong class="stat-value">
                        {{ stat.value }}
                    </strong>
                </div>
            </div>
        </section>

        <section class="trade-toolbar">
            <div class="trade-tabs">
                <button
                    v-for="tab in tabs"
                    :key="tab.value"
                    class="tab-button"
                    :class="{
                        active: activeTab === tab.value
                    }"
                    :aria-pressed="activeTab === tab.value"
                    @click="selectTab(tab.value)"
                >
                    <component
                        :is="tab.icon"
                        :size="17"
                    />
                    {{ $te('tradeLabels.' + tab.label) ? $t('tradeLabels.' + tab.label) : tab.label }}
                </button>
            </div>

            <div class="trade-filters">
                <div class="search-field">
                    <Search :size="17" />

                    <input
                        v-model="keyword"
                        :aria-label="$t('batchTrade.s10')"
                        :placeholder="$t('batchTrade.s11')"
                    />
                </div>

                <select
                    v-model="statusFilter"
                    class="status-filter"
                    :aria-label="$t('batchTrade.s12')"
                >
                    <option
                        v-for="status in statuses"
                        :key="status.value"
                        :value="status.value"
                    >
                        {{ status.label }}
                    </option>
                </select>
            </div>
        </section>

        <div
            v-if="tradeStore.loading"
            class="trade-list"
            aria-busy="true"
        >
            <div
                v-for="index in 3"
                :key="index"
                class="loading-card"
            >
                <el-skeleton
                    :rows="4"
                    animated
                />
            </div>
        </div>

        <div
            v-else-if="tradeStore.error"
            class="page-state"
        >
            <h3>{{ $t('batchTrade.s4') }}</h3>

            <p>{{ tradeStore.error }}</p>

            <button
                class="primary-button"
                :disabled="busy"
                @click="loadTrades"
            >
                {{ $t('batchTrade.s5') }}
            </button>
        </div>

        <div
            v-else-if="!filteredTrades.length"
            class="page-state"
        >
            <div class="empty-icon">
                <ArrowLeftRight :size="38" />
            </div>

            <h3>
                {{
                    tradeStore.trades.length
                        ? 'No matching trades'
                        : 'No trade proposals yet'
                }}
            </h3>

            <p>
                {{
                    tradeStore.trades.length
                        ? 'Try changing your search or filters.'
                        : 'Explore the marketplace and propose your first product exchange.'
                }}
            </p>

            <button
                v-if="tradeStore.trades.length"
                class="primary-button"
                @click="clearFilters"
            >
                {{ $t('batchTrade.s6') }}
            </button>

            <RouterLink
                v-else
                :to="{ name: 'product-catalog' }"
                class="primary-button"
            >
                {{ $t('batchTrade.s7') }}
            </RouterLink>
        </div>

        <section v-else class="trade-list">
            <div class="results-heading">
                <span>
                    {{ filteredTrades.length }}
                    {{ filteredTrades.length === 1
                        ? 'trade'
                        : 'trades' }}
                </span>

                <span v-if="productsLoading">
                    {{ $t('batchTrade.s8') }}
                </span>
            </div>

            <TradeCard
                v-for="trade in filteredTrades"
                :key="trade.id"
                :trade="trade"
                :offered-product="
                    productCache[trade.offeredProductId]
                "
                :requested-product="
                    productCache[trade.requestedProductId]
                "
                :user-id="accountStore.userId"
                :busy="busy"
                :updating="
                    tradeStore.updatingId === trade.id
                "
                @update-status="handleStatusUpdate"
                @confirm-receipt="handleConfirmReceipt"
            />

            <p class="history-note">
                {{ $t('batchTrade.s9') }}
            </p>
        </section>

    </main>
</template>

<style scoped>
.trades-page {
    max-width: 1320px;
    margin: 0 auto;
    padding: 48px 32px 72px;
    color: var(--tx-text-primary);
}

.trades-heading {
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
    gap: 20px;
    margin-bottom: 32px;
}

.eyebrow {
    display: flex;
    align-items: center;
    gap: 7px;
    color: var(--tx-accent);
    font-size: 12px;
    font-weight: 600;
    letter-spacing: 1px;
    text-transform: uppercase;
}

.trades-heading h1 {
    margin: 12px 0;
    font-family: var(--tx-font-heading);
    font-size: clamp(32px, 4vw, 46px);
    font-weight: 600;
}

.trades-heading p {
    margin: 0;
    color: var(--tx-text-muted);
    line-height: 1.6;
}

.refresh-button {
    display: flex;
    align-items: center;
    gap: 9px;
    padding: 11px 18px;
    border: 1px solid var(--tx-border);
    border-radius: 9px;
    background: var(--tx-surface-white);
    color: var(--tx-text-primary);
    font-family: inherit;
    cursor: pointer;
}

.refresh-button:disabled {
    opacity: 0.5;
    cursor: not-allowed;
}

.trade-statistics {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 18px;
    margin-bottom: 32px;
}

.stat-card {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 22px;
    border: 1px solid var(--tx-border);
    border-radius: 14px;
    background: var(--tx-surface-white);
}

.stat-icon {
    width: 48px;
    height: 48px;
    flex-shrink: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 12px;
}

.stat-icon.primary {
    color: var(--tx-action);
    background: #c8795a20;
}

.stat-icon.warning {
    color: var(--tx-warning);
    background: #96621c15;
}

.stat-icon.info {
    color: var(--tx-info);
    background: #596f8515;
}

.stat-icon.success {
    color: var(--tx-success);
    background: #4d704815;
}

.stat-label {
    display: block;
    margin-bottom: 6px;
    color: var(--tx-text-muted);
    font-size: 12px;
}

.stat-value {
    display: block;
    font-size: 27px;
}

.trade-toolbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 20px;
    flex-wrap: wrap;
    padding-bottom: 20px;
    margin-bottom: 24px;
    border-bottom: 1px solid var(--tx-border);
}

.trade-tabs,
.trade-filters {
    display: flex;
    align-items: center;
    gap: 10px;
    flex-wrap: wrap;
}

.tab-button {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 11px 16px;
    border: 1px solid transparent;
    border-radius: 9px;
    background: transparent;
    color: var(--tx-text-muted);
    font-family: inherit;
    font-size: 13px;
    cursor: pointer;
}

.tab-button.active {
    background: var(--tx-surface);
    border-color: var(--tx-border);
    color: var(--tx-action);
    font-weight: 600;
}

.search-field {
    display: flex;
    align-items: center;
    gap: 9px;
    padding: 10px 12px;
    border: 1px solid var(--tx-border);
    border-radius: 9px;
    background: var(--tx-input-background);
    color: var(--tx-text-muted);
}

.search-field input {
    width: 170px;
    border: 0;
    outline: 0;
    background: transparent;
    color: var(--tx-text-primary);
    font-family: inherit;
    font-size: 13px;
}

.search-field:focus-within {
    border-color: var(--tx-action);
}

.status-filter {
    padding: 10px 14px;
    border: 1px solid var(--tx-border);
    border-radius: 9px;
    background: var(--tx-input-background);
    color: var(--tx-text-primary);
    font-family: inherit;
    font-size: 13px;
}

.trade-list {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.results-heading {
    display: flex;
    justify-content: space-between;
    gap: 10px;
    color: var(--tx-text-muted);
    font-size: 13px;
}

.loading-card,
.page-state {
    padding: 30px;
    border: 1px solid var(--tx-border);
    border-radius: 14px;
    background: var(--tx-surface-white);
}

.page-state {
    padding: 64px 24px;
    text-align: center;
}

.page-state h3 {
    margin: 20px 0 10px;
    font-size: 22px;
}

.page-state p {
    margin-bottom: 24px;
    color: var(--tx-text-muted);
    line-height: 1.6;
}

.empty-icon {
    width: 80px;
    height: 80px;
    margin: auto;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    background: var(--tx-surface);
    color: var(--tx-accent);
}

.primary-button {
    display: inline-flex;
    justify-content: center;
    padding: 12px 22px;
    border: 0;
    border-radius: 9px;
    background: var(--tx-action);
    color: var(--tx-on-action);
    font-family: inherit;
    font-size: 14px;
    font-weight: 600;
    text-decoration: none;
    cursor: pointer;
}

.primary-button:disabled {
    opacity: 0.5;
    cursor: not-allowed;
}

.history-note {
    text-align: center;
    color: var(--tx-text-muted);
    font-size: 12px;
}

.spinning {
    animation: spin 1s linear infinite;
}

@keyframes spin {
    to {
        transform: rotate(360deg);
    }
}

@media (max-width: 1100px) {
    .trade-statistics {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
}

@media (max-width: 600px) {
    .trades-page {
        padding: 28px 16px 48px;
    }

    .trades-heading {
        align-items: flex-start;
        flex-direction: column;
    }

    .trade-statistics {
        gap: 10px;
    }

    .stat-card {
        padding: 14px;
        gap: 10px;
    }

    .stat-icon {
        width: 36px;
        height: 36px;
    }

    .stat-value {
        font-size: 22px;
    }

    .trade-tabs {
        gap: 4px;
    }

    .tab-button {
        padding: 10px;
        font-size: 12px;
    }

    .trade-filters,
    .search-field {
        width: 100%;
    }

    .search-field input {
        width: 100%;
    }
}
</style>