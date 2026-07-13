<template>
  <div class="drinking-mode-form">
    <div class="form-header">
      <h3>🍻 开启喝酒模式</h3>
      <p>请填写以下信息以确保您的安全</p>
    </div>

    <van-form @submit="startDrinking" class="form-content">
      <!-- 同喝的人 -->
      <van-cell-group inset>
        <van-cell title="同喝的人" />
        <van-field
          v-for="(companion, index) in companions" 
          :key="`companion-${index}`"
          v-model="companions[index]"
          :placeholder="`第${index + 1}位同喝人员`"
          class="companion-field"
        >
          <template #button>
            <van-button 
              size="small" 
              type="danger" 
              icon="close"
              @click="removeCompanion(index)"
              :disabled="companions.length <= 1"
              class="remove-btn"
            />
          </template>
        </van-field>
        <van-cell>
          <template #default>
            <van-button 
              size="small" 
              type="primary" 
              icon="plus"
              @click="addCompanion"
              block
              class="add-btn"
            >
              添加同喝人员
            </van-button>
          </template>
        </van-cell>
      </van-cell-group>

      <!-- 结束提醒时间 -->
      <van-field
        v-model="formData.endReminderTime"
        name="endReminderTime"
        label="结束提醒时间"
        placeholder="点击选择结束提醒时间"
        readonly
        is-link
        @click="showTimePicker = true"
        :rules="[{ required: true, message: '请选择结束提醒时间' }]"
      >
        <template #left-icon>
          <van-icon name="clock-o" />
        </template>
        <template #right-icon>
          <van-icon name="arrow" />
        </template>
      </van-field>



      <!-- 紧急联系人 -->
      <van-field
        v-model="formData.emergencyContact"
        name="emergencyContact"
        label="紧急联系人"
        placeholder="请输入紧急联系人姓名"
        :rules="[{ required: true, message: '请输入紧急联系人' }]"
      />

      <!-- 紧急联系人电话 -->
      <van-field
        v-model="formData.emergencyPhone"
        name="emergencyPhone"
        label="紧急联系电话"
        placeholder="请输入紧急联系人电话"
        type="tel"
        :rules="[{ required: true, message: '请输入紧急联系人电话' }]"
      />

      <!-- 结束是否发短信 (暂时隐藏) -->
      <!-- <van-field name="sendSmsToEscort" label="结束时发短信给紧急联系人">
        <template #input>
          <van-switch v-model="formData.sendSmsToEscort" />
        </template>
      </van-field> -->

      <!-- 朋友类别 -->
      <van-field
        v-model="formData.friendCategory"
        name="friendCategory"
        label="朋友类别"
        placeholder="点击选择朋友类别"
        readonly
        is-link
        @click="showFriendCategoryPicker = true"
        :rules="[{ required: true, message: '请选择朋友类别' }]"
      >
        <template #left-icon>
          <van-icon name="friends-o" />
        </template>
        <template #right-icon>
          <van-icon name="arrow" />
        </template>
      </van-field>

      <!-- 酒类别 (多选) -->
      <van-cell-group inset>
        <van-cell title="酒类别 (可多选)" :required="true" />
        <div class="category-options">
          <div 
            v-for="alcoholType in alcoholTypes" 
            :key="alcoholType"
            class="category-option alcohol-option"
            :class="{ active: formData.selectedAlcoholTypes.includes(alcoholType) }"
            @click="toggleAlcoholType(alcoholType)"
          >
            {{ alcoholType }}
            <van-icon v-if="formData.selectedAlcoholTypes.includes(alcoholType)" name="success" class="check-icon" />
          </div>
        </div>
        <van-cell v-if="formData.selectedAlcoholTypes.length > 0">
          <template #title>
            <span class="selected-summary">已选择: {{ formData.selectedAlcoholTypes.join(', ') }}</span>
          </template>
        </van-cell>
      </van-cell-group>

      <!-- 开启最后一分钟录音 - 暂时隐藏，后期可重新开启 -->
      <van-field v-if="false" name="recordAudio" label="开启最后一分钟录音">
        <template #input>
          <van-switch v-model="formData.recordAudio" />
        </template>
      </van-field>

      <!-- 明天重要事项 -->
      <van-field
        v-model="formData.tomorrowTasks"
        name="tomorrowTasks"
        label="明天重要事项"
        type="textarea"
        placeholder="请输入明天的重要安排，以便提醒"
        autosize
      />

      <!-- 开始位置 -->
      <van-field
        v-model="formData.startLocation"
        name="startLocation"
        label="开始喝酒位置"
        :placeholder="locationPlaceholder"
        :readonly="!manualLocationInput"
        @click="getCurrentLocation"
        :rules="[{ required: true, message: '请获取当前位置' }]"
      >
        <template #left-icon>
          <van-icon name="location-o" />
        </template>
        <template #right-icon v-if="showManualInputButton">
          <van-button 
            size="small" 
            type="primary" 
            @click.stop="toggleManualInput"
          >
            {{ manualLocationInput ? '自动获取' : '手动输入' }}
          </van-button>
        </template>
      </van-field>

      <!-- 按钮组 -->
      <div class="button-group">
        <van-button 
          @click="$emit('cancel')" 
          size="large" 
          round
          class="cancel-btn"
        >
          取消
        </van-button>
        <van-button 
          native-type="submit" 
          type="primary" 
          size="large" 
          round
          :loading="loading"
          class="start-btn"
        >
          🍻 开始喝酒
        </van-button>
      </div>
    </van-form>

    <!-- 时间选择器 -->
    <van-popup v-model:show="showTimePicker" position="bottom" round>
      <div class="time-picker-container">
        <div class="picker-header">
          <van-button type="default" size="small" @click="showTimePicker = false">取消</van-button>
          <span class="picker-title">选择结束提醒时间</span>
          <van-button type="primary" size="small" @click="confirmSimpleTime">确定</van-button>
        </div>
        <div class="simple-time-picker">
          <van-field
            v-model="tempDate"
            label="日期"
            placeholder="选择日期"
            readonly
            @click="showDatePicker = true"
          />
          <van-field
            v-model="tempTime"
            label="时间"
            placeholder="选择时间"
            readonly
            @click="showTimePicker2 = true"
          />
        </div>
      </div>
    </van-popup>

    <!-- 日期选择器 -->
    <van-popup v-model:show="showDatePicker" position="bottom" round>
      <van-datetime-picker
        :model-value="selectedDate"
        type="date"
        title="选择日期"
        :min-date="new Date()"
        :max-date="new Date(Date.now() + 24 * 60 * 60 * 1000)"
        @confirm="confirmDate"
        @cancel="showDatePicker = false"
      />
    </van-popup>

    <!-- 时间选择器 -->
    <van-popup v-model:show="showTimePicker2" position="bottom" round>
      <van-datetime-picker
        :model-value="selectedTime"
        type="time"
        title="选择时间"
        @confirm="confirmTimeOnly"
        @cancel="showTimePicker2 = false"
      />
    </van-popup>

    <!-- 朋友类别选择器 -->
    <van-popup v-model:show="showFriendCategoryPicker" position="bottom" round>
      <div class="simple-category-picker">
        <div class="picker-header">
          <van-button type="default" size="small" @click="showFriendCategoryPicker = false">取消</van-button>
          <span class="picker-title">选择朋友类别</span>
          <van-button type="primary" size="small" @click="confirmSimpleFriendCategory">确定</van-button>
        </div>
        <div class="category-list">
          <div 
            v-for="category in friendCategories" 
            :key="category"
            class="category-item"
            :class="{ active: selectedFriendCategory === category }"
            @click="selectedFriendCategory = category"
          >
            {{ category }}
            <van-icon v-if="selectedFriendCategory === category" name="success" class="check-icon" />
          </div>
        </div>
      </div>
    </van-popup>


  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { Toast } from 'vant'
