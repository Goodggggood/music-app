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
const searchKeyword = ref('')
const searching = ref(false)

onMounted(() => loadSongs())

const loadSongs = async () => {
  loading.value = true
  try {
    const result = await songApi.getSongs({ page: 0, size: 50 })
    songs.value = result.list
  } catch {
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}

const onSearch = async () => {
  if (!searchKeyword.value.trim()) {
    loadSongs()
    return
  }
  searching.value = true
  try {
    songs.value = await songApi.searchSongs(searchKeyword.value)
  } catch {
    showToast('搜索失败')
  } finally {
    searching.value = false
  }
}

const onClear = () => {
  searchKeyword.value = ''
  loadSongs()
}

const playSong = (song: Song) => router.push(`/song/${song.id}`)

const formatDuration = (seconds: number) => {
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${m}:${String(s).padStart(2, '0')}`
}
</script>

<template>
  <div class="songs-page">
    <div class="page-wrap">

      <!-- 页面标题 + 搜索 -->
      <div class="page-header">
        <div class="header-left">
          <span class="section-eyebrow">全库浏览</span>
          <h1>音乐库</h1>
        </div>
        <div class="search-box">
          <svg class="search-ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
            <circle cx="11" cy="11" r="8" /><path d="m21 21-4.35-4.35" />
          </svg>
          <input
            v-model="searchKeyword"
            class="search-input"
            placeholder="搜索歌曲、艺术家..."
            @keyup.enter="onSearch"
          />
          <button v-if="searchKeyword" class="clear-btn" type="button" @click="onClear">✕</button>
          <button class="search-btn" type="button" @click="onSearch">搜索</button>
        </div>
      </div>

      <!-- 统计栏 -->
      <div class="stats-bar">
        <span class="stats-text">
          共 <strong>{{ songs.length }}</strong> 首歌曲
          <span v-if="searchKeyword">· 搜索「{{ searchKeyword }}」</span>
        </span>
      </div>

      <!-- 歌曲表格 -->
      <div class="song-table">
        <div class="table-head">
          <span class="col-num">#</span>
          <span class="col-cover"></span>
          <span class="col-title">歌曲</span>
          <span class="col-artist">艺术家</span>
          <span class="col-duration">时长</span>
          <span class="col-action"></span>
        </div>

        <div v-if="loading || searching" class="table-state">
          <span>{{ searching ? '搜索中...' : '加载中...' }}</span>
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
          </div>
        </div>

        <div v-if="songs.length === 0 && !loading && !searching" class="table-state">
          <div class="empty-icon">🎵</div>
          <p>{{ searchKeyword ? '没有找到相关歌曲' : '暂无歌曲' }}</p>
        </div>
      </div>

    </div>
  </div>
</template>

<style scoped>
.songs-page {
  min-height: 100vh;
  background: var(--bg);
}

.page-wrap {
  width: min(1180px, calc(100% - 32px));
  margin: 0 auto;
  padding: 36px 0 60px;
}

/* 页面标题 + 搜索 */
.page-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 16px;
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

.header-left h1 {
  font-size: clamp(24px, 3vw, 36px);
  font-weight: 900;
  color: var(--ink);
  line-height: 1.1;
}

/* 搜索框 */
.search-box {
  display: flex;
  align-items: center;
  gap: 0;
  border: 1px solid var(--line);
  border-radius: var(--radius-sm);
  background: var(--surface);
  padding: 0 0 0 14px;
  height: 42px;
  box-shadow: 0 4px 12px rgba(8, 8, 8, 0.06);
  transition: border-color 0.18s, box-shadow 0.18s;
  min-width: 340px;
}

.search-box:focus-within {
  border-color: rgba(213, 22, 31, 0.4);
  box-shadow: 0 0 0 3px rgba(213, 22, 31, 0.1);
}

.search-ico {
  color: var(--muted);
  flex-shrink: 0;
  margin-right: 8px;
}

.search-input {
  flex: 1;
  border: none;
  outline: none;
  background: transparent;
  color: var(--ink);
  font-size: 14px;
}

.search-input::placeholder {
  color: var(--muted);
}

.clear-btn {
  background: none;
  border: none;
  color: var(--muted);
  font-size: 13px;
  padding: 0 10px;
  height: 100%;
  cursor: pointer;
  transition: color 0.15s;
}

.clear-btn:hover {
  color: var(--ink);
}

.search-btn {
  height: 100%;
  padding: 0 18px;
  background: var(--primary-gradient);
  color: #fff;
  border: none;
  border-radius: 0 var(--radius-sm) var(--radius-sm) 0;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: opacity 0.15s;
  white-space: nowrap;
}

.search-btn:hover {
  opacity: 0.9;
}

/* 统计栏 */
.stats-bar {
  margin-bottom: 14px;
}

.stats-text {
  font-size: 13px;
  color: var(--muted);
}

.stats-text strong {
  color: var(--ink);
  font-weight: 700;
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
  grid-template-columns: 40px 56px 1fr 200px 80px 80px;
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
  grid-template-columns: 40px 56px 1fr 200px 80px 80px;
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

.vip-badge {
  font-size: 10px;
  font-weight: 700;
  background: linear-gradient(135deg, #f59e0b, #ef4444);
  color: #fff;
  padding: 2px 7px;
  border-radius: 5px;
}

/* 状态区 */
.table-state {
  padding: 48px 24px;
  text-align: center;
  color: var(--muted);
  font-size: 14px;
}

.empty-icon {
  font-size: 40px;
  margin-bottom: 12px;
  opacity: 0.4;
}

/* 响应式 */
@media (max-width: 900px) {
  .table-head,
  .song-row {
    grid-template-columns: 36px 50px 1fr 80px 60px;
  }

  .col-artist {
    display: none;
  }

  .search-box {
    min-width: 0;
    flex: 1;
  }
}

@media (max-width: 600px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .search-box {
    width: 100%;
  }

  .table-head,
  .song-row {
    grid-template-columns: 32px 46px 1fr 60px;
  }

  .col-duration {
    display: none;
  }
}
</style>
