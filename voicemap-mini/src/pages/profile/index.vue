<template>
  <view class="page-profile">
    <!-- 个人信息头部 -->
    <view class="profile-header">
      <view class="header-content">
        <view class="avatar-wrap">
          <image v-if="userInfo.avatarUrl" :src="userInfo.avatarUrl" class="avatar-img" mode="aspectFill" />
          <text v-else class="avatar-icon">👤</text>
        </view>
        <view class="user-info">
          <text class="nickname">{{ userInfo.nickname || '未登录' }}</text>
          <text class="user-id">ID: {{ userInfo.id || '-' }}</text>
        </view>
      </view>

      <!-- 统计数据 -->
      <view class="stats-grid">
        <view class="stat-item">
          <text class="stat-icon">📍</text>
          <text class="stat-value">{{ stats.soundCount }}</text>
          <text class="stat-label">录制声音</text>
        </view>
        <view class="stat-item">
          <text class="stat-icon">📄</text>
          <text class="stat-value">{{ stats.draftCount }}</text>
          <text class="stat-label">草稿</text>
        </view>
        <view class="stat-item">
          <text class="stat-icon">🖼️</text>
          <text class="stat-value">{{ stats.postcardCount }}</text>
          <text class="stat-label">明信片</text>
        </view>
      </view>
    </view>

    <!-- 菜单列表 -->
    <scroll-view scroll-y class="menu-body">
      <view class="menu-card">
        <!-- 我的声音足迹 -->
        <view class="menu-section">
          <text class="section-title">我的声音足迹</text>
          <view v-if="soundHistory.length > 0" class="sound-list">
            <view
              v-for="sound in soundHistory"
              :key="sound.id"
              class="sound-item"
              @tap="goDetail(sound.id)"
              @longpress="handleDeleteSound(sound.id)"
            >
              <view class="sound-emoji-wrap" :style="{ backgroundColor: (sound.color || '#94a3b8') + '30' }">
                <text class="sound-emoji">{{ sound.emotion }}</text>
              </view>
              <view class="sound-info">
                <view class="sound-meta">
                  <text class="sound-date">{{ sound.date }}</text>
                  <text class="sound-private" v-if="sound.isPrivate">私密</text>
                </view>
                <text class="sound-location">{{ sound.description || '暂无描述' }} · {{ sound.duration }}</text>
              </view>
              <text class="sound-arrow">›</text>
            </view>
          </view>
          <view v-else class="empty-state">
            <text class="empty-icon"> </text>
            <text class="empty-text">还没有录制声音</text>
            <text class="empty-hint">点击底部按钮开始录制</text>
          </view>
          <view v-if="soundHistory.length > 0" class="view-all" @tap="viewAllSounds">
            <text>查看全部</text>
          </view>
        </view>

        <!-- 草稿箱 -->
        <view class="menu-section">
          <text class="section-title">草稿箱</text>
          <view class="menu-item" :class="{ orange: stats.draftCount > 0 }" @tap="goDrafts">
            <view class="menu-item-left">
              <text class="menu-icon">📄</text>
              <text v-if="stats.draftCount > 0">有 {{ stats.draftCount }} 条草稿待上传</text>
              <text v-else>暂无草稿</text>
            </view>
            <text class="menu-arrow">›</text>
          </view>
        </view>

        <!-- 明信片管理 -->
        <view class="menu-section">
          <text class="section-title">我的明信片</text>
          <view class="menu-item" @tap="goPostcards">
            <view class="menu-item-left">
              <text class="menu-icon">🖼️</text>
              <text v-if="stats.postcardCount > 0">已生成 {{ stats.postcardCount }} 张明信片</text>
              <text v-else>暂无明信片</text>
            </view>
            <text class="menu-arrow">›</text>
          </view>
        </view>

        <!-- 设置 -->
        <view class="menu-section">
          <text class="section-title">设置</text>
          <view class="settings-list">
            <view
              v-for="item in settingsItems"
              :key="item.label"
              class="menu-item"
              @tap="handleSetting(item)"
            >
              <view class="menu-item-left">
                <text class="menu-icon">{{ item.icon }}</text>
                <text>{{ item.label }}</text>
              </view>
              <text class="menu-arrow">›</text>
            </view>
          </view>
        </view>
      </view>
    </scroll-view>

    <!-- 底部导航 -->
    <bottom-nav active="profile" />

    <view class="bottom-placeholder"></view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import BottomNav from '@/components/bottom-nav.vue'
import { getUserInfo, getUserStats, getUserSounds, deleteSound } from '@/api/index'
import { EMOTION_MAP, formatDateShort, formatDuration } from '@/utils/constants'

const userInfo = ref({ id: '', nickname: '', avatarUrl: '' })
const stats = ref({ soundCount: 0, draftCount: 0, postcardCount: 0 })
const soundHistory = ref([])

const settingsItems = ref([
  { label: '编辑资料', icon: '👤' },
  { label: '清除缓存', icon: '📄' },
  { label: '关于我们', icon: '⚙️' }
])

async function loadData() {
  try {
    const [infoRes, statsRes, soundsRes] = await Promise.all([
      getUserInfo(),
      getUserStats(),
      getUserSounds({ page: 1, size: 3 })
    ])

    if (infoRes.code === 200) {
      userInfo.value = infoRes.data || {}
    }
    if (statsRes.code === 200) {
      stats.value = statsRes.data || { soundCount: 0, draftCount: 0, postcardCount: 0 }
    }
    if (soundsRes.code === 200) {
      const list = soundsRes.data?.records || soundsRes.data || []
      soundHistory.value = list.map(s => {
        const emotion = EMOTION_MAP[s.emotionTag] || { emoji: ' ', color: '#94a3b8' }
        const date = s.createdAt ? formatDateShort(s.createdAt) : ''
        const duration = s.duration ? formatDuration(s.duration) : ''
        return {
          id: s.id,
          emotion: emotion.emoji,
          color: emotion.color,
          date,
          description: s.description,
          duration,
          isPrivate: !!s.isPrivate
        }
      })
    }
  } catch (e) {
    console.error('加载个人数据失败', e)
  }
}

