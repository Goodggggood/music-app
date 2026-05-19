<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { usePlayerStore } from '@/stores/player'
import { songApi } from '@/api/song'
import type { Song } from '@/types/song'
import { showToast, showLoadingToast, closeToast } from 'vant'
import { getFullImageUrl } from '@/utils/request'

const route = useRoute()
const router = useRouter()
const playerStore = usePlayerStore()

const song = ref<Song | null>(null)
const isFavorite = ref(false)
const loading = ref(false)

onMounted(() => {
  const songId = Number(route.params.id)
  loadSongDetail(songId)
  checkFavoriteStatus(songId)
})

const loadSongDetail = async (id: number) => {
  try {
    song.value = await songApi.getSongDetail(id)
  } catch {
    showToast('加载失败')
    router.back()
  }
}

const checkFavoriteStatus = async (songId: number) => {
  try {
    const result = await songApi.getFavorites()
    const ids = (result?.list || []).map((s: Song) => s.id)
    isFavorite.value = ids.includes(songId)
  } catch {
    isFavorite.value = false
  }
}

const isCurrentSong = computed(() => playerStore.currentSong?.id === song.value?.id)
const isPlaying = computed(() => isCurrentSong.value && playerStore.isPlaying)

const progressPercent = computed(() => {
  if (!playerStore.duration) return 0
  return Math.round((playerStore.currentTime / playerStore.duration) * 100)
})

const formatTime = (s: number) => {
  const m = Math.floor(s / 60)
  return `${m}:${String(Math.floor(s % 60)).padStart(2, '0')}`
}

const togglePlay = () => {
  if (!song.value) return
  if (isCurrentSong.value) {
    playerStore.togglePlay()
  } else {
    playerStore.play(song.value)
  }
}

const toggleFavorite = async () => {
  if (!song.value) return
  loading.value = true
  showLoadingToast({ message: '处理中...', forbidClick: true })
  try {
    if (isFavorite.value) {
      await songApi.removeFavorite(song.value.id)
      showToast('已取消收藏')
      isFavorite.value = false
    } else {
      await songApi.addFavorite(song.value.id)
      showToast('已收藏')
      isFavorite.value = true
    }
  } catch (error: any) {
    showToast(error.response?.data?.message || '操作失败')
    if (song.value) checkFavoriteStatus(song.value.id)
  } finally {
    loading.value = false
    closeToast()
  }
}
</script>

<template>
  <div class="player-page" v-if="song">
    <!-- 背景模糊封面 -->
    <div class="bg-blur">
      <van-image :src="getFullImageUrl(song.coverUrl)" width="100%" height="100%" fit="cover" />
    </div>
    <div class="bg-overlay" />

    <!-- 顶部导航 -->
    <div class="nav-bar">
      <button class="back-btn" @click="router.back()">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
          <polyline points="15,18 9,12 15,6"/>
        </svg>
      </button>
      <div class="nav-center">
        <p class="nav-label">正在播放</p>
      </div>
      <button class="more-btn" @click="showToast('更多功能开发中')">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
          <circle cx="12" cy="5" r="2"/><circle cx="12" cy="12" r="2"/><circle cx="12" cy="19" r="2"/>
        </svg>
      </button>
    </div>

    <!-- 专辑封面 -->
    <div class="cover-area">
      <div class="cover-wrap" :class="{ spinning: isPlaying }">
        <van-image
          :src="getFullImageUrl(song.coverUrl)"
          width="100%"
          height="100%"
          fit="cover"
          radius="50%"
        />
        <div class="cover-center" />
      </div>
    </div>

    <!-- 歌曲信息 -->
    <div class="song-info">
      <div class="info-left">
        <h1 class="song-title">{{ song.title }}</h1>
        <p class="song-artist">{{ song.artist }}<span v-if="song.album"> · {{ song.album }}</span></p>
      </div>
      <button class="fav-btn" @click="toggleFavorite" :class="{ active: isFavorite }">
        <svg width="24" height="24" viewBox="0 0 24 24" :fill="isFavorite ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2">
          <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/>
        </svg>
      </button>
    </div>

    <!-- 进度条 -->
    <div class="progress-area" v-if="isCurrentSong">
      <div class="progress-bar">
        <div class="progress-fill" :style="{ width: progressPercent + '%' }" />
        <div class="progress-thumb" :style="{ left: progressPercent + '%' }" />
      </div>
      <div class="time-row">
        <span class="time-text">{{ formatTime(playerStore.currentTime) }}</span>
        <span class="time-text">{{ formatTime(playerStore.duration) }}</span>
      </div>
    </div>
    <div class="progress-area" v-else>
      <div class="progress-bar">
        <div class="progress-fill" style="width: 0%" />
      </div>
      <div class="time-row">
        <span class="time-text">0:00</span>
        <span class="time-text">{{ formatTime(song.duration) }}</span>
      </div>
    </div>

    <!-- 播放控制 -->
    <div class="controls">
      <button class="ctrl-btn" @click="playerStore.prev?.()">
        <svg width="28" height="28" viewBox="0 0 24 24" fill="currentColor">
          <polygon points="19,20 9,12 19,4"/><line x1="5" y1="19" x2="5" y2="5" stroke="currentColor" stroke-width="2"/>
        </svg>
      </button>

      <button class="play-btn" @click="togglePlay">
        <svg v-if="!isPlaying" width="32" height="32" viewBox="0 0 24 24" fill="currentColor">
          <polygon points="5,3 19,12 5,21"/>
        </svg>
        <svg v-else width="32" height="32" viewBox="0 0 24 24" fill="currentColor">
          <rect x="6" y="4" width="4" height="16"/><rect x="14" y="4" width="4" height="16"/>
        </svg>
      </button>

      <button class="ctrl-btn" @click="playerStore.next?.()">
        <svg width="28" height="28" viewBox="0 0 24 24" fill="currentColor">
          <polygon points="5,4 15,12 5,20"/><line x1="19" y1="5" x2="19" y2="19" stroke="currentColor" stroke-width="2"/>
        </svg>
      </button>
    </div>

    <!-- 底部附加操作 -->
    <div class="bottom-actions">
      <button class="action-btn" @click="showToast('分享功能开发中')">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="18" cy="5" r="3"/><circle cx="6" cy="12" r="3"/><circle cx="18" cy="19" r="3"/>
          <line x1="8.59" y1="13.51" x2="15.42" y2="17.49"/><line x1="15.41" y1="6.51" x2="8.59" y2="10.49"/>
        </svg>
        <span>分享</span>
      </button>

      <div class="song-tags" v-if="song.isVipOnly">
        <span class="vip-badge">VIP 专享</span>
      </div>

      <button class="action-btn" @click="router.push('/play-history')">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="23 4 23 10 17 10"/><path d="M20.49 15a9 9 0 1 1-.18-3.36"/>
        </svg>
        <span>历史</span>
      </button>
    </div>
  </div>

  <!-- 骨架屏 -->
  <div v-else class="loading-screen">
    <div class="loader" />
  </div>
