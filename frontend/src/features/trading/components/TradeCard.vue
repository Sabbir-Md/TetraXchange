<script setup>
import { computed } from 'vue'
import {
    ArrowLeftRight,
    ArrowUpRight,
    ArrowDownLeft,
    CheckCircle2,
    Clock,
    MessageSquare
} from 'lucide-vue-next'

import TradeStatusBadge from './TradeStatusBadge.vue'
import TradeProductCard from './TradeProductCard.vue'

const props = defineProps({
    trade: {
        type: Object,
        required: true
    },
    offeredProduct: {
        type: Object,
        default: null
    },
    requestedProduct: {
        type: Object,
        default: null
    },
    userId: {
        type: [Number, String],
        required: true
    },
    busy: {
        type: Boolean,
        default: false
    },
    updating: {
        type: Boolean,
        default: false
    }
})

const emit = defineEmits([
    'update-status',
    'confirm-receipt'
])

const isRequester = computed(() =>
    String(props.trade.requesterId) === String(props.userId)
)

const isRecipient = computed(() =>
    String(props.trade.recipientId) === String(props.userId)
)

const isParticipant = computed(() =>
    isRequester.value || isRecipient.value
)

const isPending = computed(() =>
    props.trade.status === 'PENDING'
)

const isAccepted = computed(() =>
    props.trade.status === 'ACCEPTED'
)

const isCompleted = computed(() =>
    props.trade.status === 'COMPLETED'
)

const alreadyConfirmed = computed(() => {
    if (isRequester.value) {
        return props.trade.requesterConfirmed
    }

    if (isRecipient.value) {
        return props.trade.recipientConfirmed
    }

    return false
})

const formattedDate = computed(() => {
    if (!props.trade.createdAt) return ''

    const date = new Date(props.trade.createdAt)

    if (Number.isNaN(date.getTime())) return ''

    return new Intl.DateTimeFormat('en', {
        dateStyle: 'medium',
        timeStyle: 'short'
    }).format(date)
})

function updateStatus(status) {
    if (!props.busy && isParticipant.value) {
        emit('update-status', {
            id: props.trade.id,
            status
        })
    }
}

function confirmReceipt() {
    if (
        !props.busy &&
        isParticipant.value &&
        isAccepted.value &&
        !alreadyConfirmed.value
    ) {
        emit('confirm-receipt', props.trade.id)
    }
}
</script>

<template>
    <article class="trade-card">

        <header class="trade-header">
            <div>
                <div class="trade-heading">
                    <h3>Trade #{{ trade.id }}</h3>

                    <span
                        v-if="isRequester"
                        class="trade-direction"
                    >
                        <ArrowUpRight :size="14" />
                        {{ $t('batchTrade.s13') }}
                    </span>

                    <span
                        v-else-if="isRecipient"
                        class="trade-direction"
                    >
                        <ArrowDownLeft :size="14" />
                        {{ $t('batchTrade.s14') }}
                    </span>
                </div>

                <span class="trade-date">
                    {{ formattedDate }}
                </span>
            </div>

            <TradeStatusBadge :status="trade.status" />
        </header>

        <div class="trade-products">
            <TradeProductCard
                :product="offeredProduct"
                :product-id="trade.offeredProductId"
                :label="isRequester
                    ? 'Your offered product'
                    : 'Their offered product'"
            />

            <div class="exchange-icon">
                <ArrowLeftRight :size="25" />
            </div>

            <TradeProductCard
                :product="requestedProduct"
                :product-id="trade.requestedProductId"
                :label="isRecipient
                    ? 'Your requested product'
                    : 'Requested product'"
            />
        </div>

        <div v-if="trade.message" class="trade-message">
            <MessageSquare :size="17" />

            <div>
                <strong>{{ $t('batchTrade.s15') }}</strong>
                <p>{{ trade.message }}</p>
            </div>
        </div>

        <div
            v-if="isAccepted || isCompleted"
            class="confirmation-panel"
        >
            <h4>{{ $t('batchTrade.s16') }}</h4>

            <div class="confirmation-grid">
                <div
                    class="confirmation-item"
                    :class="{
                        confirmed: trade.requesterConfirmed
                    }"
                >
                    <CheckCircle2
                        v-if="trade.requesterConfirmed"
                        :size="18"
                    />

                    <Clock v-else :size="18" />

                    <span>
                        Requester
                        {{
                            trade.requesterConfirmed
                                ? 'confirmed'
                                : 'awaiting confirmation'
                        }}
                    </span>
                </div>

                <div
                    class="confirmation-item"
                    :class="{
                        confirmed: trade.recipientConfirmed
                    }"
                >
                    <CheckCircle2
                        v-if="trade.recipientConfirmed"
                        :size="18"
                    />

                    <Clock v-else :size="18" />

                    <span>
                        Recipient
                        {{
                            trade.recipientConfirmed
                                ? 'confirmed'
                                : 'awaiting confirmation'
                        }}
                    </span>
                </div>
            </div>
        </div>

        <footer class="trade-footer">
            <span class="exchange-note">
                <ArrowLeftRight :size="15" />
                {{ $t('batchTrade.s17') }}
            </span>

            <div
                v-if="isParticipant"
                class="trade-actions"
            >
                <template v-if="isPending && isRecipient">
                    <button
                        class="trade-button danger-button"
                        :disabled="busy"
                        @click="updateStatus('REJECTED')"
                    >
                        {{ $t('batchTrade.s18') }}
                    </button>

                    <button
                        class="trade-button primary-button"
                        :disabled="busy"
                        @click="updateStatus('ACCEPTED')"
                    >
                        {{ $t('batchTrade.s19') }}
                    </button>
                </template>

                <button
                    v-if="isPending && isRequester"
                    class="trade-button danger-button"
                    :disabled="busy"
                    @click="updateStatus('CANCELLED')"
                >
                    {{ $t('batchTrade.s20') }}
                </button>

                <button
                    v-if="isAccepted && !alreadyConfirmed"
                    class="trade-button primary-button"
                    :disabled="busy"
                    @click="confirmReceipt"
                >
                    {{ $t('batchTrade.s21') }}
                </button>

                <span
                    v-if="isAccepted && alreadyConfirmed"
                    class="waiting-text"
                >
                    {{ $t('batchTrade.s22') }}
                </span>

                <span v-if="isCompleted" class="success-text">
                    <CheckCircle2 :size="17" />
                    {{ $t('batchTrade.s23') }}
                </span>

                <span
                    v-if="updating"
                    class="waiting-text"
                    role="status"
                >
                    {{ $t('batchTrade.s24') }}
                </span>
            </div>
        </footer>

    </article>
