import request from '@/utils/request'
import type { User } from '@/stores/user'

export interface UserStats {
  favoriteCount: number
  playCount: number
  points: number
  balance: number
  isVip: boolean
  vipLevel: number
}

export const userApi = {
  // 获取用户信息
  getUserInfo(): Promise<User> {
    return request.get('/user/info')
  },

  // 更新用户信息
  updateUserInfo(data: { nickname?: string; avatarUrl?: string }): Promise<User> {
    return request.put('/user/info', data)
  },

  // 获取用户统计（收藏数、播放量、积分、余额等）
  getUserStats(): Promise<UserStats> {
    return request.get('/user/stats')
  },

  // 充值
  recharge(amount: number, payChannel: string): Promise<void> {
    return request.post('/user/recharge', null, { params: { amount, payChannel } })
  },

  // 获取余额
  getBalance(): Promise<number> {
    return request.get('/user/balance')
  },

  // 获取积分
  getPoints(): Promise<number> {
    return request.get('/user/points')
  },

  // 检查VIP状态
  checkVip(): Promise<boolean> {
    return request.get('/user/vip/check')
  }
}
