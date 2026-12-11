
<template>
  <div class="marketplace-home">

    <!-- =====================================
         CINEMATIC HERO SECTION
         ===================================== -->

    <section class="marketplace-hero">
      <div class="hero-background" aria-hidden="true"></div>
      <div class="hero-overlay" aria-hidden="true"></div>

      <div class="hero-content">
        <span class="hero-eyebrow">
          THE SECONDHAND MARKETPLACE
        </span>

        <h1>
          Good things
          <br />
          <span>go around.</span>
        </h1>

        <p>
          Find something worth keeping. Sell or swap what
          you're ready to pass on.
        </p>

        <div class="hero-actions">
          <router-link
            :to="{ name: 'product-catalog' }"
            class="primary-link"
          >
            Browse the market
            <ArrowUpRight :size="20" />
          </router-link>

          <router-link
            v-if="!authStore.isAuthenticated"
            :to="{ name: 'register' }"
            class="secondary-link join-link"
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
    </section>

    <!-- =====================================
         MARKETPLACE SEARCH
         ===================================== -->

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

    <!-- =====================================
         PRODUCT CATEGORIES
         ===================================== -->

    <section class="home-section">
      <div class="section-heading">
        <div>
          <span class="section-eyebrow">
            Find what you need
          </span>

          <h2>Explore by category</h2>

          <p>
            Discover something for every part of your life.
          </p>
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

    <!-- =====================================
         PRODUCT LISTINGS
         ===================================== -->

    <section class="home-section">
      <div class="section-heading">
        <div>
          <span class="section-eyebrow">
            Find your next favorite
          </span>

          <h2>Discover our marketplace</h2>

          <p>
            Explore products from the TetraXchange community.
          </p>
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

    <!-- =====================================
         MARKETPLACE BENEFITS
         ===================================== -->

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

    <!-- =====================================
         COMMUNITY BANNER
         ===================================== -->

    <section class="community-banner">
      <div>
        <span class="section-eyebrow">
          Make more possible
        </span>

        <h2>
          Good products deserve a second life.
        </h2>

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
  ArrowUpRight,
  Search,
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

// Router and authentication

const router = useRouter()
const authStore = useAuthStore()

// Reactive state

const searchKeyword = ref('')
const products = ref([])
const loading = ref(true)
const error = ref(null)

let requestVersion = 0

// Marketplace categories

const categories = [
  { name: 'Electronics', icon: Laptop },
  { name: 'Fashion', icon: Shirt },
  { name: 'Home & Living', icon: Armchair },
  { name: 'Books & Education', icon: BookOpen },
  { name: 'Sports & Outdoors', icon: Dumbbell },
  { name: 'Accessories', icon: Watch },
  { name: 'Other', icon: Package }
]

// Marketplace benefits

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

// Load marketplace products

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
    error.value = err?.message || 'Unable to load products'
  } finally {
    if (version === requestVersion) {
      loading.value = false
    }
  }
}

// Marketplace search

function searchMarketplace() {
  const keyword = searchKeyword.value.trim()

  router.push({
    name: 'product-catalog',
    query: keyword ? { q: keyword } : {}
  })
}

// Lifecycle hooks

onMounted(loadProducts)

onBeforeUnmount(() => {
  requestVersion++
})
</script>

<style scoped>

/* ========================================
   PAGE CONTAINER
   ======================================== */

.marketplace-home {
  max-width: var(--tx-container-width, 1440px);
  margin: 0 auto;
  padding: 32px 32px 64px;
}

/* ========================================
   CINEMATIC HERO
   ======================================== */

.marketplace-hero {
  position: relative;
  isolation: isolate;
  display: flex;
  align-items: center;
  box-sizing: border-box;
  min-height: 570px;
  padding: 70px;
  overflow: hidden;
  border-radius: 24px;
  background: #142d23;
  color: #fffef8;
}

/* Photographic background */

.hero-background {
  position: absolute;
  inset: 0;
  z-index: -2;
  pointer-events: none;

  background-image: url('@/assets/images/marketplace-hero.png');
  background-size: cover;
  background-position: center right;
  background-repeat: no-repeat;

  animation: hero-background-motion
    24s ease-in-out infinite alternate;
}

