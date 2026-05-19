<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { songApi } from '@/api/song'
import type { Song } from '@/types/song'
import { showToast } from 'vant'
import { getFullImageUrl } from '@/utils/request'

const router = useRouter()
const songs = ref<Song[]>([])
const loading = ref(false)

onMounted(() => loadFavorites())

const loadFavorites = async () => {
  loading.value = true
  try {
    const result = await songApi.getFavorites()
    songs.value = result?.list || []
  } catch (error: any) {
    if (error.response && error.response.status !== 200) showToast('加载失败')
  } finally {
    loading.value = false
  }
}

const playSong = (song: Song) => router.push(`/song/${song.id}`)

const removeFavorite = async (song: Song, e: Event) => {
  e.stopPropagation()
  try {
    await songApi.removeFavorite(song.id)
    showToast({ message: '已取消收藏', icon: 'success' })
    loadFavorites()
  } catch {
    showToast('操作失败')
  }
}

const formatDuration = (seconds: number) => {
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${m}:${String(s).padStart(2, '0')}`
}
</script>

<template>
  <div class="fav-page">
    <div class="page-wrap">

      <!-- 页面标题 -->
      <div class="page-header">
        <div>
          <span class="section-eyebrow">我的音乐</span>
          <h1>我的收藏</h1>
        </div>
        <div class="header-right">
          <span class="count-badge" v-if="songs.length">{{ songs.length }} 首</span>
          <button class="refresh-btn" type="button" @click="loadFavorites">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="23 4 23 10 17 10"/><polyline points="1 20 1 14 7 14"/>
              <path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"/>
            </svg>
            刷新
          </button>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="songs.length === 0 && !loading" class="empty-state">
        <div class="empty-icon">❤️</div>
        <h3>还没有收藏</h3>
        <p>去音乐库发现你喜欢的歌曲吧</p>
        <button class="primary-btn" type="button" @click="router.push('/songs')">去探索音乐库</button>
      </div>

      <!-- 歌曲表格 -->
      <div v-else class="song-table">
        <div class="table-head">
          <span class="col-num">#</span>
          <span class="col-cover"></span>
          <span class="col-title">歌曲</span>
          <span class="col-artist">艺术家</span>
          <span class="col-duration">时长</span>
          <span class="col-action">操作</span>
        </div>

        <div v-if="loading" class="table-state">
          <span>加载中...</span>
        </div>

        <div
          v-for="(song, index) in songs"
          :key="song.id"
          class="song-row"
          @click="playSong(song)"
        >
          <span class="col-num">{{ index + 1 }}</span>
          <div class="col-cover">
            <div class="cover-wrap">
              <van-image
                :src="getFullImageUrl(song.coverUrl)"
                width="44"
                height="44"
                radius="6"
                fit="cover"
                lazy-load
              />
              <div class="cover-overlay">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="white"><polygon points="5,3 19,12 5,21" /></svg>
              </div>
            </div>
          </div>
          <div class="col-title">
            <p class="song-title">{{ song.title }}</p>
            <p class="song-album">{{ song.album || '未知专辑' }}</p>
          </div>
          <span class="col-artist">{{ song.artist || '未知艺术家' }}</span>
          <span class="col-duration">{{ formatDuration(song.duration) }}</span>
          <div class="col-action">
            <span v-if="song.isVipOnly" class="vip-badge">VIP</span>
            <button
              class="remove-btn"
              type="button"
              title="取消收藏"
              @click="removeFavorite(song, $event)"
            >
              <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" fill="#ef4444" stroke="#ef4444"/>
              </svg>
            </button>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<style scoped>
.fav-page {
  min-height: 100vh;
  background: var(--bg);
}

.page-wrap {
  width: min(1180px, calc(100% - 32px));
  margin: 0 auto;
  padding: 36px 0 60px;
}

/* 页面标题 */
.page-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 18px;
  margin-bottom: 24px;
  flex-wrap: wrap;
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

.page-header h1 {
  font-size: clamp(24px, 3vw, 36px);
  font-weight: 900;
  color: var(--ink);
  line-height: 1.1;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.count-badge {
  font-size: 13px;
  font-weight: 600;
  color: var(--muted);
  background: var(--surface-2);
  border: 1px solid var(--line);
  padding: 4px 12px;
  border-radius: 999px;
}

.refresh-btn {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  min-height: 36px;
  padding: 0 14px;
  border: 1px solid var(--line);
  border-radius: var(--radius-sm);
  background: var(--surface);
  color: var(--ink);
  font-size: 13px;
  font-weight: 500;
  transition: background 0.15s, transform 0.15s;
}

.refresh-btn:hover {
  background: var(--surface-2);
  transform: translateY(-1px);
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80px 24px;
  text-align: center;
}

.empty-icon {
  font-size: 56px;
  margin-bottom: 20px;
  opacity: 0.5;
}

.empty-state h3 {
  font-size: 20px;
  font-weight: 800;
  color: var(--ink);
  margin-bottom: 8px;
}

.empty-state p {
  font-size: 14px;
  color: var(--muted);
  margin-bottom: 28px;
}

.primary-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 0 24px;
  min-height: 42px;
  background: var(--primary-gradient);
  color: #fff;
  border: none;
  border-radius: var(--radius-sm);
  font-size: 14px;
  font-weight: 600;
  box-shadow: var(--primary-shadow);
  transition: opacity 0.18s, transform 0.18s;
}

.primary-btn:hover {
  opacity: 0.9;
  transform: translateY(-1px);
}

/* 表格 */
.song-table {
  border: 1px solid var(--line);
  border-radius: var(--radius);
  background: var(--surface);
  overflow: hidden;
  box-shadow: var(--shadow);
}

.table-head {
  display: grid;
  grid-template-columns: 40px 56px 1fr 200px 80px 100px;
  align-items: center;
  padding: 10px 20px;
  background: #f7f7f7;
  border-bottom: 1px solid var(--line);
  font-size: 12px;
  font-weight: 800;
  color: var(--muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.song-row {
  display: grid;
  grid-template-columns: 40px 56px 1fr 200px 80px 100px;
  align-items: center;
  padding: 10px 20px;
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

.col-num {
  font-size: 13px;
  color: var(--muted);
  text-align: center;
}

.cover-wrap {
  position: relative;
  width: 44px;
  height: 44px;
  border-radius: 6px;
  overflow: hidden;
}

.cover-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.38);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.15s;
}

.song-row:hover .cover-overlay {
  opacity: 1;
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

.song-album {
  font-size: 12px;
  color: var(--muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.col-artist {
  font-size: 13px;
  color: var(--text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  padding-right: 12px;
}

.col-duration {
  font-size: 13px;
  color: var(--muted);
}

.col-action {
  display: flex;
  align-items: center;
  gap: 8px;
}

.vip-badge {
  font-size: 10px;
  font-weight: 700;
  background: linear-gradient(135deg, #f59e0b, #ef4444);
  color: #fff;
  padding: 2px 7px;
  border-radius: 5px;
}

.remove-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border: 1px solid var(--line);
  border-radius: var(--radius-sm);
  background: var(--surface);
  color: var(--muted);
  opacity: 0;
  transition: opacity 0.15s, background 0.15s, transform 0.15s;
}

.song-row:hover .remove-btn {
  opacity: 1;
}

.remove-btn:hover {
  background: #fff1f1;
  border-color: rgba(239, 68, 68, 0.3);
  transform: scale(1.05);
}

/* 状态 */
.table-state {
  padding: 48px 24px;
  text-align: center;
  color: var(--muted);
  font-size: 14px;
}

/* 响应式 */
@media (max-width: 900px) {
  .table-head,
  .song-row {
    grid-template-columns: 36px 50px 1fr 80px 80px;
  }

  .col-artist {
    display: none;
  }
}

@media (max-width: 600px) {
  .table-head,
  .song-row {
    grid-template-columns: 32px 46px 1fr 80px;
  }

  .col-duration {
    display: none;
  }
}
</style>
