
<template>
  <div class="marketplace-home">

    <!-- =====================================
         CINEMATIC HERO SECTION
         ===================================== -->


<!-- =====================================
     CINEMATIC SLIDESHOW HERO
     ===================================== -->

<section
  class="marketplace-hero"
  :class="{ 'slideshow-paused': isPaused }"
>

  <!-- Background slideshow -->

  <div class="hero-background" aria-hidden="true">

    <div
      v-for="(slide, index) in heroSlides"
      :key="slide"
      class="hero-slide"
      :class="{
        active: activeSlide === index,
        outgoing: previousSlide === index
      }"
    >
      <img
        :src="slide"
        alt=""
        :fetchpriority="index === 0 ? 'high' : 'auto'"
        decoding="async"
      />
    </div>

  </div>

  <!-- Forest-green gradient overlay -->

  <div class="hero-overlay" aria-hidden="true"></div>

  <!-- Existing homepage content -->

  <div class="hero-content">

    <span class="hero-eyebrow">
      {{ $t('ui.s0') }}
    </span>

    <h1>
      {{ $t('ui.s1') }}
      <br />
      <span>{{ $t('ui.s2') }}</span>
    </h1>

    <p>
      {{ $t('ui.s3') }}
    </p>

    <div class="hero-actions">

      <router-link
        :to="{ name: 'product-catalog' }"
        class="primary-link"
      >
        {{ $t('ui.s4') }}
        <ArrowUpRight :size="20" />
      </router-link>

      <router-link
        v-if="!authStore.isAuthenticated"
        :to="{ name: 'register' }"
        class="secondary-link join-link"
      >
        {{ $t('ui.s5') }}
      </router-link>

      <router-link
        v-else
        :to="{ name: 'my-profile' }"
        class="secondary-link"
      >
        {{ $t('ui.s6') }}
      </router-link>

    </div>

  </div>

  <!-- Slideshow navigation -->

  <div class="hero-slide-controls">

    <button
      v-for="(slide, index) in heroSlides"
      :key="index"
      type="button"
      class="hero-slide-dot"
      :class="{ active: activeSlide === index }"
      :aria-label="slideLabel(index)"
      :aria-pressed="activeSlide === index"
      @click="goToSlide(index)"
    >
      <span></span>
    </button>

    <span class="slide-control-divider"></span>

    <button
      type="button"
      class="hero-play-button"
      :aria-label="pauseLabel"
      :title="pauseLabel"
      @click="toggleSlideshow"
    >
      <Play v-if="isPaused" :size="16" />
      <Pause v-else :size="16" />
    </button>

  </div>

</section>


    <!-- =====================================
         MARKETPLACE SEARCH
         ===================================== -->

    <section class="home-search">
      <form @submit.prevent="searchMarketplace">
        <el-input
          v-model="searchKeyword"
          :placeholder="$t('ui.s7')"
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
          {{ $t('ui.s8') }}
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
            {{ $t('ui.s9') }}
          </span>

          <h2>{{ $t('ui.s10') }}</h2>

          <p>
            {{ $t('ui.s11') }}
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

          <span>{{ $t('categoryLabels.' + category.name) }}</span>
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
            {{ $t('ui.s12') }}
          </span>

          <h2>{{ $t('ui.s13') }}</h2>

          <p>
            {{ $t('ui.s14') }}
          </p>
        </div>

        <router-link
          :to="{ name: 'product-catalog' }"
          class="section-link"
        >
          {{ $t('ui.s15') }}
          <ArrowRight :size="17" />
        </router-link>
      </div>

      <ProductGrid
        :products="products"
        :loading="loading"
        :error="error"
        :skeleton-count="4"
        :empty-title="$t('ui.s16')"
        :empty-description="$t('ui.s17')"
        @retry="loadProducts"
      >
        <template #empty-action>
          <router-link
            :to="{ name: 'product-catalog' }"
            class="secondary-link"
          >
            {{ $t('ui.s18') }}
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
          <h3>{{ $t('benefitLabels.' + benefit.title) }}</h3>
          <p>{{ $t('benefitLabels.' + benefit.description) }}</p>
        </div>
      </div>
    </section>

    <!-- =====================================
         COMMUNITY BANNER
         ===================================== -->

    <section class="community-banner">
      <div>
        <span class="section-eyebrow">
          {{ $t('ui.s19') }}
        </span>

        <h2>
          {{ $t('ui.s20') }}
        </h2>

        <p>
          {{ $t('ui.s21') }}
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
        {{ authStore.isAuthenticated ? $t('ui.s6') : $t('ui.s22') }}

        <ArrowRight :size="18" />
      </router-link>
    </section>

  </div>
</template>


<script setup>
import {
  ref,
  computed,
  onMounted,
  onBeforeUnmount
} from 'vue'

