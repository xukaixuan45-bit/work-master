<template>
  <div class="page">
    <h1 class="page-title">关于应用</h1>
    
    <div class="card">
      <h3>技术栈</h3>
      <van-cell-group>
        <van-cell title="前端框架" value="Vue 3" />
        <van-cell title="构建工具" value="Vite" />
        <van-cell title="UI组件库" value="Vant 4" />
        <van-cell title="HTTP客户端" value="Axios" />
        <van-cell title="路由管理" value="Vue Router 4" />
      </van-cell-group>
    </div>
    
    <div class="card">
      <h3>后端技术</h3>
      <van-cell-group>
        <van-cell title="后端框架" value="Spring Boot" />
        <van-cell title="开发语言" value="Java" />
        <van-cell title="数据库" value="MySQL" />
        <van-cell title="API设计" value="RESTful" />
      </van-cell-group>
    </div>
    
    <div class="card">
      <h3>项目特点</h3>
      <ul class="feature-list">
        <li>前后端分离架构</li>
        <li>移动端响应式设计</li>
        <li>现代化的开发技术栈</li>
        <li>组件化开发模式</li>
        <li>跨域配置支持</li>
      </ul>
    </div>
  </div>
</template>

<script>
export default {
  name: 'About'
}
</script>

<style scoped>
.feature-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.feature-list li {
  padding: 8px 0;
  border-bottom: 1px solid #eee;
  color: #666;
}

.feature-list li:last-child {
  border-bottom: none;
}

.feature-list li::before {
  content: '✓';
  color: #07c160;
  font-weight: bold;
  margin-right: 8px;
}
</style>