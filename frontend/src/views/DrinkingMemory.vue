<template>
  <div class="memory-container">
    <!-- 页面标题 -->
    <div class="memory-header">
        <h2>🍻 喝酒记忆</h2>
        <p class="memory-subtitle">记录每一次美好的聚会时光</p>
        <!-- 登录状态: {{ isLoggedIn ? '已登录' : '未登录' }} -->
      </div>

    <!-- 统计信息 -->
    <div class="stats-section">
      <van-row gutter="12">
        <van-col span="8">
          <div class="stat-card">
            <div class="stat-number">{{ totalSessions }}</div>
            <div class="stat-label">总次数</div>
          </div>
        </van-col>
        <van-col span="8">
          <div class="stat-card">
            <div class="stat-number">{{ totalHours }}</div>
            <div class="stat-label">总时长(小时)</div>
          </div>
        </van-col>
        <van-col span="8">
          <div class="stat-card">
            <div class="stat-number">{{ favoriteAlcohol }}</div>
            <div class="stat-label">最爱酒类</div>
          </div>
        </van-col>
      </van-row>
    </div>

    <!-- 记录列表 -->
    <div class="records-section">
      <h3 class="section-title">历史记录</h3>
      
      <!-- 加载状态 -->
      <van-loading v-if="loading" class="loading-center" size="24px">
        加载中...
      </van-loading>
      
      <!-- 错误状态 -->
      <div v-else-if="error" class="error-state">
        <van-empty description="{{ error }}">
          <template #description>
            <p>{{ error }}</p>
            <van-button type="primary" size="small" @click="loadRecords" style="margin-top: 16px;">
              重新加载
            </van-button>
          </template>
        </van-empty>
      </div>
      
      <!-- 空状态 -->
      <van-empty 
        v-else-if="!loading && records.length === 0"
        image="search"
        description="还没有喝酒记录哦"
      />
      
      <!-- 记录列表 -->
      <div v-else class="records-list">
        <van-card 
          v-for="record in records" 
          :key="record.id"
          class="record-card"
          @click="showRecordDetail(record)"
        >
          <template #title>
            <div class="record-title">
              <span class="alcohol-icon">{{ getAlcoholIcon(record.alcoholTypes) }}</span>
              <span>{{ formatAlcoholTypes(record.alcoholTypes) }}</span>
              <van-tag 
                :type="getStatusType(record.status)" 
                size="small"
                class="status-tag"
              >
                {{ getStatusText(record.status) }}
              </van-tag>
            </div>
          </template>
          
          <template #desc>
            <div class="record-info">
              <p class="record-time">
                <van-icon name="clock-o" />
                {{ formatDateTime(record.startTime) }}
              </p>
              <p class="record-duration">
                <van-icon name="fire-o" />
                时长: {{ calculateDuration(record.startTime, record.endTime) }}
              </p>
              <p v-if="record.companions && record.companions.length > 0" class="record-companions">
                <van-icon name="friends-o" />
                同喝: {{ record.companions.join(', ') }}
              </p>
              <p class="record-location" v-if="record.location">
                <van-icon name="location-o" />
                {{ record.location }}
              </p>
            </div>
          </template>
          
          <template #thumb>
            <div class="record-thumb">
              <div class="alcohol-avatar">{{ getAlcoholIcon(record.alcoholTypes) }}</div>
            </div>
          </template>
        </van-card>
        
        <!-- 分页控件 -->
        <van-pagination 
          v-if="totalPages > 1"
          v-model="currentPage" 
          :total-items="totalRecords" 
          :items-per-page="pageSize"
          @change="handlePageChange"
          class="pagination-bar"
        />
      </div>
    </div>

    <!-- 记录详情弹窗 -->
    <van-popup 
      v-model:show="showDetailDialog" 
      position="bottom" 
      :style="{ height: '70%' }"
      round
      closeable
    >
      <div class="detail-container" v-if="selectedRecord">
        <div class="detail-header">
          <h3>{{ formatAlcoholTypes(selectedRecord.alcoholTypes) }} 记录详情</h3>
          <p class="detail-date">{{ formatDateTime(selectedRecord.startTime) }}</p>
        </div>
        
        <div class="detail-content">
          <van-cell-group>
            <van-cell title="酒类" :value="formatAlcoholTypes(selectedRecord.alcoholTypes)" />
            <van-cell title="开始时间" :value="formatDateTime(selectedRecord.startTime)" />
            <van-cell title="结束时间" :value="formatDateTime(selectedRecord.endTime)" />
            <van-cell title="持续时长" :value="calculateDuration(selectedRecord.startTime, selectedRecord.endTime)" />
            <van-cell title="状态" :value="getStatusText(selectedRecord.status)" />
            <van-cell 
              v-if="selectedRecord.companions && selectedRecord.companions.length > 0"
              title="同喝人员" 
              :value="selectedRecord.companions.join(', ')" 
            />
            <van-cell 
              v-if="selectedRecord.emergencyContact"
              title="紧急联系人" 
              :value="selectedRecord.emergencyContact" 
            />
            <van-cell 
              v-if="selectedRecord.location"
              title="地点" 
              :value="selectedRecord.location" 
            />
          </van-cell-group>
          
          <div v-if="selectedRecord.notes" class="notes-section">
            <h4>备注</h4>
            <p class="notes-text">{{ selectedRecord.notes }}</p>
          </div>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { Toast } from 'vant'
