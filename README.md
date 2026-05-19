# MusicApp — 疗愈音乐播放平台

前后端分离的在线音乐平台，支持用户注册登录、歌曲浏览与搜索、收藏管理、播放历史、积分成长、订单与钱包等功能。

---

## 项目结构

```
XiaoChengXu/
├── music-app/            # 后端 Spring Boot 服务
├── music-app-frontend/   # 前端 Vue3 应用
└── automation/           # 自动化测试脚本
```

---

## 技术栈

### 后端 (music-app)
- **框架**：Spring Boot 4.0.5 + Spring Security
- **认证**：JWT (JJWT 0.11.5)
- **数据库**：PostgreSQL 15 + Spring Data JPA + Hibernate
- **缓存**：Redis
- **文件存储**：阿里云 OSS
- **支付**：微信支付 + 支付宝
- **构建**：Maven

### 前端 (music-app-frontend)
- **框架**：Vue 3 + TypeScript + Vite
- **状态管理**：Pinia
- **路由**：Vue Router
- **UI 组件**：Vant UI
- **HTTP**：Axios

### 自动化 (automation)
- **API 测试**：Python + Requests
- **自动化**：Playwright + Selenium + OCR

---

## 本地启动

### 前置条件

- Java 17
- Node.js 18+
- Docker（用于 PostgreSQL 和 Redis）

### 1. 启动数据库

```bash
# PostgreSQL
docker run -d --name music-postgres \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=your_password \
  -e POSTGRES_DB=music_app \
  -p 5432:5432 postgres:15

# Redis
docker run -d --name music-redis -p 6379:6379 redis:7
```

### 2. 配置后端

复制并修改配置文件：

```bash
cp music-app/src/main/resources/application.properties.example \
   music-app/src/main/resources/application.properties
```

填入你的数据库密码和阿里云 OSS 配置。

### 3. 启动后端

```bash
cd music-app
./mvnw spring-boot:run
# 后端运行在 http://localhost:8080
```

### 4. 启动前端

```bash
cd music-app-frontend
npm install
npm run dev
# 前端运行在 http://localhost:5173
```

---

## 主要功能

| 模块 | 功能 |
|------|------|
| 用户 | 注册、登录、JWT 认证、个人信息 |
| 歌曲 | 浏览、搜索、播放、封面展示 |
| 收藏 | 添加/取消收藏、收藏列表 |
| 历史 | 播放历史记录 |
| 积分 | 积分记录、签到、兑换 |
| 订单 | 创建订单、微信/支付宝支付 |
| 钱包 | 余额查询、充值 |

---

## API 说明

统一响应格式：

```json
{ "code": 200, "message": "success", "data": {} }
```

无需认证的接口：`POST /api/auth/register`、`POST /api/auth/login`、`GET /api/song/list`

需要认证的接口请求头携带：`Authorization: Bearer <token>`