</template>

<style scoped>
.trade-card {
    padding: 24px;
    border: 1px solid var(--tx-border);
    border-radius: 16px;
    background: var(--tx-surface-white);
}

.trade-header,
.trade-heading,
.trade-footer,
.trade-actions {
    display: flex;
    align-items: center;
    gap: 12px;
}

.trade-header,
.trade-footer {
    justify-content: space-between;
}

.trade-heading h3 {
    margin: 0;
    color: var(--tx-text-primary);
    font-size: 18px;
}

.trade-direction {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    padding: 4px 8px;
    border-radius: 6px;
    background: var(--tx-surface);
    color: var(--tx-text-muted);
    font-size: 11px;
}

.trade-date {
    display: block;
    margin-top: 6px;
    color: var(--tx-text-muted);
    font-size: 12px;
}

.trade-products {
    display: grid;
    grid-template-columns: minmax(0, 1fr) 42px minmax(0, 1fr);
    align-items: center;
    gap: 12px;
    margin: 24px 0;
}

.exchange-icon {
    display: flex;
    justify-content: center;
    color: var(--tx-accent);
}

.trade-message {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 16px;
    margin-bottom: 20px;
    border-radius: 10px;
    background: var(--tx-background);
    color: var(--tx-text-muted);
}

.trade-message svg {
    flex-shrink: 0;
}

.trade-message strong {
    font-size: 12px;
}

.trade-message p {
    margin: 6px 0 0;
    font-size: 14px;
    line-height: 1.6;
    overflow-wrap: anywhere;
    white-space: pre-wrap;
}

.confirmation-panel {
    padding: 16px;
    margin-bottom: 20px;
    border: 1px solid var(--tx-border);
    border-radius: 10px;
}

.confirmation-panel h4 {
    margin: 0 0 12px;
    color: var(--tx-text-primary);
    font-size: 13px;
}

.confirmation-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 12px;
}

.confirmation-item {
    display: flex;
    align-items: center;
    gap: 8px;
    color: var(--tx-text-muted);
    font-size: 12px;
}

.confirmation-item.confirmed {
    color: var(--tx-success);
}

.trade-footer {
    padding-top: 18px;
    border-top: 1px solid var(--tx-border);
    flex-wrap: wrap;
}

.exchange-note,
.success-text {
    display: flex;
    align-items: center;
    gap: 7px;
    font-size: 12px;
}

.exchange-note,
.waiting-text {
    color: var(--tx-text-muted);
    font-size: 12px;
}

.success-text {
    color: var(--tx-success);
}

.trade-actions {
    flex-wrap: wrap;
}

.trade-button {
    padding: 10px 17px;
    border: 1px solid transparent;
    border-radius: 8px;
    font-family: inherit;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: background 0.2s;
}

.primary-button {
    background: var(--tx-action);
    color: var(--tx-on-action);
}

.primary-button:hover:not(:disabled) {
    background: var(--tx-action-hover);
}

.danger-button {
    border-color: var(--tx-border);
    background: transparent;
    color: var(--tx-danger);
}

.danger-button:hover:not(:disabled) {
    background: var(--tx-surface);
}

.trade-button:disabled {
    opacity: 0.5;
    cursor: not-allowed;
}

@media (max-width: 768px) {
    .trade-card {
        padding: 16px;
    }

    .trade-products {
        grid-template-columns: 1fr;
    }

    .exchange-icon {
        transform: rotate(90deg);
    }

    .confirmation-grid {
        grid-template-columns: 1fr;
    }
}
</style>