import api from '../utils/request.js'

export default {
  name: 'DrinkingModeForm',
  emits: {
    start: (data) => true,
    cancel: () => true
  },
  setup(props, { emit }) {
    const loading = ref(false)
    const showTimePicker = ref(false)
    const showDatePicker = ref(false)
    const showTimePicker2 = ref(false)
    const showFriendCategoryPicker = ref(false)
    const companions = ref(['']) // 初始化一个空的输入框
    
    // 简单时间选择器的状态 - 延迟初始化避免响应式循环
    const selectedDate = ref(null)
    const selectedTime = ref(null)
    const tempDate = ref('')
    const tempTime = ref('')
    
    // 朋友类别选择器状态
    const selectedFriendCategory = ref('')
    
    const friendCategories = ref(['好友', '家人', '同事', '情侣', '陌生人'])
    const alcoholTypes = ref(['白酒', '啤酒', '洋酒', '红酒'])
    
    // 滚轮时间选择器数据
    const pickerColumns = ref([])
    const selectedDateIndex = ref(0)
    const selectedHourIndex = ref(0)
    const selectedMinuteIndex = ref(0)
    
    // 初始化空的picker列结构以避免渲染错误
    const initEmptyPickerColumns = () => {
      pickerColumns.value = [
        [{ text: '加载中...', value: '' }],
        [{ text: '加载中...', value: '' }],
        [{ text: '加载中...', value: '' }]
      ]
    }
    
    // 计算属性来检查picker是否已经初始化 - 简化检查避免响应式循环
    const isPickerReady = computed(() => {
      try {
        const columns = pickerColumns.value
        
        // 基本结构检查
        if (!Array.isArray(columns) || columns.length !== 3) {
          return false
        }
        
        // 只检查第一列的第一个元素来避免深度遍历
        if (!columns[0] || !Array.isArray(columns[0]) || columns[0].length === 0) {
          return false
        }
        
        // 检查是否还在加载状态
        return columns[0][0].text !== '加载中...'
      } catch (error) {
        console.error('检查picker状态时出错:', error)
        return false
      }
    })
    
    // 朋友类别选择器数据
    const friendCategoryColumns = ref([[{ text: '加载中...', value: '' }]])
    
    const formData = reactive({
      endReminderTime: '',
      sendSmsToEscort: false,
      emergencyContact: '',
      emergencyPhone: '',
      friendCategory: '',
      selectedAlcoholTypes: [], // 改为多选数组
      recordAudio: false,
      tomorrowTasks: '',
      startLocation: ''
    })

    const loadCategories = async () => {
      try {
        const response = await api.get('/api/get-categories')
        if (response.data.success) {
          friendCategories.value = response.data.friendCategories || []
          alcoholTypes.value = response.data.alcoholTypes || []
          console.log('分类数据加载成功 - 朋友类别:', friendCategories.value)
          console.log('分类数据加载成功 - 酒类:', alcoholTypes.value)
          
          // 如果从数据库获取的数据为空，使用默认数据
          if (friendCategories.value.length === 0) {
            friendCategories.value = ['好友', '家人', '同事', '情侣', '陌生人']
          }
          if (alcoholTypes.value.length === 0) {
            alcoholTypes.value = ['白酒', '啤酒', '洋酒', '红酒']
          }
        } else {
          console.error('获取分类数据失败:', response.data.message)
          useDefaultCategories()
        }
      } catch (error) {
        console.error('加载分类数据出错:', error)
        useDefaultCategories()
        Toast.fail('加载分类数据失败，使用默认数据')
      }
      // 生成朋友类别选择器数据
      generateFriendCategoryColumns()
    }

    const useDefaultCategories = () => {
      friendCategories.value = ['好友', '家人', '同事', '情侣', '陌生人']
      alcoholTypes.value = ['白酒', '啤酒', '洋酒', '红酒']
      // 生成朋友类别选择器数据
      generateFriendCategoryColumns()
    }

    // 生成朋友类别选择器的列数据
    const generateFriendCategoryColumns = () => {
      // 确保 friendCategories.value 是数组
      if (!Array.isArray(friendCategories.value) || friendCategories.value.length === 0) {
        console.error('朋友类别数据无效:', friendCategories.value)
        friendCategoryColumns.value = [[{ text: '好友', value: '好友' }]]
        return
      }
      
      const categoryColumn = friendCategories.value.map(category => ({
        text: category,
        value: category
      }))
      
      // 验证生成的数据
      if (Array.isArray(categoryColumn) && categoryColumn.length > 0) {
        friendCategoryColumns.value = [categoryColumn]
        console.log('朋友类别选择器列数据已生成:', categoryColumn.length, '项')
      } else {
        console.error('生成朋友类别数据失败')
        friendCategoryColumns.value = [[{ text: '好友', value: '好友' }]]
      }
    }

    // 生成滚轮选择器的列数据
    const generatePickerColumns = () => {
      console.log('开始生成时间选择器列数据...')
      const today = new Date()
      const dateColumn = []
      const hourColumn = []
      const minuteColumn = []
      
      try {
        // 生成今天和明天的日期
        for (let i = 0; i < 2; i++) {
          const date = new Date(today)
          date.setDate(today.getDate() + i)
          const month = (date.getMonth() + 1).toString().padStart(2, '0')
          const day = date.getDate().toString().padStart(2, '0')
          const weekDay = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][date.getDay()]
          const dateText = i === 0 ? '今天' : '明天'
          dateColumn.push({
            text: `${dateText} ${month}-${day} ${weekDay}`,
            value: `${new Date().getFullYear()}-${month}-${day}`
          })
        }
        
        // 生成小时选项 (0-23)
        for (let hour = 0; hour < 24; hour++) {
          const hourStr = hour.toString().padStart(2, '0')
          hourColumn.push({
            text: `${hourStr}时`,
            value: hourStr
          })
        }
        
        // 生成分钟选项 (00-59)
        for (let minute = 0; minute < 60; minute++) {
          const minuteStr = minute.toString().padStart(2, '0')
          minuteColumn.push({
            text: `${minuteStr}分`,
            value: minuteStr
          })
        }
        
        // 确保所有列都有数据
        if (dateColumn.length > 0 && hourColumn.length > 0 && minuteColumn.length > 0) {
          // 验证数据结构
          const isValidData = [dateColumn, hourColumn, minuteColumn].every(column => 
            Array.isArray(column) && column.every(item => 
              item && typeof item === 'object' && 
              typeof item.text === 'string' && 
              item.value !== undefined
            )
          )
          
          if (isValidData) {
            pickerColumns.value = [dateColumn, hourColumn, minuteColumn]
            console.log('滚轮选择器列数据已生成:', pickerColumns.value.length, '列')
            console.log('日期列:', dateColumn.length, '项')
            console.log('小时列:', hourColumn.length, '项')
            console.log('分钟列:', minuteColumn.length, '项')
          } else {
            console.error('生成的时间选择器数据结构无效')
            initEmptyPickerColumns()
          }
        } else {
          console.error('生成时间选择器数据失败，使用默认值')
          initEmptyPickerColumns()
        }
      } catch (error) {
        console.error('生成时间选择器数据时出错:', error)
        initEmptyPickerColumns()
      }
    }

    const addCompanion = () => {
      companions.value.push('') // 添加一个新的空输入框
    }

    const removeCompanion = (index) => {
      if (companions.value.length > 1) { // 至少保留一个输入框
        companions.value.splice(index, 1)
      }
    }

    // 滚轮选择器确认方法
    const confirmTime = ({ selectedValues, selectedOptions }) => {
      console.log('时间选择器确认被调用:', { selectedValues, selectedOptions })
      
      // 验证参数
      if (!selectedValues || !Array.isArray(selectedValues) || selectedValues.length < 3) {
        console.error('选中值不完整:', selectedValues)
        Toast.fail('选择数据不完整，请重试')
        return
      }
      
      // 验证 pickerColumns 状态
      if (!Array.isArray(pickerColumns.value) || pickerColumns.value.length !== 3) {
        console.error('时间选择器数据异常:', pickerColumns.value)
        Toast.fail('时间选择器数据异常，请刷新页面重试')
        return
      }
      
      const dateValue = selectedValues[0]
      const hourValue = selectedValues[1]
      const minuteValue = selectedValues[2]
      
      if (!dateValue || !hourValue || !minuteValue) {
        console.error('时间值不完整:', { dateValue, hourValue, minuteValue })
        Toast.fail('请选择完整的日期和时间')
        return
      }
      
      try {
        // 构建选择的时间
        const selectedDateTime = new Date(`${dateValue} ${hourValue}:${minuteValue}:00`)
        const currentTime = new Date()
        const minRequiredTime = new Date(currentTime.getTime() + 1 * 60 * 1000) // 当前时间 + 1分钟
        
        // 检查日期是否有效
        if (isNaN(selectedDateTime.getTime())) {
          console.error('日期解析失败:', `${dateValue} ${hourValue}:${minuteValue}:00`)
          Toast.fail('日期格式错误，请重新选择')
          return
        }
        
        // 校验时间必须比当前时间大1分钟
        if (selectedDateTime <= minRequiredTime) {
          Toast.fail('喝酒时长不能小于1分钟！')
          return
        }
        
        formData.endReminderTime = `${dateValue} ${hourValue}:${minuteValue}`
        showTimePicker.value = false
        Toast.success(`已设置提醒时间: ${formData.endReminderTime}`)
        console.log('时间选择成功:', formData.endReminderTime)
      } catch (error) {
        console.error('处理时间选择时出错:', error)
        Toast.fail('时间选择失败，请重试')
      }
    }

    // 简单时间选择器的确认方法
    const confirmDate = (value) => {
      try {
        // 先关闭选择器，避免响应式循环
        showDatePicker.value = false
        
        // 格式化日期 - 使用YYYY-MM-DD格式
        const year = value.getFullYear()
        const month = (value.getMonth() + 1).toString().padStart(2, '0')
        const day = value.getDate().toString().padStart(2, '0')
        const formattedDate = `${year}-${month}-${day}`
        
        // 使用nextTick延迟更新，避免递归更新
        setTimeout(() => {
          selectedDate.value = value
          tempDate.value = formattedDate
        }, 0)
        
      } catch (error) {
        console.error('确认日期时出错:', error)
        Toast.fail('日期选择失败')
      }
    }

    const confirmTimeOnly = (value) => {
      try {
        // 先关闭选择器，避免响应式循环
        showTimePicker2.value = false
        
        let formattedTime
        
        // 处理不同类型的时间值
        if (value instanceof Date) {
          // 如果是Date对象
          const hours = value.getHours().toString().padStart(2, '0')
          const minutes = value.getMinutes().toString().padStart(2, '0')
          formattedTime = `${hours}:${minutes}`
        } else if (typeof value === 'string') {
          // 如果已经是字符串格式，直接使用
          formattedTime = value
        } else if (value && typeof value === 'object' && value.hours !== undefined && value.minutes !== undefined) {
          // 如果是对象格式（如{hours: 14, minutes: 30}）
          const hours = value.hours.toString().padStart(2, '0')
          const minutes = value.minutes.toString().padStart(2, '0')
          formattedTime = `${hours}:${minutes}`
        } else {
          // 其他情况，使用当前时间
          const now = new Date()
          const hours = now.getHours().toString().padStart(2, '0')
          const minutes = now.getMinutes().toString().padStart(2, '0')
          formattedTime = `${hours}:${minutes}`
          console.warn('未知的时间格式，使用当前时间:', value)
        }
        
        // 使用nextTick延迟更新，避免递归更新
        setTimeout(() => {
          selectedTime.value = formattedTime
          tempTime.value = formattedTime
        }, 0)
        
      } catch (error) {
        console.error('确认时间时出错:', error)
        Toast.fail('时间选择失败')
      }
    }

    const confirmSimpleTime = () => {
      if (!tempDate.value || !tempTime.value) {
        Toast.fail('请选择完整的日期和时间')
        return
      }

      const selectedDateTime = new Date(`${tempDate.value} ${tempTime.value}:00`)
      const currentTime = new Date()
      const minRequiredTime = new Date(currentTime.getTime() + 1 * 60 * 1000)

      if (selectedDateTime <= minRequiredTime) {
        Toast.fail('喝酒时长不能小于1分钟！')
        return
      }

      formData.endReminderTime = `${tempDate.value} ${tempTime.value}`
      showTimePicker.value = false
      Toast.success(`已设置提醒时间: ${formData.endReminderTime}`)
    }

    // 简单朋友类别选择器确认方法
    const confirmSimpleFriendCategory = () => {
      if (!selectedFriendCategory.value) {
        Toast.fail('请选择朋友类别')
        return
      }
      
      formData.friendCategory = selectedFriendCategory.value
      showFriendCategoryPicker.value = false
      Toast.success(`已选择朋友类别: ${selectedFriendCategory.value}`)
    }

    // 朋友类别选择器确认方法（保留兼容性）
    const confirmFriendCategory = ({ selectedValues }) => {
      const category = selectedValues[0]
      if (category) {
        formData.friendCategory = category
        showFriendCategoryPicker.value = false
        Toast.success(`已选择朋友类别: ${category}`)
      }
    }

    // 酒类别多选切换
    const toggleAlcoholType = (alcoholType) => {
      const index = formData.selectedAlcoholTypes.indexOf(alcoholType)
      if (index > -1) {
        // 如果已选择，则移除
        formData.selectedAlcoholTypes.splice(index, 1)
      } else {
        // 如果未选择，则添加
        formData.selectedAlcoholTypes.push(alcoholType)
      }
      console.log('当前选择的酒类别:', formData.selectedAlcoholTypes)
    }

    // 手动位置输入相关状态
    const manualLocationInput = ref(false)
    const locationPlaceholder = ref('点击获取当前位置')
    const showManualInputButton = ref(true)
    
    const getCurrentLocation = () => {
      // 如果是手动输入模式，不执行自动定位
      if (manualLocationInput.value) {
        return
      }
      
      if (navigator.geolocation) {
        Toast.loading({
          message: '正在获取位置...',
          forbidClick: true,
          duration: 0
        })
        
        navigator.geolocation.getCurrentPosition(
          (position) => {
            const lat = position.coords.latitude
            const lng = position.coords.longitude
            formData.startLocation = `纬度:${lat.toFixed(6)}, 经度:${lng.toFixed(6)}`
            Toast.clear()
            Toast.success('位置获取成功')
            // 成功获取位置后，隐藏手动输入按钮
            showManualInputButton.value = false
          },
          (error) => {
            console.error('位置获取失败:', error)
            formData.startLocation = ''
            locationPlaceholder.value = '位置获取失败，请手动输入位置'
            Toast.clear()
            Toast.fail('位置获取失败，请手动输入位置')
            // 失败后显示手动输入按钮
            showManualInputButton.value = true
            // 自动切换到手动输入模式
            manualLocationInput.value = true
          },
          {
            enableHighAccuracy: true,
            timeout: 10000,
            maximumAge: 60000
          }
        )
      } else {
        formData.startLocation = ''
        locationPlaceholder.value = '浏览器不支持定位，请手动输入位置'
        Toast.fail('浏览器不支持定位功能')
        // 不支持定位时显示手动输入按钮
        showManualInputButton.value = true
        // 自动切换到手动输入模式
        manualLocationInput.value = true
      }
    }
    
    // 切换手动输入模式
    const toggleManualInput = () => {
      manualLocationInput.value = !manualLocationInput.value
      if (manualLocationInput.value) {
        locationPlaceholder.value = '请输入喝酒位置'
        formData.startLocation = ''
      } else {
        locationPlaceholder.value = '点击获取当前位置'
        formData.startLocation = ''
        getCurrentLocation()
      }
    }
    
    const startDrinking = async () => {
      // 表单验证
      const validCompanions = companions.value.filter(name => name.trim())
      if (validCompanions.length === 0) {
        Toast.fail('请至少填写一位同喝人员')
        return
      }

      if (!formData.endReminderTime) {
        Toast.fail('请选择结束提醒时间')
        return
      }

      if (!formData.emergencyContact.trim()) {
        Toast.fail('请输入紧急联系人')
        return
      }

      if (!formData.emergencyPhone.trim()) {
        Toast.fail('请输入紧急联系人电话')
        return
      }

      if (!formData.friendCategory) {
        Toast.fail('请选择朋友类别')
        return
      }

      if (formData.selectedAlcoholTypes.length === 0) {
        Toast.fail('请至少选择一种酒类别')
        return
      }

      if (!formData.startLocation.trim()) {
        Toast.fail('请获取当前位置')
        return
      }

      // 电话号码验证
      const phoneRegex = /^1[3-9]\d{9}$/
      if (!phoneRegex.test(formData.emergencyPhone.trim())) {
        Toast.fail('请输入正确的手机号码')
        return
      }

      loading.value = true
      try {
        const submitData = {
          ...formData,
          companions: validCompanions // 只提交非空的名字
        }
        
        emit('start', submitData)
      } catch (error) {
        Toast.fail('提交失败，请重试')
        console.error('提交错误:', error)
      } finally {
        loading.value = false
      }
    }

    onMounted(() => {
      // 延迟初始化日期对象，避免响应式循环
      setTimeout(() => {
        const now = new Date()
        if (!selectedDate.value) {
          selectedDate.value = new Date(now)
        }
        if (!selectedTime.value) {
          // 时间选择器期望字符串格式
          const hours = now.getHours().toString().padStart(2, '0')
          const minutes = now.getMinutes().toString().padStart(2, '0')
          selectedTime.value = `${hours}:${minutes}`
        }
      }, 0)
      
      // 初始化空的picker列结构
      initEmptyPickerColumns()
      // 先设置默认分类，确保有数据
      useDefaultCategories()
      // 然后尝试加载远程分类
      loadCategories()
      // 生成时间选择器数据
      generatePickerColumns()
      // 自动获取当前位置
      getCurrentLocation()
    })

    return {
      loading,
      showTimePicker,
      showDatePicker,
      showTimePicker2,
      showFriendCategoryPicker,
      pickerColumns,
      friendCategoryColumns,
      selectedDateIndex,
      selectedHourIndex,
      selectedMinuteIndex,
      selectedDate,
      selectedTime,
      tempDate,
      tempTime,
      selectedFriendCategory,
      companions,
      friendCategories,
      alcoholTypes,
      isPickerReady,

      formData,
      initEmptyPickerColumns,
      addCompanion,
      removeCompanion,
      confirmTime,
      confirmDate,
      confirmTimeOnly,
      confirmSimpleTime,
      confirmSimpleFriendCategory,
      confirmFriendCategory,
      toggleAlcoholType,
      getCurrentLocation,
      startDrinking,
      manualLocationInput,
      locationPlaceholder,
      showManualInputButton,
      toggleManualInput
    }
  }
}
</script>