import api from '../utils/request.js'

export default {
  name: 'DrinkingMemory',
  setup() {
    const loading = ref(true)
    const records = ref([])
    const error = ref('')
    const showDetailDialog = ref(false)
    const selectedRecord = ref(null)
    const isLoggedIn = computed(() => !!localStorage.getItem('token'))
    
    // 分页状态
    const currentPage = ref(1)
    const pageSize = ref(10)
    const totalRecords = ref(0)
    const totalPages = ref(0)
    const hasNext = ref(false)
    const hasPrevious = ref(false)
    
    // 所有数据缓存（用于统计计算）
    const allRecords = ref([])

    // 计算统计信息 - 基于所有数据
    const totalSessions = computed(() => allRecords.value.length)
    
    const totalHours = computed(() => {
      return allRecords.value.reduce((total, record) => {
        if (record.endTime) {
          const duration = new Date(record.endTime) - new Date(record.startTime)
          return total + Math.round(duration / (1000 * 60 * 60) * 10) / 10
        }
        return total
      }, 0)
    })
    
    const favoriteAlcohol = computed(() => {
      const alcoholCount = {}
      allRecords.value.forEach(record => {
        // 支持多种酒类统计
        if (Array.isArray(record.alcoholTypes)) {
          record.alcoholTypes.forEach(alcohol => {
            alcoholCount[alcohol] = (alcoholCount[alcohol] || 0) + 1
          })
        } else if (record.alcoholType) {
          // 向后兼容，如果还有旧的alcoholType字段
          alcoholCount[record.alcoholType] = (alcoholCount[record.alcoholType] || 0) + 1
        }
      })
      
      let maxCount = 0
      let favorite = '暂无'
      for (const [alcohol, count] of Object.entries(alcoholCount)) {
        if (count > maxCount) {
          maxCount = count
          favorite = alcohol
        }
      }
      return favorite
    })

    // 获取酒类图标（支持多种酒类）
    const getAlcoholIcon = (alcoholTypes) => {
      // 如果是数组，返回第一个酒类的图标，或者根据主要酒类选择
      if (Array.isArray(alcoholTypes)) {
        if (alcoholTypes.length === 0) return '🍻'
        
        // 定义酒类优先级（按常见程度）
        const priority = ['啤酒', '白酒', '红酒', '洋酒']
        
        // 找到优先级最高的酒类
        for (const type of priority) {
          if (alcoholTypes.includes(type)) {
            alcoholTypes = type
            break
          }
        }
        
        // 如果没有找到优先的，使用第一个
        if (Array.isArray(alcoholTypes)) {
          alcoholTypes = alcoholTypes[0]
        }
      }
      
      const icons = {
        '啤酒': '🍺',
        '白酒': '🥃',
        '红酒': '🍷',
        '洋酒': '🥂'
      }
      return icons[alcoholTypes] || '🍻'
    }

    // 格式化显示酒类（支持多种酒类）
    const formatAlcoholTypes = (alcoholTypes) => {
      if (!alcoholTypes || !Array.isArray(alcoholTypes) || alcoholTypes.length === 0) {
        return '未知'
      }
      
      if (alcoholTypes.length === 1) {
        return alcoholTypes[0]
      }
      
      // 多种酒类，显示前两个，如果更多则显示省略号
      if (alcoholTypes.length <= 2) {
        return alcoholTypes.join(', ')
      } else {
        return `${alcoholTypes.slice(0, 2).join(', ')} +${alcoholTypes.length - 2}`
      }
    }

    // 获取状态类型
    const getStatusType = (status) => {
      const types = {
        'completed': 'success',
        'ended_early': 'warning',
        'active': 'primary'
      }
      return types[status] || 'default'
    }

    // 获取状态文本
    const getStatusText = (status) => {
      const texts = {
        'completed': '正常结束',
        'ended_early': '提前结束',
        'active': '进行中'
      }
      return texts[status] || '未知'
    }

    // 格式化日期时间
    const formatDateTime = (dateString) => {
      if (!dateString) return '未知'
      const date = new Date(dateString)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }

    // 计算持续时长
    const calculateDuration = (startTime, endTime) => {
      if (!startTime || !endTime) return '未知'
      
      const start = new Date(startTime)
      const end = new Date(endTime)
      const duration = end - start
      
      const hours = Math.floor(duration / (1000 * 60 * 60))
      const minutes = Math.floor((duration % (1000 * 60 * 60)) / (1000 * 60))
      
      if (hours > 0) {
        return `${hours}小时${minutes}分钟`
      } else {
        return `${minutes}分钟`
      }
    }

    // 显示记录详情
    const showRecordDetail = (record) => {
      selectedRecord.value = record
      showDetailDialog.value = true
    }

    // 分页处理函数
    const handlePageChange = (page) => {
      currentPage.value = page
      loadRecords(page)
    }

    // 加载历史记录
    const loadRecords = async (page = 1) => {
      try {
        loading.value = true
        error.value = ''
        
        // 调试：检查登录状态
        const token = localStorage.getItem('token')
        const user = localStorage.getItem('user')
        console.log('当前登录状态:', { token: !!token, user: user ? JSON.parse(user) : null })
        
        // 如果用户未登录，直接使用模拟数据
        if (!token) {
          console.log('用户未登录，使用模拟数据')
          loadMockData()
          loading.value = false
          return
        }
        
        // 如果是第一页，先尝试获取所有数据用于统计计算
        if (page === 1) {
          try {
            const allDataResponse = await api.get('/api/drinking-records?page=1&pageSize=1000')
            if (allDataResponse.data && allDataResponse.data.success && allDataResponse.data.records) {
              allRecords.value = allDataResponse.data.records
            }
          } catch (statsError) {
            console.warn('获取所有统计数据失败:', statsError)
            // 继续加载当前页数据
          }
        }
        
        // 尝试加载真实数据，带分页参数
        const response = await api.get(`/api/drinking-records?page=${page}&pageSize=${pageSize.value}`)
        console.log('API响应数据:', response.data)
        
        if (response.data && response.data.success && response.data.records) {
          console.log('成功获取记录:', response.data.records.length, '条')
          console.log('分页信息:', { page: response.data.page, total: response.data.total, totalPages: response.data.totalPages })
          
          // 更新分页状态
          currentPage.value = response.data.page
          totalRecords.value = response.data.total
          totalPages.value = response.data.totalPages
          hasNext.value = response.data.hasNext
          hasPrevious.value = response.data.hasPrevious
          
          // 更新记录数据（当前页数据）
          records.value = response.data.records.sort((a, b) => 
            new Date(b.startTime) - new Date(a.startTime)
          )
          
          // 注意：这里需要获取所有数据用于统计计算
          // 由于API只返回当前页数据，我们需要额外请求所有数据
          // 或者后端需要提供专门的统计接口
          if (page === 1) {
            // 如果是第一页，尝试获取所有数据用于统计
            try {
              const allDataResponse = await api.get('/api/drinking-records?page=1&pageSize=1000')
              if (allDataResponse.data && allDataResponse.data.success && allDataResponse.data.records) {
                allRecords.value = allDataResponse.data.records
              } else {
                allRecords.value = response.data.records // 回退到当前页数据
              }
            } catch (statsError) {
              console.warn('获取所有数据失败，使用当前页数据进行统计:', statsError)
              allRecords.value = response.data.records // 回退到当前页数据
            }
          }
        } else {
          // 如果API返回空数据或格式不正确，使用模拟数据
          console.warn('API返回数据格式不正确，使用模拟数据')
          loadMockData()
        }
      } catch (error) {
        console.error('加载记录失败:', error)
        console.error('错误详情:', error.response?.data || error.message)
        error.value = '加载历史记录失败，请检查网络连接'
        // 出错时使用模拟数据作为备选
        loadMockData()
      } finally {
        loading.value = false
      }
    }

    // 加载模拟数据
    const loadMockData = () => {
      const allMockData = [
        {
          id: 1,
          alcoholTypes: ['啤酒', '白酒'],  // 多种酒类
          startTime: '2024-01-15T19:00:00',
          endTime: '2024-01-15T22:30:00',
          status: 'completed',
          companions: ['张三', '李四'],
          emergencyContact: '王五',
          location: '某某酒吧',
          notes: '和朋友聚会，气氛很好'
        },
        {
          id: 2,
          alcoholTypes: ['白酒'],  // 单一酒类
          startTime: '2024-01-10T18:30:00',
          endTime: '2024-01-10T21:00:00',
          status: 'ended_early',
          companions: ['同事A'],
          emergencyContact: '家人',
          location: '公司聚餐',
          notes: '公司年会，提前离开'
        },
        {
          id: 3,
          alcoholTypes: ['红酒', '洋酒', '啤酒'],  // 多种酒类
          startTime: '2024-01-05T20:00:00',
          endTime: '2024-01-05T23:00:00',
          status: 'completed',
          companions: [],
          emergencyContact: '朋友',
          location: '家中',
          notes: '独自品酒，放松心情'
        },
        {
          id: 4,
          alcoholTypes: ['洋酒'],  // 单一酒类
          startTime: '2023-12-25T21:00:00',
          endTime: '2023-12-26T01:30:00',
          status: 'completed',
          companions: ['小王', '小李', '小赵'],
          emergencyContact: '室友',
          location: 'KTV包厢',
          notes: '圣诞节聚会，玩得很开心'
        },
        {
          id: 5,
          alcoholTypes: ['啤酒', '白酒'],  // 多种酒类
          startTime: '2023-12-20T18:00:00',
          endTime: '2023-12-20T20:30:00',
          status: 'completed',
          companions: ['老同学'],
          emergencyContact: '家人',
          location: '烧烤店',
          notes: '老同学聚会，回忆青春'
        },
        // 添加更多模拟数据以测试分页
        {
          id: 6,
          alcoholTypes: ['红酒'],
          startTime: '2023-12-15T19:30:00',
          endTime: '2023-12-15T22:00:00',
          status: 'completed',
          companions: ['女朋友'],
          emergencyContact: '闺蜜',
          location: '西餐厅',
          notes: '浪漫晚餐，品尝红酒'
        },
        {
          id: 7,
          alcoholTypes: ['啤酒', '洋酒'],
          startTime: '2023-12-10T20:00:00',
          endTime: '2023-12-11T01:00:00',
          status: 'completed',
          companions: ['大学同学'],
          emergencyContact: '室友',
          location: '夜店',
          notes: '大学同学聚会，通宵畅饮'
        },
        {
          id: 8,
          alcoholTypes: ['白酒'],
          startTime: '2023-12-05T18:00:00',
          endTime: '2023-12-05T20:00:00',
          status: 'ended_early',
          companions: ['领导'],
          emergencyContact: '同事',
          location: '高档酒店',
          notes: '商务宴请，控制饮酒量'
        },
        {
          id: 9,
          alcoholTypes: ['啤酒'],
          startTime: '2023-11-30T19:00:00',
          endTime: '2023-11-30T22:00:00',
          status: 'completed',
          companions: ['发小'],
          emergencyContact: '家人',
          location: '大排档',
          notes: '与发小重聚，回忆童年'
        },
        {
          id: 10,
          alcoholTypes: ['红酒', '白酒'],
          startTime: '2023-11-25T18:30:00',
          endTime: '2023-11-25T23:30:00',
          status: 'completed',
          companions: ['亲戚'],
          emergencyContact: '父母',
          location: '家中',
          notes: '家庭聚会，各种酒类都尝了一些'
        },
        {
          id: 11,
          alcoholTypes: ['洋酒'],
          startTime: '2023-11-20T21:00:00',
          endTime: '2023-11-21T02:00:00',
          status: 'completed',
          companions: ['外国朋友'],
          emergencyContact: '翻译',
          location: '酒吧',
          notes: '与外国朋友交流，品尝洋酒'
        },
        {
          id: 12,
          alcoholTypes: ['啤酒'],
          startTime: '2023-11-15T19:00:00',
          endTime: '2023-11-15T21:30:00',
          status: 'completed',
          companions: ['同事'],
          emergencyContact: '家人',
          location: '公司附近餐厅',
          notes: '周五小聚，放松一周的工作压力'
        }
      ]
      
      // 缓存所有数据用于统计计算
      allRecords.value = allMockData
      
      // 模拟分页逻辑
      const startIndex = (currentPage.value - 1) * pageSize.value
      const endIndex = Math.min(startIndex + pageSize.value, allMockData.length)
      
      // 更新分页信息
      totalRecords.value = allMockData.length
      totalPages.value = Math.ceil(allMockData.length / pageSize.value)
      hasNext.value = currentPage.value < totalPages.value
      hasPrevious.value = currentPage.value > 1
      
      // 返回当前页数据
      records.value = allMockData.slice(startIndex, endIndex)
    }

    onMounted(() => {
      loadRecords()
    })

    return {
      loading,
      records,
      error,
      showDetailDialog,
      selectedRecord,
      totalSessions,
      totalHours,
      favoriteAlcohol,
      isLoggedIn,
      // 分页状态
      currentPage,
      pageSize,
      totalRecords,
      totalPages,
      hasNext,
      hasPrevious,
      // 函数
      getAlcoholIcon,
      getStatusType,
      getStatusText,
      formatDateTime,
      formatAlcoholTypes,
      calculateDuration,
      showRecordDetail,
      loadRecords,
      handlePageChange
    }
  }
}
</script>

