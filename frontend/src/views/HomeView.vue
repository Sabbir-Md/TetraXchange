<template>
  <div class="marketplace-home">

    <!-- Hero section -->
    <section class="marketplace-hero">

      <div class="hero-content">

        <span class="hero-eyebrow">
          <Leaf :size="16" />
          A smarter way to shop
        </span>

        <h1>
          Better finds.
          <br />
          <span>New possibilities.</span>
        </h1>

        <p>
          Discover products worth keeping, give unused items
          a second life, and connect with a community that
          believes in smarter shopping.
        </p>

        <div class="hero-actions">

          <router-link
            :to="{ name: 'product-catalog' }"
            class="primary-link"
          >
            Explore Marketplace
            <ArrowRight :size="18" />
          </router-link>

          <router-link
            v-if="!authStore.isAuthenticated"
            :to="{ name: 'register' }"
            class="secondary-link"
          >
            Join TetraXchange
          </router-link>

          <router-link
            v-else
            :to="{ name: 'my-profile' }"
            class="secondary-link"
          >
            My Account
          </router-link>

        </div>

      </div>

      <div class="hero-visual" aria-hidden="true">

        <div class="visual-orbit orbit-one"></div>
        <div class="visual-orbit orbit-two"></div>

        <div class="visual-card main-visual-card">
          <ShoppingBag :size="90" :stroke-width="1.2" />
          <span>TetraXchange</span>
          <small>Find. Exchange. Rediscover.</small>
        </div>

        <div class="floating-card floating-top">
          <Repeat :size="25" />
          <span>Exchange</span>
        </div>

        <div class="floating-card floating-bottom">
          <Leaf :size="25" />
          <span>Shop smarter</span>
        </div>

      </div>

    </section>

    <!-- Marketplace search -->
    <section class="home-search">

      <form @submit.prevent="searchMarketplace">

        <el-input
          v-model="searchKeyword"
          placeholder="Find your next great discovery..."
          size="large"
          clearable
          maxlength="150"
        >
          <template #prefix>
            <Search :size="21" />
          </template>
        </el-input>

        <el-button
          type="primary"
          size="large"
          native-type="submit"
        >
          Search Marketplace
        </el-button>

      </form>

    </section>

    <!-- Categories -->
    <section class="home-section">

      <div class="section-heading">

        <div>
          <span class="section-eyebrow">Find what you need</span>
          <h2>Explore by category</h2>
          <p>Discover something for every part of your life.</p>
        </div>

      </div>

      <div class="category-grid">

        <router-link
          v-for="category in categories"
          :key="category.name"
          :to="{
            name: 'product-catalog',
            query: { category: category.name }
          }"
          class="category-card"
        >

          <div class="category-icon">
            <component
              :is="category.icon"
              :size="30"
              :stroke-width="1.5"
            />
          </div>

          <span>{{ category.name }}</span>

        </router-link>

      </div>

    </section>

    <!-- Product listings -->
    <section class="home-section">

      <div class="section-heading">

        <div>
          <span class="section-eyebrow">Find your next favorite</span>
          <h2>Discover our marketplace</h2>
          <p>Explore products from the TetraXchange community.</p>
        </div>

        <router-link
          :to="{ name: 'product-catalog' }"
          class="section-link"
        >
          View all products
          <ArrowRight :size="17" />
        </router-link>

      </div>

      <ProductGrid
        :products="products"
        :loading="loading"
        :error="error"
        :skeleton-count="4"
        empty-title="Great finds are on their way"
        empty-description="New product listings will appear here when sellers publish them."
        @retry="loadProducts"
      >
        <template #empty-action>
          <router-link
            :to="{ name: 'product-catalog' }"
            class="secondary-link"
          >
            Browse Marketplace
          </router-link>
        </template>
      </ProductGrid>

    </section>

    <!-- Marketplace benefits -->
    <section class="benefits-section">

      <div
        v-for="benefit in benefits"
        :key="benefit.title"
        class="benefit-card"
      >

        <div class="benefit-icon">
          <component
            :is="benefit.icon"
            :size="28"
            :stroke-width="1.5"
          />
        </div>

        <div>
          <h3>{{ benefit.title }}</h3>
          <p>{{ benefit.description }}</p>
        </div>

      </div>

    </section>

    <!-- Community banner -->
    <section class="community-banner">

      <div>
        <span class="section-eyebrow">Make more possible</span>
        <h2>Good products deserve a second life.</h2>

        <p>
          Turn unused items into new opportunities
          with TetraXchange.
        </p>
      </div>

      <router-link
        :to="{
          name: authStore.isAuthenticated
            ? 'my-profile'
            : 'register'
        }"
        class="primary-link"
      >
        {{ authStore.isAuthenticated ? 'My Account' : 'Get Started' }}
        <ArrowRight :size="18" />
      </router-link>

    </section>

  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'

