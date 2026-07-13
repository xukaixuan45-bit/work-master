<template>
  <div class="drinking-session">
    <!-- 雨天玻璃窗动画背景 -->
    <canvas 
      ref="rainCanvas" 
      class="rain-canvas"
      @click="createRipple"
      @touchstart="handleTouch"
    ></canvas>
    
    <!-- 玻璃质感覆盖层 -->
    <div class="glass-overlay"></div>
    
    <!-- 顶部弹幕提醒 -->
    <div v-if="sessionData.tomorrowTasks" class="barrage-container">
      <div class="barrage-text" :class="{ 'barrage-animate': showBarrage }">
        💡 明天重要事项提醒：{{ sessionData.tomorrowTasks }} 请注意饮酒适量哦！
      </div>
    </div>
    
    <!-- 前景长桌 -->
    <div class="table-foreground">
      <!-- 桌面 -->
      <div class="table-surface">
        <!-- 桌上的物品 -->
        <div class="table-items">
          <!-- 根据酒类别动态显示不同物品 -->
          <template v-for="alcoholType in getSelectedAlcoholTypes()" :key="alcoholType">
            
            <!-- 啤酒套装 -->
            <div v-if="alcoholType === '啤酒'" class="beer-set">
              <div class="beer-bottle">
                <div class="beer-bottle-body"></div>
                <div class="beer-bottle-neck"></div>
                <div class="beer-label"></div>
                <div class="beer-cap"></div>
              </div>
              <div class="beer-glass">
                <div class="beer-glass-base"></div>
                <div class="beer-glass-body"></div>
                <div class="beer-foam"></div>
                <div class="beer-liquid"></div>
              </div>
            </div>

            <!-- 白酒套装 (新版) -->
            <div v-if="alcoholType === '白酒'" class="baijiu-set">
              <div class="baijiu-bottle">
                <div class="baijiu-cap"></div>
                <div class="baijiu-neck"></div>
                <div class="baijiu-body"></div>
                <div class="baijiu-ribbon"></div>
                <div class="baijiu-label"></div>
              </div>
              <div class="baijiu-cup">
                <div class="baijiu-cup-body"></div>
                <div class="baijiu-liquid"></div>
              </div>
            </div>

            <!-- 洋酒套装 -->
            <div v-if="alcoholType === '洋酒'" class="whiskey-set">
              <div class="whiskey-bottle">
                <div class="whiskey-bottle-body"></div>
                <div class="whiskey-bottle-neck"></div>
                <div class="whiskey-label"></div>
              </div>
              <div class="whiskey-glass">
                <div class="whiskey-glass-base"></div>
                <div class="whiskey-glass-body"></div>
                <div class="whiskey-liquid"></div>
                <div class="ice-cubes"></div>
              </div>
            </div>

            <!-- 红酒套装 -->
            <div v-if="alcoholType === '红酒'" class="wine-set">
              <div class="wine-bottle">
                <div class="wine-bottle-body"></div>
                <div class="wine-bottle-neck"></div>
                <div class="wine-label"></div>
              </div>
              <div class="wine-glass">
                <div class="wine-glass-base"></div>
                <div class="wine-glass-bowl"></div>
                <div class="wine-liquid"></div>
              </div>
            </div>

          </template>
          
          <!-- 手机（始终显示） -->
          <div class="phone">
            <div class="phone-screen"></div>
          </div>
          
          <!-- 装饰物（始终显示） -->
          <div class="table-decoration">
            <div class="lighter"></div>
            <div class="cigarette-box"></div>
          </div>
        </div>
      </div>
      
      <!-- 桌子边缘阴影 -->
      <div class="table-shadow"></div>
    </div>
    
    <!-- 顶部倒计时 -->
    <div class="countdown-header">
      <!-- 左上角结束按钮 -->
      <div class="end-icon" @click="endSession">
        <van-icon name="cross" size="24" />
      </div>
      
      <!-- 右上角酒单按钮 -->
      <div class="menu-icon" @click="showWineMenu = true">
        <van-icon name="orders-o" size="20" />
        <span class="menu-text">酒单</span>
      </div>
      
      <!-- 上人按钮 -->
      <div class="add-person-btn" @click="showAddPersonDialog = true">
        <van-icon name="add-o" size="20" />
        <span>上人</span>
      </div>
      

      
      <div class="countdown-title">🍻 喝酒模式进行中</div>
      <!-- 延时按钮 -->
      <div class="delay-button-top">
        <div class="delay-btn" @click="showDelayDialog = true">
          <van-icon name="clock-o" size="16" />
          <span>推迟</span>
        </div>
      </div>
      
      <div class="countdown-display">
        <div class="countdown-text">距离结束还有</div>
        <div class="countdown-time">
          <span class="time-unit">
            <span class="time-number">{{ timeLeft.hours }}</span>
            <span class="time-label">小时</span>
          </span>
          <span class="time-unit">
            <span class="time-number">{{ timeLeft.minutes }}</span>
            <span class="time-label">分钟</span>
          </span>
          <span class="time-unit">
            <span class="time-number">{{ timeLeft.seconds }}</span>
            <span class="time-label">秒</span>
          </span>
        </div>
      </div>
    </div>





    <!-- 时间到达提醒 -->
    <van-dialog
      v-model:show="showTimeUpDialog"
      title="⏰ 喝酒时间到了"
      message="您设定的喝酒时间已到，建议结束饮酒。"
      show-cancel-button
      cancel-button-text="推迟"
      confirm-button-text="立即结束"
      @confirm="confirmEndSession"
      @cancel="handleTimeUpDelay"
      @close="stopAlarm"
    />

    <!-- 提前结束确认弹窗 -->
    <van-dialog
      v-model:show="showEndConfirmDialog"
      title="🚨 提前结束喝酒模式"
      show-cancel-button
      cancel-button-text="取消"
      confirm-button-text="确认结束"
      @confirm="validateSoberInput"
      @cancel="cancelEndSession"
    >
      <div class="end-confirm-content">
        <p class="warning-text">为了您的安全，请输入以下文字确认您的状态：</p>
        <div class="input-section">
          <p class="target-text">"我没喝醉"</p>
          <van-field
            v-model="soberInputText"
            placeholder="请输入上方文字"
            :border="false"
            class="sober-input"
            @input="onSoberInputChange"
          />
          <p v-if="inputError" class="error-text">{{ inputError }}</p>
        </div>
      </div>
    </van-dialog>

    <!-- 延时确认弹窗 -->
    <van-dialog
      v-model:show="showDelayConfirmDialog"
      title="⏰ 推迟结束时间"
      show-cancel-button
      cancel-button-text="取消"
      confirm-button-text="确认推迟"
      @confirm="validateDelayInput"
      @cancel="cancelDelayConfirm"
    >
      <div class="end-confirm-content">
        <p class="warning-text">为了您的安全，请输入以下文字确认您的状态：</p>
        <div class="input-section">
          <p class="target-text">"我没喝醉"</p>
          <van-field
            v-model="soberInputText"
            placeholder="请输入上方文字"
            :border="false"
            class="sober-input"
            @input="onSoberInputChange"
          />
          <p v-if="inputError" class="error-text">{{ inputError }}</p>
        </div>
      </div>
    </van-dialog>

    <!-- 酒单弹窗 -->
    <van-popup 
      v-model:show="showWineMenu" 
      position="bottom" 
      round 
      :style="{ height: '60%' }"
      closeable
      close-icon-position="top-right"
    >
      <div class="wine-menu">
        <div class="wine-menu-header">
          <h3>🍷 酒单管理</h3>
          <p>选择您正在饮用的酒类</p>
        </div>
        
        <div class="wine-menu-content">
          <!-- 当前选择的酒类 -->
          <div class="current-selection">
            <h4>当前选择</h4>
            <div class="selected-wines">
              <van-tag 
                v-for="wine in sessionData.selectedAlcoholTypes" 
                :key="wine"
                type="primary"
                size="large"
                class="wine-tag"
              >
                {{ wine }}
              </van-tag>
              <van-tag v-if="sessionData.selectedAlcoholTypes?.length === 0" type="default">
                暂无选择
              </van-tag>
            </div>
          </div>

          <!-- 酒类选择 -->
          <div class="wine-selection">
            <h4>选择酒类 (可多选)</h4>
            <div class="wine-options">
              <div 
                v-for="alcoholType in availableAlcoholTypes" 
                :key="alcoholType"
                class="wine-option"
                :class="{ active: tempSelectedTypes.includes(alcoholType) }"
                @click="toggleWineType(alcoholType)"
              >
                <span class="wine-name">{{ alcoholType }}</span>
                <van-icon 
                  v-if="tempSelectedTypes.includes(alcoholType)" 
                  name="success" 
                  class="check-icon" 
                />
              </div>
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="wine-menu-actions">
            <van-button 
              @click="cancelWineSelection" 
              size="large" 
              round
              class="cancel-btn"
            >
              取消
            </van-button>
            <van-button 
              @click="confirmWineSelection" 
              type="primary" 
              size="large" 
              round
              class="confirm-btn"
            >
              确认修改
            </van-button>
          </div>
        </div>
      </div>
    </van-popup>

    <!-- 延时弹窗 -->
    <van-popup 
      v-model:show="showDelayDialog" 
      position="bottom" 
      round 
      :style="{ height: '50%' }"
      closeable
      close-icon-position="top-right"
    >
      <div class="delay-dialog">
        <div class="delay-header">
          <h3>⏰ 推迟喝酒时间</h3>
          <p>选择要推迟的时间</p>
        </div>
        
        <div class="delay-content">
          <!-- 当前结束时间 -->
          <div class="current-end-time">
            <h4>当前结束时间</h4>
            <div class="end-time-display">
              {{ formatTime(sessionData.endReminderTime) }}
            </div>
          </div>

          <!-- 延时选项 -->
          <div class="delay-options">
            <h4>选择推迟时间</h4>
            <div class="delay-option-grid">
              <div 
                v-for="option in delayOptions" 
                :key="option.value"
                class="delay-option"
                :class="{ active: selectedDelayOption === option.value }"
                @click="selectDelayOption(option.value)"
              >
                <div class="delay-icon">{{ option.icon }}</div>
                <div class="delay-text">{{ option.label }}</div>
                <div class="delay-time">+{{ option.display }}</div>
              </div>
            </div>
          </div>

          <!-- 新的结束时间预览 -->
          <div v-if="selectedDelayOption" class="new-end-time">
            <h4>推迟后结束时间</h4>
            <div class="new-time-display">
              {{ getNewEndTime() }}
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="delay-actions">
            <van-button 
              @click="cancelDelay" 
              size="large" 
              round
              class="cancel-btn"
            >
              取消
            </van-button>
            <van-button 
              @click="confirmDelay" 
              type="primary" 
              size="large" 
              round
              class="confirm-btn"
              :disabled="!selectedDelayOption"
            >
              确认推迟
            </van-button>
          </div>
        </div>
      </div>
    </van-popup>

    <!-- 上人弹窗 -->
    <van-popup 
      v-model:show="showAddPersonDialog" 
      position="bottom" 
      round 
      :style="{ height: '70%' }"
      closeable
      close-icon-position="top-right"
    >
      <div class="add-person-dialog">
        <div class="add-person-header">
          <h3>👥 添加同喝人员</h3>
          <p>添加新的同喝人员到当前会话</p>
        </div>
        
        <div class="add-person-content">
          <!-- 当前同喝人员列表 -->
          <div class="current-companions">
            <h4>当前同喝人员</h4>
            <div class="companions-list">
              <van-tag 
                v-for="(companion, index) in sessionData.companions" 
                :key="index"
                type="primary"
                size="large"
                class="companion-tag"
                closeable
                @close="removeCompanion(index)"
              >
                {{ companion }}
              </van-tag>
              <van-tag v-if="!sessionData.companions || sessionData.companions.length === 0" type="default">
                暂无同喝人员
              </van-tag>
            </div>
          </div>

          <!-- 添加新人员 -->
          <div class="add-new-person">
            <h4>添加新人员</h4>
            <van-field
              v-model="newPersonName"
              placeholder="请输入新人员姓名"
              clearable
              :border="false"
              class="person-input"
              @keyup.enter="addNewPerson"
            >
              <template #button>
                <van-button 
                  size="small" 
                  type="primary" 
                  @click="addNewPerson"
                  :disabled="!newPersonName.trim()"
                  class="add-btn"
                >
                  添加
                </van-button>
              </template>
            </van-field>
          </div>

          <!-- 快速添加常用人员 -->
          <div class="quick-add-section">
            <h4>快速添加</h4>
            <div class="quick-add-options">
              <div 
                v-for="person in quickAddPersons" 
                :key="person"
                class="quick-add-item"
                @click="quickAddPerson(person)"
              >
                <van-icon name="add-o" />
                <span>{{ person }}</span>
              </div>
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="add-person-actions">
            <van-button 
              @click="closeAddPersonDialog" 
              size="large" 
              round
              class="cancel-btn"
            >
              关闭
            </van-button>
            <van-button 
              @click="saveCompanions" 
              type="primary" 
              size="large" 
              round
              class="save-btn"
            >
              保存更改
            </van-button>
          </div>
        </div>
      </div>
    </van-popup>


  </div>
