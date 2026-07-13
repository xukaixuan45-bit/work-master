import { reactive, computed } from 'vue'
import api from './request.js'

// 认证状态管理
const authState = reactive({
  user: null,
  token: null,
  refreshToken: null,
  isAuthenticated: false
})

// 初始化认证状态
const initAuth = () => {
  const token = localStorage.getItem('token')
  const user = localStorage.getItem('user')
  const refreshToken = localStorage.getItem('refreshToken')
  
  if (token && user) {
    authState.token = token
    authState.user = JSON.parse(user)
    authState.refreshToken = refreshToken
    authState.isAuthenticated = true
  }
}

// 登录
const login = (userData, token, refreshToken) => {
  authState.user = userData
  authState.token = token
  authState.refreshToken = refreshToken
  authState.isAuthenticated = true
  
  localStorage.setItem('token', token)
  localStorage.setItem('refreshToken', refreshToken)
  localStorage.setItem('user', JSON.stringify(userData))
}

// 登出
const logout = () => {
  authState.user = null
  authState.token = null
  authState.refreshToken = null
  authState.isAuthenticated = false
  
  localStorage.removeItem('token')
  localStorage.removeItem('refreshToken')
  localStorage.removeItem('user')
  localStorage.removeItem('activeSessionId')
  localStorage.removeItem('currentSessionData')
}

// 更新用户信息
const updateUser = (userData) => {
  authState.user = userData
  localStorage.setItem('user', JSON.stringify(userData))
}

// 检查是否已登录
const isLoggedIn = computed(() => {
  return authState.isAuthenticated && authState.token
})

// 获取当前用户
const currentUser = computed(() => {
  return authState.user
})

// 刷新用户信息
const refreshUserInfo = async () => {
  try {
    const response = await api.get('/api/auth/me')
    if (response.data.success) {
      updateUser(response.data.user)
      return response.data.user
    }
  } catch (error) {
    console.error('刷新用户信息失败:', error)
    // 如果刷新失败，可能是token过期，执行登出
    if (error.response?.status === 401) {
      logout()
    }
    throw error
  }
}

// 验证token是否有效
const isTokenValid = () => {
  const token = authState.token
  if (!token) return false
  
  try {
    // 简单的token过期检查（这里可以根据实际情况进行更复杂的验证）
    const payload = JSON.parse(atob(token.split('.')[1]))
    const currentTime = Date.now() / 1000
    return payload.exp > currentTime
  } catch (error) {
    return false
  }
}

// 导出认证相关功能
export const useAuth = () => {
  return {
    // 状态
    authState,
    isLoggedIn,
    currentUser,
    
    // 方法
    initAuth,
    login,
    logout,
    updateUser,
    refreshUserInfo,
    isTokenValid
  }
}