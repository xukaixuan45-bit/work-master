<template>
  <div class="home-container">
    <!-- 喝酒模式快速启动 -->
    <van-card class="mode-card">
      <template #title>
        <div class="mode-title">🍻 喝酒模式</div>
      </template>
      <template #desc>
        <div class="mode-desc">安全饮酒，智能守护</div>
        <van-button 
          type="primary" 
          size="large" 
          round 
          block 
          @click="showDrinkingModeDialog"
          class="mode-btn"
        >
          开启喝酒模式
        </van-button>
      </template>
    </van-card>

    <!-- 当前活跃会话 -->
    <van-card v-if="activeSession" class="session-card active-session">
      <template #title>
        <div class="session-title">🎯 当前喝酒会话</div>
      </template>
      <template #desc>
        <div class="session-info">
          <p>开始时间: {{ formatTime(activeSession.startTime) }}</p>
          <p>同喝人员: {{ activeSession.companions ? activeSession.companions.join(', ') : '无' }}</p>
          <p>酒类: {{ activeSession.alcoholType }}</p>
          <p>紧急联系人: {{ activeSession.emergencyContact }}</p>
        </div>
        <van-button 
          type="danger" 
          size="large" 
          round 
          block 
          @click="endDrinkingMode"
          class="end-btn"
        >
          结束喝酒模式
        </van-button>
      </template>
    </van-card>

    <!-- 喝酒记忆 -->
    <van-card class="memory-card">
      <template #title>
        <div class="memory-title">📖 喝酒记忆</div>
      </template>
      <template #desc>
        <div class="memory-desc">回忆美好的喝酒时光</div>
        <van-button 
          type="warning" 
          size="large" 
          round 
          block 
          @click="goToMemoryPage"
          class="memory-btn"
        >
          回忆喝酒时光
        </van-button>

      </template>
    </van-card>





    <!-- 喝酒模式设置对话框 -->
    <van-popup 
      v-model:show="drinkingModeDialog" 
      position="bottom" 
      :style="{ height: '100%' }"
      closeable
      close-icon-position="top-right"
    >
      <DrinkingModeForm @start="startDrinkingMode" @cancel="drinkingModeDialog = false" />
    </van-popup>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Toast, Dialog } from 'vant'
import api from '../utils/request.js'
import DrinkingModeForm from '../components/DrinkingModeForm.vue'

export default {
  name: 'Home',
  components: {
    DrinkingModeForm
  },
  setup() {
    const router = useRouter()
    const drinkingModeDialog = ref(false)
    const activeSession = ref(null)
    
    const showDrinkingModeDialog = () => {
      drinkingModeDialog.value = true
    }
    
    const startDrinkingMode = async (modeData) => {
      try {
        const response = await api.post('/api/start-drinking-mode', modeData)
        if (response.data.success) {
          activeSession.value = {
            sessionId: response.data.sessionId,
            startTime: response.data.startTime,
            ...modeData
          }
          drinkingModeDialog.value = false
          Toast.success('喝酒模式已启动')
          
          // 保存会话ID和数据到本地存储
          localStorage.setItem('activeSessionId', response.data.sessionId)
          localStorage.setItem('currentSessionData', JSON.stringify({
            ...modeData,
            sessionId: response.data.sessionId,
            startTime: response.data.startTime
          }))
          
          // 跳转到喝酒会话页面
          router.push({
            name: 'DrinkingSession',
            params: {
              sessionId: response.data.sessionId,
              sessionData: encodeURIComponent(JSON.stringify({
                ...modeData,
                sessionId: response.data.sessionId,
                startTime: response.data.startTime
              }))
            }
          })
          
          // 如果开启了录音，显示提示
          if (response.data.recordingStatus) {
            Toast(response.data.recordingStatus)
          }
        } else {
          Toast.fail(response.data.message)
        }
      } catch (error) {
        Toast.fail('启动失败，请重试')
        console.error('启动错误:', error)
      }
    }
    
    const endDrinkingMode = async () => {
      try {
        const confirmed = await Dialog.confirm({
          title: '结束喝酒模式',
          message: '确认要结束当前喝酒会话吗？'
        })
        
        if (confirmed && activeSession.value) {
          const response = await api.post(`/api/end-drinking-mode/${activeSession.value.sessionId}`)
          if (response.data.success) {
            Toast.success('喝酒模式已结束')
            if (response.data.tomorrowReminder) {
              Toast({
                message: response.data.tomorrowReminder,
                duration: 5000
              })
            }
            activeSession.value = null
            localStorage.removeItem('activeSessionId')
          } else {
            Toast.fail(response.data.message)
          }
        }
      } catch (error) {
        if (error !== 'cancel') {
          Toast.fail('结束失败，请重试')
          console.error('结束错误:', error)
        }
      }
    }
    
    const formatTime = (timeString) => {
      if (!timeString) return '未知'
      return new Date(timeString).toLocaleString('zh-CN')
    }
    
    const goToMemoryPage = () => {
      router.push('/drinking-memory')
    }
    

    

    
    const loadActiveSession = async () => {
      const sessionId = localStorage.getItem('activeSessionId')
      if (sessionId) {
        try {
          const response = await api.get(`/api/drinking-session/${sessionId}`)
          if (response.data.success && response.data.isActive) {
            activeSession.value = response.data
          } else {
            localStorage.removeItem('activeSessionId')
          }
        } catch (error) {
          localStorage.removeItem('activeSessionId')
        }
      }
    }
    
    onMounted(() => {
      loadActiveSession()
    })
    
    return {
      drinkingModeDialog,
      activeSession,
      showDrinkingModeDialog,
      startDrinkingMode,
      endDrinkingMode,
      formatTime,
      goToMemoryPage
    }
  }
}
</script>

<style scoped>
.home-container {
  padding: 16px;
}

.mode-card {
  margin-bottom: 16px;
  border-radius: 12px;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.mode-title {
  font-size: 20px;
  font-weight: bold;
}

.mode-desc {
  font-size: 14px;
  margin: 8px 0 16px 0;
  opacity: 0.9;
}

.mode-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
}

.session-card {
  margin-bottom: 16px;
  border-radius: 12px;
  overflow: hidden;
}

.active-session {
  background: linear-gradient(135deg, #10b981, #059669);
  color: white;
}

.session-title {
  font-size: 18px;
  font-weight: bold;
}

.session-info {
  margin: 8px 0 16px 0;
  line-height: 1.6;
}

.session-info p {
  margin: 4px 0;
  font-size: 14px;
}

.end-btn {
  background: rgba(239, 68, 68, 0.2);
  border: 1px solid rgba(239, 68, 68, 0.3);
  color: white;
}

.memory-card {
  margin-bottom: 16px;
  border-radius: 12px;
  overflow: hidden;
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: white;
}

.memory-title {
  font-size: 20px;
  font-weight: bold;
}

.memory-desc {
  font-size: 14px;
  margin: 8px 0 16px 0;
  opacity: 0.9;
}

.memory-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
}



/* 卡片内容样式 */
:deep(.van-card__content) {
  padding: 16px;
}

:deep(.van-card__title) {
  margin-bottom: 8px;
}

/* 自定义按钮样式 */


/* 响应式设计 */
@media (max-width: 768px) {
  .home-container {
    padding: 15px;
  }
  
  .mode-title,
  .session-title,
  .memory-title {
    font-size: 20px;
  }
  
  .mode-desc,
  .memory-desc {
    font-size: 14px;
  }
}

:deep(.van-button--large) {
  height: 44px;
  font-size: 16px;
}
</style>