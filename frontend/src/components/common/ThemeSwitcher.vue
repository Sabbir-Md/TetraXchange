
<template>
  <el-dropdown
    class="theme-switcher"
    trigger="click"
    placement="bottom-end"
    :hide-on-click="true"
    @command="changeTheme"
  >
    <button
      type="button"
      class="theme-trigger"
      aria-label="Change appearance"
      aria-haspopup="menu"
      :title="currentTheme.label"
    >
      <component
        :is="currentTheme.icon"
        :size="18"
        :stroke-width="1.8"
      />

      <ChevronDown
        :size="12"
        class="theme-chevron"
      />
    </button>

    <template #dropdown>
      <el-dropdown-menu class="theme-dropdown">

        <div class="theme-menu-heading">
          Appearance
        </div>

        <el-dropdown-item
          v-for="option in themeOptions"
          :key="option.value"
          :command="option.value"
          :class="{
            'theme-option-selected':
              preferenceStore.theme === option.value
          }"
        >
          <div class="theme-option">

            <component
              :is="option.icon"
              :size="17"
              :stroke-width="1.8"
            />

            <div class="theme-option-text">
              <span>{{ option.label }}</span>
              <small>{{ option.description }}</small>
            </div>

            <Check
              v-if="preferenceStore.theme === option.value"
              :size="16"
              class="theme-check"
            />

          </div>
        </el-dropdown-item>

      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<script setup>
import { computed } from 'vue'

import {
  Sun,
  Moon,
  Monitor,
  ChevronDown,
  Check
} from 'lucide-vue-next'

import { usePreferenceStore } from
  '@/stores/preferenceStore'

const preferenceStore = usePreferenceStore()

const themeOptions = [
  {
    value: 'light',
    label: 'Light',
    description: 'Classic editorial appearance',
    icon: Sun
  },
  {
    value: 'dark',
    label: 'Dark',
    description: 'Comfortable night appearance',
    icon: Moon
  },
  {
    value: 'system',
    label: 'System',
    description: 'Follow your device settings',
    icon: Monitor
  }
]

const currentTheme = computed(() =>
  themeOptions.find(
    option => option.value === preferenceStore.theme
  ) || themeOptions[0]
)

function changeTheme(theme) {
  preferenceStore.setTheme(theme)
}
</script>

<style scoped>
.theme-switcher {
  display: inline-flex;
  align-items: center;
  flex-shrink: 0;
}

.theme-trigger {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 5px;

  height: 38px;
  min-width: 44px;
  padding: 0 9px;

  background: var(--tx-surface-white);
  color: var(--tx-text-primary);

  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-md);

  cursor: pointer;

  transition:
    background var(--tx-transition),
    border-color var(--tx-transition),
    color var(--tx-transition);
}

.theme-trigger:hover {
  background: var(--tx-surface-hover);
  border-color: var(--tx-border-hover);
  color: var(--tx-action);
}

.theme-trigger:focus-visible {
  outline: 2px solid var(--tx-action);
  outline-offset: 3px;
}

.theme-chevron {
  color: var(--tx-text-muted);
}

.theme-dropdown {
  min-width: 245px;
  padding: 7px;
}

.theme-menu-heading {
  padding: 8px 10px 10px;

  color: var(--tx-text-muted);

  font-size: 10px;
  font-weight: 700;
  letter-spacing: 1.2px;
  text-transform: uppercase;
}

.theme-dropdown :deep(.el-dropdown-menu__item) {
  padding: 10px;
  border-radius: 8px;
  line-height: 1.4;
}

.theme-option {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
}

.theme-option > svg {
  flex-shrink: 0;
}

.theme-option-text {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 3px;
}

.theme-option-text span {
  color: var(--tx-text-primary);
  font-size: 13px;
  font-weight: 600;
}

.theme-option-text small {
  color: var(--tx-text-muted);
  font-size: 11px;
  font-weight: 400;
}

.theme-dropdown :deep(.theme-option-selected) {
  background: var(--tx-action-soft);
  color: var(--tx-action);
}

.theme-check {
  color: var(--tx-action);
}

@media (max-width: 480px) {
  .theme-trigger {
    min-width: 34px;
    height: 34px;
    padding: 0 7px;
  }

  .theme-chevron {
    display: none;
  }
}
</style>