import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'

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
  Repeat,
  Play,
  Pause
} from 'lucide-vue-next'

import { useAuthStore } from '@/features/auth/stores/authStore'
import { productApi } from '@/features/product/api/productApi'
import ProductGrid from '@/features/product/components/ProductGrid.vue'

// ========================================
// SLIDESHOW IMAGE IMPORTS
// ========================================

import slideshow1 from '@/assets/images/slideshow1.png'
import slideshow2 from '@/assets/images/slideshow2.png'
import slideshow3 from '@/assets/images/slideshow3.png'
import slideshow4 from '@/assets/images/slideshow4.png'
import slideshow5 from '@/assets/images/slideshow5.png'
import slideshow6 from '@/assets/images/slideshow6.png'
import slideshow7 from '@/assets/images/slideshow7.png'

// ========================================
// ROUTER, AUTHENTICATION AND LANGUAGE
// ========================================

const router = useRouter()
const authStore = useAuthStore()
const { locale } = useI18n()

// ========================================
// SLIDESHOW CONFIGURATION
// ========================================

const heroSlides = [
  slideshow1,
  slideshow2,
  slideshow3,
  slideshow4,
  slideshow5,
  slideshow6,
  slideshow7
]

const SLIDE_DURATION = 8000
const TRANSITION_DURATION = 1800

const activeSlide = ref(0)
const previousSlide = ref(-1)
const isPaused = ref(false)
const isTransitioning = ref(false)

let slideshowTimer = null
let transitionTimer = null
let motionPreference = null

// ========================================
// SLIDESHOW LOCALIZATION
// ========================================

function slideLabel(index) {
  return locale.value === 'zh-CN'
    ? `显示第 ${index + 1} 张幻灯片`
    : `Show slide ${index + 1}`
}

const pauseLabel = computed(() => {
  if (locale.value === 'zh-CN') {
    return isPaused.value
      ? '播放幻灯片'
      : '暂停幻灯片'
  }

  return isPaused.value
    ? 'Play slideshow'
    : 'Pause slideshow'
})

// ========================================
// SLIDESHOW NAVIGATION
// ========================================

function changeSlide(index) {
  if (
    index === activeSlide.value ||
    index < 0 ||
    index >= heroSlides.length ||
    isTransitioning.value
  ) {
    return
  }

  clearTimeout(transitionTimer)

  previousSlide.value = activeSlide.value
  activeSlide.value = index

  if (motionPreference?.matches) {
    previousSlide.value = -1
    return
  }

  isTransitioning.value = true

  transitionTimer = setTimeout(() => {
    previousSlide.value = -1
    isTransitioning.value = false
  }, TRANSITION_DURATION)
}

function nextSlide() {
  const next =
    (activeSlide.value + 1) % heroSlides.length

  changeSlide(next)
}

function goToSlide(index) {
  changeSlide(index)

  if (!isPaused.value) {
    startSlideshow()
  }
}

// ========================================
// SLIDESHOW TIMER
// ========================================

function stopSlideshow() {
  clearInterval(slideshowTimer)
  slideshowTimer = null
}

function startSlideshow() {
  stopSlideshow()

  if (
    isPaused.value ||
    document.hidden ||
    motionPreference?.matches
  ) {
    return
  }

  slideshowTimer = setInterval(() => {
    nextSlide()
  }, SLIDE_DURATION)
}

// ========================================
// PLAY AND PAUSE
// ========================================

function toggleSlideshow() {
  isPaused.value = !isPaused.value

  if (isPaused.value) {
    stopSlideshow()
  } else {
    startSlideshow()
  }
}

// ========================================
// BROWSER VISIBILITY
// ========================================

function handleVisibilityChange() {
  if (document.hidden) {
    stopSlideshow()
  } else {
    startSlideshow()
  }
}

// ========================================
// REDUCED MOTION ACCESSIBILITY
// ========================================

function handleMotionPreference(event) {
  if (event.matches) {
    isPaused.value = true

    stopSlideshow()
    clearTimeout(transitionTimer)

    previousSlide.value = -1
    isTransitioning.value = false
  }
}

// ========================================
// MARKETPLACE REACTIVE STATE
// ========================================

const searchKeyword = ref('')
const products = ref([])
const loading = ref(true)
const error = ref(null)

let requestVersion = 0

// ========================================
// MARKETPLACE CATEGORIES
// ========================================

const categories = [
  { name: 'Electronics', icon: Laptop },
  { name: 'Fashion', icon: Shirt },
  { name: 'Home & Living', icon: Armchair },
  { name: 'Books & Education', icon: BookOpen },
  { name: 'Sports & Outdoors', icon: Dumbbell },
  { name: 'Accessories', icon: Watch },
  { name: 'Other', icon: Package }
]

// ========================================
// MARKETPLACE BENEFITS
// ========================================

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

