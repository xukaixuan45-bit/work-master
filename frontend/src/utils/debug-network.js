/**
 * 网络调试工具 - 用于诊断手机APP连接问题
 */

// 网络状态检测
export const checkNetworkStatus = async () => {
  const results = {
    timestamp: new Date().toISOString(),
    deviceInfo: {
      userAgent: navigator.userAgent,
      platform: navigator.platform,
      capacitor: !!window.Capacitor,
      location: window.location.href
    },
    networkTests: []
  }

  // 测试地址列表
  const testUrls = [
    'http://192.168.1.199:8081/api/test',
    'http://10.0.2.2:8081/api/test',
    'http://localhost:8081/api/test'
  ]

  console.log('🌐 开始网络诊断测试...')
  
  for (const url of testUrls) {
    const startTime = Date.now()
    try {
      const response = await fetch(url, {
        method: 'GET',
        mode: 'cors',
        headers: {
          'Content-Type': 'application/json',
          'X-Debug': 'true'
        },
        timeout: 5000
      })
      
      const duration = Date.now() - startTime
      const data = await response.json()
      
      results.networkTests.push({
        url,
        success: true,
        status: response.status,
        duration: duration + 'ms',
        response: data,
        headers: Object.fromEntries(response.headers.entries())
      })
      
      console.log(`✅ ${url} - 成功 (${duration}ms)`)
      
    } catch (error) {
      const duration = Date.now() - startTime
      results.networkTests.push({
        url,
        success: false,
        duration: duration + 'ms',
        error: {
          message: error.message,
          type: error.name,
          stack: error.stack
        }
      })
      
      console.error(`❌ ${url} - 失败 (${duration}ms):`, error.message)
    }
  }

  console.log('📊 网络诊断完成:', results)
  return results
}

// 获取详细的设备信息
export const getDeviceInfo = () => {
  const info = {
    // 基础信息
    userAgent: navigator.userAgent,
    platform: navigator.platform,
    language: navigator.language,
    
    // 网络信息
    connection: navigator.connection || navigator.mozConnection || navigator.webkitConnection,
    
    // Capacitor信息
    capacitor: {
      available: !!window.Capacitor,
      platform: window.Capacitor?.platform,
      version: window.Capacitor?.version,
      isNative: window.Capacitor?.isNative
    },
    
    // 位置信息
    location: {
      href: window.location.href,
      protocol: window.location.protocol,
      hostname: window.location.hostname,
      port: window.location.port,
      origin: window.location.origin
    },
    
    // 屏幕信息
    screen: {
      width: window.screen.width,
      height: window.screen.height,
      pixelRatio: window.devicePixelRatio
    }
  }

  console.log('📱 设备信息:', info)
  return info
}

// 测试实际的API请求
export const testApiRequest = async () => {
  console.log('🧪 开始测试实际API请求...')
  
  try {
    // 使用当前配置的API地址
    const baseURL = getCurrentBaseURL()
    console.log('当前API基础地址:', baseURL)
    
    const response = await fetch(`${baseURL}/api/test`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json'
      }
    })
    
    const data = await response.json()
    console.log('API请求成功:', data)
    return { success: true, data, baseURL }
    
  } catch (error) {
    console.error('API请求失败:', error)
    return { success: false, error: error.message, baseURL: getCurrentBaseURL() }
  }
}

// 获取当前实际使用的baseURL
function getCurrentBaseURL() {
  if (window.Capacitor) {
    const isEmulator = /10\.0\.2\.2/.test(window.location.href) || /localhost/.test(window.location.href)
    return isEmulator ? 'http://10.0.2.2:8081' : 'http://192.168.1.199:8081'
  }
  return 'http://localhost:8081'
}