<style scoped>
.drinking-mode-form {
  height: 100vh;
  overflow-y: auto;
  padding: 16px;
  background: #f7f8fa;
}

.form-header {
  text-align: center;
  margin-bottom: 20px;
}

.form-header h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
  color: #333;
}

.form-header p {
  margin: 0;
  font-size: 14px;
  color: #666;
}

.form-content {
  padding: 0;
}

.companion-tag {
  margin: 2px 4px 2px 0;
}

.companion-field {
  margin-bottom: 8px;
}

.remove-btn {
  min-width: 32px;
  height: 32px;
  border-radius: 50%;
  margin-left: 8px;
}

.add-btn {
  margin: 8px 0;
  border-style: dashed;
  background: transparent;
  color: #667eea;
  border-color: #667eea;
}

.button-group {
  display: flex;
  gap: 12px;
  margin-top: 24px;
  padding: 0 16px;
}

.cancel-btn,
.start-btn {
  flex: 1;
  font-size: 16px;
}

.cancel-btn {
  background-color: #f5f5f5;
  color: #666;
  border: 1px solid #ddd;
}

.start-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

/* 自定义表单样式 */
:deep(.van-field__label) {
  font-weight: 500;
  color: #333;
  min-width: 90px;
}

/* 滚轮时间选择器样式 */
:deep(.van-picker) {
  background: white;
}

