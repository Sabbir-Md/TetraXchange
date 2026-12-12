
<template>
  <el-dropdown
    class="language-switcher"
    trigger="click"
    placement="bottom-end"
    :hide-on-click="true"
    @command="changeLanguage"
  >
    <button
      type="button"
      class="language-trigger"
      :aria-label="t('preferences.changeLanguage')"
      :title="t('preferences.language')"
      aria-haspopup="menu"
    >
      <Globe
        :size="18"
        :stroke-width="1.8"
      />

      <span class="language-code">
        {{ preferenceStore.isChinese ? '中文' : 'EN' }}
      </span>

      <ChevronDown
        :size="12"
        class="language-chevron"
      />
    </button>

    <template #dropdown>
      <el-dropdown-menu class="language-dropdown">

        <div class="language-menu-heading">
          {{ t('preferences.language') }}
        </div>

        <el-dropdown-item
          v-for="option in languageOptions"
          :key="option.value"
          :command="option.value"
          :class="{
            'language-option-selected':
              preferenceStore.language === option.value
          }"
        >
          <div class="language-option">

            <div class="language-option-code">
              {{ option.code }}
            </div>

            <div class="language-option-text">
              <span>{{ option.label }}</span>
              <small>{{ option.description }}</small>
            </div>

            <Check
              v-if="preferenceStore.language === option.value"
              :size="16"
              class="language-check"
            />

          </div>
        </el-dropdown-item>

      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<script setup>
import { useI18n } from 'vue-i18n'

import {
  Globe,
  ChevronDown,
  Check
} from 'lucide-vue-next'

import { usePreferenceStore } from
  '@/stores/preferenceStore'

const { t } = useI18n()

const preferenceStore = usePreferenceStore()

const languageOptions = [
  {
    value: 'en',
    code: 'EN',
    label: 'English',
    description: 'English'
  },
  {
    value: 'zh-CN',
    code: '中',
    label: '简体中文',
    description: 'Simplified Chinese'
  }
]

function changeLanguage(language) {
  preferenceStore.setLanguage(language)
}
</script>

<style scoped>
.language-switcher {
  display: inline-flex;
  align-items: center;
  flex-shrink: 0;
}

.language-trigger {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;

  height: 38px;
  padding: 0 10px;

  background: var(--tx-surface-white);
  color: var(--tx-text-primary);

  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-md);

  font: inherit;
  cursor: pointer;

  transition:
    background 0.2s ease,
    color 0.2s ease,
    border-color 0.2s ease;
}

.language-trigger:hover {
  background: var(--tx-surface-hover);
  color: var(--tx-action);
  border-color: var(--tx-border-hover);
}

.language-trigger:focus-visible {
  outline: 2px solid var(--tx-action);
  outline-offset: 3px;
}

.language-code {
  font-size: 12px;
  font-weight: 600;
}

.language-chevron {
  color: var(--tx-text-muted);
}

.language-dropdown {
  min-width: 220px;
  padding: 7px;
}

.language-menu-heading {
  padding: 8px 10px 10px;
  color: var(--tx-text-muted);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 1.2px;
  text-transform: uppercase;
}

.language-dropdown :deep(.el-dropdown-menu__item) {
  padding: 10px;
  border-radius: 8px;
  line-height: 1.4;
}

.language-option {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
}

.language-option-code {
  display: grid;
  place-items: center;

  width: 34px;
  height: 34px;

  flex-shrink: 0;

  border-radius: 8px;
  background: var(--tx-surface);
  color: var(--tx-action);

  font-size: 12px;
  font-weight: 700;
}

.language-option-text {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 3px;
}

.language-option-text span {
  color: var(--tx-text-primary);
  font-size: 13px;
  font-weight: 600;
}

.language-option-text small {
  color: var(--tx-text-muted);
  font-size: 11px;
}

.language-dropdown :deep(.language-option-selected) {
  background: var(--tx-surface-hover);
  color: var(--tx-action);
}

.language-check {
  color: var(--tx-action);
}

@media (max-width: 480px) {
  .language-trigger {
    height: 34px;
    padding: 0 7px;
  }

  .language-chevron {
    display: none;
  }
}
</style>