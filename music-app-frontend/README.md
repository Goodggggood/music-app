# Music App Frontend

基于 Vue3 + Vite + Vant 的音乐 App 前端项目

## 技术栈

- **框架**: Vue3 + TypeScript
- **构建工具**: Vite
- **UI组件库**: Vant 4
- **状态管理**: Pinia
- **路由**: Vue Router 4
- **HTTP客户端**: Axios
- **音频引擎**: Howler.js

## 项目结构

```
src/
  api/          # API 接口封装
  assets/       # 静态资源
  components/   # 公共组件
  router/       # 路由配置
  stores/       # Pinia 状态管理
  types/        # TypeScript 类型定义
  utils/        # 工具函数
  views/        # 页面视图
```

## 开发环境

```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build

# 代码检查
npm run lint
```

## 后端接口代理

开发环境下，API 请求会自动代理到 `http://localhost:8080`

## 功能模块

- [x] 登录/注册
- [x] 歌曲列表
- [x] 歌曲播放
- [x] 收藏管理
- [x] 个人中心
- [x] 钱包/积分
- [ ] AI功能（待开发）
- [ ] 播放历史（待开发）