/* Cinematic forest-green overlay */

.hero-overlay {
  position: absolute;
  inset: 0;
  z-index: -1;
  pointer-events: none;

  background: linear-gradient(
    90deg,
    rgba(15, 39, 29, 0.98) 0%,
    rgba(15, 39, 29, 0.90) 20%,
    rgba(15, 39, 29, 0.65) 42%,
    rgba(15, 39, 29, 0.22) 70%,
    rgba(15, 39, 29, 0.05) 100%
  );
}

/* Hero content */

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 650px;
}

/* Hero eyebrow */

.hero-eyebrow {
  display: inline-block;
  color: #e8f2ae;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 2px;
  text-transform: uppercase;

  animation: hero-reveal 0.8s ease both;
}

/* Main heading */

.hero-content h1 {
  margin: 24px 0;
  color: #fffef8;

  font-family: 'Cormorant Garamond', Georgia, serif;
  font-size: clamp(54px, 7.5vw, 112px);
  font-weight: 600;
  line-height: 0.92;
  letter-spacing: -0.055em;

  animation: hero-reveal 1s 0.15s ease both;
}

/* Italic highlighted heading */

.hero-content h1 span {
  color: #e8f2ae;
  font-style: italic;
  font-weight: 500;
}

/* Hero description */

.hero-content p {
  max-width: 480px;
  margin: 28px 0 0;
  color: rgba(255, 254, 248, 0.94);
  font-size: 18px;
  line-height: 1.7;

  animation: hero-reveal 1s 0.3s ease both;
}

/* Hero action container */

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 14px;
  margin-top: 30px;

  animation: hero-reveal 1s 0.45s ease both;
}

/* ========================================
   SHARED BUTTON STYLES
   ======================================== */

.primary-link,
.secondary-link {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 14px 22px;
  border: 1px solid transparent;
  border-radius: var(--tx-radius-md, 12px);
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;

  transition:
    background 0.3s ease,
    color 0.3s ease,
    border-color 0.3s ease,
    transform 0.3s ease,
    box-shadow 0.3s ease;
}

.primary-link {
  background: var(--tx-action);
  color: var(--tx-on-action);
}

.primary-link:hover {
  background: var(--tx-action-hover);
}

.secondary-link {
  border-color: var(--tx-border);
  background: var(--tx-surface-white);
  color: var(--tx-text-primary);
}

.secondary-link:hover {
  background: var(--tx-surface-hover);
}

/* ========================================
   HERO BUTTONS
   ======================================== */

.hero-actions .primary-link,
.hero-actions .secondary-link {
  padding: 17px 24px;
  border-radius: 999px;
  font-size: 16px;
  font-weight: 700;
}

/* Browse the market button */

.hero-actions .primary-link {
  background: #e8f2ae;
  color: #183c31;
}

.hero-actions .primary-link:hover {
  background: #f3f9d2;
  color: #183c31;
  transform: translateY(-3px);

  box-shadow: 0 8px 24px
    rgba(232, 242, 174, 0.2);
}

/* My Account button */

.hero-actions .secondary-link {
  background: transparent;
  border-color: rgba(255, 254, 248, 0.45);
  color: #fffef8;
}

.hero-actions .secondary-link:hover {
  background: rgba(255, 254, 248, 0.12);
  transform: translateY(-3px);
}

/* Join TetraXchange — Soft Lime */

.hero-actions .join-link {
  color: #e8f2ae;
  border-color: #e8f2ae;
}

.hero-actions .join-link:hover {
  background: #e8f2ae;
  border-color: #e8f2ae;
  color: #183c31;

  box-shadow: 0 8px 24px
    rgba(232, 242, 174, 0.2);
}

/* Keyboard accessibility */

.primary-link:focus-visible,
.secondary-link:focus-visible,
.section-link:focus-visible,
.category-card:focus-visible {
  outline: 2px solid var(--tx-action, #183c31);
  outline-offset: 4px;
}

.hero-actions a:focus-visible {
  outline-color: #e8f2ae;
}

/* ========================================
   MARKETPLACE SEARCH
   ======================================== */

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

/* ========================================
   SHARED SECTION STYLES
   ======================================== */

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
  transition: gap 0.2s ease;
}

