import request from '@/utils/request'

export interface Order {
  id: number
  orderNo: string
  userId: number
  orderType: 'song' | 'vip' | 'recharge'
  songId?: number
  vipDays?: number
  amount: number
  payChannel: string
  status: 'pending' | 'paid' | 'failed' | 'refunded'
  paidAt?: string
  createdAt: string
}

export interface CreateOrderParams {
  orderType: string
  songId?: number
  vipDays?: number
  amount: number
  payChannel: string
}

export const orderApi = {
  // 创建订单
  create(data: CreateOrderParams): Promise<Order> {
    return request.post('/order/create', data)
  },

  // 获取订单列表
  getList(page: number = 0, size: number = 10): Promise<{ list: Order[]; total: number; page: number; size: number }> {
    return request.get('/order/list', { params: { page, size } })
  },

  // 获取订单详情
  getDetail(orderNo: string): Promise<Order> {
    return request.get(`/order/${orderNo}`)
  }
}
