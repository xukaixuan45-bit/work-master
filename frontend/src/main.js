import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import './style.css'
import { useAuth } from './utils/auth.js'

// Vant UI库 (Vant 3 新语法)
import Vant from 'vant'
import 'vant/lib/index.css'

// 路由配置
import Home from './views/Home.vue'
import About from './views/About.vue'
import Profile from './views/Profile.vue'
import DrinkingSession from './views/DrinkingSession.vue'
import DrinkingMemory from './views/DrinkingMemory.vue'
import Login from './views/Login.vue'



const routes = [
  { path: '/', component: Home, meta: { requiresAuth: true } },
  { path: '/about', component: About, meta: { requiresAuth: true } },
  { path: '/profile', component: Profile, meta: { requiresAuth: true } },
  { 
    path: '/drinking-session/:sessionId?', 
    name: 'DrinkingSession',
    component: DrinkingSession,
    meta: { requiresAuth: true }
  },
  { 
    path: '/drinking-memory', 
    name: 'DrinkingMemory',
    component: DrinkingMemory,
    meta: { requiresAuth: true }
  },

  { 
    path: '/login', 
    name: 'Login',
    component: Login,
    meta: { requiresAuth: false }
  },

]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const { isLoggedIn } = useAuth()
  
  if (to.meta.requiresAuth && !isLoggedIn.value) {
    next('/login')
  } else if (to.path === '/login' && isLoggedIn.value) {
    next('/')
  } else {
    next()
  }
})

const app = createApp(App)

// 初始化认证状态
const { initAuth } = useAuth()
initAuth()

// 注册Vant组件
app.use(Vant)

app.use(router)
app.mount('#app')