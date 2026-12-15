<script setup>
import { computed, ref, watch } from 'vue'
import { ArrowLeftRight, Package, Info } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'

import { productApi } from '@/features/product/api/productApi'
import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'
import { useTradeStore } from '../stores/tradeStore'

import TradeProductCard from './TradeProductCard.vue'

const props = defineProps({
    modelValue: {
        type: Boolean,
        default: false
    },
    product: {
        type: Object,
        default: null
    }
})

const emit = defineEmits([
    'update:modelValue',
    'created'
])

const authStore = useAuthStore()
const accountStore = useAccountStore()
const tradeStore = useTradeStore()

const listings = ref([])
const selectedProductId = ref(null)
const message = ref('')
const loading = ref(false)
const error = ref('')
const submitting = ref(false)

let requestVersion = 0

const visible = computed({
    get: () => props.modelValue,
    set: value => {
        if (!submitting.value) {
            emit('update:modelValue', value)
        }
    }
})

const selectedProduct = computed(() =>
    listings.value.find(
        item => item.id === selectedProductId.value
    ) || null
)

const eligible = computed(() =>
    authStore.isAuthenticated &&
    authStore.role === 'SELLER' &&
    accountStore.userId != null &&
    props.product?.id != null &&
    props.product?.stock > 0 &&
    String(props.product.sellerId) !==
        String(accountStore.userId)
)

const canSubmit = computed(() =>
    eligible.value &&
    selectedProduct.value !== null &&
    message.value.length <= 500 &&
    !loading.value &&
    !submitting.value &&
    !tradeStore.busy
)

async function loadListings() {
    const version = ++requestVersion
    const session = authStore.sessionVersion
    const targetId = props.product?.id

    loading.value = true
    error.value = ''
    listings.value = []

    try {
        const result = await productApi.getMyListings({
            page: 1,
            size: 100
        })

        if (
            version !== requestVersion ||
            session !== authStore.sessionVersion ||
            targetId !== props.product?.id ||
            !props.modelValue
        ) {
            return
        }

        if (!Array.isArray(result?.items)) {
            throw new Error('Invalid product list response.')
        }

        listings.value = result.items.filter(item =>
            item.stock > 0 &&
            String(item.sellerId) ===
                String(accountStore.userId) &&
            String(item.id) !== String(targetId)
        )

    } catch (err) {
        if (
            version === requestVersion &&
            session === authStore.sessionVersion
        ) {
            error.value =
                err.message || 'Unable to load your products.'
        }
    } finally {
        if (version === requestVersion) {
            loading.value = false
        }
    }
}

function resetDialog() {
    requestVersion++

    listings.value = []
    selectedProductId.value = null
    message.value = ''
    error.value = ''
    loading.value = false
    submitting.value = false
}

watch(
    [
        () => props.modelValue,
        () => props.product?.id
    ],
    ([open]) => {
        resetDialog()

        if (open && eligible.value) {
            loadListings()
        }
    },
    { immediate: true }
)

watch(
    () => authStore.sessionVersion,
    () => {
        resetDialog()
        emit('update:modelValue', false)
    }
)

async function submitTrade() {
    if (!canSubmit.value) return

    const session = authStore.sessionVersion
    const version = requestVersion

    submitting.value = true
    error.value = ''

    try {
        const result = await tradeStore.createTrade({
            offeredProductId: selectedProductId.value,
            requestedProductId: props.product.id,
            message: message.value
        })

        if (
            session !== authStore.sessionVersion ||
            version !== requestVersion ||
            !result
        ) {
            return
        }

        ElMessage.success('Trade proposal sent successfully.')

        submitting.value = false

        emit('update:modelValue', false)
        emit('created', result)

    } catch (err) {
        if (
            session === authStore.sessionVersion &&
            version === requestVersion
        ) {
            error.value =
                err.message || 'Unable to submit trade proposal.'
        }
    } finally {
        if (
            session === authStore.sessionVersion &&
            version === requestVersion
        ) {
            submitting.value = false
        }
    }
}
</script>

<template>
    <el-dialog
    v-model="visible"
    :title="$t('batchTrade.s35')"
    width="680px"
    class="trade-proposal-dialog"
    append-to-body
    align-center
    :close-on-click-modal="false"
    :close-on-press-escape="!submitting"
    :show-close="!submitting"
    destroy-on-close
