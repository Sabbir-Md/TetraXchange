
<template>
  <footer class="app-footer">
    <div class="footer-container">

      <div class="footer-brand">
        <router-link to="/" class="brand">
          Tetra<span>X</span>change
        </router-link>

        <p>
          Better finds. Less waste. More possibilities.
        </p>
      </div>

      <div class="footer-features">
        <div class="footer-feature">
          <Leaf :size="18" />
          <span>Sustainable Shopping</span>
        </div>

        <div class="footer-feature">
          <Truck :size="18" />
          <span>Cash on Delivery</span>
        </div>
      </div>

    </div>

    <div class="footer-bottom">
      <p>
        © {{ currentYear }} TetraXchange.
        All rights reserved.
      </p>
    </div>
  </footer>
</template>

<script setup>
import { Leaf, Truck } from 'lucide-vue-next'

const currentYear = new Date().getFullYear()
</script>

<style scoped>
.app-footer {
  background: var(--tx-text-primary);
  color: var(--tx-background);
}

.footer-container {
  max-width: var(--tx-container-width);
  margin: 0 auto;
  padding: 40px;

  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 32px;
}

.brand {
  color: var(--tx-background);
  font-family: var(--tx-font-heading);
  font-size: 28px;
  font-weight: 700;
  letter-spacing: -1px;
}

.brand span {
  color: var(--tx-primary);
}

.footer-brand p {
  margin: 8px 0 0;
  color: var(--tx-surface);
  font-size: 13px;
}

.footer-features {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
}

.footer-feature {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.footer-feature svg {
  color: var(--tx-surface);
}

.footer-bottom {
  padding: 18px 24px;
  text-align: center;
  border-top: 1px solid
    rgba(255, 255, 255, 0.15);
}

.footer-bottom p {
  margin: 0;
  color: var(--tx-surface);
  font-size: 12px;
}

@media (max-width: 768px) {
  .footer-container {
    padding: 32px 24px;
    flex-direction: column;
    align-items: flex-start;
  }

  .footer-features {
    gap: 16px;
  }
}
</style>