</template>

<style scoped>
.player-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
  padding: 0 24px 40px;
}

/* 背景模糊封面 */
.bg-blur {
  position: fixed;
  inset: 0;
  z-index: 0;
  transform: scale(1.1);
}

.bg-overlay {
  position: fixed;
  inset: 0;
  z-index: 1;
  background: rgba(10, 10, 20, 0.82);
  backdrop-filter: blur(40px);
  -webkit-backdrop-filter: blur(40px);
}

/* 内容都在 z-index: 2 以上 */
.nav-bar,
.cover-area,
.song-info,
.progress-area,
.controls,
.bottom-actions {
  position: relative;
  z-index: 2;
}

/* 导航栏 */
.nav-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 52px;
  margin-bottom: 32px;
}

.back-btn,
.more-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.nav-center {
  text-align: center;
}

.nav-label {
  font-size: 13px;
  color: var(--text-secondary);
  font-weight: 500;
  letter-spacing: 0.5px;
}

/* 专辑封面 */
.cover-area {
  display: flex;
  justify-content: center;
  margin-bottom: 36px;
}

.cover-wrap {
  width: 240px;
  height: 240px;
  border-radius: 50%;
  position: relative;
  box-shadow:
    0 0 0 8px rgba(255, 255, 255, 0.05),
    0 0 0 16px rgba(255, 255, 255, 0.03),
    0 20px 60px rgba(0, 0, 0, 0.6);
  overflow: hidden;
}

.cover-wrap.spinning {
  animation: spin 20s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.cover-center {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: var(--bg);
  border: 3px solid rgba(255, 255, 255, 0.15);
  z-index: 1;
}

/* 歌曲信息 */
.song-info {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 28px;
}

.info-left {
  flex: 1;
  min-width: 0;
}

.song-title {
  font-size: 22px;
  font-weight: 800;
  color: var(--text);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 6px;
}

.song-artist {
  font-size: 14px;
  color: var(--text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.fav-btn {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  flex-shrink: 0;
  transition: color 0.2s, background 0.2s;
}

.fav-btn.active {
  color: #EF4444;
  background: rgba(239, 68, 68, 0.15);
  border-color: rgba(239, 68, 68, 0.3);
}

/* 进度条 */
.progress-area {
  margin-bottom: 32px;
}

.progress-bar {
  position: relative;
  height: 4px;
  background: rgba(255, 255, 255, 0.12);
  border-radius: 4px;
  margin-bottom: 10px;
}

.progress-fill {
  height: 100%;
  background: var(--primary-gradient);
  border-radius: 4px;
  transition: width 0.5s linear;
}

.progress-thumb {
  position: absolute;
  top: 50%;
  transform: translate(-50%, -50%);
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background: #fff;
  box-shadow: 0 2px 8px rgba(139, 92, 246, 0.5);
  transition: left 0.5s linear;
}

.time-row {
  display: flex;
  justify-content: space-between;
}

.time-text {
  font-size: 12px;
  color: var(--text-muted);
  font-variant-numeric: tabular-nums;
}

/* 播放控制 */
.controls {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 36px;
  margin-bottom: 36px;
}

.ctrl-btn {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background 0.2s, color 0.2s;
}

.ctrl-btn:active {
  background: rgba(139, 92, 246, 0.2);
  color: #fff;
}

.play-btn {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  background: var(--primary-gradient);
  border: none;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 8px 28px rgba(139, 92, 246, 0.5);
  transition: transform 0.1s, box-shadow 0.2s;
}

.play-btn:active {
  transform: scale(0.94);
  box-shadow: 0 4px 16px rgba(139, 92, 246, 0.4);
}

/* 底部操作 */
.bottom-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.action-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  background: none;
  border: none;
  color: var(--text-secondary);
  cursor: pointer;
  font-family: inherit;
}

.action-btn span {
  font-size: 11px;
}

.song-tags {
  display: flex;
  align-items: center;
}

.vip-badge {
  font-size: 11px;
  font-weight: 700;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  color: #fff;
  padding: 3px 10px;
  border-radius: 8px;
}

/* 加载屏 */
.loading-screen {
  min-height: 100vh;
  background: var(--bg);
  display: flex;
  align-items: center;
  justify-content: center;
}

.loader {
  width: 36px;
  height: 36px;
  border: 3px solid rgba(139, 92, 246, 0.2);
  border-top-color: var(--primary);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}
</style>