// ========================================
// LOAD MARKETPLACE PRODUCTS
// ========================================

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
    error.value =
      err?.message || 'Unable to load products'

  } finally {
    if (version === requestVersion) {
      loading.value = false
    }
  }
}

// ========================================
// MARKETPLACE SEARCH
// ========================================

function searchMarketplace() {
  const keyword = searchKeyword.value.trim()

  router.push({
    name: 'product-catalog',
    query: keyword ? { q: keyword } : {}
  })
}

// ========================================
// COMPONENT LIFECYCLE
// ========================================

onMounted(() => {
  loadProducts()

  motionPreference = window.matchMedia(
    '(prefers-reduced-motion: reduce)'
  )

  isPaused.value = motionPreference.matches

  motionPreference.addEventListener(
    'change',
    handleMotionPreference
  )

  document.addEventListener(
    'visibilitychange',
    handleVisibilityChange
  )

  startSlideshow()
})

onBeforeUnmount(() => {
  requestVersion++

  stopSlideshow()
  clearTimeout(transitionTimer)

  document.removeEventListener(
    'visibilitychange',
    handleVisibilityChange
  )

  motionPreference?.removeEventListener(
    'change',
    handleMotionPreference
  )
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

  background: #10271e;
  color: #fffef8;
}

/* ========================================
   CINEMATIC BACKGROUND SLIDESHOW
   ======================================== */

.hero-background {
  position: absolute;
  inset: 0;
  z-index: -2;

  overflow: hidden;
  pointer-events: none;

  background: #10271e;
}

/* Individual slideshow layer */

.hero-slide {
  position: absolute;
  inset: 0;

  opacity: 0;
  z-index: 0;

  overflow: hidden;
  pointer-events: none;

  transition: opacity 1.8s ease-in-out;
}

/* Previous slide remains visible
   underneath the incoming slide */

.hero-slide.outgoing {
  opacity: 1;
  z-index: 1;
}

/* Currently active slide */

.hero-slide.active {
  opacity: 1;
  z-index: 2;
}

/* Background photograph */

.hero-slide img {
  display: block;

  width: 100%;
  height: 100%;

  object-fit: cover;
  object-position: center right;

  transform: scale(1);
  transform-origin: 75% center;
}

/* Cinematic zoom animation */

.hero-slide.active img,
.hero-slide.outgoing img {
  animation: slideshow-zoom 12s linear both;
}

/* Pause background movement */

.slideshow-paused .hero-slide img {
  animation-play-state: paused;
}

/* ========================================
   CINEMATIC FOREST-GREEN OVERLAY
   ======================================== */

.hero-overlay {
  position: absolute;
  inset: 0;

  z-index: -1;
  pointer-events: none;

  background: linear-gradient(
    90deg,
    rgba(16, 39, 30, 0.98) 0%,
    rgba(16, 39, 30, 0.94) 15%,
    rgba(16, 39, 30, 0.78) 35%,
    rgba(16, 39, 30, 0.48) 55%,
    rgba(16, 39, 30, 0.15) 75%,
    rgba(16, 39, 30, 0.00) 100%
  );
}

/* ========================================
   HERO CONTENT
   ======================================== */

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
   SLIDESHOW NAVIGATION CONTROLS
   ======================================== */

.hero-slide-controls {
  position: absolute;

  right: 32px;
  bottom: 48px;

  z-index: 5;

  display: flex;
  align-items: center;
  justify-content: center;

  gap: 4px;
  padding: 9px 14px;

  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 999px;

  background: rgba(16, 39, 30, 0.78);

  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);

  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);

  animation: hero-reveal 1s 0.6s ease both;
}

/* Slide indicator buttons */

.hero-slide-dot {
  display: grid;
  place-items: center;

  flex-shrink: 0;

  width: 25px;
  height: 30px;

  padding: 0;

  border: none;
  border-radius: 999px;

  background: transparent;

  cursor: pointer;
}

/* Inactive slide indicator */

.hero-slide-dot span {
  display: block;

  width: 8px;
  height: 8px;

  border-radius: 999px;

  background: rgba(255, 255, 255, 0.55);

  transition:
    width 0.35s ease,
    background 0.35s ease,
    transform 0.35s ease;
}

/* Active slide indicator */

.hero-slide-dot.active span {
  width: 22px;

  background: #e8f2ae;

  box-shadow: 0 0 10px rgba(232, 242, 174, 0.15);
}

/* Slide indicator hover */

.hero-slide-dot:hover span {
  background: #e8f2ae;
  transform: scale(1.1);
}

/* Control divider */

.slide-control-divider {
  flex-shrink: 0;

  width: 1px;
  height: 18px;

  margin: 0 5px;

  background: rgba(255, 255, 255, 0.20);
}

/* Play and pause button */

