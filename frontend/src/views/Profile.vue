<template>
  <div class="page">
    <h1 class="page-title">个人中心</h1>
    
    <div class="card">
      <div class="profile-header">
        <div class="avatar">
          <span>{{ userInitial }}</span>
        </div>
        <div class="profile-info">
          <h3>{{ currentUser?.nickname || currentUser?.username || '用户' }}</h3>
          <p>{{ currentUser?.email || '欢迎使用酒后无忧' }}</p>
        </div>
      </div>
    </div>
    
    <div class="card" v-if="currentUser">
      <h3>个人信息</h3>
      <van-cell-group>
        <van-cell title="用户名" :value="currentUser.username" />
        <van-cell 
          title="昵称" 
          :value="currentUser.nickname || '未设置'" 
          is-link 
          @click="editNickname"
        />
        <van-cell title="邮箱" :value="currentUser.email" />
        <van-cell 
          title="手机号" 
          :value="currentUser.phoneNumber || '未设置'" 
          is-link 
          @click="editPhoneNumber"
        />
        <van-cell title="注册时间" :value="formatDate(currentUser.createdAt)" />
        <van-cell title="上次登录" :value="formatDate(currentUser.lastLoginAt) || '首次登录'" />
      </van-cell-group>
    </div>
    
    <div class="card">
      <h3>应用设置</h3>
      <van-cell-group>
        <van-cell title="关于应用" is-link @click="showAbout" />
      </van-cell-group>
    </div>
    
    <!-- 编辑昵称弹窗 -->
    <van-popup v-model:show="showNicknameDialog" position="center" :style="{ padding: '20px', borderRadius: '8px' }">
      <div class="edit-dialog">
        <h3 style="text-align: center; margin-bottom: 20px;">编辑昵称</h3>
        <van-field
          v-model="editForm.nickname"
          label="昵称"
          placeholder="请输入昵称"
          maxlength="50"
          show-word-limit
        />
        <div class="dialog-buttons">
          <van-button 
            round 
            @click="showNicknameDialog = false"
            style="margin-right: 10px;"
          >
            取消
          </van-button>
          <van-button 
            type="primary" 
            round 
            @click="saveNickname"
            :loading="updateLoading"
          >
            保存
          </van-button>
        </div>
      </div>
    </van-popup>

    <!-- 编辑手机号弹窗 -->
    <van-popup v-model:show="showPhoneDialog" position="center" :style="{ padding: '20px', borderRadius: '8px' }">
      <div class="edit-dialog">
        <h3 style="text-align: center; margin-bottom: 20px;">编辑手机号</h3>
        <van-field
          v-model="editForm.phoneNumber"
          label="手机号"
          placeholder="请输入手机号"
          maxlength="20"
          type="tel"
        />
        <div class="dialog-buttons">
          <van-button 
            round 
            @click="showPhoneDialog = false"
            style="margin-right: 10px;"
          >
            取消
          </van-button>
          <van-button 
            type="primary" 
            round 
            @click="savePhoneNumber"
            :loading="updateLoading"
          >
            保存
          </van-button>
        </div>
      </div>
    </van-popup>

    <!-- 关于应用弹窗 -->
    <van-popup v-model:show="showAboutDialog" position="center" :style="{ padding: '20px', borderRadius: '8px' }">
      <div class="about-content">
        <h3 style="text-align: center; margin-bottom: 20px;">关于应用</h3>
        <div class="contact-info">
          <p>🍻 酒友交流</p>
          <p>🤝 商务合作</p>
          <p style="margin-top: 16px; text-align: center; color: #1989fa;">
            联系QQ: 1010446583
          </p>
        </div>
        <van-button 
          type="primary" 
          block 
          round 
          style="margin-top: 20px;"
          @click="showAboutDialog = false"
        >
          知道了
        </van-button>
      </div>
    </van-popup>
    
    <div class="card">
      <div class="logout-section">
        <van-button
          round
          block
          type="danger"
          @click="handleLogout"
          :loading="logoutLoading"
        >
          退出登录
        </van-button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Toast } from 'vant'
import { useAuth } from '../utils/auth.js'
import api from '../utils/request.js'

