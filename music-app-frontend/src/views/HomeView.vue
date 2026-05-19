<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { songApi } from '@/api/song'
import { playHistoryApi, type PlayHistory } from '@/api/play-history'
import type { Song } from '@/types/song'
import { showToast } from 'vant'
import { getFullImageUrl } from '@/utils/request'

const router = useRouter()
const userStore = useUserStore()

const songs = ref<Song[]>([])
const recentHistory = ref<PlayHistory[]>([])
const recommendations = ref<Song[]>([])
const loading = ref(false)

const greetingText = () => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了，来首歌吧'
  if (h < 12) return '早上好'
  if (h < 18) return '下午好'
  return '晚上好'
}

onMounted(() => {
  loadSongs()
  if (userStore.isLoggedIn) {
    loadRecentHistory()
    loadRecommendations()
  }
})

const loadSongs = async () => {
  loading.value = true
  try {
    const result = await songApi.getSongs({ page: 0, size: 20 })
    songs.value = result.list
  } catch {
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}

const loadRecentHistory = async () => {
  try {
    const result = await playHistoryApi.getHistory(10)
    recentHistory.value = result.slice(0, 6)
  } catch {}
}

const loadRecommendations = async () => {
  try {
    const result = await playHistoryApi.getRecommendations()
    recommendations.value = result.slice(0, 6)
  } catch {}
}

const playSong = (song: Song) => router.push(`/song/${song.id}`)
const playFromHistory = (h: PlayHistory) => router.push(`/song/${h.songId}`)

const formatDuration = (seconds: number) => {
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${m}:${String(s).padStart(2, '0')}`
}
</script>

<template>
  <div class="home-page">
    <div class="page-wrap">

      <!-- 欢迎区 -->
      <div class="welcome-band">
        <div class="welcome-text">
          <span class="eyebrow">{{ greetingText() }}</span>
          <h1>{{ userStore.isLoggedIn ? `${userStore.user?.nickname}，欢迎回来` : '发现好音乐' }}</h1>
          <p>探索海量音乐，找到属于你的节拍</p>
        </div>
      </div>

      <!-- 特色 Banner -->
      <div class="hero-banner" @click="router.push('/songs')">
        <div class="hero-content">
          <span class="eyebrow-pill">今日推荐</span>
          <h2>为你精选</h2>
          <p>根据你的喜好智能推荐，发现更多好音乐</p>
          <button class="hero-btn" type="button">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="white">
              <polygon points="5,3 19,12 5,21" />
            </svg>
            开始聆听
          </button>
        </div>
        <div class="hero-visual">🎧</div>
      </div>

      <!-- 最近播放 -->
      <section v-if="recentHistory.length > 0" class="content-section">
        <div class="section-heading">
          <div>
            <span class="section-eyebrow">播放记录</span>
            <h2>最近播放</h2>
          </div>
          <button class="text-link" type="button" @click="router.push('/play-history')">查看全部 →</button>
        </div>
        <div class="thumb-row">
          <div
            v-for="h in recentHistory"
            :key="h.id"
            class="thumb-card"
            @click="playFromHistory(h)"
          >
            <div class="thumb-img-wrap">
              <van-image :src="getFullImageUrl(h.songCoverUrl)" width="80" height="80" radius="8" fit="cover" />
              <div class="thumb-play">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="white"><polygon points="5,3 19,12 5,21" /></svg>
              </div>
            </div>
            <p class="thumb-title">{{ h.songTitle }}</p>
            <p class="thumb-artist">{{ h.songArtist }}</p>
          </div>
        </div>
      </section>

      <!-- 为你推荐 -->
      <section v-if="recommendations.length > 0" class="content-section">
        <div class="section-heading">
          <div>
            <span class="section-eyebrow">智能推荐</span>
            <h2>为你推荐</h2>
          </div>
        </div>
        <div class="rec-grid">
          <div
            v-for="song in recommendations"
            :key="song.id"
            class="rec-card"
            @click="playSong(song)"
          >
            <van-image :src="getFullImageUrl(song.coverUrl)" width="100%" height="110" radius="8" fit="cover" />
            <p class="rec-title">{{ song.title }}</p>
            <p class="rec-artist">{{ song.artist }}</p>
          </div>
        </div>
      </section>

      <!-- 全部歌曲 -->
      <section class="content-section">
        <div class="section-heading">
          <div>
            <span class="section-eyebrow">音乐库</span>
            <h2>全部歌曲</h2>
          </div>
          <button class="text-link" type="button" @click="router.push('/songs')">查看全部 →</button>
        </div>

        <div class="song-table">
          <div v-if="loading" class="song-loading">
            <span>加载中...</span>
          </div>
          <div
            v-for="(song, index) in songs.slice(0, 8)"
            :key="song.id"
            class="song-row"
            @click="playSong(song)"
          >
            <span class="song-num">{{ index + 1 }}</span>
            <van-image
              :src="getFullImageUrl(song.coverUrl)"
              width="44"
              height="44"
              radius="6"
              fit="cover"
              lazy-load
            />
            <div class="song-info">
              <p class="song-title">{{ song.title }}</p>
              <p class="song-meta">{{ song.artist }} · {{ formatDuration(song.duration) }}</p>
            </div>
            <div class="song-right">
              <span v-if="song.isVipOnly" class="vip-badge">VIP</span>
              <svg class="play-icon" width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
                <polygon points="5,3 19,12 5,21" />
              </svg>
            </div>
          </div>
          <div v-if="songs.length === 0 && !loading" class="empty-row">
            <span>暂无歌曲</span>
          </div>
        </div>
      </section>

    </div>
  </div>
</template>

<style scoped>
.home-page {
  min-height: 100vh;
  background: var(--bg);
}

.page-wrap {
  width: min(1180px, calc(100% - 32px));
  margin: 0 auto;
  padding: 36px 0 60px;
}

/* 欢迎区 */
.welcome-band {
  margin-bottom: 28px;
}

.eyebrow {
  display: inline-flex;
  align-items: center;
  min-height: 26px;
  padding: 0 10px;
  border: 1px solid rgba(213, 22, 31, 0.16);
  border-radius: var(--radius-sm);
  background: var(--primary-light);
  color: var(--primary);
  font-size: 13px;
  font-weight: 700;
  margin-bottom: 14px;
}

.welcome-text h1 {
  font-size: clamp(28px, 4vw, 44px);
  font-weight: 900;
  color: var(--ink);
  line-height: 1.08;
  margin-bottom: 10px;
}

.welcome-text p {
  color: var(--muted);
  font-size: 16px;
  line-height: 1.6;
}

/* Hero Banner */
.hero-banner {
  display: grid;
  grid-template-columns: 1fr auto;
  align-items: center;
  gap: 32px;
  padding: 36px 42px;
  border-radius: var(--radius);
  background:
    radial-gradient(circle at 80% 50%, rgba(244, 45, 45, 0.18), transparent 50%),
    linear-gradient(135deg, #ffffff 0%, #fffafa 60%, #f5f5f5 100%);
  border: 1px solid rgba(8, 8, 8, 0.06);
  box-shadow: var(--shadow);
  cursor: pointer;
  margin-bottom: 40px;
  transition: box-shadow 0.2s ease, transform 0.2s ease;
}

.hero-banner:hover {
  box-shadow: 0 28px 56px rgba(8, 8, 8, 0.13);
  transform: translateY(-2px);
}

.eyebrow-pill {
  display: inline-flex;
  align-items: center;
  min-height: 24px;
  padding: 0 10px;
  border: 1px solid rgba(213, 22, 31, 0.16);
  border-radius: var(--radius-sm);
  background: #fff;
  color: var(--primary);
  font-size: 12px;
  font-weight: 700;
  margin-bottom: 12px;
  box-shadow: 0 6px 14px rgba(8, 8, 8, 0.07);
}

.hero-content h2 {
  font-size: 30px;
  font-weight: 900;
  color: var(--ink);
  line-height: 1.15;
  margin-bottom: 10px;
}

.hero-content p {
  color: #3a3a3a;
  font-size: 15px;
  line-height: 1.7;
  margin-bottom: 22px;
}

.hero-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 0 20px;
  min-height: 42px;
  background: var(--primary-gradient);
  color: #fff;
  border: none;
  border-radius: var(--radius-sm);
  font-size: 14px;
  font-weight: 600;
  box-shadow: var(--primary-shadow);
  transition: opacity 0.18s ease, transform 0.18s ease;
}

.hero-btn:hover {
  opacity: 0.9;
  transform: translateY(-1px);
}

.hero-visual {
  font-size: 80px;
  filter: drop-shadow(0 8px 20px rgba(0, 0, 0, 0.12));
  line-height: 1;
}

/* 内容分区 */
.content-section {
  margin-bottom: 44px;
}

.section-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 18px;
  margin-bottom: 18px;
}

.section-eyebrow {
  display: block;
  font-size: 12px;
  font-weight: 700;
  color: var(--primary);
  text-transform: uppercase;
  letter-spacing: 0.8px;
  margin-bottom: 4px;
}

.section-heading h2 {
  font-size: 22px;
  font-weight: 800;
  color: var(--ink);
  line-height: 1.2;
}

.text-link {
  background: none;
  border: none;
  color: var(--primary);
  font-size: 13px;
  font-weight: 600;
  padding: 0;
  white-space: nowrap;
  transition: opacity 0.15s;
}

.text-link:hover {
  opacity: 0.75;
}

/* 缩略图横向滚动 */
.thumb-row {
  display: flex;
  gap: 18px;
  overflow-x: auto;
  scrollbar-width: none;
  padding-bottom: 6px;
}

.thumb-row::-webkit-scrollbar {
  display: none;
}

.thumb-card {
  flex-shrink: 0;
  width: 84px;
  cursor: pointer;
}

.thumb-img-wrap {
  position: relative;
  margin-bottom: 8px;
  border-radius: 8px;
  overflow: hidden;
}

.thumb-play {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.36);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.15s;
}

.thumb-card:hover .thumb-play {
  opacity: 1;
}

.thumb-title {
  font-size: 12px;
  font-weight: 600;
  color: var(--ink);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.thumb-artist {
  font-size: 11px;
  color: var(--muted);
  margin-top: 2px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 推荐网格 */
.rec-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
}

.rec-card {
  cursor: pointer;
  transition: transform 0.15s;
}

.rec-card:hover {
  transform: translateY(-3px);
}

.rec-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--ink);
  margin-top: 8px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.rec-artist {
  font-size: 11px;
  color: var(--muted);
  margin-top: 3px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 歌曲表格 */
.song-table {
  border: 1px solid var(--line);
  border-radius: var(--radius);
  background: var(--surface);
  overflow: hidden;
  box-shadow: var(--shadow);
}

.song-row {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 20px;
  border-bottom: 1px solid var(--line);
  cursor: pointer;
  transition: background 0.15s;
}

.song-row:last-child {
  border-bottom: none;
}

.song-row:hover {
  background: #fafafa;
}

.song-num {
  width: 22px;
  font-size: 13px;
  color: var(--muted);
  text-align: center;
  flex-shrink: 0;
}

.song-info {
  flex: 1;
  min-width: 0;
}

.song-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--ink);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 3px;
}

.song-meta {
  font-size: 12px;
  color: var(--muted);
}

.song-right {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.vip-badge {
  font-size: 10px;
  font-weight: 700;
  background: linear-gradient(135deg, #f59e0b, #ef4444);
  color: #fff;
  padding: 2px 7px;
  border-radius: 5px;
}

.play-icon {
  color: var(--muted);
  opacity: 0;
  transition: opacity 0.15s;
}

.song-row:hover .play-icon {
  opacity: 1;
}

.song-loading,
.empty-row {
  padding: 32px;
  text-align: center;
  color: var(--muted);
  font-size: 14px;
}

/* 响应式 */
@media (max-width: 1000px) {
  .rec-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 700px) {
  .hero-banner {
    grid-template-columns: 1fr;
    padding: 28px 24px;
  }

  .hero-visual {
    display: none;
  }

  .rec-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 480px) {
  .rec-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
