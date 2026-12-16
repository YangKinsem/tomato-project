/**
 * 应用全局配置
 */

// 从 localStorage 读取用户自定义的后端地址，默认使用开发代理
const storedServerUrl = localStorage.getItem('tomato_server_url')

// Capacitor 原生环境默认后端地址（需替换为实际服务器 IP）
const PRODUCTION_SERVER_URL = 'http://8.140.200.186:8088'

export const API_BASE_URL = storedServerUrl || '/v1'

export const getApiBaseUrl = (isNative: boolean) => {
  if (isNative && !storedServerUrl) {
    return PRODUCTION_SERVER_URL
  }
  return API_BASE_URL
}
