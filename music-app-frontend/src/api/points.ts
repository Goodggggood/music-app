import request from '@/utils/request'

export interface PointsRecord {
  id: number
  userId: number
  actionType: 'earn' | 'spend'
  points: number
  action: string
  description: string
  createdAt: string
}

export interface PageResult<T> {
  list: T[]
  total: number
  page: number
  size: number
}

export const pointsApi = {
  // 获取积分记录
  getRecords(page: number = 0, size: number = 20): Promise<PageResult<PointsRecord>> {
    return request.get('/points/records', { params: { page, size } })
  },

  // 积分兑换
  exchange(points: number, exchangeType: string): Promise<void> {
    return request.post('/points/exchange', null, { params: { points, exchangeType } })
  }
}
