import axios from 'axios'
import { Capacitor } from '@capacitor/core'

// Capacitor 原生环境下无法使用 Vite proxy，需指向真实后端地址
// 用户可在设置页自定义服务器地址
const getBaseURL = () => {
  if (Capacitor.isNativePlatform()) {
    const stored = localStorage.getItem('tomato_server_url')
    return stored || 'http://8.140.200.186:8088/v1'
  }
  return '/v1'
}

const client = axios.create({
  baseURL: getBaseURL(),
  timeout: 10000,
})

// JWT 拦截器：请求头注入 token
client.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers['token'] = token
  }
  return config
})

// 跳转到登录页并标记原因
function redirectToLogin() {
  localStorage.removeItem('token')
  sessionStorage.setItem('token_expired', '1')
  if (window.location.pathname !== '/login') {
    window.location.href = '/login'
  }
}

// 响应拦截器：统一 401/403 处理
client.interceptors.response.use(
  (response) => {
    // 后端将认证失败包装为 HTTP 200 + code:401
    if (response.data?.code === 401) {
      redirectToLogin()
      return Promise.reject(new Error('未登录'))
    }
    return response
  },
  (error) => {
    const status = error.response?.status
    if (status === 401 || status === 403) {
      redirectToLogin()
    }
    return Promise.reject(error)
  },
)

export default client
