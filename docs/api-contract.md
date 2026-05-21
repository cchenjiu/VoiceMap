# 城市声音日记地图 — API 接口契约

> Base URL: `https://api.voicediary.example.com`
> 所有需要登录的接口在 Header 中携带 `Authorization: Bearer <token>`
> 统一响应格式：

```json
{
  "code": 0,
  "message": "success",
  "data": { }
}
```

---

## 全局错误码

| code | 含义 |
|------|------|
| 0 | 成功 |
| 40001 | Token 无效或已过期 |
| 40002 | 微信 code 无效 |
| 40003 | 参数校验失败 |
| 40004 | 资源不存在 |
| 40005 | 无权限操作 |
| 40006 | 音频文件格式不支持 |
| 40007 | 音频文件超过大小限制（5MB） |
| 40008 | 内容审核不通过 |
| 40009 | 举报已处理 / 重复举报 |
| 40010 | 声音不存在或已删除 |
| 50000 | 服务内部错误 |
| 50001 | 第三方服务调用失败（天气/存储等） |

---

## 1. 微信登录

```
POST /api/auth/login
```

**说明：** 小程序端调用 `wx.login()` 获取 code，后端通过 code 向微信服务器换取 openid，生成 JWT token 返回。

**请求参数（JSON Body）：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| code | string | 是 | wx.login() 返回的临时登录凭证 |

**成功响应（200）：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "expireAt": 1716000000,
    "isNewUser": true
  }
}
```

**错误响应：**

| HTTP 状态码 | code | 场景 |
|-------------|------|------|
| 400 | 40002 | 微信 code 无效或已过期 |
| 500 | 50001 | 微信接口调用失败 |

---

## 2. 获取用户信息

```
GET /api/auth/userinfo
```

**说明：** 需要登录。返回当前登录用户的资料信息。

**请求参数：** 无（通过 Header 中的 Token 识别用户）

**成功响应（200）：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 10001,
    "openid": "oXxxxxxxx",
    "nickname": "声音旅行者",
    "avatarUrl": "https://cdn.voicediary.example.com/avatars/10001.jpg",
    "status": "active",
    "soundCount": 42,
    "postcardCount": 5,
    "createdAt": "2026-01-15T08:30:00Z"
  }
}
```

**错误响应：**

| HTTP 状态码 | code | 场景 |
|-------------|------|------|
| 401 | 40001 | 未登录或 Token 过期 |

---

## 3. 修改用户信息

```
PUT /api/auth/userinfo
```

**说明：** 需要登录。修改当前用户的昵称和头像。

**请求参数（JSON Body）：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| nickname | string | 否 | 昵称，2-20 字符，仅支持中文/英文/数字 |
| avatarUrl | string | 否 | 头像 URL（需先通过上传接口获取） |

**成功响应（200）：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 10001,
    "nickname": "新昵称",
    "avatarUrl": "https://cdn.voicediary.example.com/avatars/10001_v2.jpg",
    "updatedAt": "2026-05-20T12:00:00Z"
  }
}
```

**错误响应：**

| HTTP 状态码 | code | 场景 |
|-------------|------|------|
| 400 | 40003 | 昵称长度不合法或含特殊字符 |
| 401 | 40001 | 未登录 |

---

## 4. 区域声音查询

```
GET /api/sounds
```

**说明：** 根据地图可见区域查询声音列表，支持分页、情绪标签筛选和时间范围筛选。未登录用户只能查看非私密声音。

**请求参数（Query String）：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| lng1 | number | 是 | 区域左下角经度 |
| lat1 | number | 是 | 区域左下角纬度 |
| lng2 | number | 是 | 区域右上角经度 |
| lat2 | number | 是 | 区域右上角纬度 |
| page | integer | 否 | 页码，默认 1 |
| size | integer | 否 | 每页条数，默认 20，最大 100 |
| emotionTag | string | 否 | 情绪标签筛选，可选值：happy / sad / calm / excited / lonely / surprised |
| from | string | 否 | 录制时间起始（ISO 8601 格式） |
| to | string | 否 | 录制时间结束（ISO 8601 格式） |

**成功响应（200）：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "total": 156,
    "page": 1,
    "size": 20,
    "list": [
      {
        "id": 20001,
        "userId": 10001,
        "nickname": "声音旅行者",
        "avatarUrl": "https://cdn.voicediary.example.com/avatars/10001.jpg",
        "location": {
          "lng": 116.397428,
          "lat": 39.90923
        },
        "emotionTag": "calm",
        "weather": "sunny",
        "description": "故宫角楼旁的鸟鸣声",
        "audioUrl": "https://cdn.voicediary.example.com/sounds/20001.mp3",
        "waveformUrl": "https://cdn.voicediary.example.com/waveforms/20001.json",
        "duration": 15.5,
        "decibel": 62.3,
        "isPrivate": false,
        "recordedAt": "2026-05-18T16:30:00Z",
        "createdAt": "2026-05-18T16:31:00Z"
      }
    ]
  }
}
```