export default {
  name: 'Profile',
  setup() {
    const router = useRouter()
    const { logout, currentUser, refreshUserInfo } = useAuth()
    const logoutLoading = ref(false)
    const showAboutDialog = ref(false)
    const showNicknameDialog = ref(false)
    const showPhoneDialog = ref(false)
    const updateLoading = ref(false)
    
    const editForm = reactive({
      nickname: '',
      phoneNumber: ''
    })
    
    const userInfo = reactive({
      name: '',
      email: '',
      phone: ''
    })
    
    // 计算用户头像初始字母
    const userInitial = computed(() => {
      const user = currentUser.value
      if (user?.nickname) {
        return user.nickname.charAt(0).toUpperCase()
      } else if (user?.username) {
        return user.username.charAt(0).toUpperCase()
      }
      return 'U'
    })
    
    // 格式化日期
    const formatDate = (dateString) => {
      if (!dateString) return ''
      const date = new Date(dateString)
      return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }
    
    // 编辑昵称
    const editNickname = () => {
      editForm.nickname = currentUser.value?.nickname || ''
      showNicknameDialog.value = true
    }
    
    // 编辑手机号
    const editPhoneNumber = () => {
      editForm.phoneNumber = currentUser.value?.phoneNumber || ''
      showPhoneDialog.value = true
    }
    
    // 保存昵称
    const saveNickname = async () => {
      try {
        updateLoading.value = true
        
        const response = await api.put('/api/auth/profile', {
          nickname: editForm.nickname
        })
        
        if (response.data.success) {
          // 更新本地用户信息
          await refreshUserInfo()
          Toast.success('昵称更新成功')
          showNicknameDialog.value = false
        } else {
          Toast(response.data.message || '更新失败')
        }
      } catch (error) {
        console.error('更新昵称失败:', error)
        Toast('更新失败，请稍后再试')
      } finally {
        updateLoading.value = false
      }
    }
    
    // 保存手机号
    const savePhoneNumber = async () => {
      try {
        updateLoading.value = true
        
        const response = await api.put('/api/auth/profile', {
          phoneNumber: editForm.phoneNumber
        })
        
        if (response.data.success) {
          // 更新本地用户信息
          await refreshUserInfo()
          Toast.success('手机号更新成功')
          showPhoneDialog.value = false
        } else {
          Toast(response.data.message || '更新失败')
        }
      } catch (error) {
        console.error('更新手机号失败:', error)
        Toast('更新失败，请稍后再试')
      } finally {
        updateLoading.value = false
      }
    }
    
    // 显示关于应用弹窗
    const showAbout = () => {
      showAboutDialog.value = true
    }
    
    // 处理退出登录
    const handleLogout = async () => {
      try {
        logoutLoading.value = true
        
        // 调用登出函数
        logout()
        
        Toast.success('退出登录成功')
        
        // 延迟跳转到登录页
        setTimeout(() => {
          router.push('/login')
        }, 1000)
      } catch (error) {
        console.error('退出登录失败:', error)
        Toast('退出登录失败')
      } finally {
        logoutLoading.value = false
      }
    }
    
    const onSubmit = (values) => {
      console.log('提交的表单数据:', values)
      Toast('保存成功')
    }
    
    return {
      userInfo,
      currentUser,
      userInitial,
      logoutLoading,
      showAboutDialog,
      showNicknameDialog,
      showPhoneDialog,
      updateLoading,
      editForm,
      onSubmit,
      formatDate,
      showAbout,
      handleLogout,
      editNickname,
      editPhoneNumber,
      saveNickname,
      savePhoneNumber
    }
  }
}
</script>

<style scoped>
.profile-header {
  display: flex;
  align-items: center;
  padding: 20px 0;
}

.avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  font-weight: bold;
  margin-right: 16px;
}

.profile-info h3 {
  margin: 0 0 4px 0;
  color: #323233;
  font-size: 18px;
}

.profile-info p {
  margin: 0;
  color: #969799;
  font-size: 14px;
}

.form-buttons {
  margin: 16px;
}

.logout-section {
  padding: 16px 0;
}

.logout-section .van-button {
  margin-top: 8px;
}

.about-content {
  min-width: 280px;
}

.contact-info {
  text-align: center;
  line-height: 1.8;
}

.contact-info p {
  margin: 8px 0;
  font-size: 16px;
  color: #323233;
}

.edit-dialog {
  min-width: 280px;
}

.dialog-buttons {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.dialog-buttons .van-button {
  flex: 1;
  max-width: 100px;
}
</style>