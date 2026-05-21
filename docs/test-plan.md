# 城市声音日记地图 — 测试计划

## 一、测试范围

| 类型 | 说明 |
|------|------|
| 单元测试 | 后端 Service/Util 层逻辑 |
| 接口测试 | 后端 Controller 层 REST API |
| 冒烟测试 | 核心业务流程端到端验证 |

## 二、冒烟测试用例（10 个核心场景）

| # | 场景 | 前置条件 | 操作 | 预期结果 |
|---|------|---------|------|---------|
| S1 | 微信登录 | 小程序打开 | 调用 wx.login → POST /api/auth/login | 返回 token + userId |
| S2 | 地图加载声音 | 已登录，数据库有声音数据 | GET /api/sounds?lng1&lat1&lng2&lat2 | 返回区域内声音列表 |
| S3 | 录音上传 | 已授权录音权限 | 录音 → 标注情绪 → 上传 | 地图上出现新声音点 |
| S4 | 播放声音 | 地图上有声音点 | 点击声音点 → 点击播放 | 音频播放，进度条走动 |
| S5 | 生成明信片 | 已有声音 | 点击"生成明信片" → 编辑文字 → 生成 | 返回 shareCode，可分享 |
| S6 | 分享明信片 | 已生成明信片 | 点击分享给好友 | 好友收到卡片，可打开 H5 |
| S7 | 时光机筛选 | 数据库有不同日期的声音 | 选择时间范围 → 点击"开始穿越" | 只显示该时间段的声音 |
| S8 | 时光机连续播放 | 时光机有筛选结果 | 点击"连续播放" | 声音按顺序自动播放 |
| S9 | 个人中心 | 已录制过声音 | 进入"我的"页面 | 显示声音足迹列表 |
| S10 | 删除声音 | 个人中心有声音 | 左滑 → 确认删除 | 声音从列表消失，地图标记消失 |

## 三、接口测试清单

### 3.1 登录模块

| 测试点 | 验证内容 |
|--------|---------|
| 正常登录 | 有效 code → 返回 token |
| 空 code | 请求被拒绝，返回 400 |
| 无效 code | 微信接口报错 → 返回 500 + 错误信息 |
| 重复登录 | 同一用户多次登录 → 返回同一 token |

### 3.2 声音模块

| 测试点 | 验证内容 |
|--------|---------|
| 区域查询 | 正确经纬度 → 返回声音列表 |
| 空区域 | 区域内无声音 → 返回空数组 |
| 情绪筛选 | emotionTag=calm → 只返回 calm 类型 |
| 分页 | page=2, size=5 → 返回第 6-10 条 |
| 声音详情 | 存在的 ID → 返回完整信息 |
| 声音详情-不存在 | 不存在的 ID → 返回"声音不存在" |
| 上传声音 | 有效数据 → 创建记录 |
| 上传-未登录 | 无 token → 返回 401 |
| 删除声音 | 自己的声音 → 软删除成功 |
| 删除他人声音 | 他人 ID → 返回 403 |
| 删除-不存在 | 已删除的声音 → 返回"声音不存在" |

### 3.3 时光机模块

| 测试点 | 验证内容 |
|--------|---------|
| 时间筛选 | from/to 参数 → 只返回该范围内的声音 |
| 区域+时间 | 同时指定区域和时间 → 两个条件都满足 |

### 3.4 JWT 工具

| 测试点 | 验证内容 |
|--------|---------|
| 生成 token | 传入 userId → 返回非空字符串 |
| 解析 token | 有效 token → 返回正确 userId |
| 校验 token | 有效 token → 返回 true |
| 篡改 token | 修改 token 内容 → 返回 false |
| 空 token | 空字符串/null → 返回 false |

## 四、测试数据准备

```sql
-- 测试用户
INSERT INTO users (id, openid, nickname, status) VALUES
(1, 'test_openid_001', '测试用户A', 1),
(2, 'test_openid_002', '测试用户B', 1);

-- 测试声音（上海静安区附近）
INSERT INTO sounds (id, user_id, lng, lat, emotion_tag, weather, description, audio_url, duration, decibel, is_private, audit_status, recorded_at) VALUES
(1, 1, 121.4500000, 31.2300000, 'happy', 'sunny', '公园鸟鸣', 'https://cos.example.com/audio/1.aac', 120, 65.3, 0, 'approved', '2026-05-20 14:30:00'),
(2, 1, 121.4600000, 31.2400000, 'calm', 'cloudy', '咖啡馆背景音', 'https://cos.example.com/audio/2.aac', 90, 55.1, 0, 'approved', '2026-05-18 10:15:00'),
(3, 2, 121.4700000, 31.2200000, 'sad', 'rainy', '雨打窗户', 'https://cos.example.com/audio/3.aac', 180, 70.5, 0, 'approved', '2026-05-15 16:00:00'),
(4, 2, 121.4400000, 31.2500000, 'energetic', 'sunny', '街头音乐', 'https://cos.example.com/audio/4.aac', 200, 78.2, 0, 'pending', '2026-05-10 12:00:00');

-- 测试明信片
INSERT INTO postcards (id, user_id, sound_id, share_code, image_url, text_content) VALUES
(1, 1, 1, 'pc_test_001', 'https://cos.example.com/postcard/1.jpg', '春天的声音');
```

## 五、测试运行方式

### 后端测试
```bash
cd voicemap-server
mvn test
```

### 前端（小程序）
用微信开发者工具的"自动化测试"功能，或手动按冒烟测试用例执行。
