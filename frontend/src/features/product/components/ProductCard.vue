
<template>
  <article class="product-card">

    <!-- Product image -->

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
        <span>{{ $t('batchAuthMarket.s56') }}</span>
      </div>

      <span
        class="product-card__stock"
        :class="{ unavailable: product.stock <= 0 }"
      >
        {{ product.stock > 0 ? $t('batchAuthMarket.s57') : $t('batchAuthMarket.s58') }}
      </span>
    </router-link>

    <!-- Product information -->

    <div class="product-card__body">

      <span class="product-card__category">
        {{ $te('categoryLabels.' + product.category) ? $t('categoryLabels.' + product.category) : product.category }}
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
        {{ product.description || $t('batchAuthMarket.s59') }}
      </p>

      <!-- Price and availability -->

      <div class="product-card__bottom">

        <span class="product-card__price">
          {{ formattedPrice }}
        </span>

        <span class="product-card__quantity">
          {{ $t('batchAuthMarket.s61', { count: product.stock }) }}
        </span>

      </div>

      <!-- View details button -->

      <router-link
        :to="{
          name: 'product-details',
          params: { id: product.id }
        }"
        class="product-card__button"
      >
        <span>{{ $t('batchAuthMarket.s60') }}</span>
        <ArrowRight :size="16" :stroke-width="1.8" />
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
/* ==========================================
   PRODUCT CARD
========================================== */

.product-card {
  display: flex;
  flex-direction: column;
  min-width: 0;
  height: 100%;
  overflow: hidden;

  background: var(--tx-surface-white, #fffef8);
  border: 1px solid var(--tx-border, #d5ddd0);
  border-radius: var(--tx-radius-lg, 16px);

  transition:
    transform 0.25s ease,
    box-shadow 0.25s ease,
    border-color 0.25s ease;
}

.product-card:hover {
  transform: translateY(-3px);
  border-color: #b8c7b3;
  box-shadow: 0 10px 26px rgba(23, 56, 46, 0.09);
}

/* ==========================================
   PRODUCT IMAGE
========================================== */

.product-card__image {
  position: relative;
  display: block;
  aspect-ratio: 4 / 3;
  overflow: hidden;
  background: var(--tx-surface, #edf0e7);
}

.product-card__image img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.product-card:hover img {
  transform: scale(1.04);
}

/* ==========================================
   IMAGE PLACEHOLDER
========================================== */

.product-card__placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  height: 100%;

  background: var(--tx-surface-raised, #edf0e7);
  color: var(--tx-text-muted, #637363);

  font-size: 12px;
}

/* ==========================================
   STOCK BADGE
========================================== */

.product-card__stock {
  position: absolute;
  top: 12px;
  right: 12px;

  padding: 6px 11px;
  border-radius: 999px;

  background: var(--tx-surface-white, #fffef8);
  color: var(--tx-market-primary, #38634f);

  font-size: 11px;
  font-weight: 600;

  box-shadow: 0 2px 8px rgba(23, 56, 46, 0.08);
}

.product-card__stock.unavailable {
  background: #f7e5df;
  color: var(--tx-danger, #b44f35);
}

/* ==========================================
   PRODUCT INFORMATION
========================================== */

.product-card__body {
  display: flex;
  flex-direction: column;
  flex: 1;
  gap: 12px;
  padding: 20px;
}

.product-card__category {
  color: var(--tx-accent, #38634f);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 1px;
  text-transform: uppercase;
}

.product-card__name {
  color: var(--tx-text-primary, #17382e);

  font-family: var(--tx-font-heading, Georgia, serif);
  font-size: 21px;
  font-weight: 600;
  line-height: 1.3;

  text-decoration: none;
  overflow-wrap: anywhere;

  transition: color 0.2s ease;
}

.product-card__name:hover {
  color: var(--tx-market-primary, #38634f);
}

.product-card__description {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;

  overflow: hidden;
  overflow-wrap: anywhere;

  min-height: 42px;
  margin: 0;

  color: var(--tx-text-muted, #637363);

  font-size: 13px;
  line-height: 1.6;
}

/* ==========================================
   PRICE AND QUANTITY
========================================== */

.product-card__bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: auto;
}

.product-card__price {
  color: var(--tx-market-price, #b44f35);
  font-size: 23px;
  font-weight: 700;
}

.product-card__quantity {
  color: var(--tx-text-muted, #637363);
  font-size: 12px;
}

/* ==========================================
   VIEW DETAILS BUTTON
========================================== */

.product-card__button {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;

  width: 100%;
  min-height: 42px;
  padding: 11px 16px;

  box-sizing: border-box;

  background: var(--tx-market-primary, #38634f);
  color: var(--tx-market-on-primary, #ffffff);

  border: 1px solid transparent;
  border-radius: 10px;

  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.1px;

  text-decoration: none;
  cursor: pointer;

  transition:
    background 0.22s ease,
    color 0.22s ease,
    box-shadow 0.22s ease;
}

.product-card__button svg {
  flex-shrink: 0;
  transition: transform 0.22s ease;
}

.product-card__button:hover {
  background: var(--tx-market-hover, #284b3c);
  color: #ffffff;

  box-shadow: 0 4px 12px rgba(23, 56, 46, 0.12);
}

.product-card__button:hover svg {
  transform: translateX(3px);
}

.product-card__button:active {
  background: var(--tx-market-active, #17382e);
  box-shadow: none;
}

/* ==========================================
   KEYBOARD ACCESSIBILITY
========================================== */

.product-card__name:focus-visible,
.product-card__button:focus-visible {
  outline: 2px solid #38634f;
  outline-offset: 3px;
}

.product-card__image:focus-visible {
  outline: 2px solid #38634f;
  outline-offset: -3px;
}

/* ==========================================
   RESPONSIVE DESIGN
========================================== */

@media (max-width: 768px) {
  .product-card__body {
    padding: 16px;
    gap: 10px;
  }

  .product-card__name {
    font-size: 19px;
  }

  .product-card__price {
    font-size: 21px;
  }

  .product-card__button {
    min-height: 40px;
    padding: 10px 12px;
    font-size: 12px;
  }
}

@media (max-width: 480px) {
  .product-card__body {
    padding: 12px;
  }

  .product-card__name {
    font-size: 17px;
  }

  .product-card__description {
    font-size: 12px;
  }

  .product-card__price {
    font-size: 19px;
  }

  .product-card__quantity {
    font-size: 11px;
  }

  .product-card__stock {
    top: 8px;
    right: 8px;
    padding: 5px 8px;
    font-size: 10px;
  }

  .product-card__button {
    gap: 7px;
  }
}

/* ==========================================
   REDUCED MOTION
========================================== */

@media (prefers-reduced-motion: reduce) {
  .product-card,
  .product-card__image img,
  .product-card__name,
  .product-card__button,
  .product-card__button svg {
    transition: none;
  }

  .product-card:hover,
  .product-card:hover img,
  .product-card__button:hover svg {
    transform: none;
  }
}
</style>
