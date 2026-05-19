import request from '@/utils/request'
import type { Song } from '@/types/song'

export interface SongQuery {
  page?: number
  size?: number
  categoryId?: number
  keyword?: string
  isVipOnly?: boolean
}

export interface PageResult<T> {
  list: T[]
  total: number
  page: number
  size: number
}

export const songApi = {
  // 获取歌曲列表
  getSongs(params: SongQuery): Promise<PageResult<Song>> {
    return request.get('/song/list', { params })
  },
  
  // 获取歌曲详情
  getSongDetail(id: number): Promise<Song> {
    return request.get(`/song/${id}`)
  },
  
  // 搜索歌曲
  searchSongs(keyword: string): Promise<Song[]> {
    return request.get('/song/search', { params: { keyword } })
  },
  
  // 获取推荐歌曲
  getRecommendations(): Promise<Song[]> {
    return request.get('/play-history/recommend')
  },
  
  // 获取收藏列表
  getFavorites(): Promise<PageResult<Song>> {
    return request.get('/favorite/list')
  },
  
  // 添加收藏
  addFavorite(songId: number): Promise<void> {
    return request.post(`/favorite/${songId}`)
  },
  
  // 取消收藏
  removeFavorite(songId: number): Promise<void> {
    return request.delete(`/favorite/${songId}`)
  }
}
