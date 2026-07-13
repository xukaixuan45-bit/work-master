<template>
  <div id="app">
    <!-- 导航栏 -->
    <van-nav-bar 
      v-if="!isDrinkingSession && !isLoginPage" 
      title="酒后无忧" 
      fixed 
    />
    
    <!-- 主要内容区域 -->
    <div class="content" :class="{ 'no-navbar': isDrinkingSession || isLoginPage }">
      <router-view />
    </div>
    
    <!-- 底部标签栏 -->
    <van-tabbar v-if="!isLoginPage" v-model="activeTab" @change="onTabChange" fixed>
      <van-tabbar-item icon="calculator-o">喝酒模式</van-tabbar-item>
      <van-tabbar-item icon="records">喝酒记忆</van-tabbar-item>
      <van-tabbar-item icon="user-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script>
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'

export default {
  name: 'App',
  setup() {
    const activeTab = ref(0)
    const router = useRouter()
    const route = useRoute()
    
    // 检查是否在喝酒模式页面
    const isDrinkingSession = computed(() => {
      return route.name === 'DrinkingSession' || route.path.includes('/drinking-session')
    })
    
    // 检查是否在登录页面
    const isLoginPage = computed(() => {
      return route.path === '/login'
    })
    
    // 根据当前路由设置活跃标签
    const updateActiveTab = () => {
      if (route.path === '/' || isDrinkingSession.value) {
        activeTab.value = 0 // 喝酒模式
      } else if (route.path === '/drinking-memory') {
        activeTab.value = 1 // 喝酒记忆
      } else if (route.path === '/profile') {
        activeTab.value = 2 // 我的
      }
    }
    
    // 监听路由变化
    watch(route, updateActiveTab, { immediate: true })
    
    const onTabChange = (index) => {
      // 检查是否有活跃的喝酒会话
      const activeSessionId = localStorage.getItem('activeSessionId')
      const currentSessionData = localStorage.getItem('currentSessionData')
      
      if (index === 0) {
        if (activeSessionId && currentSessionData) {
          // 如果有活跃会话，跳转到喝酒会话页面
          router.push(`/drinking-session/${activeSessionId}`)
        } else {
          // 没有活跃会话，跳转到主页
          router.push('/')
        }
      } else if (index === 1) {
        router.push('/drinking-memory')
      } else if (index === 2) {
        router.push('/profile')
      }
    }
    
    return {
      activeTab,
      onTabChange,
      isDrinkingSession,
      isLoginPage,
      updateActiveTab
    }
  }
}
</script>

<style>
body {
  margin: 0;
  padding: 0;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
}

#app {
  height: 100vh;
}

.content {
  padding-top: 46px;
  padding-bottom: 50px;
  min-height: calc(100vh - 96px);
  background: linear-gradient(to bottom, rgba(255,255,255,0.1) 0%, #f7f8fa 10%);
}

.content.no-navbar {
  padding-top: 0;
  min-height: calc(100vh - 50px);
}
</style>