<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { userApi, type UserStats } from '@/api/user'
import { showConfirmDialog } from 'vant'

const router = useRouter()
const userStore = useUserStore()
const stats = ref<UserStats>({
  favoriteCount: 0,
  playCount: 0,
  points: 0,
  balance: 0,
  isVip: false,
  vipLevel: 0
})

onMounted(async () => {
  try {
    stats.value = await userApi.getUserStats()
  } catch {}
})

const logout = async () => {
  try {
    await showConfirmDialog({ title: '退出登录', message: '确定要退出登录吗？' })
    userStore.logout()
    router.push('/login')
  } catch {}
}

const menus = [
  { icon: '💰', label: '我的钱包', sub: () => `余额 ¥${stats.value.balance}`, path: '/wallet' },
  { icon: '❤️', label: '我的收藏', sub: () => `${stats.value.favoriteCount} 首歌曲`, path: '/favorites' },
  { icon: '🕐', label: '播放历史', sub: () => `共播放 ${stats.value.playCount} 次`, path: '/play-history' },
  { icon: '📋', label: '我的订单', sub: () => '查看购买记录', path: '/orders' },
  { icon: '⚙️', label: '账号设置', sub: () => '修改个人信息', path: '/settings' },
]
</script>

<template>
  <div class="profile-page">
    <div class="page-wrap">

      <!-- 用户信息卡片 -->
      <div class="user-card">
        <div class="user-card-left">
          <div class="avatar-wrap">
            <van-image
              round
              width="72"
              height="72"
              :src="userStore.user?.avatarUrl || 'https://img.yzcdn.cn/vant/cat.jpeg'"
              fit="cover"
            />
            <span v-if="stats.isVip" class="crown">👑</span>
          </div>
          <div class="user-info">
            <h2 class="nickname">{{ userStore.user?.nickname || '未登录' }}</h2>
            <div class="vip-row">
              <span v-if="stats.isVip" class="vip-tag">VIP {{ stats.vipLevel }}</span>
              <span v-else class="non-vip" @click="router.push('/wallet')">开通 VIP →</span>
            </div>
          </div>
        </div>
        <div class="stats-row">
          <div class="stat-item">
            <strong>{{ stats.favoriteCount }}</strong>
            <span>收藏</span>
          </div>
          <div class="stat-divider" />
          <div class="stat-item">
            <strong>{{ stats.playCount }}</strong>
            <span>播放</span>
          </div>
          <div class="stat-divider" />
          <div class="stat-item">
            <strong>{{ stats.points }}</strong>
            <span>积分</span>
          </div>
        </div>
      </div>

      <!-- 功能菜单 -->
      <div class="section-label">功能入口</div>
      <div class="menu-panel">
        <div
          v-for="item in menus"
          :key="item.path"
          class="menu-item"
          @click="router.push(item.path)"
        >
          <span class="menu-icon">{{ item.icon }}</span>
          <div class="menu-body">
            <span class="menu-label">{{ item.label }}</span>
            <span class="menu-sub">{{ item.sub() }}</span>
          </div>
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" class="menu-arrow">
            <polyline points="9,18 15,12 9,6" />
          </svg>
        </div>
      </div>

      <!-- 退出按钮 -->
      <button class="logout-btn" type="button" @click="logout">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/>
        </svg>
        退出登录
      </button>

    </div>
  </div>
</template>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: var(--bg);
}

.page-wrap {
  width: min(860px, calc(100% - 32px));
  margin: 0 auto;
  padding: 36px 0 60px;
}

/* 用户卡片 */
.user-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 28px 32px;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  background: var(--surface);
  box-shadow: var(--shadow);
  margin-bottom: 28px;
  flex-wrap: wrap;
}

.user-card-left {
  display: flex;
  align-items: center;
  gap: 18px;
}

.avatar-wrap {
  position: relative;
  flex-shrink: 0;
}

.crown {
  position: absolute;
  top: -8px;
  right: -4px;
  font-size: 16px;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.2));
}

.nickname {
  font-size: 22px;
  font-weight: 800;
  color: var(--ink);
  margin-bottom: 8px;
}

.vip-row {
  display: flex;
  align-items: center;
}

.vip-tag {
  display: inline-flex;
  align-items: center;
  background: linear-gradient(135deg, #f59e0b, #ef4444);
  color: #fff;
  font-size: 12px;
  font-weight: 700;
  padding: 3px 12px;
  border-radius: 999px;
  letter-spacing: 0.5px;
}

.non-vip {
  font-size: 13px;
  color: var(--primary);
  border: 1px solid rgba(189, 0, 9, 0.3);
  padding: 3px 12px;
  border-radius: 999px;
  cursor: pointer;
  font-weight: 600;
  transition: background 0.15s;
}

.non-vip:hover {
  background: var(--primary-light);
}

/* 统计 */
.stats-row {
  display: flex;
  align-items: center;
  gap: 28px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  min-width: 56px;
}

.stat-item strong {
  font-size: 24px;
  font-weight: 800;
  color: var(--ink);
  line-height: 1;
}

.stat-item span {
  font-size: 12px;
  color: var(--muted);
}

.stat-divider {
  width: 1px;
  height: 32px;
  background: var(--line);
}

/* 菜单 */
.section-label {
  font-size: 12px;
  font-weight: 700;
  color: var(--muted);
  text-transform: uppercase;
  letter-spacing: 0.8px;
  margin-bottom: 10px;
}

.menu-panel {
  border: 1px solid var(--line);
  border-radius: var(--radius);
  background: var(--surface);
  overflow: hidden;
  box-shadow: var(--shadow);
  margin-bottom: 24px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px 20px;
  border-bottom: 1px solid var(--line);
  cursor: pointer;
  transition: background 0.15s;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-item:hover {
  background: #fafafa;
}

.menu-icon {
  font-size: 20px;
  flex-shrink: 0;
  width: 32px;
  text-align: center;
}

.menu-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.menu-label {
  font-size: 15px;
  font-weight: 600;
  color: var(--ink);
}

.menu-sub {
  font-size: 12px;
  color: var(--muted);
}

.menu-arrow {
  color: var(--muted);
  flex-shrink: 0;
}

/* 退出按钮 */
.logout-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 0 20px;
  min-height: 42px;
  border: 1px solid rgba(239, 68, 68, 0.3);
  border-radius: var(--radius-sm);
  background: #fff1f1;
  color: #ef4444;
  font-size: 14px;
  font-weight: 600;
  transition: background 0.15s, border-color 0.15s;
}

.logout-btn:hover {
  background: #ffe4e4;
  border-color: rgba(239, 68, 68, 0.5);
}

/* 响应式 */
@media (max-width: 600px) {
  .user-card {
    flex-direction: column;
    align-items: flex-start;
  }

  .stats-row {
    gap: 20px;
  }
}
</style>
