import axios from 'axios'
import { Toast } from 'vant'

// 根据环境确定API基础URL
const getBaseURL = () => {
  // 检查是否在Capacitor环境中（原生APP）
  if (window.Capacitor) {
    console.log('Capacitor环境检测到')
    
    // 优先使用局域网IP地址，因为测试显示它可以正常工作
    console.log('使用局域网API地址')
    return 'http://192.168.1.199:8081'
  }
  // 在Web浏览器中使用localhost
  console.log('Web浏览器环境检测到，使用localhost API地址')
  return 'http://localhost:8081'
}

const baseURL = getBaseURL()
console.log('API Base URL:', baseURL)

// 创建axios实例
const api = axios.create({
  baseURL: baseURL,
  timeout: 15000, // 增加超时时间
  headers: {
    'Content-Type': 'application/json',
  }
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    console.log('API请求:', config.method?.toUpperCase(), config.baseURL + config.url)
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    console.error('API请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    console.log('API响应成功:', response.config.url, response.status)
    return response
  },
  async error => {
    console.error('API响应错误:', error.config?.url, error.message)
    console.error('错误详情:', error)
    
    // 网络错误处理
    if (error.code === 'NETWORK_ERROR' || error.message.includes('Failed to fetch') || error.message.includes('Network Error')) {
      Toast('网络连接失败，请检查网络设置')
      console.error('网络连接失败，当前API地址:', baseURL)
      // 尝试其他可能的地址
      return tryAlternativeUrls(error.config)
    }
    
    const { response } = error
    
    if (response?.status === 401) {
      // token过期，尝试刷新token
      const refreshToken = localStorage.getItem('refreshToken')
      if (refreshToken) {
        try {
          const refreshResponse = await axios.post(`${baseURL}/api/auth/refresh`, {
            refreshToken: refreshToken
          })
          
          if (refreshResponse.data.success) {
            // 更新token
            localStorage.setItem('token', refreshResponse.data.token)
            localStorage.setItem('refreshToken', refreshResponse.data.refreshToken)
            
            // 重新发送原请求
            const originalRequest = error.config
            originalRequest.headers.Authorization = `Bearer ${refreshResponse.data.token}`
            return api(originalRequest)
          }
        } catch (refreshError) {
          console.error('刷新token失败:', refreshError)
        }
      }
      
      // 刷新失败或没有refreshToken，清除认证信息并跳转到登录页
      localStorage.removeItem('token')
      localStorage.removeItem('refreshToken')
      localStorage.removeItem('user')
      
      // 如果不在登录页，则跳转到登录页
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
      
      Toast('登录已过期，请重新登录')
    } else if (response?.status >= 500) {
      Toast('服务器错误，请稍后重试')
    } else if (response?.status >= 400) {
      Toast(response.data?.message || '请求失败')
    }
    
    return Promise.reject(error)
  }
)

// 尝试备用URL
async function tryAlternativeUrls(config) {
  // 优先尝试可以工作的URL
  const urls = [
    'http://192.168.1.199:8081',
    'http://10.0.2.2:8081',
    'http://localhost:8081'
  ]
  
  for (const url of urls) {
    if (url === baseURL) continue // 跳过当前已失败的URL
    
    try {
      console.log('尝试备用URL:', url)
      const newConfig = { ...config }
      newConfig.baseURL = url
      const response = await api.request(newConfig)
      console.log('备用URL成功:', url)
      Toast('网络连接已恢复')
      // 更新全局baseURL
      api.defaults.baseURL = url
      return response
    } catch (error) {
      console.log('备用URL失败:', url, error.message)
    }
  }
  
  // 所有URL都失败了
  throw new Error('所有API地址都无法连接，请检查网络设置')
}

export default api