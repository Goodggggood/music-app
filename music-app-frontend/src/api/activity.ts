import request from '@/utils/request'

export interface Activity {
  id: number
  title: string
  description: string
  activityType: string
  ruleConfig: string
  startTime: string
  endTime: string
  status: string
}

export const activityApi = {
  // 获取活动列表
  getActiveList(): Promise<Activity[]> {
    return request.get('/activity/list')
  },

  // 参与活动
  joinActivity(activityId: number): Promise<void> {
    return request.post(`/activity/${activityId}/join`)
  },

  // 每日签到
  dailySignIn(): Promise<void> {
    return request.post('/activity/daily-sign-in')
  }
}
