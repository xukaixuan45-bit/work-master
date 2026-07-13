import { createApp } from 'vue'
import App from './src/App.vue'
import './src/style.css'

// 简化的路由配置，不包含复杂的Vant组件
import Home from './src/views/Home.vue'
import About from './src/views/About.vue'
import Profile from './src/views/Profile.vue'
import Login from './src/views/Login.vue'

const app = createApp({
  template: `
    <div id="app">
      <nav>
        <a href="/">首页</a>
        <a href="/about">关于</a>
        <a href="/profile">个人中心</a>
      </nav>
      <div class="content">
        <h1>酒后无忧 - 智能饮酒安全助手</h1>
        <p>这是一个专注于饮酒安全的移动应用程序。</p>
        <div class="features">
          <div class="feature">
            <h3>🍻 喝酒模式</h3>
            <p>智能记录和安全提醒</p>
            <button>开启喝酒模式</button>
          </div>
          <div class="feature">
            <h3>📖 喝酒记忆</h3>
            <p>回忆美好的喝酒时光</p>
            <button>查看历史记录</button>
          </div>
        </div>
      </div>
    </div>
  `,
  style: `
    #app { 
      font-family: Avenir, Helvetica, Arial, sans-serif;
      padding: 20px;
    }
    nav {
      display: flex;
      gap: 20px;
      margin-bottom: 20px;
    }
    nav a {
      text-decoration: none;
      color: #1976d2;
    }
    .features {
      display: grid;
      gap: 20px;
      margin-top: 20px;
    }
    .feature {
      border: 1px solid #ddd;
      padding: 20px;
      border-radius: 8px;
    }
    button {
      background: #1976d2;
      color: white;
      border: none;
      padding: 10px 20px;
      border-radius: 4px;
      cursor: pointer;
    }
  `
})

app.mount('#app')