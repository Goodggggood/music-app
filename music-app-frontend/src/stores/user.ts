import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

export interface User {
  id: number
  phone: string
  nickname: string
  avatarUrl: string
  vipLevel: number
  vip: boolean
  balance: number
  points: number
}

const STORAGE_KEY = 'music_app_user'

// 从 localStorage 读取初始数据
const getStoredData = () => {
  try {
    const data = localStorage.getItem(STORAGE_KEY)
    console.log('从 localStorage 读取:', data)
    if (data) {
      const parsed = JSON.parse(data)
      console.log('解析后的数据:', parsed)
      return parsed
    }
  } catch (e) {
    console.error('读取用户数据失败', e)
    // 清除损坏的数据
    localStorage.removeItem(STORAGE_KEY)
  }
  return { user: null, accessToken: '' }
}

export const useUserStore = defineStore('user', () => {
  // 从 localStorage 初始化状态
  const stored = getStoredData()
  
  // State
  const user = ref<User | null>(stored.user)
  const accessToken = ref<string>(stored.accessToken)
  
  // Getters
  const isLoggedIn = computed(() => !!accessToken.value && !!user.value)
  const isVip = computed(() => (user.value?.vipLevel || 0) > 0)
  
  // 保存到 localStorage
  const saveToStorage = () => {
    const data = {
      user: user.value,
      accessToken: accessToken.value
    }
    localStorage.setItem(STORAGE_KEY, JSON.stringify(data))
    console.log('用户数据已保存:', data)
  }
  
  // Actions
  const setUser = (userData: User) => {
    user.value = userData
    saveToStorage()
  }
  
  const setToken = (token: string) => {
    accessToken.value = token
    saveToStorage()
  }
  
  const logout = () => {
    user.value = null
    accessToken.value = ''
    localStorage.removeItem(STORAGE_KEY)
  }
  
  return {
    user,
    accessToken,
    isLoggedIn,
    isVip,
    setUser,
    setToken,
    logout
  }
})
