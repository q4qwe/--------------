import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import axios from 'axios'

import App from './App.vue'
import router from './router'

// 配置 axios 基础路径
axios.defaults.baseURL = 'http://localhost:8080/api'
axios.defaults.headers.common['Content-Type'] = 'application/json'

// 导入 PWA 注册函数
import { registerSW } from 'virtual:pwa-register'

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.use(ElementPlus)

app.mount('#app')

// 注册 PWA 服务
const updateSW = registerSW({
  onNeedRefresh() {
    if (confirm('有新版本可用，是否更新？')) {
      updateSW()
    }
  },
  onOfflineReady() {
    console.log('应用已准备好离线使用')
  }
})
