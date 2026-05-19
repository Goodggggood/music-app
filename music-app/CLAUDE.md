# music-app — 后端项目 Agent 配置

> Spring Boot 音乐平台后端服务。本文件用于引导 Claude Code 在此项目中高效工作。

---

## 项目概览

| 项目 | 说明 |
|------|------|
| 框架 | Spring Boot 4.0.5 |
| 语言 | Java 17 |
| 数据库 | PostgreSQL 15（Docker 容器） |
| ORM | Spring Data JPA + Hibernate（ddl-auto=update，自动建表） |
| 缓存 | Redis |
| 认证 | Spring Security + JWT（JJWT 0.11.5） |
| 文件存储 | 阿里云 OSS |
| 支付 | 微信支付、支付宝 |
| 构建 | Maven Wrapper（`mvnw`） |

---

## 常用命令

```bash
# 启动开发服务器（自动建表）
./mvnw spring-boot:run

# 编译打包（跳过测试）
./mvnw package -DskipTests

# 运行测试
./mvnw test

# 仅编译（不打包）
./mvnw compile

# 清理构建产物
./mvnw clean
```

> Windows 下使用 `mvnw.cmd` 替代 `./mvnw`

---

## 数据库连接

配置文件：`src/main/resources/application.properties`

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/music_app
spring.datasource.username=postgres
spring.datasource.password=123456
spring.jpa.hibernate.ddl-auto=update   # 启动时自动创建/更新表结构
```

启动 PostgreSQL 容器：
```bash
docker start music-postgres
# 如果容器不存在，重新创建：
docker run -d --name music-postgres \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=123456 \
  -e POSTGRES_DB=music_app \
  -p 5432:5432 postgres:15
```

---

## 项目结构

```
src/main/java/com/music/music_app/
├── MusicAppApplication.java        # 启动入口
├── config/
│   ├── SecurityConfig.java         # Spring Security + JWT 白名单配置
│   ├── JwtAuthenticationFilter.java # JWT 请求拦截器
│   └── WebConfig.java              # CORS 配置（允许 localhost:5173）
├── controller/                     # REST 接口层
│   ├── AuthController.java         # /api/auth — 注册、登录
│   ├── SongController.java         # /api/song — 歌曲 CRUD、搜索、播放
│   ├── UserController.java         # /api/user — 用户信息、余额、积分
│   ├── FavoriteController.java     # /api/favorite — 收藏管理
│   ├── PlayHistoryController.java  # /api/play-history — 播放历史、推荐
│   ├── OrderController.java        # /api/order — 订单、支付
│   ├── PointsController.java       # /api/points — 积分记录、兑换
│   ├── ActivityController.java     # /api/activity — 活动、签到
│   └── AiController.java           # /api/ai — AI 生成（占位符）
├── entity/                         # JPA 实体（对应数据库表）
│   ├── User.java                   # 表：users
│   ├── Song.java                   # 表：songs
│   ├── Order.java                  # 表：orders
│   ├── PlayHistory.java            # 表：play_history
│   ├── UserFavorite.java           # 表：user_favorites
│   ├── PointsRecord.java           # 表：points_records
│   ├── Activity.java               # 表：activities
│   ├── UserActivityRecord.java     # 表：user_activity_records
│   ├── AiGenerationRecord.java     # 表：ai_generation_records
│   └── Category.java               # 表：categories
├── service/                        # 业务逻辑层（接口 + impl/）
├── repository/                     # Spring Data JPA 仓库
├── dto/                            # 请求入参 DTO
├── vo/                             # 响应出参 VO
├── common/
│   └── Result.java                 # 统一响应格式 {code, message, data}
├── exception/
│   ├── BusinessException.java      # 业务异常
│   └── GlobalExceptionHandler.java # 全局异常处理
└── util/
    └── JwtUtil.java                # JWT 生成/验证工具
```

---

## API 规范

### 统一响应格式

```json
{ "code": 200, "message": "success", "data": { ... } }
{ "code": 400, "message": "错误原因", "data": null }
```

### 认证方式

需要认证的接口，请求头携带：
```
Authorization: Bearer <access_token>
```

### 白名单（无需 Token）

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/song/list`
- `GET /api/song/{id}`
- `POST /api/order/pay/callback`

---

## 关键约定

1. **新增实体** → 在 `entity/` 创建 `@Entity` 类，Hibernate 自动建表，无需写 SQL
2. **新增接口** → Controller → Service 接口 → ServiceImpl（注入 Repository）
3. **当前用户 ID** → 从 `JwtAuthenticationFilter` 存入 `SecurityContext`，用 `@AuthenticationPrincipal` 或手动从 context 取
4. **密码加密** → 一律使用 `BCryptPasswordEncoder`，禁止明文存储
5. **CORS** → 已配置允许 `http://localhost:5173`，前端联调无需额外处理
6. **Redis** → 目前配置了依赖但业务代码中尚未全面使用，可用于 Token 黑名单、热点数据缓存
7. **阿里云 OSS** → 歌曲封面、音频文件的上传存储，配置项在 `application.properties`

---

## 开发注意事项

- 修改实体字段时，`ddl-auto=update` 只会**新增**列，不会删除或重命名列；重命名字段需手动处理数据库
- 支付回调接口需要公网可访问，本地开发可用 ngrok 内网穿透
- AI 相关 Controller 和 Service 目前是占位符实现，需要接入实际 LLM API

---

## 端口与服务

| 服务 | 地址 |
|------|------|
| 后端 API | http://localhost:8080 |
| PostgreSQL | localhost:5432 |
| Redis | localhost:6379 |
| 前端（开发） | http://localhost:5173 |
