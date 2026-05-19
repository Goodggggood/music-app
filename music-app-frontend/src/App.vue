<script setup lang="ts">
import { RouterView, useRoute, useRouter } from 'vue-router'
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isAuthPage = computed(() => ['/login', '/register'].includes(route.path))

const showTabBar = computed(() =>
  ['/', '/songs', '/favorites', '/profile'].includes(route.path)
)

const activeTab = computed(() => {
  const path = route.path
  if (path === '/songs') return 'songs'
  if (path === '/favorites') return 'favorites'
  if (path === '/profile') return 'profile'
  return 'home'
})

const tabs = [
  { key: 'home', label: '首页' },
  { key: 'songs', label: '音乐库' },
  { key: 'favorites', label: '我的收藏' },
  { key: 'profile', label: '个人中心' },
]

const navigate = (tab: string) => {
  const map: Record<string, string> = {
    home: '/',
    songs: '/songs',
    favorites: '/favorites',
    profile: '/profile',
  }
  router.push(map[tab])
}
</script>

<template>
  <div class="app-root">
    <header v-if="!isAuthPage" class="topbar">
      <a class="brand" href="/" @click.prevent="router.push('/')">
        <span class="brand-mark">MA</span>
        <span>
          <strong>MusicApp</strong>
          <small>在线音乐平台</small>
        </span>
      </a>

      <nav v-if="showTabBar" class="tab-row">
        <button
          v-for="tab in tabs"
          :key="tab.key"
          :class="['tab-btn', { 'is-active': activeTab === tab.key }]"
          type="button"
          @click="navigate(tab.key)"
        >
          {{ tab.label }}
        </button>
      </nav>

      <div class="topbar-right">
        <button
          class="topbar-user-btn"
          type="button"
          @click="userStore.isLoggedIn ? router.push('/profile') : router.push('/login')"
        >
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/>
          </svg>
          {{ userStore.isLoggedIn ? (userStore.user?.nickname || '我的') : '登录' }}
        </button>
      </div>
    </header>

    <RouterView />
  </div>
</template>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html,
body,
#app {
  height: 100%;
  font-family: Inter, 'PingFang SC', 'Microsoft YaHei', system-ui, -apple-system,
    BlinkMacSystemFont, 'Segoe UI', sans-serif;
  -webkit-font-smoothing: antialiased;
  letter-spacing: 0;
}

:root {
  /* 颜色系统 — 浅色主题 */
  --bg: #f8f8f8;
  --surface: #ffffff;
  --surface-2: #f4f4f4;
  --card: #ffffff;
  --line: #ebebeb;
  --border: rgba(8, 8, 8, 0.08);
  --ink: #080808;
  --muted: #747474;

  /* 主色：红色 */
  --primary: #bd0009;
  --primary-dark: #740005;
  --primary-coral: #f0443e;
  --primary-light: #fff1f1;
  --primary-gradient: linear-gradient(180deg, #f42d2d 0%, #bd0009 100%);
  --primary-shadow: 0 24px 48px rgba(189, 0, 9, 0.25);
  --shadow: 0 22px 50px rgba(8, 8, 8, 0.09);

  /* 功能色 */
  --gold: #f59e0b;
  --danger: #ef4444;
  --success: #10b981;
  --amber: #c47b16;
  --green: #2d7a45;

  /* 圆角 */
  --radius: 8px;
  --radius-sm: 6px;

  /* 兼容旧变量名 */
  --text: #080808;
  --text-secondary: #747474;
  --text-muted: #a0a0a0;
  --primary-end: #960006;
  --tabbar-height: 0px;
}

body {
  background:
    radial-gradient(circle at 18% 0%, rgba(213, 22, 31, 0.06), transparent 34%),
    linear-gradient(180deg, #fff 0%, var(--bg) 100%);
  color: var(--ink);
  min-height: 100vh;
}

button,
input,
select,
textarea {
  font: inherit;
}

button {
  border: 0;
  cursor: pointer;
  -webkit-tap-highlight-color: transparent;
}

a {
  -webkit-tap-highlight-color: transparent;
}

.app-root {
  min-height: 100%;
}

/* ── Topbar ── */
.topbar {
  position: sticky;
  top: 0;
  z-index: 200;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 14px clamp(16px, 4vw, 48px);
  border-bottom: 1px solid rgba(8, 8, 8, 0.07);
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  text-decoration: none;
  color: var(--ink);
  cursor: pointer;
  flex-shrink: 0;
}

.brand-mark {
  display: grid;
  width: 42px;
  height: 42px;
  place-items: center;
  border-radius: var(--radius);
  background: linear-gradient(135deg, #090909 0%, var(--primary) 100%);
  color: #fff;
  font-weight: 800;
  font-size: 14px;
  letter-spacing: 0.5px;
}

.brand strong {
  display: block;
  font-size: 15px;
  line-height: 1.2;
}

.brand small {
  display: block;
  margin-top: 2px;
  color: var(--muted);
  font-size: 11px;
}

/* Tab 行 */
.tab-row {
  display: flex;
  align-items: center;
  gap: 6px;
  flex: 1;
  justify-content: center;
}

.tab-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 38px;
  padding: 0 18px;
  border: 1px solid var(--line);
  border-radius: var(--radius-sm);
  background: var(--surface);
  color: var(--muted);
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
  transition:
    background 0.18s ease,
    color 0.18s ease,
    border-color 0.18s ease,
    transform 0.18s ease;
}

.tab-btn:hover:not(.is-active) {
  background: var(--surface-2);
  color: var(--ink);
  transform: translateY(-1px);
}

.tab-btn.is-active {
  border-color: rgba(213, 22, 31, 0.28);
  background: var(--primary-light);
  color: var(--primary);
  font-weight: 600;
}

/* 右侧用户按钮 */
.topbar-right {
  flex-shrink: 0;
}

.topbar-user-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  min-height: 38px;
  padding: 0 16px;
  border: 1px solid var(--line);
  border-radius: var(--radius-sm);
  background: var(--surface);
  color: var(--ink);
  font-size: 14px;
  font-weight: 500;
  transition: background 0.18s ease, transform 0.18s ease;
}

.topbar-user-btn:hover {
  background: var(--surface-2);
  transform: translateY(-1px);
}

/* Vant 组件全局覆写 */
.van-nav-bar {
  background: transparent !important;
  --van-nav-bar-title-text-color: var(--ink) !important;
  --van-nav-bar-icon-color: var(--ink) !important;
  --van-nav-bar-background: transparent !important;
}

.van-pull-refresh {
  min-height: auto !important;
  overflow: visible !important;
}

.van-toast {
  --van-toast-background: #080808 !important;
}
</style>
