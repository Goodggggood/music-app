import request from '@/utils/request'
import type { Song } from '@/types/song'

export interface PlayHistory {
  id: number
  userId: number
  songId: number
  songTitle: string
  songArtist: string
  songCoverUrl: string
  progress: number
  duration: number
  playedAt: string
}

export const playHistoryApi = {
  // 获取播放历史
  getHistory(limit: number = 50): Promise<PlayHistory[]> {
    return request.get('/play-history/list', { params: { limit } })
  },

  // 记录播放（上报进度）
  recordPlay(songId: number, progress: number, duration: number): Promise<void> {
    return request.post(`/play-history/${songId}`, null, {
      params: { progress, duration }
    })
  },

  // 获取推荐歌曲
  getRecommendations(): Promise<Song[]> {
    return request.get('/play-history/recommend')
  }
}
