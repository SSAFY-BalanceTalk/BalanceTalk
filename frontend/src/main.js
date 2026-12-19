import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router/index.js'
import './assets/main.css'
import { useAuthStore } from './stores/auth.js'

const app = createApp(App).use(createPinia()).use(router)
useAuthStore().loadMe() // 새로고침해도 토큰으로 내 정보 복구
app.mount('#app')
