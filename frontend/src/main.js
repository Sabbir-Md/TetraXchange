
import { createApp } from 'vue'
import { createPinia } from 'pinia'

import App from './App.vue'
import router from './router'

// Element Plus
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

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

// Remove previous dark theme
document.documentElement.classList.remove('dark')

// Initialize application
const app = createApp(App)

// Register plugins
app.use(createPinia())
app.use(router)
app.use(ElementPlus)

// Mount application
app.mount('#app')
