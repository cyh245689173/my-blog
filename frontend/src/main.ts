import { createPinia } from 'pinia'
import { createApp } from 'vue'

import 'highlight.js/styles/github-dark.css'
import './styles/main.css'

import App from './App.vue'
import { setUnauthorizedHandler } from './api/http'
import router from './router'
import { useAuthStore } from './stores/auth'

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(router)

// 任意接口返回 40100（登录接口除外）：清理登录态并跳转登录页
setUnauthorizedHandler(() => {
  const authStore = useAuthStore(pinia)
  authStore.logout()
  const current = router.currentRoute.value
  if (current.name !== 'admin-login') {
    router.push({ name: 'admin-login', query: { redirect: current.fullPath } })
  }
})

app.mount('#app')