<style scoped>
.memory-container {
  padding: 16px;
  background-color: #f8f9fa;
  min-height: 100vh;
}

.memory-header {
  text-align: center;
  margin-bottom: 24px;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  color: white;
}

.memory-header h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: bold;
}

.memory-subtitle {
  margin: 0;
  opacity: 0.9;
  font-size: 14px;
}

.stats-section {
  margin-bottom: 24px;
}

.stat-card {
  background: white;
  padding: 16px;
  border-radius: 12px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.stat-number {
  font-size: 20px;
  font-weight: bold;
  color: #667eea;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 12px;
  color: #666;
}

.records-section {
  margin-bottom: 60px;
}

.section-title {
  margin: 0 0 16px 0;
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.loading-center {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 200px;
}

.records-list {
  space-y: 12px;
}

.record-card {
  margin-bottom: 12px;
  border-radius: 12px;
  overflow: hidden;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: transform 0.2s ease;
}

.record-card:hover {
  transform: translateY(-2px);
}

.record-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.alcohol-icon {
  font-size: 18px;
}

.status-tag {
  margin-left: auto;
}

.record-info {
  margin-top: 8px;
}

.record-info p {
  margin: 4px 0;
  font-size: 14px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 4px;
}

.record-thumb {
  display: flex;
  align-items: center;
  justify-content: center;
}

.alcohol-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.detail-container {
  padding: 20px;
}

.detail-header {
  text-align: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #eee;
}

.detail-header h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
  color: #333;
}

.detail-date {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.detail-content {
  margin-top: 16px;
}

.notes-section {
  margin-top: 20px;
  padding: 16px;
  background-color: #f8f9fa;
  border-radius: 8px;
}

.notes-section h4 {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #333;
}

.notes-text {
  margin: 0;
  color: #666;
  line-height: 1.6;
}

/* 卡片内容样式 */
:deep(.van-card__content) {
  padding: 16px;
}

:deep(.van-card__thumb) {
  width: 60px;
  height: 60px;
}

/* 空状态样式 */
:deep(.van-empty) {
  padding: 60px 20px;
}

/* 分页控件样式 */
.pagination-bar {
  margin-top: 20px;
  padding: 16px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

:deep(.van-pagination__item) {
  border-radius: 8px;
  margin: 0 2px;
}

:deep(.van-pagination__item--active) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: #667eea;
  color: white;
}
</style>