onShow(() => {
  loadData()
})

function goDetail(id) {
  uni.navigateTo({ url: `/pages/detail/index?id=${id}` })
}

function handleDeleteSound(id) {
  uni.showModal({
    title: '确认删除',
    content: '删除后不可恢复，确定要删除这条声音吗？',
    confirmText: '删除',
    confirmColor: '#ef4444',
    async success(res) {
      if (res.confirm) {
        try {
          await deleteSound(id)
          soundHistory.value = soundHistory.value.filter(s => s.id !== id)
          uni.showToast({ title: '已删除', icon: 'success' })
        } catch (e) {
          uni.showToast({ title: e.message || '删除失败', icon: 'none' })
        }
      }
    }
  })
}

function viewAllSounds() {
  uni.showToast({ title: '查看全部声音', icon: 'none' })
}

function goDrafts() {
  uni.navigateTo({ url: '/pages/drafts/index' })
}

function goPostcards() {
  uni.showToast({ title: '明信片管理', icon: 'none' })
}

function handleSetting(item) {
  if (item.label === '清除缓存') {
    uni.showModal({
      title: '提示',
      content: '确定要清除音频缓存吗？',
      success(res) {
        if (res.confirm) {
          try {
            const fs = uni.getFileSystemManager()
            const dir = `${wx.env.USER_DATA_PATH}/audio_cache`
            fs.rmdirSync(dir, true)
          } catch (e) {
            // 目录不存在时忽略
          }
          uni.showToast({ title: '已清除', icon: 'success' })
        }
      }
    })
  } else if (item.label === '编辑资料') {
    uni.navigateTo({ url: '/pages/edit-profile/index' })
  } else if (item.label === '关于我们') {
    uni.navigateTo({ url: '/pages/about/index' })
  } else {
    uni.showToast({ title: item.label, icon: 'none' })
  }
}
</script>

<style lang="scss" scoped>
.page-profile {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f8fafc;
}

/* 头部 */
.profile-header {
  background: linear-gradient(135deg, #a855f7, #ec4899);
  padding: 48rpx 40rpx;
  padding-top: calc(var(--status-bar-height, 44px) + 48rpx);
  padding-bottom: 72rpx;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.avatar-wrap {
  width: 160rpx;
  height: 160rpx;
  background: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.avatar-img {
  width: 100%;
  height: 100%;
}

.avatar-icon {
  font-size: 72rpx;
}

.user-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.nickname {
  font-size: 44rpx;
  color: #fff;
  font-weight: 600;
}

.user-id {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
}

/* 统计 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24rpx;
  margin-top: 40rpx;
}

.stat-item {
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(8rpx);
  border-radius: 16rpx;
  padding: 24rpx;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
}

.stat-icon {
  font-size: 32rpx;
}

.stat-value {
  font-size: 40rpx;
  color: #fff;
  font-weight: 600;
}

.stat-label {
  font-size: 20rpx;
  color: rgba(255, 255, 255, 0.8);
}

/* 菜单体 */
.menu-body {
  flex: 1;
  margin-top: -36rpx;
}

.menu-card {
  background: #fff;
  border-radius: 48rpx 48rpx 0 0;
  padding: 40rpx;
  display: flex;
  flex-direction: column;
  gap: 40rpx;
  min-height: 100%;
}

.menu-section {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #1e293b;
}

/* 声音列表 */
.sound-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.sound-item {
  display: flex;
  align-items: center;
  gap: 24rpx;
  padding: 24rpx;
  background: #f8fafc;
  border-radius: 16rpx;
}

.sound-emoji-wrap {
  width: 80rpx;
  height: 80rpx;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.sound-emoji {
  font-size: 40rpx;
}

.sound-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.sound-meta {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.sound-date {
  font-size: 26rpx;
  color: #1e293b;
}

.sound-private {
  padding: 4rpx 12rpx;
  background: #e2e8f0;
  border-radius: 9999rpx;
  font-size: 20rpx;
  color: #64748b;
}

.sound-location {
  font-size: 22rpx;
  color: #94a3b8;
}

.sound-arrow {
  font-size: 36rpx;
  color: #94a3b8;
}

.view-all {
  text-align: center;
  padding: 16rpx;
  font-size: 26rpx;
  color: #7c3aed;
  border-radius: 12rpx;
}

.view-all:active {
  background: #f3e8ff;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 48rpx 0;
  gap: 12rpx;
}

.empty-icon {
  font-size: 80rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #64748b;
  font-weight: 500;
}

.empty-hint {
  font-size: 24rpx;
  color: #94a3b8;
}

/* 菜单项 */
.menu-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx;
  background: #f8fafc;
  border-radius: 16rpx;
}

.menu-item.orange {
  background: #fff7ed;
}

.menu-item-left {
  display: flex;
  align-items: center;
  gap: 16rpx;
  font-size: 26rpx;
}

.menu-icon {
  font-size: 32rpx;
}

.menu-arrow {
  font-size: 36rpx;
  color: #94a3b8;
}

.settings-list {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.bottom-placeholder {
  height: 120rpx;
}
</style>