import {
  ArrowRight,
  Search,
  ShoppingBag,
  Laptop,
  Shirt,
  Armchair,
  BookOpen,
  Dumbbell,
  Watch,
  Package,
  Leaf,
  Truck,
  Repeat
} from 'lucide-vue-next'

import { useAuthStore } from '@/features/auth/stores/authStore'
import { productApi } from '@/features/product/api/productApi'
import ProductGrid from '@/features/product/components/ProductGrid.vue'

const router = useRouter()
const authStore = useAuthStore()

const searchKeyword = ref('')
const products = ref([])
const loading = ref(true)
const error = ref(null)

let requestVersion = 0

const categories = [
  { name: 'Electronics', icon: Laptop },
  { name: 'Fashion', icon: Shirt },
  { name: 'Home & Living', icon: Armchair },
  { name: 'Books & Education', icon: BookOpen },
  { name: 'Sports & Outdoors', icon: Dumbbell },
  { name: 'Accessories', icon: Watch },
  { name: 'Other', icon: Package }
]

const benefits = [
  {
    title: 'Cash on Delivery',
    description: 'Pay when your order arrives.',
    icon: Truck
  },
  {
    title: 'Shop Sustainably',
    description: 'Give useful products a second life.',
    icon: Leaf
  },
  {
    title: 'Buy, Sell & Exchange',
    description: 'More possibilities in one marketplace.',
    icon: Repeat
  }
]

async function loadProducts() {

  const version = ++requestVersion

  loading.value = true
  error.value = null

  try {

    const result = await productApi.getProducts({
      page: 1,
      size: 8
    })

    if (version !== requestVersion) return

    if (!Array.isArray(result?.items)) {
      throw new Error('Invalid product response')
    }

    products.value = result.items

  } catch (err) {

    if (version !== requestVersion) return

    products.value = []
    error.value = err.message || 'Unable to load products'

  } finally {

    if (version === requestVersion) {
      loading.value = false
    }

  }
}

function searchMarketplace() {

  const keyword = searchKeyword.value.trim()

  router.push({
    name: 'product-catalog',
    query: keyword ? { q: keyword } : {}
  })

}

onMounted(loadProducts)

onBeforeUnmount(() => {
  requestVersion++
})
</script>

<style scoped>
.marketplace-home {
  max-width: var(--tx-container-width, 1440px);
  margin: 0 auto;
  padding: 32px 32px 64px;
}

.marketplace-hero {
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  align-items: center;
  min-height: 450px;
  padding: 60px;
  overflow: hidden;
  border-radius: var(--tx-radius-xl);
  background: var(--tx-surface);
}

.hero-content {
  position: relative;
  z-index: 2;
}

.hero-eyebrow,
.section-eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: var(--tx-accent);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 1.5px;
  text-transform: uppercase;
}

.hero-content h1 {
  margin: 24px 0;
  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: clamp(38px, 4.5vw, 68px);
  font-weight: 600;
  line-height: 1.1;
  letter-spacing: -1.5px;
}

.hero-content h1 span {
  color: var(--tx-action);
}

.hero-content p {
  max-width: 530px;
  color: var(--tx-text-muted);
  font-size: 16px;
  line-height: 1.8;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 32px;
}

.primary-link,
.secondary-link {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 14px 22px;
  border-radius: var(--tx-radius-md);
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
  transition: background 0.2s ease;
}

.primary-link {
  background: var(--tx-action);
  color: var(--tx-on-action);
}

.primary-link:hover {
  background: var(--tx-action-hover);
}

.secondary-link {
  border: 1px solid var(--tx-border);
  background: var(--tx-surface-white);
  color: var(--tx-text-primary);
}

.secondary-link:hover {
  background: var(--tx-surface-hover);
}

.hero-visual {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 340px;
}

.visual-orbit {
  position: absolute;
  border: 1px solid var(--tx-border);
  border-radius: 50%;
}

.orbit-one {
  width: 340px;
  height: 340px;
}

.orbit-two {
  width: 280px;
  height: 280px;
}

.main-visual-card {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 18px;
  width: 230px;
  height: 270px;
  padding: 20px;
  border-radius: 28px;
  background: var(--tx-accent);
  color: #fff;
  transform: rotate(-8deg);
  box-shadow: 0 24px 45px rgba(89, 70, 56, 0.18);
}

.main-visual-card span {
  font-family: var(--tx-font-heading);
  font-size: 25px;
  font-weight: 600;
}