>
        <div class="proposal-content">

            <div class="proposal-intro">
                <div class="proposal-icon">
                    <ArrowLeftRight :size="25" />
                </div>

                <div>
                    <h3>{{ $t('batchTrade.s25') }}</h3>
                    <p>
                        {{ $t('batchTrade.s26') }}
                    </p>
                </div>
            </div>

            <el-alert
                v-if="!eligible"
                :title="$t('batchTrade.s36')"
                type="warning"
                :closable="false"
                show-icon
            />

            <template v-else>
                <TradeProductCard
                    :product="product"
                    :product-id="product?.id"
                    :label="$t('batchTrade.s37')"
                />

                <div class="form-group">
                    <label for="offered-product">
                        {{ $t('batchTrade.s27') }}
                    </label>

                    <el-select
                        id="offered-product"
                        v-model="selectedProductId"
                        :placeholder="$t('batchTrade.s38')"
                        :loading="loading"
                        :disabled="submitting || loading"
                        filterable
                        clearable
                        size="large"
                        style="width: 100%"
                    >
                        <el-option
                            v-for="item in listings"
                            :key="item.id"
                            :label="item.name"
                            :value="item.id"
                        >
                            <div class="listing-option">
                                <span>{{ item.name }}</span>
                                <small>
                                    Stock: {{ item.stock }}
                                </small>
                            </div>
                        </el-option>
                    </el-select>
                </div>

                <TradeProductCard
                    v-if="selectedProduct"
                    :product="selectedProduct"
                    :label="$t('batchTrade.s39')"
                />

                <div
                    v-if="!loading && !listings.length && !error"
                    class="empty-listings"
                >
                    <Package :size="28" />

                    <p>
                        {{ $t('batchTrade.s28') }}
                    </p>

                    <RouterLink
                        :to="{ name: 'create-product' }"
                        class="listing-link"
                    >
                        {{ $t('batchTrade.s29') }}
                    </RouterLink>
                </div>

                <div class="form-group">
                    <label for="trade-message">
                        {{ $t('batchTrade.s30') }}
                    </label>

                    <el-input
                        id="trade-message"
                        v-model="message"
                        type="textarea"
                        :rows="4"
                        maxlength="500"
                        show-word-limit
                        :disabled="submitting"
                        :placeholder="$t('batchTrade.s40')"
                    />
                </div>

                <div class="proposal-notice">
                    <Info :size="18" />

                    <p>
                        {{ $t('batchTrade.s31') }}
                    </p>
                </div>
            </template>

            <el-alert
                v-if="error"
                :title="error"
                type="error"
                :closable="false"
                show-icon
            />

            <el-button
                v-if="error && !listings.length && eligible"
                :disabled="loading || submitting"
                @click="loadListings"
            >
                {{ $t('batchTrade.s32') }}
            </el-button>

        </div>

        <template #footer>
            <div class="dialog-actions">
                <el-button
                    :disabled="submitting"
                    @click="visible = false"
                >
                    {{ $t('batchTrade.s33') }}
                </el-button>

                <el-button
                    class="submit-proposal"
                    :loading="submitting"
                    :disabled="!canSubmit"
                    @click="submitTrade"
                >
                    {{ $t('batchTrade.s34') }}
                </el-button>
            </div>
        </template>
    </el-dialog>
</template>

<style scoped>
.proposal-content {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.proposal-intro {
    display: flex;
    align-items: center;
    gap: 14px;
}

.proposal-icon {
    width: 50px;
    height: 50px;
    flex-shrink: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 12px;
    background: var(--tx-surface);
    color: var(--tx-accent);
}

.proposal-intro h3 {
    margin: 0 0 6px;
    color: var(--tx-text-primary);
    font-size: 18px;
}

.proposal-intro p {
    margin: 0;
    color: var(--tx-text-muted);
    font-size: 13px;
    line-height: 1.6;
}

.form-group {
    display: flex;
    flex-direction: column;
    gap: 9px;
}

.form-group label {
    color: var(--tx-text-primary);
    font-size: 13px;
    font-weight: 600;
}

.listing-option {
    display: flex;
    justify-content: space-between;
    gap: 15px;
}

.listing-option small {
    color: var(--tx-text-muted);
}

.empty-listings {
    padding: 24px;
    text-align: center;
    background: var(--tx-background);
    border-radius: 10px;
    color: var(--tx-text-muted);
}

.listing-link {
    color: var(--tx-action);
    font-weight: 600;
}

.proposal-notice {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 14px;
    border-radius: 9px;
    background: var(--tx-surface);
    color: var(--tx-text-muted);
}

.proposal-notice svg {
    flex-shrink: 0;
}

.proposal-notice p {
    margin: 0;
    font-size: 12px;
    line-height: 1.7;
}

.dialog-actions {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
}

.submit-proposal {
    --el-button-bg-color: var(--tx-action);
    --el-button-text-color: var(--tx-on-action);
    --el-button-border-color: var(--tx-action);
    --el-button-hover-bg-color: var(--tx-action-hover);
    --el-button-hover-text-color: var(--tx-on-action);
    --el-button-hover-border-color: var(--tx-action-hover);
}
</style>

<style>
.trade-proposal-dialog {
    width: 680px;
    max-width: calc(100vw - 32px);

    max-height: calc(100vh - 48px);
    max-height: calc(100dvh - 48px);

    display: flex;
    flex-direction: column;
    overflow: hidden;
    box-sizing: border-box;

    --el-dialog-bg-color: var(--tx-surface-white);
    --el-dialog-border-radius: 16px;
}

/* Keep the dialog header visible */
.trade-proposal-dialog .el-dialog__header {
    flex-shrink: 0;
}

/* Allow the dialog content to scroll */
.trade-proposal-dialog .el-dialog__body {
    flex: 1 1 auto;
    min-height: 0;
    overflow-y: auto;
    overflow-x: hidden;
    overscroll-behavior: contain;
    scrollbar-width: thin;
    scrollbar-color: var(--tx-border) transparent;
}

/* Keep the action buttons visible */
.trade-proposal-dialog .el-dialog__footer {
    flex-shrink: 0;
}

/* Responsive layout for mobile devices */
@media (max-width: 600px) {
    .trade-proposal-dialog {
        width: calc(100vw - 24px);
        max-width: calc(100vw - 24px);

        max-height: calc(100vh - 24px);
        max-height: calc(100dvh - 24px);

        --el-dialog-border-radius: 12px;
        --el-dialog-padding-primary: 16px;
    }

    .trade-proposal-dialog .dialog-actions {
        flex-wrap: wrap;
    }

    .trade-proposal-dialog .dialog-actions .el-button {
        flex: 1;
        margin-left: 0;
    }
}
</style>