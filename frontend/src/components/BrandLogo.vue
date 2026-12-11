
<template>
  <router-link
    :to="{ name: 'home' }"
    class="tetra-brand"
    aria-label="TetraXchange home"
  >
    <img
      :src="brandLogo"
      class="tetra-brand-logo"
      alt=""
      width="40"
      height="40"
    />

    <span class="tetra-brand-title">
      Tetra<span class="tetra-brand-x">X</span>change
    </span>
  </router-link>
</template>

<script setup>
import brandLogo from '@/assets/images/tetraxchange-logo.svg'
</script>

<style scoped>
.tetra-brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;

  color: #17382e;
  text-decoration: none;
  white-space: nowrap;
}

/* Brand icon */

.tetra-brand-logo {
  display: block;

  width: 40px;
  height: 40px;
  flex-shrink: 0;

  object-fit: contain;
  border-radius: 11px;

  transition: transform 0.3s ease;
}

/* Brand typography */

.tetra-brand-title {
  font-family: var(--tx-font-heading), Georgia, 'Times New Roman', serif;
  font-size: 32px;
  font-weight: 800;
  line-height: 1;
  letter-spacing: -1.3px;
  color: #17382e;
  white-space: nowrap;
}

.tetra-brand-x {
  color: #B44F35;
}

/* Signature terracotta X */

.tetra-brand-x {
  color: #b44f35;
}

/* Subtle hover animation */

.tetra-brand:hover .tetra-brand-logo {
  transform: translateY(-2px) rotate(-5deg);
}

.tetra-brand:focus-visible {
  outline: 2px solid #17382e;
  outline-offset: 5px;
  border-radius: 6px;
}

/* Tablet */

@media (max-width: 900px) {
  .tetra-brand-logo {
    width: 36px;
    height: 36px;
  }

  .tetra-brand-title {
    font-size: 29px;
  }
}

/* Mobile */

@media (max-width: 480px) {
  .tetra-brand {
    gap: 7px;
  }

  .tetra-brand-logo {
    width: 32px;
    height: 32px;
  }

  .tetra-brand-title {
    font-size: 25px;
  }
}

/* Accessibility */

@media (prefers-reduced-motion: reduce) {
  .tetra-brand-logo {
    transition: none;
  }

  .tetra-brand:hover .tetra-brand-logo {
    transform: none;
  }
}

@media (max-width: 480px) {
  .tetra-brand-title {
    font-size: 25px;
    letter-spacing: -0.8px;
  }
}
</style>