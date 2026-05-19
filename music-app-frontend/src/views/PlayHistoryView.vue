<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { playHistoryApi } from '@/api/play-history'
import { usePlayerStore } from '@/stores/player'
import type { PlayHistory } from '@/api/play-history'
import { showToast } from 'vant'
import { getFullImageUrl } from '@/utils/request'

const router = useRouter()
const playerStore = usePlayerStore()

const historyList = ref<PlayHistory[]>([])
const loading = ref(false)

onMounted(() => {
  loadHistory()
})

const loadHistory = async () => {
  loading.value = true
  try {
    const result = await playHistoryApi.getHistory(50)
    historyList.value = result || []
  } catch (error: any) {
    console.error('历史记录加载失败:', error)
    // 只在真实错误时显示提示
    if (error.response && error.response.status !== 200) {
      showToast('加载失败')
    }
  } finally {
    loading.value = false
  }
}

const playSong = (history: PlayHistory) => {
  // 从历史记录播放，直接跳转详情页
  router.push(`/song/${history.songId}`)
}

const formatTime = (dateStr: string) => {
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}/${date.getDate()} ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
}

const formatDuration = (seconds: number) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}:${String(secs).padStart(2, '0')}`
}
</script>

<template>
  <div class="history-page">
    <van-nav-bar title="播放历史" fixed left-arrow @click-left="router.back" />
    
    <div class="content">
      <van-pull-refresh v-model="loading" @refresh="loadHistory">
        <van-list>
          <div
            v-for="history in historyList"
            :key="history.id"
            class="history-item"
            @click="playSong(history)"
          >
            <van-image
              :src="getFullImageUrl(history.songCoverUrl)"
              width="60"
              height="60"
              radius="8"
            />
            <div class="song-info">
              <div class="title">{{ history.songTitle }}</div>
              <div class="artist">{{ history.songArtist }}</div>
              <div class="play-info">
                播放到 {{ formatDuration(history.progress) }} / {{ formatDuration(history.duration) }}
                <span class="play-time">{{ formatTime(history.playedAt) }}</span>
              </div>
            </div>
            <van-icon name="play-circle-o" size="24" color="#666" />
          </div>
        </van-list>
        
        <van-empty v-if="historyList.length === 0" description="暂无播放记录" />
      </van-pull-refresh>
    </div>
  </div>
</template>

<style scoped>
.history-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-top: 46px;
}

.content {
  padding: 10px;
}

.history-item {
  display: flex;
  align-items: center;
  padding: 12px;
  background: white;
  margin-bottom: 8px;
  border-radius: 8px;
}

.song-info {
  flex: 1;
  margin-left: 12px;
}

.title {
  font-size: 15px;
  font-weight: 500;
  margin-bottom: 4px;
}

.artist {
  font-size: 13px;
  color: #666;
  margin-bottom: 4px;
}

.play-info {
  font-size: 12px;
  color: #999;
}

.play-time {
  margin-left: 8px;
}
</style>
