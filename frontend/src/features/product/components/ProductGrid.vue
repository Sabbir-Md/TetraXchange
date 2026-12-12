<template>
  <section class="product-grid-section">

    <!-- Loading -->
    <div v-if="loading" class="product-grid">

      <div
        v-for="index in skeletonCount"
        :key="index"
        class="product-skeleton"
      >
        <el-skeleton animated>

          <template #template>
            <el-skeleton-item
              variant="image"
              class="skeleton-image"
            />

            <div class="skeleton-body">
              <el-skeleton-item
                variant="text"
                style="width: 40%"
              />

              <el-skeleton-item
                variant="h3"
                style="width: 85%"
              />

              <el-skeleton-item variant="text" />
              <el-skeleton-item variant="text" />

              <el-skeleton-item
                variant="h3"
                style="width: 50%"
              />

              <el-skeleton-item
                variant="button"
                style="width: 100%; height: 40px"
              />
            </div>
          </template>

        </el-skeleton>
      </div>

    </div>

    <!-- Error -->
    <div v-else-if="error" class="grid-state">

      <AlertCircle :size="44" :stroke-width="1.4" />

      <h3>{{ $t('batchProduct.s21') }}</h3>

      <p>{{ error }}</p>

      <el-button type="primary" @click="$emit('retry')">
        {{ $t('batchProduct.s4') }}
      </el-button>

    </div>

    <!-- Empty catalog -->
    <div v-else-if="products.length === 0" class="grid-state">

      <PackageOpen :size="52" :stroke-width="1.3" />

      <h3>{{ emptyTitle }}</h3>

      <p>{{ emptyDescription }}</p>

      <slot name="empty-action" />

    </div>

    <!-- Product cards -->
    <div v-else class="product-grid">

      <ProductCard
        v-for="product in products"
        :key="product.id"
        :product="product"
      />

    </div>

  </section>
</template>

<script setup>
import { AlertCircle, PackageOpen } from 'lucide-vue-next'
import ProductCard from './ProductCard.vue'

defineProps({

  products: {
    type: Array,
    default: () => []
  },

  loading: {
    type: Boolean,
    default: false
  },

  error: {
    type: String,
    default: null
  },

  skeletonCount: {
    type: Number,
    default: 8
  },

  emptyTitle: {
    type: String,
    default: 'No products found'
  },

  emptyDescription: {
    type: String,
    default: 'New listings will appear here when available.'
  }

})

defineEmits(['retry'])
</script>

<style scoped>
.product-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 24px;
}

.product-skeleton {
  overflow: hidden;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  background: var(--tx-surface-white);
}

.skeleton-image {
  width: 100%;
  height: auto;
  aspect-ratio: 4 / 3;
}

.skeleton-body {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 20px;
}

.grid-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 300px;
  padding: 48px 24px;
  gap: 16px;
  border: 1px dashed var(--tx-border);
  border-radius: var(--tx-radius-lg);
  background: var(--tx-surface-white);
  color: var(--tx-accent);
  text-align: center;
}

.grid-state h3 {
  margin: 0;
  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: 24px;
}

.grid-state p {
  max-width: 420px;
  margin: 0;
  color: var(--tx-text-muted);
  font-size: 14px;
  line-height: 1.6;
}

@media (max-width: 1100px) {
  .product-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 800px) {
  .product-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 16px;
  }
}

@media (max-width: 480px) {
  .product-grid {
    grid-template-columns: 1fr;
  }
}
</style>