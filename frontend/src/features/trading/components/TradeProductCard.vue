<script setup>
import { computed, ref, watch } from 'vue'
import { Package } from 'lucide-vue-next'
import { mediaApi } from '@/features/media/api/mediaApi'

const props = defineProps({
    product: {
        type: Object,
        default: null
    },
    productId: {
        type: [Number, String],
        default: null
    },
    label: {
        type: String,
        required: true
    }
})

const imageFailed = ref(false)

const imageUrl = computed(() => {
    if (!props.product?.imageId || imageFailed.value) {
        return ''
    }

    return mediaApi.getImageUrl(props.product.imageId)
})

watch(
    () => props.product?.imageId,
    () => {
        imageFailed.value = false
    }
)

const formattedPrice = computed(() => {
    if (props.product?.price == null) {
        return ''
    }

    return new Intl.NumberFormat('zh-CN', {
        style: 'currency',
        currency: 'CNY'
    }).format(props.product.price)
})
</script>

<template>
    <div class="trade-product">
        <span class="product-label">{{ label }}</span>

        <div class="product-content">
            <div class="product-image">
                <img
                    v-if="imageUrl"
                    :src="imageUrl"
                    :alt="product?.name || 'Product'"
                    @error="imageFailed = true"
                />

                <Package
                    v-else
                    :size="32"
                    :stroke-width="1.5"
                />
            </div>

            <div class="product-info">
                <RouterLink
                    v-if="product?.id"
                    :to="{
                        name: 'product-details',
                        params: { id: product.id }
                    }"
                    class="product-name"
                >
                    {{ product.name }}
                </RouterLink>

                <span v-else class="product-name">
                    Product #{{ productId }}
                </span>

                <span
                    v-if="product?.category"
                    class="product-category"
                >
                    {{ product.category }}
                </span>

                <span
                    v-if="formattedPrice"
                    class="product-price"
                >
                    {{ formattedPrice }}
                </span>

                <span
                    v-if="!product"
                    class="product-category"
                >
                    {{ $t('batchAiAdmin.s99') }}
                </span>
            </div>
        </div>
    </div>
</template>

<style scoped>
.trade-product {
    min-width: 0;
    padding: 16px;
    border: 1px solid var(--tx-border);
    border-radius: 12px;
    background: var(--tx-background);
}

.product-label {
    display: block;
    margin-bottom: 12px;
    color: var(--tx-text-muted);
    font-size: 11px;
    font-weight: 600;
    text-transform: uppercase;
    letter-spacing: 0.7px;
}

.product-content {
    display: flex;
    align-items: center;
    gap: 14px;
}

.product-image {
    width: 86px;
    height: 86px;
    flex-shrink: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    overflow: hidden;
    border-radius: 9px;
    background: var(--tx-surface);
    color: var(--tx-text-muted);
}

.product-image img {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.product-info {
    display: flex;
    flex-direction: column;
    gap: 6px;
    min-width: 0;
}

.product-name {
    color: var(--tx-text-primary);
    font-size: 14px;
    font-weight: 600;
    text-decoration: none;
    overflow-wrap: anywhere;
}

a.product-name:hover {
    color: var(--tx-action);
}

.product-category {
    color: var(--tx-text-muted);
    font-size: 12px;
}

.product-price {
    color: var(--tx-action);
    font-size: 16px;
    font-weight: 700;
}

@media (max-width: 480px) {
    .product-image {
        width: 64px;
        height: 64px;
    }

    .trade-product {
        padding: 12px;
    }
}
</style>