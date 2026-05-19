# music-app-frontend — 前端项目 Agent 配置

> Vue 3 音乐平台移动端前端应用。本文件用于引导 Claude Code 在此项目中高效工作。

---

## 项目概览

| 项目 | 说明 |
|------|------|
| 框架 | Vue 3.4.21 + TypeScript 5.4 |
| 构建工具 | Vite 5.2.8 |
| 路由 | Vue Router 4.3.0 |
| 状态管理 | Pinia 2.1.7 |
| UI 组件库 | Vant 4.8.11（移动端） |
| HTTP 客户端 | Axios 1.6.8 |
| 音频引擎 | Howler.js 2.2.4 |
| 代码风格 | ESLint + Prettier |

---

## 常用命令

```bash
# 安装依赖
npm install

# 启动开发服务器（端口 5173）
npm run dev

# 类型检查
npm run type-check

# 构建生产包
npm run build

# 预览生产构建
npm run preview

# 代码格式化
npm run format

# 代码检查（含自动修复）
npm run lint
```

---

## 项目结构

```
src/
├── main.ts                         # 应用入口，注册 Vue / Pinia / Router / Vant
├── App.vue                         # 根组件，包含全局底部导航栏（首页/音乐/收藏/我的）
├── router/
│   └── index.ts                    # 路由配置（12 个路由，requiresAuth 元信息）
├── stores/
│   ├── user.ts                     # 用户状态：token、user 信息、isLoggedIn、isVip
│   └── player.ts                   # 播放器状态：当前歌曲、播放列表、进度、音量、播放模式
├── api/                            # Axios 接口封装（按业务模块分文件）
│   ├── auth.ts                     # 登录、注册
│   ├── song.ts                     # 歌曲列表、详情、搜索、收藏
│   ├── user.ts                     # 用户信息、充值、积分、VIP、统计
│   ├── play-history.ts             # 播放历史、记录播放、推荐
│   ├── order.ts                    # 订单创建、列表、详情
│   ├── points.ts                   # 积分记录、兑换
│   ├── activity.ts                 # 活动列表、参与、签到
│   └── ai.ts                       # AI 歌单、歌词、聊天
├── views/                          # 页面组件
│   ├── LoginView.vue               # /login
│   ├── RegisterView.vue            # /register
│   ├── HomeView.vue                # / （首页，带底部导航）
│   ├── SongsView.vue               # /songs （歌曲列表，带底部导航）
│   ├── SongDetailView.vue          # /song/:id （播放器页面）
│   ├── FavoritesView.vue           # /favorites （收藏，带底部导航）
│   ├── ProfileView.vue             # /profile （个人中心，带底部导航）
│   ├── WalletView.vue              # /wallet
│   ├── PlayHistoryView.vue         # /play-history
│   ├── OrderView.vue               # /orders
│   └── SettingsView.vue            # /settings
├── types/
│   └── song.ts                     # Song / Playlist / LyricLine 类型定义
└── utils/
    └── request.ts                  # Axios 实例 + 拦截器 + getFullImageUrl 工具函数
```

---

## 设计系统（CSS 变量）

全局 CSS 变量定义在 `App.vue` 的 `<style>` 中：

```css
--bg: #0A0A14              /* 页面背景 */
--surface: #14142A         /* 次级背景 */
--card: rgba(255,255,255,0.06)  /* 卡片背景 */
--border: rgba(255,255,255,0.08)
--primary: #8B5CF6         /* 紫色主色 */
--primary-end: #6366F1
--primary-gradient: linear-gradient(135deg, #8B5CF6 0%, #6366F1 100%)
--gold: #F59E0B            /* 金色（VIP）*/
--text: #FFFFFF
--text-secondary: #94A3B8
--text-muted: #4B5563
--danger: #EF4444
--success: #10B981
--tabbar-height: 64px      /* 底部导航高度 */
```

**新建页面必须**在最外层容器加 `padding-bottom: calc(var(--tabbar-height) + 16px)` 以避免内容被底部导航遮挡（仅限带底部导航的 4 个主页）。

---

## 路由与底部导航

底部导航仅在以下 4 个路由显示：`/`、`/songs`、`/favorites`、`/profile`

其他页面（详情、设置等）不显示底部导航，自行实现返回按钮。

---

## API 调用规范

- 所有请求通过 `src/utils/request.ts` 中的 Axios 实例发送，baseURL 为 `/api`
- 请求拦截器自动读取 localStorage 中的 `access_token` 并添加到 `Authorization: Bearer` 头
- 响应拦截器统一处理：`code === 200` 返回 `data`，否则 `throw error`
- 图片 URL 使用 `getFullImageUrl(url)` 处理，支持相对路径和绝对路径

```typescript
import { getFullImageUrl } from '@/utils/request'
// 使用示例
<van-image :src="getFullImageUrl(song.coverUrl)" />
```

---

## 状态管理

### userStore（`stores/user.ts`）

```typescript
userStore.isLoggedIn          // 是否已登录
userStore.isVip               // 是否 VIP
userStore.user                // 当前用户对象（含 nickname, avatarUrl, vipLevel 等）
userStore.setToken(token)     // 设置 access token
userStore.setUser(user)       // 设置用户信息
userStore.logout()            // 清除所有登录态
```

### playerStore（`stores/player.ts`）

```typescript
playerStore.currentSong       // 当前播放歌曲（Song | null）
playerStore.isPlaying         // 是否正在播放
playerStore.currentTime       // 当前播放时间（秒）
playerStore.duration          // 总时长（秒）
playerStore.progress          // 进度百分比（0-100）
playerStore.play(song)        // 播放指定歌曲
playerStore.togglePlay()      // 切换播放/暂停
playerStore.next()            // 下一首
playerStore.prev()            // 上一首
```

---

## 开发约定

1. **暗色主题优先**：所有新页面使用 `background: var(--bg)`，禁止白色背景
2. **组件优先用 Vant**：表单字段 `van-field`，图片 `van-image`（支持 lazy-load），滑动删除 `van-swipe-cell`，下拉刷新 `van-pull-refresh`，无限滚动 `van-list`
3. **TypeScript 严格类型**：`Song` 等类型从 `@/types/song` 导入，API 返回类型在各 api 文件中定义
4. **路径别名**：使用 `@/` 代替相对路径引用 src 下的文件
5. **Toast 提示**：统一使用 `showToast` / `showLoadingToast` / `closeToast`（从 vant 导入）

---

## Vite 代理配置

开发环境中，`/api` 请求代理到后端：
- 前端：`http://localhost:5173`
- 后端：`http://localhost:8080`

如果 Vite 配置了代理，确认 `vite.config.ts` 中有：
```typescript
proxy: { '/api': 'http://localhost:8080' }
```

---

## 端口说明

| 服务 | 地址 |
|------|------|
| 前端开发服务器 | http://localhost:5173 |
| 后端 API | http://localhost:8080 |