**错误响应：**

| HTTP 状态码 | code | 场景 |
|-------------|------|------|
| 400 | 40003 | 坐标参数缺失或非法（lng1>=lng2 等） |

---

## 5. 上传声音

```
POST /api/sounds
Content-Type: multipart/form-data
```

**说明：** 需要登录。上传音频文件及元数据，后端进行格式校验、元数据提取（FFmpeg）、波形生成、内容审核（腾讯云天御）。

**请求参数（Form Data）：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| audio | file | 是 | 音频文件，支持格式：mp3/wav/m4a/aac，最大 5MB |
| lng | number | 是 | 录制经度 |
| lat | number | 是 | 录制纬度 |
| emotionTag | string | 是 | 情绪标签：happy / sad / calm / excited / lonely / surprised |
| weather | string | 否 | 天气：sunny / cloudy / rainy / snowy / windy / foggy |
| description | string | 否 | 描述，最大 200 字符 |
| isPrivate | boolean | 否 | 是否私密，默认 false |
| recordedAt | string | 否 | 录制时间（ISO 8601），默认服务端当前时间 |

**成功响应（200）：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 20002,
    "audioUrl": "https://cdn.voicediary.example.com/sounds/20002.mp3",
    "waveformUrl": "https://cdn.voicediary.example.com/waveforms/20002.json",
    "duration": 12.8,
    "decibel": 58.7,
    "auditStatus": "pending",
    "createdAt": "2026-05-20T10:30:00Z"
  }
}
```

**错误响应：**

| HTTP 状态码 | code | 场景 |
|-------------|------|------|
| 400 | 40006 | 音频格式不支持 |
| 400 | 40007 | 文件大小超过 5MB |
| 400 | 40003 | 必填参数缺失或格式错误 |
| 400 | 40008 | 内容审核不通过（同步审核场景） |
| 401 | 40001 | 未登录 |

---

## 6. 删除声音

```
DELETE /api/sounds/:id
```

**说明：** 需要登录。仅声音发布者本人可删除，采用软删除（设置 deleted_at）。

**路径参数：**

| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 声音 ID |

**成功响应（200）：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 20001,
    "deleted": true
  }
}
```

**错误响应：**

| HTTP 状态码 | code | 场景 |
|-------------|------|------|
| 400 | 40010 | 声音不存在或已删除 |
| 403 | 40005 | 非发布者本人 |
| 401 | 40001 | 未登录 |

---

## 7. 声音详情

```
GET /api/sounds/:id
```

**说明：** 获取单条声音的详细信息。未登录用户只能查看非私密声音。

**路径参数：**

| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 声音 ID |