.hero-play-button {
  display: grid;
  place-items: center;

  flex-shrink: 0;

  width: 30px;
  height: 30px;

  padding: 0;

  border: none;
  border-radius: 50%;

  background: transparent;
  color: #e8f2ae;

  cursor: pointer;

  transition:
    background 0.25s ease,
    transform 0.25s ease;
}

.hero-play-button:hover {
  background: rgba(255, 255, 255, 0.12);
}

.hero-play-button:active {
  transform: scale(0.92);
}

/* Slideshow keyboard accessibility */

.hero-slide-dot:focus-visible,
.hero-play-button:focus-visible {
  outline: 2px solid #e8f2ae;
  outline-offset: 3px;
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

/* Join TetraXchange button */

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

@keyframes slideshow-zoom {
  from {
    transform: scale(1);
  }

  to {
    transform: scale(1.09);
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
    padding: 50px 50px 90px;
  }

  .category-grid {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }

  .hero-slide-controls {
    right: 26px;
    bottom: 42px;
  }

}

/* ========================================
   TABLET RESPONSIVENESS
   ======================================== */

@media (max-width: 850px) {

  .marketplace-hero {
    min-height: 520px;
    padding: 40px 40px 100px;
  }

  .hero-content {
    max-width: 550px;
  }

  .hero-slide img {
    object-position: 70% center;
  }

  .hero-overlay {
    background: linear-gradient(
      90deg,
      rgba(16, 39, 30, 0.96) 0%,
      rgba(16, 39, 30, 0.85) 25%,
      rgba(16, 39, 30, 0.60) 55%,
      rgba(16, 39, 30, 0.25) 100%
    );
  }

  .hero-slide-controls {
    right: 22px;
    bottom: 42px;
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

    padding: 32px 24px 110px;

    border-radius: 18px;
  }

  .hero-slide img {
    object-position: 65% center;
    transform-origin: center;
  }

  .hero-overlay {
    background: linear-gradient(
      90deg,
      rgba(16, 39, 30, 0.94) 0%,
      rgba(16, 39, 30, 0.82) 35%,
      rgba(16, 39, 30, 0.55) 100%
    );
  }

  .hero-content {
    width: 100%;
    max-width: 100%;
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

  /* Center slideshow controls on mobile */

  .hero-slide-controls {
    right: auto;
    left: 50%;
    bottom: 40px;

    transform: translateX(-50%);

    gap: 2px;
    padding: 6px 10px;

    animation: none;
  }

  .hero-slide-dot {
    width: 23px;
    height: 28px;
  }

  .hero-slide-dot span {
    width: 6px;
    height: 6px;
  }

  .hero-slide-dot.active span {
    width: 18px;
  }

  .hero-play-button {
    width: 26px;
    height: 26px;
  }

  .slide-control-divider {
    margin: 0 3px;
  }

  /* Marketplace search */

  .home-search {
    margin: -20px 10px 0;
    padding: 12px;
  }

  .home-search form {
    flex-direction: column;
  }

  /* Product categories */

  .category-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .home-section {
    margin-top: 40px;
  }

  /* Marketplace benefits */

  .benefits-section {
    margin-top: 40px;
    padding: 24px;
  }

  /* Community banner */

  .community-banner {
    padding: 24px;
  }

}

/* ========================================
   SMALL MOBILE RESPONSIVENESS
   ======================================== */

@media (max-width: 380px) {

  .marketplace-home {
    padding-right: 10px;
    padding-left: 10px;
  }

  .marketplace-hero {
    padding-right: 18px;
    padding-left: 18px;
  }

  .hero-content h1 {
    font-size: clamp(38px, 11vw, 46px);
  }

  .hero-slide-controls {
    gap: 1px;
    padding: 6px 8px;
  }

  .hero-slide-dot {
    width: 20px;
    height: 26px;
  }

  .hero-slide-dot.active span {
    width: 16px;
  }

}

/* ========================================
   REDUCED MOTION ACCESSIBILITY
   ======================================== */

@media (prefers-reduced-motion: reduce) {

  .hero-background,
  .hero-slide img,
  .hero-slide.active img,
  .hero-slide.outgoing img,
  .hero-eyebrow,
  .hero-content h1,
  .hero-content p,
  .hero-actions,
  .hero-slide-controls {
    animation: none;
  }

  .hero-slide img,
  .hero-slide.active img,
  .hero-slide.outgoing img {
    transform: none;
  }

  .hero-slide,
  .hero-slide-dot span,
  .hero-play-button,
  .primary-link,
  .secondary-link,
  .section-link,
  .category-card,
  .category-icon {
    transition: none;
  }

  .hero-actions a:hover,
  .category-card:hover,
  .category-card:hover .category-icon,
  .hero-slide-dot:hover span,
  .hero-play-button:active {
    transform: none;
  }

}

</style>