:deep(.van-picker__toolbar) {
  background: #f7f8fa;
  border-bottom: 1px solid #eee;
}

:deep(.van-picker__confirm) {
  color: #667eea;
}

:deep(.van-picker__cancel) {
  color: #666;
}

:deep(.van-field__control) {
  color: #333;
}

:deep(.van-switch--on) {
  background-color: #667eea;
}

:deep(.van-field__body) {
  border-radius: 8px;
}

:deep(.van-cell) {
  border-radius: 8px;
  margin-bottom: 8px;
  border: 1px solid #f0f0f0;
}

:deep(.van-cell-group) {
  background: transparent;
}

:deep(.van-cell-group--inset) {
  border-radius: 12px;
  overflow: hidden;
}

/* 时间选择器样式 */
.time-picker-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background-color: #f7f8fa;
  border-bottom: 1px solid #eee;
}

.picker-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}

.picker-cancel {
  color: #666;
}

.picker-confirm {
  color: #667eea;
}

.date-time-container {
  padding: 16px;
}

.picker-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background-color: #f7f8fa;
  border-bottom: 1px solid #eee;
}

.picker-cancel {
  background: transparent;
  color: #666;
  border: none;
}

.picker-confirm {
  background: #667eea;
  border: none;
}

/* 自定义picker头部样式 */
.picker-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background-color: #f7f8fa;
  border-bottom: 1px solid #eee;
}

