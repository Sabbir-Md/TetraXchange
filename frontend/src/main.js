
import { createApp } from 'vue'
import { createPinia } from 'pinia'

import App from './App.vue'
import router from './router'

// Element Plus
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'element-plus/theme-chalk/dark/css-vars.css'

import { usePreferenceStore } from '@/stores/preferenceStore'

// Inter — Application typography
import '@fontsource/inter/400.css'
import '@fontsource/inter/500.css'
import '@fontsource/inter/600.css'
import '@fontsource/inter/700.css'

// Fraunces — Marketing typography
import '@fontsource/fraunces/400.css'
import '@fontsource/fraunces/500.css'
import '@fontsource/fraunces/600.css'
import '@fontsource/fraunces/700.css'

// TetraXchange Design System
import '@/styles/theme.css'
import '@/styles/global.css'
import '@/styles/theme.css'
import '@/styles/dark.css'
import '@/styles/dialogs.css'

import i18n from '@/i18n/index.js'



const app = createApp(App)

const pinia = createPinia()

app.use(pinia)
app.use(i18n)

const preferenceStore = usePreferenceStore(pinia)

preferenceStore.initialize()

app.use(router)
app.use(ElementPlus)

app.mount('#app')