</template>

<script>
import { ref, reactive, onMounted, onUnmounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Dialog, Toast } from 'vant'
import api from '../utils/request.js'
import { scheduleMusicReminder, cancelAllMusicReminders, scheduleSimpleNotification } from '@/utils/backgroundMusic.js'

export default {
  name: 'DrinkingSession',
  setup() {
    const router = useRouter()
    const route = useRoute()
    
    const sessionData = reactive({})
    const timeLeft = reactive({
      hours: '00',
      minutes: '00',
      seconds: '00'
    })
    
    const showTimeUpDialog = ref(false)
    const showWineMenu = ref(false)
    const showEndConfirmDialog = ref(false)
    const showAddPersonDialog = ref(false)
    const showDelayDialog = ref(false)
    const showDelayConfirmDialog = ref(false)

    const rainCanvas = ref(null)
    let countdownTimer = null
    let endTime = null
    
    // 响铃提醒相关变量
    let audioContext = null
    let alarmInterval = null
    let notificationPermission = 'default'
    let alarmAudio = null  // 添加音频对象变量
    
    // 弹幕相关变量
    const showBarrage = ref(false)
    let barrageTimer = null
    
    // 酒单相关数据
    const availableAlcoholTypes = ref([])
    const tempSelectedTypes = ref([])
    
    // 提前结束验证相关数据
    const soberInputText = ref('')
    const inputError = ref('')
    const targetText = '我没喝醉'
    
    // 上人功能相关数据
    const newPersonName = ref('')
    const quickAddPersons = ref(['小王', '小李', '小张', '小刘', '老板', '同事'])
    
    // 延时功能相关数据
    const selectedDelayOption = ref(null)
    const delayOptions = ref([
      { value: 15, label: '15分钟', display: '15分钟', icon: '⏱️' },
      { value: 30, label: '30分钟', display: '30分钟', icon: '⏰' },
      { value: 60, label: '1小时', display: '1小时', icon: '🕐' },
      { value: 120, label: '2小时', display: '2小时', icon: '🕑' },
      { value: 180, label: '3小时', display: '3小时', icon: '🕒' },
      { value: 300, label: '5小时', display: '5小时', icon: '🕔' }
    ])
    
    // 雨滴动画相关变量
    let canvas = null
    let ctx = null
    let animationId = null
    let raindrops = []
    let waterDrops = []
    let ripples = []

    // 初始化音频上下文和通知权限
    const initAlarmSystem = async () => {
      // 初始化 Web Audio API
      try {
        audioContext = new (window.AudioContext || window.webkitAudioContext)()
      } catch (error) {
        console.warn('Web Audio API 不支持:', error)
      }

      // 请求通知权限
      if ('Notification' in window) {
        notificationPermission = await Notification.requestPermission()
      }
      
      // 预加载音频文件
      try {
        // 使用import方式导入音频文件，确保Vite正确处理
        const audioUrl = new URL('@/music/酒后无忧.mp3', import.meta.url).href
        alarmAudio = new Audio(audioUrl)
        alarmAudio.preload = 'auto'
        // 测试音频文件是否存在
        alarmAudio.addEventListener('error', (e) => {
          console.warn('音频文件加载错误:', e)
          console.warn('音频URL:', audioUrl)
          // 如果音频加载失败，使用程序化声音
          if (!alarmAudio) {
            createFallbackAlarmSound()
          }
        })
      } catch (error) {
        console.warn('音频文件加载失败:', error)
      }
    }

    // 播放提示音（使用音频文件）
    const createAlarmSound = () => {
      if (alarmAudio) {
        // 重置音频并播放
        alarmAudio.currentTime = 0
        alarmAudio.play().catch(error => {
          console.warn('音频播放失败:', error)
          // 如果音频播放失败，回退到原来的程序化声音
          createFallbackAlarmSound()
        })
      } else {
        // 如果没有音频文件，使用原来的程序化声音
        createFallbackAlarmSound()
      }
    }
    
    // 原来的程序化声音生成函数（作为备选方案）
    const createFallbackAlarmSound = () => {
      if (!audioContext) return

      const oscillator = audioContext.createOscillator()
      const gainNode = audioContext.createGain()
      
      // 连接音频节点
      oscillator.connect(gainNode)
      gainNode.connect(audioContext.destination)
      
      // 设置音频参数 - 创建类似闹钟的声音
      oscillator.frequency.setValueAtTime(800, audioContext.currentTime) // 高频率
      oscillator.frequency.setValueAtTime(600, audioContext.currentTime + 0.1) // 频率变化
      oscillator.frequency.setValueAtTime(800, audioContext.currentTime + 0.2)
      
      // 设置音量包络
      gainNode.gain.setValueAtTime(0, audioContext.currentTime)
      gainNode.gain.linearRampToValueAtTime(0.3, audioContext.currentTime + 0.01)
      gainNode.gain.linearRampToValueAtTime(0.1, audioContext.currentTime + 0.1)
      gainNode.gain.linearRampToValueAtTime(0.3, audioContext.currentTime + 0.11)
      gainNode.gain.linearRampToValueAtTime(0, audioContext.currentTime + 0.3)
      
      // 播放声音
      oscillator.start(audioContext.currentTime)
      oscillator.stop(audioContext.currentTime + 0.3)
    }

    // 发送浏览器通知
    const sendNotification = () => {
      if (notificationPermission === 'granted') {
        const notification = new Notification('🍻 喝酒时间到了！', {
          body: '您设定的喝酒时间已到，建议结束饮酒。',
          tag: 'drinking-alarm', // 防止重复通知
          requireInteraction: true, // 需要用户交互才能关闭
          silent: false // 使用系统默认声音
        })

        // 点击通知时聚焦到页面
        notification.onclick = () => {
          window.focus()
          notification.close()
        }

        // 5秒后自动关闭通知
        setTimeout(() => {
          notification.close()
        }, 5000)
      }
    }

    // 开始响铃提醒
    const startAlarm = () => {
      // 播放一次提示音（取消重复播放机制）
      createAlarmSound()
      
      // 发送浏览器通知
      sendNotification()
    }

    // 停止响铃提醒
    const stopAlarm = () => {
      // 停止音频播放
      if (alarmAudio) {
        alarmAudio.pause()
        alarmAudio.currentTime = 0
      }
      
      // 清除定时器（如果存在）
      if (alarmInterval) {
        clearInterval(alarmInterval)
        alarmInterval = null
      }
    }

    // 启动弹幕提醒
    const startBarrage = () => {
      if (!sessionData.tomorrowTasks || !sessionData.tomorrowTasks.trim()) {
        return
      }
      
      // 立即显示一次弹幕
      showBarrageOnce()
      
      // 每20秒显示一次弹幕
      barrageTimer = setInterval(() => {
        showBarrageOnce()
      }, 20 * 1000) // 20秒 = 20000毫秒
    }

    // 显示一次弹幕
    const showBarrageOnce = () => {
      showBarrage.value = true
      
      // 10秒后隐藏弹幕
      setTimeout(() => {
        showBarrage.value = false
      }, 10000)
    }

    // 停止弹幕提醒
    const stopBarrage = () => {
      if (barrageTimer) {
        clearInterval(barrageTimer)
        barrageTimer = null
      }
      showBarrage.value = false
    }

    // 雨滴类
    class Raindrop {
      constructor() {
        this.x = Math.random() * canvas.width
        this.y = -10
        this.speed = Math.random() * 3 + 2
        this.length = Math.random() * 20 + 10
        this.opacity = Math.random() * 0.6 + 0.4
      }
      
      update() {
        this.y += this.speed
        return this.y < canvas.height + 10
      }
      
      draw() {
        ctx.save()
        ctx.globalAlpha = this.opacity
        ctx.strokeStyle = 'rgba(174, 194, 224, 0.6)'
        ctx.lineWidth = 1
        ctx.beginPath()
        ctx.moveTo(this.x, this.y)
        ctx.lineTo(this.x - 2, this.y - this.length)
        ctx.stroke()
        ctx.restore()
      }
    }
    
    // 水珠类
    class WaterDrop {
      constructor() {
        this.x = Math.random() * canvas.width
        this.y = Math.random() * canvas.height * 0.3
        this.radius = Math.random() * 3 + 1
        this.speed = Math.random() * 0.5 + 0.1
        this.opacity = Math.random() * 0.8 + 0.2
        this.life = Math.random() * 300 + 200
        this.maxLife = this.life
      }
      
      update() {
        this.y += this.speed
        this.life--
        this.opacity = (this.life / this.maxLife) * 0.8
        return this.life > 0 && this.y < canvas.height
      }
      
      draw() {
        ctx.save()
        ctx.globalAlpha = this.opacity
        ctx.fillStyle = 'rgba(174, 194, 224, 0.4)'
        ctx.beginPath()
        ctx.arc(this.x, this.y, this.radius, 0, Math.PI * 2)
        ctx.fill()
        ctx.restore()
      }
    }
    
    // 水波纹类
    class Ripple {
      constructor(x, y) {
        this.x = x
        this.y = y
        this.radius = 0
        this.maxRadius = Math.random() * 50 + 30
        this.opacity = 1
        this.speed = 2
      }
      
      update() {
        this.radius += this.speed
        this.opacity = 1 - (this.radius / this.maxRadius)
        return this.radius < this.maxRadius
      }
      
      draw() {
        ctx.save()
        ctx.globalAlpha = this.opacity * 0.3
        ctx.strokeStyle = 'rgba(174, 194, 224, 0.8)'
        ctx.lineWidth = 2
        ctx.beginPath()
        ctx.arc(this.x, this.y, this.radius, 0, Math.PI * 2)
        ctx.stroke()
        ctx.restore()
      }
    }

    // 格式化时间显示
    const formatTime = (timeString) => {
      if (!timeString) return '未知'
      return new Date(timeString).toLocaleString('zh-CN')
    }

    // 计算剩余时间
    const calculateTimeLeft = () => {
      if (!endTime) return

      const now = new Date().getTime()
      const difference = endTime - now

      if (difference > 0) {
        const hours = Math.floor(difference / (1000 * 60 * 60))
        const minutes = Math.floor((difference % (1000 * 60 * 60)) / (1000 * 60))
        const seconds = Math.floor((difference % (1000 * 60)) / 1000)

        timeLeft.hours = hours.toString().padStart(2, '0')
        timeLeft.minutes = minutes.toString().padStart(2, '0')
        timeLeft.seconds = seconds.toString().padStart(2, '0')
      } else {
        // 时间到了
        timeLeft.hours = '00'
        timeLeft.minutes = '00'
        timeLeft.seconds = '00'
        
        if (countdownTimer) {
          clearInterval(countdownTimer)
          countdownTimer = null
        }
        
        // 开始响铃提醒
        startAlarm()
        
        showTimeUpDialog.value = true
      }
    }

    // 开始倒计时
    const startCountdown = () => {
      if (!sessionData.endReminderTime) return

      // 解析结束时间
      endTime = new Date(sessionData.endReminderTime).getTime()
      
      // 立即计算一次
      calculateTimeLeft()
      
      // 每秒更新一次
      countdownTimer = setInterval(calculateTimeLeft, 1000)
    }

    // 点击结束按钮时的处理
    const endSession = () => {
      // 重置输入状态
      soberInputText.value = ''
      inputError.value = ''
      // 显示确认弹窗
      showEndConfirmDialog.value = true
    }

    // 时间到达时的确认结束（无需验证）
    const confirmEndSession = async () => {
      // 停止响铃提醒
      stopAlarm()
      await performEndSession()
    }

    // 处理时间到达时的推迟操作
    const handleTimeUpDelay = () => {
      // 停止响铃提醒
      stopAlarm()
      // 关闭时间到达弹窗
      showTimeUpDialog.value = false
      // 打开延时选择弹窗
      showDelayDialog.value = true
    }

    // 验证清醒状态输入
    const validateSoberInput = () => {
      const trimmedInput = soberInputText.value.trim()
      
      if (trimmedInput === '') {
        inputError.value = '请输入验证文字'
        return
      }
      
      if (trimmedInput !== targetText) {
        inputError.value = '输入不正确，请重新输入'
        soberInputText.value = ''
        return
      }
      
      // 验证通过，执行结束操作
      showEndConfirmDialog.value = false
      performEndSession()
    }

    // 取消结束操作
    const cancelEndSession = () => {
      soberInputText.value = ''
      inputError.value = ''
      showEndConfirmDialog.value = false
    }

    // 输入变化时清除错误信息
    const onSoberInputChange = () => {
      if (inputError.value) {
        inputError.value = ''
      }
    }

    // 执行实际的结束操作
    const performEndSession = async () => {
      try {
        // 清除定时器
        if (countdownTimer) {
          clearInterval(countdownTimer)
          countdownTimer = null
        }
        
        // 停止响铃提醒
        stopAlarm()
        
        // 停止弹幕提醒
        stopBarrage()
        
        // 取消后台音乐提醒
        await cancelAllMusicReminders()
        
        // 调用结束API
        const sessionId = route.params.sessionId || localStorage.getItem('activeSessionId')
        if (sessionId) {
          const response = await api.post(`/api/end-drinking-mode/${sessionId}`)
          if (response.data.success) {
            Toast.success('喝酒模式已结束')
            localStorage.removeItem('activeSessionId')
          }
        }
        
        // 跳转回首页
        router.push('/')
      } catch (error) {
        Toast.fail('结束失败，请重试')
        console.error('结束错误:', error)
      }
    }

    // 初始化Canvas动画
    const initRainAnimation = () => {
      canvas = rainCanvas.value
      if (!canvas) return
      
      ctx = canvas.getContext('2d')
      
      // 设置Canvas尺寸
      const resizeCanvas = () => {
        canvas.width = window.innerWidth
        canvas.height = window.innerHeight
      }
      
      resizeCanvas()
      window.addEventListener('resize', resizeCanvas)
      
      // 创建初始雨滴和水珠
      for (let i = 0; i < 100; i++) {
        raindrops.push(new Raindrop())
      }
      
      for (let i = 0; i < 20; i++) {
        waterDrops.push(new WaterDrop())
      }
      
      // 开始动画循环
      animate()
    }
    
    // 动画循环
    const animate = () => {
      ctx.clearRect(0, 0, canvas.width, canvas.height)
      
      // 更新和绘制雨滴
      raindrops = raindrops.filter(drop => {
        drop.update()
        drop.draw()
        return drop.y < canvas.height + 10
      })
      
      // 添加新雨滴
      if (Math.random() < 0.3) {
        raindrops.push(new Raindrop())
      }
      
      // 更新和绘制水珠
      waterDrops = waterDrops.filter(drop => {
        drop.update()
        drop.draw()
        return drop.life > 0 && drop.y < canvas.height
      })
      
      // 添加新水珠
      if (Math.random() < 0.02) {
        waterDrops.push(new WaterDrop())
      }
      
      // 更新和绘制水波纹
      ripples = ripples.filter(ripple => {
        ripple.update()
        ripple.draw()
        return ripple.radius < ripple.maxRadius
      })
      
      animationId = requestAnimationFrame(animate)
    }
    
    // 创建水波纹效果
    const createRipple = (event) => {
      const rect = canvas.getBoundingClientRect()
      const x = event.clientX - rect.left
      const y = event.clientY - rect.top
      ripples.push(new Ripple(x, y))
    }
    
    // 处理触摸事件
    const handleTouch = (event) => {
      event.preventDefault()
      const rect = canvas.getBoundingClientRect()
      const touch = event.touches[0]
      const x = touch.clientX - rect.left
      const y = touch.clientY - rect.top
      ripples.push(new Ripple(x, y))
    }

    // 获取选择的酒类别
    const getSelectedAlcoholTypes = () => {
      return sessionData.selectedAlcoholTypes || []
    }

    // 酒单管理方法
    const toggleWineType = (alcoholType) => {
      const index = tempSelectedTypes.value.indexOf(alcoholType)
      if (index > -1) {
        tempSelectedTypes.value.splice(index, 1)
      } else {
        tempSelectedTypes.value.push(alcoholType)
      }
    }

    const cancelWineSelection = () => {
      showWineMenu.value = false
      // 重置临时选择为当前选择
      tempSelectedTypes.value = [...(sessionData.selectedAlcoholTypes || [])]
    }

    const confirmWineSelection = () => {
      if (tempSelectedTypes.value.length === 0) {
        Toast.fail('请至少选择一种酒类')
        return
      }
      
      // 更新会话数据
      sessionData.selectedAlcoholTypes = [...tempSelectedTypes.value]
      
      // 保存到本地存储
      localStorage.setItem('currentSessionData', JSON.stringify(sessionData))
      
      showWineMenu.value = false
      Toast.success(`已更新酒单: ${tempSelectedTypes.value.join(', ')}`)
    }

    // 初始化酒单弹窗时的临时选择
    const initWineMenu = () => {
      tempSelectedTypes.value = [...(sessionData.selectedAlcoholTypes || [])]
    }

    // 上人功能相关方法
    const addNewPerson = () => {
      const name = newPersonName.value.trim()
      if (!name) {
        Toast.fail('请输入人员姓名')
        return
      }
      
      // 检查是否已存在
      if (sessionData.companions && sessionData.companions.includes(name)) {
        Toast.fail('该人员已在列表中')
        return
      }
      
      // 添加到列表
      if (!sessionData.companions) {
        sessionData.companions = []
      }
      sessionData.companions.push(name)
      
      // 清空输入框
      newPersonName.value = ''
      
      Toast.success(`已添加 ${name}`)
    }

    const quickAddPerson = (personName) => {
      // 检查是否已存在
      if (sessionData.companions && sessionData.companions.includes(personName)) {
        Toast.fail('该人员已在列表中')
        return
      }
      
      // 添加到列表
      if (!sessionData.companions) {
        sessionData.companions = []
      }
      sessionData.companions.push(personName)
      
      Toast.success(`已添加 ${personName}`)
    }

    const removeCompanion = (index) => {
      if (sessionData.companions && sessionData.companions.length > index) {
        const removedName = sessionData.companions[index]
        sessionData.companions.splice(index, 1)
        Toast.success(`已移除 ${removedName}`)
      }
    }

    const closeAddPersonDialog = () => {
      showAddPersonDialog.value = false
      newPersonName.value = ''
    }

    const saveCompanions = () => {
      // 保存到本地存储
      localStorage.setItem('currentSessionData', JSON.stringify(sessionData))
      
      showAddPersonDialog.value = false
      newPersonName.value = ''
      Toast.success('同喝人员已更新')
    }

    // 延时功能相关方法
    const selectDelayOption = (minutes) => {
      selectedDelayOption.value = minutes
    }

    const getNewEndTime = () => {
      if (!selectedDelayOption.value || !sessionData.endReminderTime) {
        return '未知'
      }
      
      const currentEndTime = new Date(sessionData.endReminderTime)
      const newEndTime = new Date(currentEndTime.getTime() + selectedDelayOption.value * 60 * 1000)
      return formatTime(newEndTime.toISOString())
    }

    const cancelDelay = () => {
      showDelayDialog.value = false
      selectedDelayOption.value = null
    }

    const confirmDelay = () => {
      if (!selectedDelayOption.value) {
        Toast.fail('请选择推迟时间')
        return
      }

      // 关闭延时弹窗，显示验证弹窗
      showDelayDialog.value = false
      // 重置输入状态
      soberInputText.value = ''
      inputError.value = ''
      // 显示验证弹窗
      showDelayConfirmDialog.value = true
    }

    const validateDelayInput = () => {
      const trimmedInput = soberInputText.value.trim()
      
      if (trimmedInput === '') {
        inputError.value = '请输入验证文字'
        return
      }
      
      if (trimmedInput !== targetText) {
        inputError.value = '输入不正确，请重新输入'
        soberInputText.value = ''
        return
      }
      
      // 验证通过，执行延长操作
      showDelayConfirmDialog.value = false
      performDelay()
    }

    const cancelDelayConfirm = () => {
      soberInputText.value = ''
      inputError.value = ''
      showDelayConfirmDialog.value = false
      selectedDelayOption.value = null
    }

    const performDelay = async () => {
      const delayMinutes = selectedDelayOption.value

      // 计算新的结束时间
      const currentEndTime = new Date(sessionData.endReminderTime)
      const newEndTime = new Date(currentEndTime.getTime() + delayMinutes * 60 * 1000)
      
      // 更新会话数据
      sessionData.endReminderTime = newEndTime.toISOString()
      
      // 保存到本地存储
      localStorage.setItem('currentSessionData', JSON.stringify(sessionData))
      
      // 重新设置倒计时
      endTime = newEndTime.getTime()
      
      // 清除现有的倒计时定时器
      if (countdownTimer) {
        clearInterval(countdownTimer)
        countdownTimer = null
      }
      
      // 重新设置后台音乐提醒
      await setupBackgroundMusicReminder()
      
      // 重新启动倒计时
      startCountdown()
      
      // 重置选择
      selectedDelayOption.value = null
      
      Toast.success(`已推迟 ${delayMinutes} 分钟`)
    }

    // 加载酒单数据
    const loadAlcoholTypes = async () => {
      try {
        const response = await api.get('/api/get-categories')
        if (response.data.success) {
          availableAlcoholTypes.value = response.data.alcoholTypes || []
          console.log('酒单数据加载成功:', availableAlcoholTypes.value)
        } else {
          console.error('获取酒单数据失败:', response.data.message)
          // 使用默认数据作为备选
          availableAlcoholTypes.value = ['白酒', '啤酒', '洋酒', '红酒']
        }
      } catch (error) {
        console.error('加载酒单数据出错:', error)
        // 使用默认数据作为备选
        availableAlcoholTypes.value = ['白酒', '啤酒', '洋酒', '红酒']
        Toast.fail('加载酒单数据失败，使用默认数据')
      }
    }

    // 加载会话数据
    const loadSessionData = async () => {
      // 从路由参数或localStorage获取会话数据
      const sessionInfo = route.params.sessionData
      if (sessionInfo) {
        Object.assign(sessionData, JSON.parse(decodeURIComponent(sessionInfo)))
      } else {
        // 从localStorage获取
        const savedData = localStorage.getItem('currentSessionData')
        if (savedData) {
          Object.assign(sessionData, JSON.parse(savedData))
        }
      }
      
      // 设置开始时间为当前时间
      if (!sessionData.startTime) {
        sessionData.startTime = new Date().toISOString()
      }
      
      // 加载酒单数据
      await loadAlcoholTypes()
      
      // 初始化酒单临时选择
      initWineMenu()
      
      // 设置后台音乐提醒
      await setupBackgroundMusicReminder()
      
      startCountdown()
    }

    // 设置后台音乐提醒
    const setupBackgroundMusicReminder = async () => {
      try {
        console.log('开始设置后台音乐提醒...')
        
        // 取消之前的所有音乐提醒
        console.log('取消之前的音乐提醒...')
        await cancelAllMusicReminders()
        console.log('之前的音乐提醒已取消')
        
        // 检查是否有结束提醒时间
        if (sessionData.endReminderTime) {
          const notificationId = Date.now()
          const title = '🍻 喝酒时间到了'
          const body = '您设定的喝酒时间已到，建议结束饮酒。'
          const triggerTime = new Date(sessionData.endReminderTime).getTime()
          
          console.log('准备设置新的音乐提醒:', {
            notificationId,
            title,
            body,
            triggerTime: new Date(triggerTime).toLocaleString(),
            soundFile: '酒后无忧.mp3',
            currentTime: new Date().toLocaleString()
          })
          
          // 设置音乐提醒
          const result = await scheduleMusicReminder(
            notificationId,
            title,
            body,
            triggerTime,
            '酒后无忧.mp3'
          )
          
          if (result) {
            console.log('后台音乐提醒设置成功')
            // 给用户成功提示
            Toast.success('音乐提醒设置成功')
            return true;
          } else {
            console.warn('后台音乐提醒设置失败，尝试使用简单通知')
            // 如果音乐提醒失败，尝试使用简单通知
            try {
              console.log('尝试简单通知方案...')
              const simpleResult = await scheduleSimpleNotification(
                notificationId,
                title,
                body,
                triggerTime
              );
              
              if (simpleResult) {
                console.log('简单通知设置成功')
                Toast.success('提醒设置成功')
                return true;
              } else {
                console.error('简单通知也设置失败')
                Toast.fail('提醒设置失败，但倒计时功能正常')
                return false;
              }
            } catch (backupError) {
              console.error('备选方案失败:', backupError);
              console.error('错误详情:', {
                message: backupError.message,
                stack: backupError.stack,
                name: backupError.name
              })
              Toast.fail('提醒设置失败，但倒计时功能正常')
              return false;
            }
          }
        } else {
          console.log('未设置结束提醒时间，跳过音乐提醒设置')
          return false;
        }
      } catch (error) {
        console.error('设置后台音乐提醒时出错:', error)
        console.error('错误详情:', {
          message: error.message,
          stack: error.stack,
          name: error.name
        })
        Toast.fail(`音乐提醒设置失败: ${error.message || '未知错误'}`)
        return false;
      }
    }

    // 监听酒单弹窗显示状态
    watch(showWineMenu, (newValue) => {
      if (newValue) {
        initWineMenu()
      }
    })

    onMounted(async () => {
      await loadSessionData()
      // 延迟初始化动画，确保DOM已渲染
      setTimeout(() => {
        initRainAnimation()
      }, 100)
      // 初始化响铃系统
      initAlarmSystem()
      // 启动弹幕提醒
      setTimeout(() => {
        startBarrage()
      }, 3000) // 3秒后开始弹幕，避免与页面加载冲突
    })

    onUnmounted(() => {
      if (countdownTimer) {
        clearInterval(countdownTimer)
      }
      if (animationId) {
        cancelAnimationFrame(animationId)
      }
      // 清理响铃资源
      stopAlarm()
      if (audioContext && audioContext.state !== 'closed') {
        audioContext.close()
      }
      // 清理弹幕资源
      stopBarrage()
    })

    return {
      sessionData,
      timeLeft,
      showTimeUpDialog,
      showWineMenu,
      showEndConfirmDialog,
      showAddPersonDialog,
      showDelayDialog,
      showDelayConfirmDialog,
      rainCanvas,
      availableAlcoholTypes,
      tempSelectedTypes,
      soberInputText,
      inputError,
      newPersonName,
      quickAddPersons,
      selectedDelayOption,
      delayOptions,
      formatTime,
      endSession,
      confirmEndSession,
      validateSoberInput,
      cancelEndSession,
      onSoberInputChange,
      createRipple,
      handleTouch,
      getSelectedAlcoholTypes,
      toggleWineType,
      cancelWineSelection,
      confirmWineSelection,
      initWineMenu,
      addNewPerson,
      quickAddPerson,
      removeCompanion,
      closeAddPersonDialog,
      saveCompanions,
      selectDelayOption,
      getNewEndTime,
      cancelDelay,
      confirmDelay,
      validateDelayInput,
      cancelDelayConfirm,
      stopAlarm,
      handleTimeUpDelay,
      showBarrage
    }
  }
}
</script>

