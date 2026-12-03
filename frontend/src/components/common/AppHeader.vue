
<template>
  <header class="app-header">
    <div class="header-container">

      <!-- Brand -->
      <router-link to="/" class="brand">
        Tetra<span>X</span>change
      </router-link>

      <!-- Navigation -->
      <nav class="navigation" aria-label="Main navigation">

        <router-link
          :to="{ name: 'user-management' }"
          class="nav-link"
        >
          Users
        </router-link>

        <router-link
          :to="{ name: 'my-profile' }"
          class="nav-link"
          :class="{
            'account-active':
              $route.path.startsWith('/account/')
          }"
        >
          My Account
        </router-link>

      </nav>

      <!-- Marketplace label -->
      <div class="header-label">
        <ShoppingBag :size="15" />
        <span>Marketplace</span>
      </div>

    </div>
  </header>
</template>

<script setup>
import { ShoppingBag } from 'lucide-vue-next'
</script>

<style scoped>
/* ==========================================
   Application Header
========================================== */

.app-header {
  background: var(--tx-surface-white);
  border-bottom: 1px solid var(--tx-border);
  box-shadow: var(--tx-shadow-sm);
}

/* Header container */

.header-container {
  max-width: var(--tx-container-width);
  min-height: var(--tx-header-height);

  margin: 0 auto;
  padding: 16px 40px;

  display: flex;
  align-items: center;
  justify-content: space-between;

  gap: 24px;
}

/* ==========================================
   Brand
========================================== */

.brand {
  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: 28px;
  font-weight: 700;
  letter-spacing: -1px;

  white-space: nowrap;

  transition: color var(--tx-transition);
}

.brand span {
  color: var(--tx-primary);
}

.brand:hover {
  color: var(--tx-action);
}

/* ==========================================
   Navigation
========================================== */

.navigation {
  display: flex;
  align-items: center;
  gap: 32px;
}

.nav-link {
  position: relative;

  padding: 8px 0;

  color: var(--tx-text-muted);
  font-size: 14px;
  font-weight: 500;

  white-space: nowrap;

  transition: color var(--tx-transition);
}

.nav-link:hover {
  color: var(--tx-action);
}

/* Active navigation */

.nav-link.router-link-active,
.nav-link.account-active {
  color: var(--tx-action);
  font-weight: 600;
}

.nav-link.router-link-active::after,
.nav-link.account-active::after {
  content: '';

  position: absolute;
  bottom: 0;
  left: 0;

  width: 100%;
  height: 2px;

  background: var(--tx-action);
  border-radius: var(--tx-radius-full);
}

/* ==========================================
   Marketplace Label
========================================== */

.header-label {
  display: flex;
  align-items: center;
  gap: 8px;

  padding: 8px 14px;

  background: var(--tx-surface);
  color: var(--tx-text-primary);

  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-full);

  font-size: 12px;
  font-weight: 500;

  white-space: nowrap;
}

.header-label svg {
  color: var(--tx-accent);
}

/* ==========================================
   Responsive Design
========================================== */

@media (max-width: 768px) {
  .header-container {
    padding: 16px 24px;
    gap: 20px;
  }

  .brand {
    font-size: 25px;
  }

  .navigation {
    gap: 20px;
  }

  .header-label {
    display: none;
  }
}

@media (max-width: 480px) {
  .header-container {
    padding: 14px 16px;
    gap: 12px;
    flex-wrap: wrap;
  }

  .brand {
    font-size: 23px;
  }

  .navigation {
    gap: 16px;
  }

  .nav-link {
    font-size: 13px;
  }
}
</style>
