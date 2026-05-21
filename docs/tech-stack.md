# 城市声音日记地图 — 技术选型文档

---

## 项目概述

"城市声音日记地图"是一款基于地理位置的声音记录与分享小程序。用户可以在地图上录制、标记、浏览城市中的声音，并通过明信片功能进行社交分享。

---

## 一、小程序前端

| 项 | 选型 | 说明 |
|----|------|------|
| 框架 | **uni-app (Vue 3)** | 一套代码编译到微信小程序，保留扩展支付宝/抖音小程序的能力 |
| 语言 | **TypeScript** | 类型安全，减少运行时错误 |
| 状态管理 | **Pinia** | Vue 3 官方推荐的状态管理库，替代 Vuex |
| 地图组件 | **微信原生 map 组件** | uni-app 中通过 `<map>` 使用微信原生地图，支持 markers/自定义图层 |
| 音频录制 | **wx.getRecorderManager()** | 微信原生录音 API，支持指定采样率和格式 |
| 音频播放 | **InnerAudioContext** | 微信原生音频播放，支持波形可视化联动 |
| CSS 方案 | **UnoCSS** | 原子化 CSS，编译体积小，适合小程序场景 |
| HTTP 请求 | **@uni-helper/axios-adapter** + Axios | 统一封装请求拦截器，自动携带 Token |
| 分包加载 | **主包 < 2MB，按页面分包** | 地图/录音/明信片各一个分包，减少首次加载时间 |

### 前端目录结构（预期）

```
src/
├── pages/
│   ├── index/          # 地图首页（主包）
│   ├── recording/      # 录音页（分包）
│   ├── sound-detail/   # 声音详情（分包）
│   ├── postcard/       # 明信片生成（分包）
│   ├── profile/        # 个人中心（主包）
│   ├── time-machine/   # 时光机（分包）
│   └── onboarding/     # 引导页（主包）
├── stores/             # Pinia stores
│   ├── user.ts
│   ├── sound.ts
│   └── map.ts
├── api/                # 接口请求封装
├── utils/              # 工具函数
├── components/         # 公共组件
├── static/             # 静态资源
└── App.vue
```

---

## 二、后端

| 项 | 选型 | 说明 |
|----|------|------|
| 框架 | **Spring Boot 3.2+** | Java 21 LTS，Spring 生态成熟 |
| ORM | **MyBatis-Plus 3.5+** | 在 MyBatis 基础上增强 CRUD，支持分页插件、代码生成器 |
| 数据库 | **MySQL 8.0** | 经度+纬度联合索引实现区域查询（WHERE lng BETWEEN ... AND lat BETWEEN ...），百万级数据毫秒响应 |
| 缓存 | **Redis 7** | 用户 Session、热门区域查询缓存、限流计数器 |
| 对象存储 | **腾讯云 COS** | 存录音文件、波形数据、明信片图片 |
| 认证 | **JWT (jjwt 0.12)** | 无状态 Token 认证，7 天有效期 |
| 内容审核 | **腾讯云天御（T-Sec）** | 音频内容安全审核，支持异步回调 |
| 天气 API | **和风天气 API** | 代理调用，前端不暴露 API Key |
| 任务调度 | **Spring @Async + 自定义线程池** | 音频处理（FFmpeg）、审核、波形生成等异步任务 |
| API 文档 | **Springdoc OpenAPI 3 (Knife4j)** | 自动生成 Swagger 文档 |
| 日志 | **SLF4J + Logback** | 统一日志格式，接入 ELK 可选 |

### 后端模块划分（预期）

```
voicediary-server/
├── voicediary-api/             # Web 入口层
│   ├── controller/             # REST 控制器
│   ├── interceptor/            # Token 校验拦截器
│   └── config/                 # Web 配置（CORS、Jackson、Swagger）
├── voicediary-service/         # 业务逻辑层
│   ├── auth/                   # 登录/鉴权
│   ├── sound/                  # 声音 CRUD
│   ├── postcard/               # 明信片
│   ├── report/                 # 举报
│   ├── weather/                # 天气代理
│   └── media/                  # 音频处理（FFmpeg 封装）
├── voicediary-dao/             # 数据访问层
│   ├── mapper/                 # MyBatis Mapper 接口
│   ├── entity/                 # 实体类
│   └── xml/                    # SQL XML
├── voicediary-common/          # 公共模块
│   ├── result/                 # 统一响应体
│   ├── exception/              # 全局异常处理
│   ├── cos/                    # 腾讯云 COS 客户端封装
│   └── security/               # JWT 工具类
└── voicediary-admin/           # 管理后台（可选独立部署）
```

### 关键技术方案

#### 微信登录流程

```
小程序 wx.login() → code
    ↓
POST /api/auth/login { code }
    ↓
后端 → 微信 code2Session API → openid + session_key
    ↓
查询/创建 users 记录 → 生成 JWT token
    ↓
返回 { token, expireAt, isNewUser }
```