<style scoped>
.drinking-session {
  min-height: 100vh;
  background: linear-gradient(135deg, #2c3e50 0%, #34495e 100%);
  padding: 0;
  position: relative;
  overflow: hidden;
}

/* 雨天Canvas背景 */
.rain-canvas {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  pointer-events: auto;
}

/* 玻璃质感覆盖层 */
.glass-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: calc(100% - 60px); /* 为底部导航留出空间 */
  background: rgba(255, 255, 255, 0.02);
  backdrop-filter: blur(1px);
  z-index: 2;
  pointer-events: none;
}

.countdown-header {
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(15px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px;
  text-align: center;
  color: white;
  position: relative;
  z-index: 10;
  margin: 20px;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.end-icon {
  position: absolute;
  top: 20px;
  left: 20px;
  width: 40px;
  height: 40px;
  background: rgba(239, 68, 68, 0.7);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  z-index: 15;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
}

.end-icon:hover {
  background: rgba(239, 68, 68, 0.9);
  transform: scale(1.1);
  box-shadow: 0 6px 20px rgba(239, 68, 68, 0.3);
}

.end-icon:active {
  transform: scale(0.95);
}

.menu-icon {
  position: fixed;
  top: calc(50vh - 50px); /* 酒单按钮向上移动，放在倒计时下方 */
  right: 20px;
  background: rgba(52, 152, 219, 0.8);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 25px;
  padding: 12px 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  z-index: 15;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
  color: white;
  font-size: 12px;
  font-weight: 500;
  min-width: 60px;
  gap: 4px;
}

.menu-icon:hover {
  background: rgba(52, 152, 219, 0.9);
  transform: scale(1.1);
  box-shadow: 0 6px 20px rgba(52, 152, 219, 0.3);
}

.menu-icon:active {
  transform: scale(0.95);
}

.menu-text {
  font-size: 12px;
  font-weight: 500;
  color: white;
  line-height: 1;
}

.add-person-btn {
  position: fixed;
  top: calc(50vh - 120px); /* 上人按钮进一步向上移动，放在倒计时下方 */
  right: 20px;
  background: rgba(46, 204, 113, 0.8);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 25px;
  padding: 12px 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  z-index: 15;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
  color: white;
  font-size: 16px;
  font-weight: 500;
  min-width: 80px;
  justify-content: center;
}

.add-person-btn:hover {
  background: rgba(46, 204, 113, 0.9);
  transform: scale(1.05);
  box-shadow: 0 6px 20px rgba(46, 204, 113, 0.3);
}

.add-person-btn:active {
  transform: scale(0.95);
}



.countdown-title {
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 16px;
}

.countdown-text {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 12px;
}

.countdown-time {
  display: flex;
  justify-content: center;
  gap: 16px;
}

.time-unit {
  display: flex;
  flex-direction: column;
  align-items: center;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  padding: 12px 16px;
  min-width: 70px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.time-number {
  font-size: 28px;
  font-weight: bold;
  line-height: 1;
}

.time-label {
  font-size: 12px;
  opacity: 0.8;
  margin-top: 4px;
}

/* 延时按钮样式 */
.delay-button-top {
  position: absolute;
  top: 20px;
  right: 10px;
  z-index: 20;
}

.delay-btn {
  background: rgba(255, 193, 7, 0.8);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 16px;
  padding: 6px 12px;
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: white;
  font-size: 12px;
  font-weight: 500;
  box-shadow: 0 3px 12px rgba(0, 0, 0, 0.1);
}

.delay-btn:hover {
  background: rgba(255, 193, 7, 0.9);
  transform: scale(1.05);
  box-shadow: 0 6px 20px rgba(255, 193, 7, 0.3);
}

.delay-btn:active {
  transform: scale(0.95);
}

/* 前景长桌样式 */
.table-foreground {
  position: fixed;
  bottom: 60px; /* 为底部导航留出空间 */
  left: 0;
  width: 100%;
  height: 30vh; /* 减少高度 */
  z-index: 5;
  pointer-events: none;
}

.table-surface {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 18vh; /* 减少桌面高度 */
  background: linear-gradient(180deg, 
    #8B4513 0%,
    #A0522D 20%,
    #CD853F  40%,
    #D2691E 60%,
    #8B4513 100%
  );
  border-radius: 0 0 0 0;
  box-shadow: 
    0 -10px 30px rgba(0, 0, 0, 0.3),
    inset 0 5px 15px rgba(255, 255, 255, 0.1),
    inset 0 -5px 15px rgba(0, 0, 0, 0.2);
  
  /* 木纹纹理效果 */
  background-image: 
    repeating-linear-gradient(90deg,
      transparent,
      transparent 2px,
      rgba(0, 0, 0, 0.1) 2px,
      rgba(0, 0, 0, 0.1) 4px
    ),
    repeating-linear-gradient(0deg,
      transparent,
      transparent 20px,
      rgba(0, 0, 0, 0.05) 20px,
      rgba(0, 0, 0, 0.05) 22px
    );
}

.table-shadow {
  position: absolute;
  bottom: 18vh; /* 调整阴影位置 */
  left: 0;
  width: 100%;
  height: 12vh; /* 减少阴影高度 */
  background: linear-gradient(180deg,
    transparent 0%,
    rgba(0, 0, 0, 0.1) 30%,
    rgba(0, 0, 0, 0.2) 70%,
    rgba(0, 0, 0, 0.3) 100%
  );
}

/* 桌上物品容器 */
.table-items {
  position: absolute;
  top: 10%;
  left: 0;
  width: 100%;
  height: 80%;
  display: flex;
  justify-content: space-around;
  align-items: flex-start;
  padding: 0 10%;
}

/* 啤酒套装样式 */
.beer-set {
  display: flex;
  gap: 15px;
  align-items: flex-end;
}

.beer-bottle {
  position: relative;
  width: 18px;
  height: 70px;
}

.beer-bottle-body {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 18px;
  height: 55px;
  background: linear-gradient(180deg, #228B22, #006400);
  border-radius: 0 0 6px 6px;
}

.beer-bottle-neck {
  position: absolute;
  bottom: 55px;
  left: 4px;
  width: 10px;
  height: 15px;
  background: linear-gradient(180deg, #228B22, #32CD32);
  border-radius: 2px 2px 0 0;
}

.beer-label {
  position: absolute;
  bottom: 20px;
  left: 2px;
  width: 14px;
  height: 20px;
  background: linear-gradient(180deg, #FFD700, #FFA500);
  border-radius: 2px;
}

.beer-cap {
  position: absolute;
  bottom: 70px;
  left: 3px;
  width: 12px;
  height: 4px;
  background: #C0C0C0;
  border-radius: 2px;
}

.beer-glass {
  position: relative;
  width: 30px;
  height: 50px;
}

.beer-glass-base {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 25px;
  height: 6px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 50%;
}

.beer-glass-body {
  position: absolute;
  bottom: 6px;
  left: 50%;
  transform: translateX(-50%);
  width: 22px;
  height: 35px;
  background: rgba(255, 255, 255, 0.1);
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-radius: 0 0 40% 40%;
}

.beer-liquid {
  position: absolute;
  bottom: 8px;
  left: 50%;
  transform: translateX(-50%);
  width: 18px;
  height: 25px;
  background: linear-gradient(180deg, #FFD700, #DAA520);
  border-radius: 0 0 40% 40%;
}

.beer-foam {
  position: absolute;
  bottom: 33px;
  left: 50%;
  transform: translateX(-50%);
  width: 18px;
  height: 8px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 50% 50% 0 0;
}

/* 白酒套装样式 (新版) */
.baijiu-set {
  display: flex;
  gap: 10px;
  align-items: flex-end;
}

.baijiu-bottle {
  position: relative;
  width: 22px;
  height: 75px;
}

.baijiu-cap {
  position: absolute;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 14px;
  height: 18px;
  background: linear-gradient(180deg, #E53935, #C62828);
  border-radius: 4px 4px 0 0;
  box-shadow: 0 -2px 5px rgba(0,0,0,0.2);
}

.baijiu-neck {
  position: absolute;
  top: 18px;
  left: 50%;
  transform: translateX(-50%);
  width: 10px;
  height: 8px;
  background: linear-gradient(180deg, #F5F5F5, #E0E0E0);
}

.baijiu-body {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 50px;
  background: linear-gradient(180deg, #FFFFFF, #E8E8E8);
  border-radius: 6px 6px 4px 4px;
  box-shadow: 
    inset 2px 0 4px rgba(255,255,255,0.7),
    inset -2px 0 4px rgba(0,0,0,0.15);
}

.baijiu-ribbon {
  position: absolute;
  top: 16px;
  left: 50%;
  transform: translateX(-50%);
  width: 18px;
  height: 10px;
  background: #E53935;
  border-radius: 2px;
}
.baijiu-ribbon::before, .baijiu-ribbon::after {
  content: '';
  position: absolute;
  top: 5px;
  width: 0;
  height: 0;
  border-style: solid;
}
.baijiu-ribbon::before {
  left: -4px;
  border-width: 5px 4px 5px 0;
  border-color: transparent #E53935 transparent transparent;
}
.baijiu-ribbon::after {
  right: -4px;
  border-width: 5px 0 5px 4px;
  border-color: transparent transparent transparent #E53935;
}

.baijiu-label {
  position: absolute;
  bottom: 12px;
  left: 50%;
  transform: translateX(-50%);
  width: 70%;
  height: 18px;
  background: linear-gradient(180deg, #E53935, #C62828);
  border-radius: 2px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.3);
}

.baijiu-cup {
  position: relative;
  width: 18px;
  height: 22px;
}

.baijiu-cup-body {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 2px 2px 4px 4px;
  clip-path: polygon(0 0, 100% 0, 85% 100%, 15% 100%);
}

.baijiu-liquid {
  position: absolute;
  bottom: 1px;
  left: 1px;
  width: calc(100% - 2px);
  height: 60%;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 0 0 3px 3px;
}

/* 洋酒套装样式 */
.whiskey-set {
  display: flex;
  gap: 15px;
  align-items: flex-end;
}

.whiskey-bottle {
  position: relative;
  width: 20px;
  height: 75px;
}

.whiskey-bottle-body {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 20px;
  height: 60px;
  background: linear-gradient(180deg, #8B4513, #654321);
  border-radius: 0 0 6px 6px;
}

.whiskey-bottle-neck {
  position: absolute;
  bottom: 60px;
  left: 5px;
  width: 10px;
  height: 15px;
  background: linear-gradient(180deg, #8B4513, #A0522D);
  border-radius: 2px 2px 0 0;
}

.whiskey-label {
  position: absolute;
  bottom: 25px;
  left: 2px;
  width: 16px;
  height: 20px;
  background: linear-gradient(180deg, #000000, #2F2F2F);
  border-radius: 2px;
  border: 1px solid #FFD700;
}

.whiskey-glass {
  position: relative;
  width: 28px;
  height: 35px;
}

.whiskey-glass-base {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 26px;
  height: 6px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 50%;
}

.whiskey-glass-body {
  position: absolute;
  bottom: 6px;
  left: 50%;
  transform: translateX(-50%);
  width: 24px;
  height: 25px;
  background: rgba(255, 255, 255, 0.1);
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-radius: 4px;
}

.whiskey-liquid {
  position: absolute;
  bottom: 8px;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 12px;
  background: linear-gradient(180deg, #B8860B, #DAA520);
  border-radius: 2px;
}

.ice-cubes {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  width: 18px;
  height: 6px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 2px;
}

/* 红酒套装样式 */
.wine-set {
  display: flex;
  gap: 15px;
  align-items: flex-end;
}

.wine-bottle {
  position: relative;
  width: 20px;
  height: 80px;
}

.wine-bottle-body {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 20px;
  height: 60px;
  background: linear-gradient(180deg, #2F4F2F, #006400);
  border-radius: 0 0 8px 8px;
}

.wine-bottle-neck {
  position: absolute;
  bottom: 60px;
  left: 6px;
  width: 8px;
  height: 20px;
  background: linear-gradient(180deg, #2F4F2F, #228B22);
  border-radius: 4px 4px 0 0;
}

.wine-label {
  position: absolute;
  bottom: 20px;
  left: 2px;
  width: 16px;
  height: 25px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 2px;
}

.wine-glass {
  position: relative;
  width: 40px;
  height: 60px;
}

.wine-glass-base {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 30px;
  height: 8px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 50%;
}

.wine-glass-bowl {
  position: absolute;
  bottom: 8px;
  left: 50%;
  transform: translateX(-50%);
  width: 25px;
  height: 35px;
  background: rgba(255, 255, 255, 0.1);
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-radius: 0 0 50% 50%;
}

.wine-liquid {
  position: absolute;
  bottom: 10px;
  left: 50%;
  transform: translateX(-50%);
  width: 21px;
  height: 15px;
  background: linear-gradient(180deg, #722F37, #8B0000);
  border-radius: 0 0 50% 50%;
}

/* 手机样式 */
.phone {
  position: relative;
  width: 35px;
  height: 60px;
  background: #2C2C2C;
  border-radius: 8px;
  margin-top: -10px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.4);
}

.phone-screen {
  position: absolute;
  top: 5px;
  left: 3px;
  width: 29px;
  height: 50px;
  background: linear-gradient(135deg, #1a1a1a, #333);
  border-radius: 4px;
  box-shadow: inset 0 0 10px rgba(0, 100, 200, 0.3);
}

/* 装饰物样式 */
.table-decoration {
  display: flex;
  align-items: flex-end; /* Align items to the bottom */
  gap: 15px;
  margin-top: 5px;
  transform: translateX(10px); /* Adjust position */
}

/* 新版打火机 (Zippo风格) */
.lighter {
  width: 22px;
  height: 30px;
  background: linear-gradient(to right, #f5f5f5, #b8b8b8, #f5f5f5);
  border: 1px solid #888;
  border-radius: 3px;
  position: relative;
  box-shadow: 1px 1px 3px rgba(0,0,0,0.4);
  transform: rotate(5deg);
}

.lighter::before {
  content: '';
  position: absolute;
  top: -8px;
  left: 0;
  width: 100%;
  height: 8px;
  background: linear-gradient(to right, #f5f5f5, #c8c8c8, #f5f5f5);
  border: 1px solid #888;
  border-bottom: none;
  border-radius: 3px 3px 0 0;
}

.lighter::after {
  content: '';
  position: absolute;
  top: -7px;
  right: -3px;
  width: 3px;
  height: 6px;
  background: #aaa;
  border-radius: 0 1px 1px 0;
  border-top: 1px solid #888;
  border-right: 1px solid #888;
  border-bottom: 1px solid #888;
}

/* 新版烟盒 */
.cigarette-box {
  width: 32px;
  height: 40px;
  background: #fff;
  border: 1px solid #ccc;
  border-radius: 2px;
  position: relative;
  box-shadow: 1px 1px 4px rgba(0,0,0,0.3);
  transform: rotate(-5deg) translateY(-5px);
}

.cigarette-box::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 12px;
  background: #00A8A8; /* Teal color */
  border-bottom: 1px solid #008080;
  border-radius: 2px 2px 0 0;
}

.cigarette-box::after {
  content: 'M'; /* Simple logo */
  position: absolute;
  top: 1px;
  left: 50%;
  transform: translateX(-50%);
  font-family: 'Times New Roman', serif;
  font-weight: bold;
  font-size: 10px;
  color: #fff;
  text-shadow: 0 0 1px rgba(0,0,0,0.5);
}

/* 弹幕样式 */
.barrage-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 60px;
  z-index: 20;
  pointer-events: none;
  overflow: hidden;
}

.barrage-text {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  right: -100%;
  white-space: nowrap;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  background: linear-gradient(135deg, rgba(255, 193, 7, 0.9) 0%, rgba(255, 152, 0, 0.9) 100%);
  padding: 8px 16px;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(255, 193, 7, 0.3);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.barrage-text.barrage-animate {
  animation: barrage-scroll 10s linear;
}

@keyframes barrage-scroll {
  0% {
    right: -100%;
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    right: 100%;
    opacity: 0;
  }
}

/* 弹幕悬停效果 */
.barrage-text:hover {
  animation-play-state: paused;
  transform: translateY(-50%) scale(1.05);
  box-shadow: 0 6px 25px rgba(255, 193, 7, 0.4);
}

/* 响应式调整 */
@media (max-width: 768px) {
  .barrage-container {
    height: 50px;
  }
  
  .barrage-text {
    font-size: 14px;
    padding: 6px 12px;
  }
  
  .table-items {
    padding: 0 5%;
  }
  
  .wine-glass, .wine-bottle, .phone {
    transform: scale(0.8);
  }
  
  .menu-icon {
    right: 15px;
    padding: 10px 14px;
    font-size: 11px;
    min-width: 55px;
    top: calc(50vh - 45px); /* 酒单按钮向上移动，放在倒计时下方 */
  }
  
  .add-person-btn {
    right: 15px;
    padding: 10px 14px;
    font-size: 14px;
    min-width: 70px;
    top: calc(50vh - 110px); /* 上人按钮进一步向上移动 */
  }
}

@media (max-width: 480px) {
  .menu-icon {
    right: 10px;
    padding: 8px 12px;
    font-size: 10px;
    min-width: 50px;
    top: calc(50vh - 40px); /* 酒单按钮向上移动，放在倒计时下方 */
  }
  
  .add-person-btn {
    right: 10px;
    padding: 8px 12px;
    font-size: 12px;
    min-width: 60px;
    top: calc(50vh - 100px); /* 上人按钮进一步向上移动 */
  }
}

/* 酒单弹窗样式 */
.wine-menu {
  padding: 20px;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.wine-menu-header {
  text-align: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.wine-menu-header h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
  color: #333;
  font-weight: 600;
}

.wine-menu-header p {
  margin: 0;
  font-size: 14px;
  color: #666;
}

.wine-menu-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.current-selection {
  margin-bottom: 25px;
}

.current-selection h4 {
  margin: 0 0 12px 0;
  font-size: 16px;
  color: #333;
  font-weight: 500;
}

.selected-wines {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.wine-tag {
  font-size: 14px;
  padding: 6px 12px;
}

.wine-selection {
  flex: 1;
  margin-bottom: 20px;
}

.wine-selection h4 {
  margin: 0 0 15px 0;
  font-size: 16px;
  color: #333;
  font-weight: 500;
}

.wine-options {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.wine-option {
  padding: 15px;
  background: #f8f9fa;
  border: 2px solid #e9ecef;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 60px;
}

.wine-option:hover {
  background: #e3f2fd;
  border-color: #2196f3;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(33, 150, 243, 0.15);
}

.wine-option.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: #667eea;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.3);
}

.wine-name {
  font-size: 16px;
  font-weight: 500;
}

.check-icon {
  font-size: 18px;
  color: white;
}

.wine-menu-actions {
  display: flex;
  gap: 12px;
  margin-top: auto;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.wine-menu-actions .cancel-btn,
.wine-menu-actions .confirm-btn {
  flex: 1;
  font-size: 16px;
  height: 48px;
}

.wine-menu-actions .cancel-btn {
  background-color: #f5f5f5;
  color: #666;
  border: 1px solid #ddd;
}

.wine-menu-actions .confirm-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

/* 弹窗内容滚动 */
.wine-menu-content {
  overflow-y: auto;
}

/* 自定义弹窗样式 */
:deep(.van-popup) {
  background: white;
}

:deep(.van-popup__close-icon) {
  color: #666;
  font-size: 20px;
}

/* 提前结束确认弹窗样式 */
.end-confirm-content {
  padding: 20px;
  text-align: center;
}

.warning-text {
  color: #ff6b6b;
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 20px;
  line-height: 1.5;
}

.input-section {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  margin: 15px 0;
}

.target-text {
  font-size: 18px;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 15px;
  padding: 10px;
  background: #e3f2fd;
  border-radius: 8px;
  border-left: 4px solid #2196f3;
}

.sober-input {
  background: white;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  margin-top: 10px;
  transition: border-color 0.3s ease;
}

.sober-input:focus-within {
  border-color: #2196f3;
}

.error-text {
  color: #ff4757;
  font-size: 14px;
  margin-top: 10px;
  font-weight: 500;
}

/* 自定义弹窗按钮样式 */
:deep(.van-dialog__footer) {
  padding: 20px;
}

:deep(.van-dialog__cancel) {
  background: #f5f5f5;
  color: #666;
  border: 1px solid #ddd;
}

:deep(.van-dialog__confirm) {
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a52 100%);
  border: none;
}

:deep(.van-field__control) {
  font-size: 16px;
  text-align: center;
}

/* 上人弹窗样式 */
.add-person-dialog {
  padding: 20px;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.add-person-header {
  text-align: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.add-person-header h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
  color: #333;
  font-weight: 600;
}

.add-person-header p {
  margin: 0;
  font-size: 14px;
  color: #666;
}

.add-person-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.current-companions h4,
.add-new-person h4,
.quick-add-section h4 {
  margin: 0 0 12px 0;
  font-size: 16px;
  color: #333;
  font-weight: 500;
}

.companions-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  min-height: 40px;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 8px;
}

.companion-tag {
  font-size: 14px;
  padding: 6px 12px;
}

.person-input {
  background: white;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  transition: border-color 0.3s ease;
}

.person-input:focus-within {
  border-color: #2196f3;
}

.person-input .add-btn {
  background: linear-gradient(135deg, #46c93a 0%, #2ecc71 100%);
  border: none;
  color: white;
  font-weight: 500;
}

.quick-add-options {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}

.quick-add-item {
  padding: 12px;
  background: #f8f9fa;
  border: 2px solid #e9ecef;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 14px;
  color: #333;
}

.quick-add-item:hover {
  background: #e8f5e8;
  border-color: #2ecc71;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(46, 204, 113, 0.15);
}

.add-person-actions {
  display: flex;
  gap: 12px;
  margin-top: auto;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.add-person-actions .cancel-btn,
.add-person-actions .save-btn {
  flex: 1;
  font-size: 16px;
  height: 48px;
}

.add-person-actions .cancel-btn {
  background-color: #f5f5f5;
  color: #666;
  border: 1px solid #ddd;
}

.add-person-actions .save-btn {
  background: linear-gradient(135deg, #46c93a 0%, #2ecc71 100%);
}

/* 延时弹窗样式 */
.delay-dialog {
  padding: 20px;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.delay-header {
  text-align: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.delay-header h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
  color: #333;
  font-weight: 600;
}

.delay-header p {
  margin: 0;
  font-size: 14px;
  color: #666;
}

.delay-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.current-end-time h4,
.delay-options h4,
.new-end-time h4 {
  margin: 0 0 12px 0;
  font-size: 16px;
  color: #333;
  font-weight: 500;
}

.end-time-display,
.new-time-display {
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  font-size: 16px;
  color: #333;
  text-align: center;
  font-weight: 500;
}

.new-time-display {
  background: linear-gradient(135deg, #e8f5e8 0%, #f0f8f0 100%);
  border: 2px solid #2ecc71;
  color: #27ae60;
}

.delay-option-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.delay-option {
  padding: 16px;
  background: #f8f9fa;
  border: 2px solid #e9ecef;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  min-height: 80px;
  justify-content: center;
}

.delay-option:hover {
  background: #fff3cd;
  border-color: #ffc107;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 193, 7, 0.15);
}

.delay-option.active {
  background: linear-gradient(135deg, #ffc107 0%, #ffb300 100%);
  border-color: #ffc107;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 193, 7, 0.3);
}

.delay-icon {
  font-size: 24px;
}

.delay-text {
  font-size: 14px;
  font-weight: 500;
}

.delay-time {
  font-size: 12px;
  opacity: 0.8;
}

.delay-option.active .delay-time {
  opacity: 1;
  font-weight: 600;
}

.delay-actions {
  display: flex;
  gap: 12px;
  margin-top: auto;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.delay-actions .cancel-btn,
.delay-actions .confirm-btn {
  flex: 1;
  font-size: 16px;
  height: 48px;
}

.delay-actions .cancel-btn {
  background-color: #f5f5f5;
  color: #666;
  border: 1px solid #ddd;
}

.delay-actions .confirm-btn {
  background: linear-gradient(135deg, #ffc107 0%, #ffb300 100%);
}

.delay-actions .confirm-btn:disabled {
  background: #e9ecef;
  color: #6c757d;
  cursor: not-allowed;
}

/* 响应式调整 */
@media (max-width: 480px) {
  .quick-add-options {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .add-person-btn {
    font-size: 12px;
    padding: 6px 10px;
  }
  
  .delay-option-grid {
    grid-template-columns: repeat(1, 1fr);
  }
  
  .delay-option {
    min-height: 60px;
    padding: 12px;
  }
}

</style>