.section-link:hover {
  gap: 12px;
}

/* ========================================
   PRODUCT CATEGORIES
   ======================================== */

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
  border-radius: 17px;
  background: var(--tx-surface-white);
  color: var(--tx-text-primary);
  font-size: 13px;
  font-weight: 600;
  text-align: center;
  text-decoration: none;

  transition:
    transform 0.25s ease,
    border-color 0.25s ease,
    box-shadow 0.25s ease;
}

.category-card:hover {
  transform: translateY(-5px);
  border-color: var(--tx-accent);
  box-shadow: 0 10px 25px rgba(24, 60, 49, 0.08);
}

.category-icon {
  display: grid;
  place-items: center;
  width: 62px;
  height: 62px;
  border-radius: 50%;
  background: var(--tx-surface);
  color: var(--tx-accent);

  transition:
    background 0.25s ease,
    color 0.25s ease,
    transform 0.25s ease;
}

.category-card:hover .category-icon {
  background: #e8f2ae;
  color: #183c31;
  transform: scale(1.08);
}

/* ========================================
   MARKETPLACE BENEFITS
   ======================================== */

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

/* ========================================
   COMMUNITY BANNER
   ======================================== */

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

/* ========================================
   CINEMATIC ANIMATIONS
   ======================================== */

/* Slow photographic zoom */

@keyframes hero-background-motion {
  from {
    transform: scale(1);
  }

  to {
    transform: scale(1.12) translateX(-1.5%);
  }
}

/* Staggered text entrance */

@keyframes hero-reveal {
  from {
    opacity: 0;
    transform: translateY(28px);
    filter: blur(4px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
    filter: blur(0);
  }
}

/* ========================================
   LARGE TABLET RESPONSIVENESS
   ======================================== */

@media (max-width: 1100px) {
  .marketplace-hero {
    min-height: 540px;
    padding: 50px;
  }

  .category-grid {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }
}

/* ========================================
   TABLET RESPONSIVENESS
   ======================================== */

@media (max-width: 850px) {
  .marketplace-hero {
    min-height: 520px;
    padding: 40px;
  }

  .hero-content {
    max-width: 550px;
  }

  .hero-overlay {
    background: linear-gradient(
      90deg,
      rgba(15, 39, 29, 0.95),
      rgba(15, 39, 29, 0.45)
    );
  }

  .benefits-section {
    grid-template-columns: 1fr;
  }

  .community-banner {
    flex-direction: column;
    align-items: flex-start;
  }
}

/* ========================================
   MOBILE RESPONSIVENESS
   ======================================== */

@media (max-width: 600px) {
  .marketplace-home {
    padding: 16px 16px 40px;
  }

  .marketplace-hero {
    min-height: 500px;
    padding: 32px 24px 50px;
    border-radius: 18px;
  }

  .hero-background {
    background-position: 65% center;
  }

  .hero-overlay {
    background: linear-gradient(
      90deg,
      rgba(15, 39, 29, 0.94),
      rgba(15, 39, 29, 0.60)
    );
  }

  .hero-eyebrow {
    font-size: 10px;
    letter-spacing: 1.5px;
  }

  .hero-content h1 {
    font-size: clamp(46px, 10vw, 64px);
  }

  .hero-content p {
    margin-top: 20px;
    font-size: 15px;
  }

  .hero-actions {
    flex-direction: column;
    align-items: stretch;
  }

  .hero-actions .primary-link,
  .hero-actions .secondary-link {
    padding: 15px 20px;
    font-size: 14px;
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

  .benefits-section {
    margin-top: 40px;
    padding: 24px;
  }

  .community-banner {
    padding: 24px;
  }
}

/* ========================================
   REDUCED MOTION ACCESSIBILITY
   ======================================== */

@media (prefers-reduced-motion: reduce) {
  .hero-background,
  .hero-eyebrow,
  .hero-content h1,
  .hero-content p,
  .hero-actions {
    animation: none;
  }

  .primary-link,
  .secondary-link,
  .section-link,
  .category-card,
  .category-icon {
    transition: none;
  }

  .hero-actions a:hover,
  .category-card:hover,
  .category-card:hover .category-icon {
    transform: none;
  }
}

</style>
