<template>
  <div class="debug-network">
    <h1>🔍 网络连接调试工具</h1>
    
    <div class="debug-section">
      <h2>设备信息</h2>
      <button @click="getDeviceInfo" class="btn btn-primary">获取设备信息</button>
      <div v-if="deviceInfo" class="info-box">
        <pre>{{ JSON.stringify(deviceInfo, null, 2) }}</pre>
      </div>
    </div>

    <div class="debug-section">
      <h2>网络测试</h2>
      <button @click="runNetworkTests" class="btn btn-primary">运行网络测试</button>
      <div v-if="networkResults" class="info-box">
        <h3>测试结果：</h3>
        <div v-for="(test, index) in networkResults.networkTests" :key="index" class="test-result">
          <div class="test-url">{{ test.url }}</div>
          <div class="test-status" :class="{ success: test.success, failed: !test.success }">
            {{ test.success ? '✅ 成功' : '❌ 失败' }}
            <span class="duration">({{ test.duration }})</span>
          </div>
          <div v-if="test.error" class="test-error">
            {{ test.error.message }}
          </div>
          <div v-if="test.response" class="test-response">
            响应: {{ JSON.stringify(test.response) }}
          </div>
        </div>
      </div>
    </div>

    <div class="debug-section">
      <h2>实际API测试</h2>
      <button @click="testApiRequest" class="btn btn-primary">测试实际API请求</button>
      <div v-if="apiTestResult" class="info-box">
        <div class="test-status" :class="{ success: apiTestResult.success, failed: !apiTestResult.success }">
          {{ apiTestResult.success ? '✅ API请求成功' : '❌ API请求失败' }}
        </div>
        <div v-if="apiTestResult.baseURL" class="api-url">
          使用的API地址: {{ apiTestResult.baseURL }}
        </div>
        <div v-if="apiTestResult.error" class="test-error">
          错误: {{ apiTestResult.error }}
        </div>
        <div v-if="apiTestResult.data" class="test-response">
          响应数据: {{ JSON.stringify(apiTestResult.data) }}
        </div>
      </div>
    </div>

    <div class="debug-section">
      <h2>控制台日志</h2>
      <div class="log-box" ref="logBox">
        <div v-for="(log, index) in logs" :key="index" class="log-entry" :class="log.type">
          [{{ log.timestamp }}] {{ log.message }}
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { checkNetworkStatus, getDeviceInfo, testApiRequest } from '@/utils/debug-network.js'

export default {
  name: 'DebugNetwork',
  data() {
    return {
      deviceInfo: null,
      networkResults: null,
      apiTestResult: null,
      logs: []
    }
  },
  methods: {
    addLog(message, type = 'info') {
      const timestamp = new Date().toLocaleTimeString()
      this.logs.push({ timestamp, message, type })
      this.$nextTick(() => {
        const logBox = this.$refs.logBox
        if (logBox) {
          logBox.scrollTop = logBox.scrollHeight
        }
      })
    },

    async getDeviceInfo() {
      this.addLog('正在获取设备信息...')
      try {
        this.deviceInfo = getDeviceInfo()
        this.addLog('设备信息获取成功', 'success')
      } catch (error) {
        this.addLog(`获取设备信息失败: ${error.message}`, 'error')
      }
    },

    async runNetworkTests() {
      this.addLog('开始网络测试...')
      try {
        this.networkResults = await checkNetworkStatus()
        const successCount = this.networkResults.networkTests.filter(t => t.success).length
        const totalCount = this.networkResults.networkTests.length
        this.addLog(`网络测试完成: ${successCount}/${totalCount} 个测试通过`, 'success')
      } catch (error) {
        this.addLog(`网络测试失败: ${error.message}`, 'error')
      }
    },

    async testApiRequest() {
      this.addLog('开始测试实际API请求...')
      try {
        this.apiTestResult = await testApiRequest()
        if (this.apiTestResult.success) {
          this.addLog(`API请求成功: ${this.apiTestResult.baseURL}`, 'success')
        } else {
          this.addLog(`API请求失败: ${this.apiTestResult.error}`, 'error')
        }
      } catch (error) {
        this.addLog(`API测试失败: ${error.message}`, 'error')
      }
    }
  },
  mounted() {
    this.addLog('调试工具已加载')
    this.addLog('建议按顺序点击按钮进行测试')
  }
}
</script>

<style scoped>
.debug-network {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.debug-section {
  margin-bottom: 30px;
  padding: 20px;
  border: 1px solid #ddd;
  border-radius: 8px;
  background: #f9f9f9;
}

.debug-section h2 {
  margin-top: 0;
  color: #333;
}

.btn {
  padding: 10px 20px;
  margin: 5px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.btn-primary {
  background: #007bff;
  color: white;
}

.btn-primary:hover {
  background: #0056b3;
}

.info-box {
  margin-top: 15px;
  padding: 15px;
  background: white;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.info-box pre {
  margin: 0;
  white-space: pre-wrap;
  font-size: 12px;
}

.test-result {
  margin-bottom: 15px;
  padding: 10px;
  border-left: 4px solid #ddd;
  background: #f5f5f5;
}

.test-url {
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.test-status {
  font-weight: bold;
}

.test-status.success {
  color: #28a745;
}

.test-status.failed {
  color: #dc3545;
}

.duration {
  color: #666;
  font-size: 12px;
}

.test-error {
  color: #dc3545;
  font-size: 12px;
  margin-top: 5px;
}

.test-response {
  color: #28a745;
  font-size: 12px;
  margin-top: 5px;
}

.api-url {
  color: #007bff;
  font-weight: bold;
  margin: 10px 0;
}

.log-box {
  height: 300px;
  overflow-y: auto;
  background: #1e1e1e;
  color: #fff;
  padding: 10px;
  font-family: 'Courier New', monospace;
  font-size: 12px;
}

.log-entry {
  margin-bottom: 5px;
}

.log-entry.info {
  color: #17a2b8;
}

.log-entry.success {
  color: #28a745;
}

.log-entry.error {
  color: #dc3545;
}
</style>