.picker-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}

/* 自定义picker样式 */
.custom-picker {
  min-height: 200px;
}

/* 备用选择器样式 */
.picker-debug {
  padding: 16px;
  background-color: #f5f5f5;
  border-top: 1px solid #eee;
}

.option-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
}

.option-item {
  padding: 8px 12px;
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
}

.option-item:hover {
  background-color: #e6f7ff;
  border-color: #1890ff;
}

.option-item.active {
  background-color: #1890ff;
  color: white;
  border-color: #1890ff;
}

/* 新的类别选择按钮样式 */
.category-options {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 12px 16px;
}

.category-option {
  padding: 8px 12px;
  background-color: #f5f5f5;
  border: 1px solid #ddd;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
  color: #333;
  display: flex;
  align-items: center;
  gap: 4px;
}

.category-option:hover {
  background-color: #e6f7ff;
  border-color: #1890ff;
}

.category-option.active {
  background-color: #667eea;
  color: white;
  border-color: #667eea;
}

.alcohol-option.active {
  background-color: #52c41a;
  border-color: #52c41a;
}

.check-icon {
  font-size: 12px;
  color: white;
}

.selected-summary {
  font-size: 12px;
  color: #666;
  font-weight: normal;
}

/* 选择器加载状态 */
.picker-loading {
  padding: 40px;
  text-align: center;
  color: #666;
}

/* 简单时间选择器样式 */
.time-picker-container {
  background: white;
}

.picker-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background-color: #f7f8fa;
  border-bottom: 1px solid #eee;
}

.picker-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}

.simple-time-picker {
  padding: 16px;
}

/* 简单朋友类别选择器样式 */
.simple-category-picker {
  background: white;
}

.category-list {
  padding: 16px;
  max-height: 300px;
  overflow-y: auto;
}

.category-item {
  padding: 12px 16px;
  border: 1px solid #eee;
  border-radius: 8px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.category-item:hover {
  background-color: #f0f8ff;
  border-color: #1890ff;
}

.category-item.active {
  background-color: #667eea;
  color: white;
  border-color: #667eea;
}

.category-item .check-icon {
  font-size: 16px;
  color: white;
}
</style>