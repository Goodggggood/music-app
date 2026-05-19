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

onMounted(() => {
  loadFavorites()
})

const loadFavorites = async () => {
  loading.value = true
  try {
    const result = await songApi.getFavorites()
    songs.value = result.list
  } catch (error) {
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}

const playSong = (song: Song) => {
  router.push(`/song/${song.id}`)
}

const removeFavorite = async (song: Song, event: Event) => {
  event.stopPropagation()
  try {
    await songApi.removeFavorite(song.id)
    showToast('已取消收藏')
    loadFavorites()
  } catch (error) {
    showToast('操作失败')
  }
}
</script>

<template>
  <div class="favorites-page">
    <van-nav-bar
      title="我的收藏"
      fixed
      left-arrow
      :border="false"
      @click-left="router.back"
    />
    
    <div class="content">
      <van-pull-refresh v-model="loading" @refresh="loadFavorites">
        <van-list>
          <van-swipe-cell v-for="song in songs" :key="song.id">
            <div class="song-item" @click="playSong(song)">
              <van-image
                :src="getFullImageUrl(song.coverUrl)"
                width="60"
                height="60"
                radius="4"
              />
              <div class="song-info">
                <div class="title">{{ song.title }}</div>
                <div class="artist">{{ song.artist }}</div>
              </div>
            </div>
            <template #right>
              <van-button
                square
                text="删除"
                type="danger"
                class="delete-button"
                @click="removeFavorite(song, $event)"
              />
            </template>
          </van-swipe-cell>
        </van-list>
        
        <van-empty
          v-if="songs.length === 0"
          description="暂无收藏歌曲"
        />
      </van-pull-refresh>
    </div>
  </div>
</template>

<style scoped>
.favorites-page {
  min-height: 100vh;
  background: #0f0f1a;
  padding-top: 46px;
}

.content {
  padding: 10px;
}

.song-item {
  display: flex;
  align-items: center;
  padding: 12px;
  background: rgba(255, 255, 255, 0.05);
  margin-bottom: 1px;
}

.song-info {
  flex: 1;
  margin-left: 12px;
}

.title {
  font-size: 15px;
  font-weight: 500;
  color: #fff;
}

.artist {
  font-size: 13px;
  color: #999;
  margin-top: 4px;
}

.delete-button {
  height: 100%;
}
</style>