#### 声音上传处理流程

```
客户端上传音频 (multipart)
    ↓
后端接收 → 校验格式/大小
    ↓
上传至 COS（原始文件）
    ↓
异步任务：
  ├─ FFmpeg 提取时长、采样率、转码 mp3
  ├─ 生成波形数据（PCM 采样 → JSON）
  ├─ 腾讯云天御音频审核（异步回调）
  └─ 更新 sounds 记录（audio_url, waveform_url, duration, decibel）
    ↓
返回即时响应（status=pending）
```

#### 空间查询方案

```
GET /api/sounds?lng1=...&lat1=...&lng2=...&lat2=...

后端 SQL（MyBatis XML）：
SELECT * FROM sounds
WHERE lng BETWEEN #{lng1} AND #{lng2}
  AND lat BETWEEN #{lat1} AND #{lat2}
  AND audit_status = 'approved'
  AND is_private = 0
  AND deleted_at IS NULL
ORDER BY recorded_at DESC
LIMIT #{size} OFFSET #{offset}

→ 走 lng+lat 联合索引，百万级数据毫秒响应
```

---

## 三、管理后台

| 项 | 选型 | 说明 |
|----|------|------|
| 前端框架 | **Vue 3 + Vite + TypeScript** | 与小程序技术栈统一 |
| UI 组件库 | **Element Plus** | 功能全面的后台 UI 组件库 |
| 权限管理 | **Spring Security + RBAC** | 角色：admin（超级管理员）、reviewer（审核员）、viewer（只读） |
| HTTP 请求 | **Axios** | 统一拦截器 |
| 图表 | **ECharts** | 数据统计可视化 |

### 管理后台核心功能

- 声音审核队列（待审核/通过/拒绝，支持批量操作）
- 用户管理（查看/封禁/解封）
- 举报处理（查看详情/处理/驳回）
- 种子数据管理（上传预埋声音，标记 is_seed）
- 数据统计看板（日活、新增声音数、地域分布热力图）

---

## 四、其他工具与服务

| 用途 | 工具/服务 | 说明 |
|------|-----------|------|
| 音频处理 | **FFmpeg 6.x** | 服务器端音频转码、元数据提取、格式统一为 mp3 |
| 波形生成 | **FFmpeg + 自定义脚本** | 提取 PCM 数据 → 按固定间隔采样 → 输出 JSON 数组 |
| 内容审核 | **腾讯云天御（T-Sec Content Safety）** | 音频鉴黄/暴恐/政治/广告，支持异步回调 URL |
| 天气数据 | **和风天气 API v7** | 免费版支持 1000 次/天，付费版不限 |
| 对象存储 | **腾讯云 COS** | 音频文件/图片/波形数据，CDN 加速分发 |
| 短信/推送 | **微信订阅消息** | 审核结果通知（可选） |
| 监控 | **Prometheus + Grafana** | 服务端指标监控（可选，后期接入） |
| CI/CD | **GitHub Actions / Jenkins** | 自动构建、测试、部署 |

---

## 五、部署架构（预期）

```
                    ┌─────────────────────────────────┐
                    │         微信小程序客户端           │
                    └──────────────┬──────────────────┘
                                   │ HTTPS
                    ┌──────────────▼──────────────────┐
                    │         Nginx（反向代理）          │
                    │    SSL 终止 / 负载均衡 / 限流      │
                    └───────┬───────────────┬─────────┘
                            │               │
              ┌─────────────▼─────┐  ┌──────▼──────────────┐
              │  Spring Boot API  │  │  管理后台 (Vue SPA)   │
              │  (多实例部署)      │  │  (静态资源 + Nginx)   │
              └──┬─────┬─────┬───┘  └─────────────────────┘
                 │     │     │
       ┌─────────▼┐ ┌──▼───┐ ┌▼──────────┐
       │MySQL 8.0 │ │Redis │ │ 腾讯云 COS │
       │  │ │      │ │ + CDN     │
       └──────────┘ └──────┘ └───────────┘
                          │
                    ┌─────▼──────┐
                    │  FFmpeg    │
                    │  (音频处理)  │
                    └────────────┘
```

---

## 六、关键依赖版本

| 依赖 | 版本 | 备注 |
|------|------|------|
| Java | 21 LTS | Spring Boot 3 最低要求 |
| Spring Boot | 3.2.x | |
| MyBatis-Plus | 3.5.5+ | |
| MySQL | 8.0 | |
| Redis | 7.x | |
| Node.js | 20 LTS | 前端构建 |
| Vue | 3.4+ | |
| uni-app | Vue3 版 | 使用 `@dcloudio/uni-app` |
| Pinia | 2.1+ | |
| FFmpeg | 6.x | 服务器端安装 |
