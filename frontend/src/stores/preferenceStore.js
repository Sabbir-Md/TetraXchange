
import { defineStore } from 'pinia'
import i18n from '@/i18n/index.js'

const STORAGE_KEY = 'tetraxchange.preferences'

const VALID_THEMES = ['light', 'dark', 'system']
const VALID_LANGUAGES = ['en', 'zh-CN']

function readPreferences() {
  try {
    const saved = JSON.parse(
      localStorage.getItem(STORAGE_KEY) || '{}'
    ) || {}

    return {
      theme: VALID_THEMES.includes(saved.theme)
        ? saved.theme
        : 'light',

      language: VALID_LANGUAGES.includes(saved.language)
        ? saved.language
        : 'en'
    }
  } catch {
    return {
      theme: 'light',
      language: 'en'
    }
  }
}

let systemMediaQuery = null
let systemThemeListener = null

export const usePreferenceStore = defineStore('preferences', {

  state: () => ({
    ...readPreferences(),

    systemDark: window.matchMedia(
      '(prefers-color-scheme: dark)'
    ).matches,

    // Temporary route-based theme override.
    // Never saved to localStorage.
    forceLightTheme: false
  }),

  getters: {

    // User's actual preferred theme
    resolvedTheme: state => {
      if (state.theme === 'system') {
        return state.systemDark ? 'dark' : 'light'
      }

      return state.theme
    },

    // Theme currently displayed by the application
    effectiveTheme() {
      return this.forceLightTheme
        ? 'light'
        : this.resolvedTheme
    },

    isDark() {
      return this.effectiveTheme === 'dark'
    },

    isChinese: state => state.language === 'zh-CN'
  },

  actions: {

    initialize() {
      this.dispose()

      systemMediaQuery = window.matchMedia(
        '(prefers-color-scheme: dark)'
      )

      this.systemDark = systemMediaQuery.matches

      systemThemeListener = event => {
        this.systemDark = event.matches
        this.applyTheme()
      }

      systemMediaQuery.addEventListener(
        'change',
        systemThemeListener
      )

      this.applyTheme()
      this.applyLanguage()
    },

    // ========================================
    // ROUTE-BASED THEME OVERRIDE
    // ========================================

    setForceLightTheme(enabled) {
      this.forceLightTheme = Boolean(enabled)

      this.applyTheme()
    },

    // ========================================
    // USER THEME PREFERENCES
    // ========================================

    setTheme(theme) {
      if (!VALID_THEMES.includes(theme)) return

      this.theme = theme

      this.applyTheme()
      this.persist()
    },

    setLanguage(language) {
      if (!VALID_LANGUAGES.includes(language)) return

      this.language = language

      this.applyLanguage()
      this.persist()
    },

    // ========================================
    // APPLY EFFECTIVE THEME
    // ========================================

    applyTheme() {
      const root = document.documentElement
      const theme = this.effectiveTheme

      root.classList.toggle(
        'dark',
        theme === 'dark'
      )

      root.dataset.theme = theme
      root.style.colorScheme = theme
    },

    applyLanguage() {
      i18n.global.locale.value = this.language

      document.documentElement.lang = this.language
    },

    // ========================================
    // SAVE USER PREFERENCES
    // ========================================

    persist() {
      try {
        localStorage.setItem(
          STORAGE_KEY,
          JSON.stringify({
            theme: this.theme,
            language: this.language
          })
        )
      } catch {
        // Preferences remain available in memory
        // when browser storage is unavailable.
      }
    },

    resetPreferences() {
      this.theme = 'light'
      this.language = 'en'

      this.applyTheme()
      this.applyLanguage()
      this.persist()
    },

    dispose() {
      if (systemMediaQuery && systemThemeListener) {
        systemMediaQuery.removeEventListener(
          'change',
          systemThemeListener
        )
      }

      systemMediaQuery = null
      systemThemeListener = null
    }
  }
})
