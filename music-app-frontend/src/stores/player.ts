import { ref, computed } from 'vue'
import { defineStore } from 'pinia'
import type { Song } from '@/types/song'

type PlayMode = 'list' | 'random' | 'single'

export const usePlayerStore = defineStore('player', () => {
  // State
  const currentSong = ref<Song | null>(null)
  const playlist = ref<Song[]>([])
  const isPlaying = ref(false)
  const currentTime = ref(0)
  const duration = ref(0)
  const playMode = ref<PlayMode>('list')
  const volume = ref(0.8)
  
  // Getters
  const progress = computed(() => {
    if (duration.value === 0) return 0
    return (currentTime.value / duration.value) * 100
  })
  
  const hasNext = computed(() => playlist.value.length > 1)
  const hasPrev = computed(() => playlist.value.length > 1)
  
  // Actions
  const play = (song?: Song) => {
    if (song) {
      currentSong.value = song
    }
    isPlaying.value = true
  }
  
  const pause = () => {
    isPlaying.value = false
  }
  
  const togglePlay = () => {
    isPlaying.value = !isPlaying.value
  }
  
  const setPlaylist = (songs: Song[]) => {
    playlist.value = songs
  }
  
  const next = () => {
    // 实现下一首逻辑
  }
  
  const prev = () => {
    // 实现上一首逻辑
  }
  
  const seek = (time: number) => {
    currentTime.value = time
  }
  
  const setVolume = (val: number) => {
    volume.value = Math.max(0, Math.min(1, val))
  }
  
  return {
    currentSong,
    playlist,
    isPlaying,
    currentTime,
    duration,
    playMode,
    volume,
    progress,
    hasNext,
    hasPrev,
    play,
    pause,
    togglePlay,
    setPlaylist,
    next,
    prev,
    seek,
    setVolume
  }
})
