import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router/index.js'
import './assets/main.css'
import './assets/notebook.css'

// 새로고침 뒤 내 정보 복구는 router의 beforeEach에서 합니다.
const app = createApp(App).use(createPinia()).use(router)
app.mount('#app')
