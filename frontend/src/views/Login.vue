<template>
  <div class="login-container">
    <div class="login-header">
      <van-nav-bar title="登录 / 注册" left-arrow @click-left="$router.back()" />
    </div>
    
    <div class="login-content">
      <div class="logo-section">
        <h1>酒后无忧</h1>
        <p>安全饮酒，守护健康</p>
      </div>
      
      <van-tabs v-model:active="activeTab" class="auth-tabs">
        <!-- 登录Tab -->
        <van-tab title="登录">
          <van-form @submit="handleLogin" class="auth-form">
            <van-field
              v-model="loginForm.username"
              name="username"
              label="用户名"
              placeholder="请输入用户名"
              :rules="[{ required: true, message: '请输入用户名' }]"
            />
            <van-field
              v-model="loginForm.password"
              type="password"
              name="password"
              label="密码"
              placeholder="请输入密码"
              :rules="[{ required: true, message: '请输入密码' }]"
            />
            <div class="form-footer">
              <van-button
                round
                block
                type="primary"
                native-type="submit"
                :loading="loginLoading"
                loading-text="登录中..."
              >
                登录
              </van-button>
            </div>
          </van-form>
        </van-tab>
        
        <!-- 注册Tab -->
        <van-tab title="注册">
          <van-form @submit="handleRegister" class="auth-form">
            <van-field
              v-model="registerForm.username"
              name="username"
              label="用户名"
              placeholder="3-20个字符"
              :rules="[
                { required: true, message: '请输入用户名' },
                { min: 3, max: 20, message: '用户名长度为3-20个字符' }
              ]"
            />
            <van-field
              v-model="registerForm.email"
              name="email"
              label="邮箱"
              placeholder="请输入邮箱"
              :rules="[
                { required: true, message: '请输入邮箱' },
                { pattern: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, message: '邮箱格式不正确' }
              ]"
            />
            <van-field
              v-model="registerForm.password"
              type="password"
              name="password"
              label="密码"
              placeholder="6-20个字符"
              :rules="[
                { required: true, message: '请输入密码' },
                { min: 6, max: 20, message: '密码长度为6-20个字符' }
              ]"
            />
            <van-field
              v-model="registerForm.confirmPassword"
              type="password"
              name="confirmPassword"
              label="确认密码"
              placeholder="请再次输入密码"
              :rules="[
                { required: true, message: '请确认密码' },
                { validator: validateConfirmPassword }
              ]"
            />
            <van-field
              v-model="registerForm.nickname"
              name="nickname"
              label="昵称"
              placeholder="请输入昵称（可选）"
            />
            <van-field
              v-model="registerForm.phoneNumber"
              name="phoneNumber"
              label="手机号"
              placeholder="请输入手机号（可选）"
            />
            <div class="form-footer">
              <van-button
                round
                block
                type="primary"
                native-type="submit"
                :loading="registerLoading"
                loading-text="注册中..."
              >
                注册
              </van-button>
            </div>
          </van-form>
        </van-tab>
      </van-tabs>
      

    </div>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { Toast } from 'vant'
import { useAuth } from '../utils/auth.js'
import api from '../utils/request.js'

export default {
  name: 'Login',
  setup() {
    const router = useRouter()
    const { login } = useAuth()
    const activeTab = ref(0)
    const loginLoading = ref(false)
    const registerLoading = ref(false)
    
    const loginForm = reactive({
      username: '',
      password: ''
    })
    
    const registerForm = reactive({
      username: '',
      email: '',
      password: '',
      confirmPassword: '',
      nickname: '',
      phoneNumber: ''
    })
    
    // 验证确认密码
    const validateConfirmPassword = (val) => {
      if (val !== registerForm.password) {
        return '两次输入的密码不一致'
      }
      return true
    }
    
    // 处理登录
    const handleLogin = async () => {
      try {
        loginLoading.value = true
        
        const response = await api.post('/api/auth/login', {
          username: loginForm.username,
          password: loginForm.password
        })
        
        if (response.data.success) {
          // 使用认证状态管理
          const { login } = useAuth()
          login(
            response.data.user,
            response.data.token,
            response.data.refreshToken
          )
          
          Toast.success('登录成功')
          
          // 跳转到主页
          setTimeout(() => {
            router.push('/')
          }, 1000)
        } else {
          Toast(response.data.message || '登录失败')
        }
      } catch (error) {
        console.error('登录错误:', error)
        Toast('登录失败，请检查用户名和密码')
      } finally {
        loginLoading.value = false
      }
    }
    
    // 处理注册
    const handleRegister = async () => {
      try {
        registerLoading.value = true
        
        // 构建请求数据，过滤空值
        const requestData = {
          username: registerForm.username,
          email: registerForm.email,
          password: registerForm.password
        }
        
        // 只在有值时添加可选字段
        if (registerForm.nickname && registerForm.nickname.trim()) {
          requestData.nickname = registerForm.nickname.trim()
        }
        
        if (registerForm.phoneNumber && registerForm.phoneNumber.trim()) {
          requestData.phoneNumber = registerForm.phoneNumber.trim()
        }
        
        console.log('发送注册请求:', requestData)
        
        const response = await api.post('/api/auth/register', requestData)
        
        if (response.data.success) {
          // 使用认证状态管理
          const { login } = useAuth()
          login(
            response.data.user,
            response.data.token,
            response.data.refreshToken
          )
          
          Toast.success('注册成功')
          
          // 跳转到主页
          setTimeout(() => {
            router.push('/')
          }, 1000)
        } else {
          Toast(response.data.message || '注册失败')
        }
      } catch (error) {
        console.error('注册错误:', error)
        console.error('响应数据:', error.response?.data)
        
        // 显示具体的错误信息
        if (error.response?.data?.message) {
          Toast(error.response.data.message)
        } else {
          Toast('注册失败，请检查输入信息')
        }
      } finally {
        registerLoading.value = false
      }
    }
    

    
    return {
      activeTab,
      loginForm,
      registerForm,
      loginLoading,
      registerLoading,
      validateConfirmPassword,
      handleLogin,
      handleRegister,

    }
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-header {
  position: relative;
  z-index: 1000;
}

.login-content {
  padding: 0 20px 20px;
}

.logo-section {
  text-align: center;
  padding: 40px 0;
  color: white;
}

.logo-section h1 {
  font-size: 32px;
  font-weight: bold;
  margin: 0 0 10px 0;
  text-shadow: 0 2px 4px rgba(0,0,0,0.3);
}

.logo-section p {
  font-size: 16px;
  margin: 0;
  opacity: 0.9;
}

.auth-tabs {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0,0,0,0.1);
}

.auth-form {
  padding: 20px;
}

.form-footer {
  margin-top: 30px;
}

:deep(.van-tabs__nav) {
  background: transparent;
}

:deep(.van-tab) {
  color: #666;
  font-weight: 500;
}

:deep(.van-tab--active) {
  color: #1989fa;
  font-weight: 600;
}

:deep(.van-tabs__line) {
  background: #1989fa;
}

:deep(.van-field__label) {
  width: 80px;
  color: #333;
  font-weight: 500;
}

:deep(.van-button--primary) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
}

:deep(.van-nav-bar) {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
}

:deep(.van-nav-bar__title) {
  color: white;
  font-weight: 600;
}

:deep(.van-icon) {
  color: white;
}
</style>