**成功响应（200）：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 20001,
    "userId": 10001,
    "nickname": "声音旅行者",
    "avatarUrl": "https://cdn.voicediary.example.com/avatars/10001.jpg",
    "location": {
      "lng": 116.397428,
      "lat": 39.90923
    },
    "emotionTag": "calm",
    "weather": "sunny",
    "description": "故宫角楼旁的鸟鸣声",
    "audioUrl": "https://cdn.voicediary.example.com/sounds/20001.mp3",
    "waveformUrl": "https://cdn.voicediary.example.com/waveforms/20001.json",
    "duration": 15.5,
    "decibel": 62.3,
    "isPrivate": false,
    "auditStatus": "approved",
    "recordedAt": "2026-05-18T16:30:00Z",
    "createdAt": "2026-05-18T16:31:00Z"
  }
}
```

**错误响应：**

| HTTP 状态码 | code | 场景 |
|-------------|------|------|
| 400 | 40010 | 声音不存在或已删除 |
| 403 | 40005 | 私密声音且非本人 |

---

## 8. 声音聚合查询（可选，前端亦可自行聚合）

```
GET /api/sounds/clusters
```

**说明：** 在大缩放级别下返回聚合点，减少前端渲染压力。返回每个聚合簇的中心点和数量。

**请求参数（Query String）：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| lng1 | number | 是 | 区域左下角经度 |
| lat1 | number | 是 | 区域左下角纬度 |
| lng2 | number | 是 | 区域右上角经度 |
| lat2 | number | 是 | 区域右上角纬度 |
| zoom | integer | 是 | 当前地图缩放级别（1-20） |

**成功响应（200）：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "clusters": [
      {
        "lng": 116.397,
        "lat": 39.909,
        "count": 23
      },
      {
        "lng": 116.405,
        "lat": 39.915,
        "count": 8
      }
    ]
  }
}
```

**错误响应：**

| HTTP 状态码 | code | 场景 |
|-------------|------|------|
| 400 | 40003 | 坐标参数缺失或 zoom 不合法 |

---

## 9. 时光机筛选

```
GET /api/time-machine
```

**说明：** 根据时间维度筛选声音，返回指定时间范围内、指定区域内的声音列表。用于"穿越时空听声音"功能。

**请求参数（Query String）：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| lng1 | number | 是 | 区域左下角经度 |
| lat1 | number | 是 | 区域左下角纬度 |
| lng2 | number | 是 | 区域右上角经度 |
| lat2 | number | 是 | 区域右上角纬度 |
| from | string | 是 | 起始时间（ISO 8601） |
| to | string | 是 | 结束时间（ISO 8601） |
| emotionTag | string | 否 | 情绪标签筛选 |
| page | integer | 否 | 页码，默认 1 |
| size | integer | 否 | 每页条数，默认 20 |

**成功响应（200）：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "total": 89,
    "page": 1,
    "size": 20,
    "timeRange": {
      "from": "2026-03-01T00:00:00Z",
      "to": "2026-03-31T23:59:59Z"
    },
    "list": [
      {
        "id": 20010,
        "userId": 10002,
        "nickname": "城市捕手",
        "avatarUrl": "https://cdn.voicediary.example.com/avatars/10002.jpg",
        "location": { "lng": 116.404, "lat": 39.915 },
        "emotionTag": "excited",
        "weather": "cloudy",
        "description": "三里屯街头艺人弹唱",
        "audioUrl": "https://cdn.voicediary.example.com/sounds/20010.mp3",
        "waveformUrl": "https://cdn.voicediary.example.com/waveforms/20010.json",
        "duration": 30.0,
        "decibel": 75.2,
        "recordedAt": "2026-03-15T19:00:00Z",
        "createdAt": "2026-03-15T19:01:00Z"
      }
    ]
  }
}
```

**错误响应：**

| HTTP 状态码 | code | 场景 |
|-------------|------|------|
| 400 | 40003 | 时间范围或坐标参数缺失 |

---

## 10. 生成明信片

```
POST /api/postcards
```

**说明：** 需要登录。基于一条声音生成明信片，返回分享码和图片 URL。

**请求参数（JSON Body）：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| soundId | long | 是 | 声音 ID（必须是自己的声音） |
| textContent | string | 否 | 明信片寄语文字，最大 100 字符 |
| style | string | 否 | 明信片风格模板，默认 "default"。可选：default / vintage / minimal / postcard |

**成功响应（200）：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 30001,
    "shareCode": "pc_a1b2c3d4",
    "shareUrl": "https://h5.voicediary.example.com/postcard/pc_a1b2c3d4",
    "imageUrl": "https://cdn.voicediary.example.com/postcards/30001_image.jpg",
    "posterUrl": "https://cdn.voicediary.example.com/postcards/30001_poster.jpg",
    "createdAt": "2026-05-20T11:00:00Z"
  }
}
```