.main-visual-card small {
  font-size: 11px;
  text-align: center;
}

.floating-card {
  position: absolute;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 16px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  background: var(--tx-surface-white);
  color: var(--tx-action);
  font-size: 12px;
  font-weight: 600;
  box-shadow: 0 10px 25px rgba(89, 70, 56, 0.1);
}

.floating-top {
  top: 30px;
  right: 0;
}

.floating-bottom {
  bottom: 20px;
  left: 0;
  color: var(--tx-accent);
}

.home-search {
  position: relative;
  z-index: 3;
  max-width: 900px;
  margin: -28px auto 0;
  padding: 18px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  background: var(--tx-surface-white);
  box-shadow: 0 10px 30px rgba(89, 70, 56, 0.08);
}

.home-search form {
  display: flex;
  gap: 14px;
}

.home-search :deep(.el-input__wrapper) {
  min-height: 48px;
}

.home-search :deep(.el-button) {
  height: 48px;
}

.home-section {
  margin-top: 64px;
}

.section-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 18px;
  margin-bottom: 28px;
}

.section-heading h2,
.community-banner h2 {
  margin: 10px 0;
  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: clamp(26px, 3vw, 36px);
  font-weight: 600;
}

.section-heading p,
.community-banner p {
  margin: 0;
  color: var(--tx-text-muted);
  font-size: 14px;
  line-height: 1.7;
}

.section-link {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: var(--tx-action);
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
  gap: 16px;
}

.category-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 15px;
  min-height: 150px;
  padding: 20px 12px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  background: var(--tx-surface-white);
  color: var(--tx-text-primary);
  font-size: 13px;
  font-weight: 600;
  text-align: center;
  text-decoration: none;
  transition: transform 0.2s ease, border-color 0.2s ease;
}

.category-card:hover {
  transform: translateY(-4px);
  border-color: var(--tx-accent);
}

.category-icon {
  display: grid;
  place-items: center;
  width: 62px;
  height: 62px;
  border-radius: 50%;
  background: var(--tx-surface);
  color: var(--tx-accent);
}

.benefits-section {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  margin-top: 64px;
  padding: 32px;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  background: var(--tx-surface-white);
}

.benefit-card {
  display: flex;
  align-items: center;
  gap: 16px;
}

.benefit-icon {
  display: grid;
  place-items: center;
  flex-shrink: 0;
  width: 56px;
  height: 56px;
  border-radius: var(--tx-radius-md);
  background: var(--tx-surface);
  color: var(--tx-accent);
}

.benefit-card h3 {
  margin: 0 0 7px;
  color: var(--tx-text-primary);
  font-size: 15px;
}

.benefit-card p {
  margin: 0;
  color: var(--tx-text-muted);
  font-size: 12px;
  line-height: 1.6;
}

.community-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  margin-top: 48px;
  padding: 40px;
  border-radius: var(--tx-radius-xl);
  background: var(--tx-surface);
}

.community-banner .primary-link {
  flex-shrink: 0;
}

@media (max-width: 1100px) {
  .marketplace-hero {
    padding: 40px;
  }

  .category-grid {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }
}

@media (max-width: 850px) {
  .marketplace-hero {
    grid-template-columns: 1fr;
  }

  .hero-visual {
    margin-top: 24px;
  }

  .benefits-section {
    grid-template-columns: 1fr;
  }

  .community-banner {
    flex-direction: column;
    align-items: flex-start;
  }
}

@media (max-width: 600px) {
  .marketplace-home {
    padding: 16px 16px 40px;
  }

  .marketplace-hero {
    min-height: auto;
    padding: 30px 24px 50px;
  }

  .hero-visual {
    display: none;
  }

  .hero-actions {
    flex-direction: column;
  }

  .home-search {
    margin: -20px 10px 0;
    padding: 12px;
  }

  .home-search form {
    flex-direction: column;
  }

  .category-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .home-section {
    margin-top: 40px;
  }

  .community-banner {
    padding: 24px;
  }
}

.marketplace-hero { background:var(--tx-accent); color:#fffef8; }
.marketplace-hero h1,.marketplace-hero p { color:#fffef8; }
.marketplace-hero h1 span,.marketplace-hero .hero-eyebrow { color:#e8f2ae; }
.marketplace-hero .primary-link { background:#e8f2ae; color:#183c31; border-radius:999px; }
.marketplace-hero .secondary-link { color:#fffef8; border-color:#fffef8; border-radius:999px; }
.hero-content { animation:tx-enter .6s ease both; }
.hero-visual { animation:tx-enter .7s .12s ease both; }
.category-card { border-radius:17px; }
</style>