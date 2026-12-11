<template>
  <article class="product-card">

    <router-link
      :to="{
        name: 'product-details',
        params: { id: product.id }
      }"
      class="product-card__image"
    >

      <img
        v-if="imageUrl && !imageFailed"
        :src="imageUrl"
        :alt="product.name"
        loading="lazy"
        @error="imageFailed = true"
      />

      <div v-else class="product-card__placeholder">
        <ImageOff :size="40" :stroke-width="1.3" />
        <span>No image available</span>
      </div>

      <span
        class="product-card__stock"
        :class="{ unavailable: product.stock <= 0 }"
      >
        {{ product.stock > 0 ? 'In stock' : 'Out of stock' }}
      </span>

    </router-link>

    <div class="product-card__body">

      <span class="product-card__category">
        {{ product.category }}
      </span>

      <router-link
        :to="{
          name: 'product-details',
          params: { id: product.id }
        }"
        class="product-card__name"
      >
        {{ product.name }}
      </router-link>

      <p class="product-card__description">
        {{ product.description || 'No description provided.' }}
      </p>

      <div class="product-card__bottom">

        <span class="product-card__price">
          {{ formattedPrice }}
        </span>

        <span class="product-card__quantity">
          {{ product.stock }} available
        </span>

      </div>

      <router-link
        :to="{
          name: 'product-details',
          params: { id: product.id }
        }"
        class="product-card__button"
      >
        View Details
        <ArrowRight :size="16" />
      </router-link>

    </div>

  </article>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { ImageOff, ArrowRight } from 'lucide-vue-next'
import { mediaApi } from '@/features/media/api/mediaApi'

const props = defineProps({
  product: {
    type: Object,
    required: true
  }
})

const imageFailed = ref(false)

const imageUrl = computed(() =>
  mediaApi.getImageUrl(props.product.imageId)
)

watch(imageUrl, () => {
  imageFailed.value = false
})

const formattedPrice = computed(() =>
  new Intl.NumberFormat('en-CN', {
    style: 'currency',
    currency: 'CNY'
  }).format(Number(props.product.price))
)
</script>

<style scoped>
.product-card {
  display: flex;
  flex-direction: column;
  min-width: 0;
  height: 100%;
  overflow: hidden;
  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 28px rgba(89, 70, 56, 0.1);
}

.product-card__image {
  position: relative;
  display: block;
  aspect-ratio: 4 / 3;
  overflow: hidden;
  background: var(--tx-surface);
}

.product-card__image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.product-card:hover img {
  transform: scale(1.04);
}

.product-card__placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  height: 100%;
  color: var(--tx-text-muted);
  font-size: 12px;
}

.product-card__stock {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 6px 10px;
  border-radius: 999px;
  background: var(--tx-surface-white);
  color: var(--tx-success);
  font-size: 11px;
  font-weight: 600;
}

.product-card__stock.unavailable {
  color: var(--tx-danger);
}

.product-card__body {
  display: flex;
  flex-direction: column;
  flex: 1;
  gap: 12px;
  padding: 20px;
}

.product-card__category {
  color: var(--tx-accent);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 1px;
  text-transform: uppercase;
}

.product-card__name {
  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: 21px;
  font-weight: 600;
  line-height: 1.3;
  text-decoration: none;
  overflow-wrap: anywhere;
}

.product-card__name:hover {
  color: var(--tx-action);
}

.product-card__description {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  overflow-wrap: anywhere;
  min-height: 42px;
  margin: 0;
  color: var(--tx-text-muted);
  font-size: 13px;
  line-height: 1.6;
}

.product-card__bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: auto;
}

.product-card__price {
  color: var(--tx-action);
  font-size: 23px;
  font-weight: 700;
}

.product-card__quantity {
  color: var(--tx-text-muted);
  font-size: 12px;
}

.product-card__button {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 12px;
  border-radius: var(--tx-radius-md);
  background: var(--tx-action);
  color: var(--tx-on-action);
  font-size: 13px;
  font-weight: 600;
  text-decoration: none;
  transition: background 0.2s ease;
}

.product-card__button:hover {
  background: var(--tx-action-hover);
}
</style>