**错误响应：**

| HTTP 状态码 | code | 场景 |
|-------------|------|------|
| 400 | 40004 | 声音不存在 |
| 400 | 40005 | 非本人声音 |
| 401 | 40001 | 未登录 |
| 500 | 50001 | 明信片图片生成失败 |

---

## 11. H5 获取明信片数据

```
GET /api/postcards/:code
```

**说明：** 无需登录。通过分享码获取明信片数据，供 H5 分享页展示。

**路径参数：**

| 参数 | 类型 | 说明 |
|------|------|------|
| code | string | 明信片分享码，如 pc_a1b2c3d4 |

**成功响应（200）：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 30001,
    "nickname": "声音旅行者",
    "avatarUrl": "https://cdn.voicediary.example.com/avatars/10001.jpg",
    "audioUrl": "https://cdn.voicediary.example.com/sounds/20001.mp3",
    "waveformUrl": "https://cdn.voicediary.example.com/waveforms/20001.json",
    "duration": 15.5,
    "imageUrl": "https://cdn.voicediary.example.com/postcards/30001_image.jpg",
    "posterUrl": "https://cdn.voicediary.example.com/postcards/30001_poster.jpg",
    "textContent": "在这座城市的转角，听到了最温柔的声音",
    "emotionTag": "calm",
    "weather": "sunny",
    "location": {
      "lng": 116.397428,
      "lat": 39.90923
    },
    "recordedAt": "2026-05-18T16:30:00Z",
    "createdAt": "2026-05-20T11:00:00Z"
  }
}
```

**错误响应：**

| HTTP 状态码 | code | 场景 |
|-------------|------|------|
| 400 | 40004 | 明信片不存在或分享码无效 |

---

## 12. 提交举报

```
POST /api/reports
```

**说明：** 需要登录。对某条声音提交举报。

**请求参数（JSON Body）：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| soundId | long | 是 | 被举报的声音 ID |
| reason | string | 是 | 举报原因：spam / inappropriate / copyright / other |
| description | string | 否 | 补充说明，最大 500 字符 |

**成功响应（200）：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 40001,
    "soundId": 20001,
    "status": "pending",
    "createdAt": "2026-05-20T11:30:00Z"
  }
}
```

**错误响应：**

| HTTP 状态码 | code | 场景 |
|-------------|------|------|
| 400 | 40010 | 声音不存在 |
| 400 | 40009 | 已举报过该声音 |
| 401 | 40001 | 未登录 |

---

## 13. 代理天气 API

```
GET /api/weather
```

**说明：** 无需登录。后端代理和风天气 API，避免前端暴露 API Key。根据经纬度查询当前天气。

**请求参数（Query String）：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| lng | number | 是 | 经度 |
| lat | number | 是 | 纬度 |

**成功响应（200）：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "weather": "sunny",
    "weatherText": "晴",
    "temp": 28,
    "feelsLike": 30,
    "humidity": 45,
    "windDir": "南风",
    "windScale": "3级",
    "icon": "100"
  }
}
```

**错误响应：**

| HTTP 状态码 | code | 场景 |
|-------------|------|------|
| 400 | 40003 | 坐标参数缺失 |
| 500 | 50001 | 和风天气 API 调用失败 |

---

## 14. 我的声音足迹

```
GET /api/user/sounds
```

**说明：** 需要登录。获取当前用户发布的所有声音（含私密），按时间倒序分页。

**请求参数（Query String）：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | integer | 否 | 页码，默认 1 |
| size | integer | 否 | 每页条数，默认 20 |

**成功响应（200）：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "total": 42,
    "page": 1,
    "size": 20,
    "list": [
      {
        "id": 20001,
        "location": { "lng": 116.397428, "lat": 39.90923 },
        "emotionTag": "calm",
        "weather": "sunny",
        "description": "故宫角楼旁的鸟鸣声",
        "audioUrl": "https://cdn.voicediary.example.com/sounds/20001.mp3",
        "duration": 15.5,
        "decibel": 62.3,
        "isPrivate": false,
        "auditStatus": "approved",
        "recordedAt": "2026-05-18T16:30:00Z",
        "createdAt": "2026-05-18T16:31:00Z"
      }
    ]
  }
}
```

