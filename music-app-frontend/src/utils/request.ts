import axios from 'axios'
import router from '@/router'

// 后端基础 URL（用于图片等静态资源）
export const API_BASE_URL = 'http://localhost:8080'

// 创建 axios 实例
const request = axios.create({
  baseURL: `${API_BASE_URL}/api`,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 辅助函数：将相对图片路径转换为完整 URL
export const getFullImageUrl = (url: string | null | undefined): string => {
  if (!url) return ''
  if (url.startsWith('http://') || url.startsWith('https://')) {
    return url
  }
  // 相对路径，添加后端基础 URL
  return `${API_BASE_URL}${url.startsWith('/') ? '' : '/'}${url}`
}

// 从 localStorage 直接读取 token（避免 Pinia 初始化问题）
const getToken = () => {
  try {
    const data = localStorage.getItem('music_app_user')
    console.log('请求拦截器读取 localStorage:', data)
    if (data) {
      const parsed = JSON.parse(data)
      console.log('请求拦截器 token:', parsed.accessToken)
      return parsed.accessToken || ''
    }
  } catch (e) {
    console.error('读取 token 失败', e)
  }
  return ''
}

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    const { code, message, data } = response.data
    
    if (code === 200) {
      return data
    } else {
      // 业务错误
      return Promise.reject(new Error(message || '请求失败'))
    }
  },
  (error) => {
    // 仅返回错误，让组件自行处理
    return Promise.reject(error)
  }
)

export default request
