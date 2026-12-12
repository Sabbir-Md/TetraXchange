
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
    ).matches
  }),

  getters: {
    resolvedTheme: state => {
      if (state.theme === 'system') {
        return state.systemDark ? 'dark' : 'light'
      }

      return state.theme
    },

    isDark() {
      return this.resolvedTheme === 'dark'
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

    applyTheme() {
      const root = document.documentElement

      root.classList.toggle('dark', this.isDark)
      root.dataset.theme = this.resolvedTheme
      root.style.colorScheme = this.resolvedTheme
    },

      applyLanguage() {
        i18n.global.locale.value = this.language

        document.documentElement.lang = this.language
      },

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