**错误响应：**

| HTTP 状态码 | code | 场景 |
|-------------|------|------|
| 401 | 40001 | 未登录 |

---

## 15. 我的明信片列表

```
GET /api/user/postcards
```

**说明：** 需要登录。获取当前用户生成的明信片列表。

**请求参数（Query String）：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | integer | 否 | 页码，默认 1 |
| size | integer | 否 | 每页条数，默认 20 |

**成功响应（200）：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "total": 5,
    "page": 1,
    "size": 20,
    "list": [
      {
        "id": 30001,
        "soundId": 20001,
        "shareCode": "pc_a1b2c3d4",
        "shareUrl": "https://h5.voicediary.example.com/postcard/pc_a1b2c3d4",
        "imageUrl": "https://cdn.voicediary.example.com/postcards/30001_image.jpg",
        "posterUrl": "https://cdn.voicediary.example.com/postcards/30001_poster.jpg",
        "textContent": "在这座城市的转角，听到了最温柔的声音",
        "createdAt": "2026-05-20T11:00:00Z"
      }
    ]
  }
}
```

**错误响应：**

| HTTP 状态码 | code | 场景 |
|-------------|------|------|
| 401 | 40001 | 未登录 |

---

## 16. 我的草稿列表

```
GET /api/user/drafts
```

**说明：** 需要登录。获取当前用户的草稿列表。

**请求参数（Query String）：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | integer | 否 | 页码，默认 1 |
| size | integer | 否 | 每页条数，默认 20 |

**成功响应（200）：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "total": 3,
    "page": 1,
    "size": 20,
    "list": [
      {
        "id": 50001,
        "audioUrl": "https://cdn.voicediary.example.com/drafts/50001.mp3",
        "emotionTag": null,
        "weather": null,
        "lng": 116.397428,
        "lat": 39.90923,
        "description": null,
        "isPrivate": false,
        "duration": 8.2,
        "decibel": 55.1,
        "createdAt": "2026-05-19T20:00:00Z"
      }
    ]
  }
}
```

**错误响应：**

| HTTP 状态码 | code | 场景 |
|-------------|------|------|
| 401 | 40001 | 未登录 |

---

## 17. 保存草稿

```
POST /api/user/drafts
Content-Type: multipart/form-data
```

**说明：** 需要登录。保存声音草稿，后续可补充元数据后发布。草稿中音频为必填，其余字段均可后续补充。

**请求参数（Form Data）：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| audio | file | 是 | 音频文件，支持格式：mp3/wav/m4a/aac，最大 5MB |
| lng | number | 否 | 录制经度 |
| lat | number | 否 | 录制纬度 |
| emotionTag | string | 否 | 情绪标签 |
| weather | string | 否 | 天气 |
| description | string | 否 | 描述，最大 200 字符 |
| isPrivate | boolean | 否 | 是否私密，默认 false |

**成功响应（200）：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 50002,
    "audioUrl": "https://cdn.voicediary.example.com/drafts/50002.mp3",
    "duration": 10.3,
    "decibel": 60.5,
    "createdAt": "2026-05-20T12:00:00Z"
  }
}
```

**错误响应：**

| HTTP 状态码 | code | 场景 |
|-------------|------|------|
| 400 | 40006 | 音频格式不支持 |
| 400 | 40007 | 文件大小超过 5MB |
| 401 | 40001 | 未登录 |

---

## 附录：鉴权方案

- 登录接口返回 JWT token，有效期 7 天
- 小程序端将 token 存储在 `wx.setStorageSync('token', value)`
- 每次请求在 Header 中携带 `Authorization: Bearer <token>`
- Token 过期后客户端自动调用登录接口刷新

## 附录：内容审核流程

1. 上传声音时，音频文件先上传至腾讯云 COS 临时目录
2. 后端异步调用腾讯云天御进行音频内容审核
3. 审核结果通过回调更新 `sounds.audit_status`
4. `audit_status` 为 `pending` 的声音仅发布者本人可见
5. `audit_status` 为 `rejected` 的声音标记为 `deleted_at`，不对外展示
