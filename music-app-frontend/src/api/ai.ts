import request from '@/utils/request'

export interface AiGenerationRecord {
  id: number
  userId: number
  genType: 'playlist' | 'lyrics' | 'recommend'
  inputPrompt: string
  outputResult: string
  modelName: string
  costTokens: number
  status: string
  errorMsg?: string
  createdAt: string
  completedAt?: string
}

export const aiApi = {
  // AI生成歌单
  generatePlaylist(description: string): Promise<string> {
    return request.post('/ai/generate/playlist', null, { params: { description } })
  },

  // AI生成歌词
  generateLyrics(theme: string): Promise<string> {
    return request.post('/ai/generate/lyrics', null, { params: { theme } })
  },

  // AI聊天
  chatWithAi(message: string): Promise<string> {
    return request.post('/ai/chat', null, { params: { message } })
  },

  // 获取生成历史
  getGenerationHistory(): Promise<AiGenerationRecord[]> {
    return request.get('/ai/records')
  }
}
