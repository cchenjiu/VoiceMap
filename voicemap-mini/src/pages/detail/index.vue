<template>
  <view class="page-detail">
    <!-- 半透明背景 -->
    <view class="detail-bg" @tap="goBack"></view>

    <!-- 底部抽屉 -->
    <view class="detail-drawer">
      <view class="drawer-handle"></view>

      <!-- 顶部栏 -->
      <view class="drawer-header">
        <view class="drawer-close" @tap="goBack">
          <text>✕</text>
        </view>
        <text class="drawer-title">声音详情</text>
        <view class="drawer-flag" @tap="handleReport">
          <text class="flag-icon">🚩</text>
        </view>
      </view>

      <scroll-view scroll-y class="drawer-body" v-if="sound">
        <!-- 情绪与天气标签 -->
        <view class="tag-row">
          <view class="emotion-tag" :style="{ backgroundColor: sound.emotionColor + '20' }">
            <text class="tag-emoji">{{ sound.emotionEmoji }}</text>
            <text class="tag-label">{{ sound.emotionLabel }}</text>
          </view>
          <view class="weather-tag" v-if="sound.weatherIcon">
            <text>{{ sound.weatherIcon }}</text>
            <text class="tag-label">{{ sound.weather }}</text>
          </view>
        </view>

        <!-- 时间与位置 -->
        <view class="info-list">
          <view class="info-item">
            <text>📅 {{ sound.date }}</text>
          </view>
          <view class="info-item" v-if="sound.duration">
            <text>⏱️ 时长 {{ sound.duration }}</text>
          </view>
          <view class="info-item" v-if="sound.userNickname">
            <text>  {{ sound.userNickname }}</text>
          </view>
        </view>

        <!-- 播放器 -->
        <view class="player-card">
          <view class="waveform">
            <view
              v-for="(h, i) in waveforms"
              :key="i"
              class="wave-bar"
              :class="{ played: i < playedBars }"
              :style="{ height: h + '%' }"
            ></view>
          </view>

          <view class="player-controls">
            <view class="play-btn" @tap="togglePlay">
              <text class="play-icon">{{ isPlaying ? '⏸' : '▶️' }}</text>
            </view>
            <view class="progress-wrap">
              <view class="progress-track">
                <view class="progress-fill" :style="{ width: progress + '%' }"></view>
              </view>
              <view class="progress-time">
                <text>{{ formatTime(currentTime) }}</text>
                <text>{{ sound.duration }}</text>
              </view>
            </view>
          </view>
        </view>

        <!-- 文字描述 -->
        <view class="desc-card" v-if="sound.description">
          <text class="desc-text">{{ sound.description }}</text>
        </view>

        <!-- 操作按钮 -->
        <view class="action-grid">
          <view class="action-item purple" @tap="goPostcard">
            <text class="action-icon">🖼️</text>
            <text class="action-text">生成明信片</text>
          </view>
          <view class="action-item red" @tap="toggleFavorite">
            <text class="action-icon">{{ isFavorited ? '❤️' : '🤍' }}</text>
            <text class="action-text">收藏</text>
          </view>
          <view class="action-item blue" @tap="handleShare">
            <text class="action-icon">🔗</text>
            <text class="action-text">分享</text>
          </view>
        </view>
      </scroll-view>

      <!-- 加载中 -->
      <view v-else-if="loading" class="loading-state">
        <text class="loading-text">加载中...</text>
      </view>

      <!-- 加载失败 -->
      <view v-else class="error-state">
        <text class="error-icon">❌</text>
        <text class="error-text">声音不存在或已删除</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { onShareAppMessage } from '@dcloudio/uni-app'
import { getSoundDetail, getSoundDetailAuth } from '@/api/index'
import { EMOTION_MAP, WEATHER_MAP, formatDuration, formatDateTime } from '@/utils/constants'

const soundId = ref(null)
const loading = ref(true)
const isPlaying = ref(false)
const progress = ref(0)
const currentTime = ref(0)
const isFavorited = ref(false)
const totalDuration = ref(0)

const sound = ref(null)
const waveforms = ref(Array.from({ length: 60 }, () => Math.random() * 60 + 20))
const playedBars = computed(() => Math.floor((progress.value / 100) * 60))

let audioCtx = null
let progressTimer = null

async function loadDetail(id) {
  loading.value = true
  try {
    // 优先使用登录接口查看私密声音
    const token = uni.getStorageSync('token')
    const res = token ? await getSoundDetailAuth(id).catch(() => getSoundDetail(id)) : await getSoundDetail(id)
    if (res.code === 200 && res.data) {
      const s = res.data
      const emotion = EMOTION_MAP[s.emotionTag] || { emoji: ' ', label: '未知', color: '#94a3b8' }
      const weather = WEATHER_MAP[s.weather] || { icon: '', label: '' }
      const dur = Number(s.duration) || 0
      totalDuration.value = dur

      sound.value = {
        id: s.id,
        emotionEmoji: emotion.emoji,
        emotionLabel: emotion.label,
        emotionColor: emotion.color,
        weatherIcon: weather.icon,
        weather: weather.label,
        date: formatDateTime(s.recordedAt || s.createdAt),
        duration: formatDuration(dur),
        description: s.description,
        audioUrl: s.audioUrl,
        userNickname: s.userNickname
      }
    }
  } catch (e) {
    console.error('加载声音详情失败', e)
  } finally {
    loading.value = false
  }
}

function togglePlay() {
  if (!sound.value?.audioUrl) {
    uni.showToast({ title: '暂无音频', icon: 'none' })
    return
  }

  if (isPlaying.value) {
    pauseAudio()
  } else {
    playAudio()
  }
}

function playAudio() {
  if (!audioCtx) {
    audioCtx = uni.createInnerAudioContext()
    audioCtx.src = sound.value.audioUrl
    audioCtx.onEnded(() => {
      isPlaying.value = false
      progress.value = 100
      currentTime.value = totalDuration.value
      clearInterval(progressTimer)
    })
    audioCtx.onError(() => {
      isPlaying.value = false
      clearInterval(progressTimer)
      uni.showToast({ title: '播放失败', icon: 'none' })
    })
  }

  audioCtx.play()
  isPlaying.value = true
  progressTimer = setInterval(() => {
    if (audioCtx && audioCtx.duration > 0) {
      progress.value = (audioCtx.currentTime / audioCtx.duration) * 100
      currentTime.value = Math.floor(audioCtx.currentTime)
    }
  }, 200)
}

function pauseAudio() {
  if (audioCtx) {
    audioCtx.pause()
  }
  isPlaying.value = false
  clearInterval(progressTimer)
}

function toggleFavorite() {
  isFavorited.value = !isFavorited.value
  uni.showToast({
    title: isFavorited.value ? '已收藏' : '已取消收藏',
    icon: 'none'
  })
}

function handleShare() {
  wx.shareAppMessage({
    title: sound.value?.description || '来自城市声音日记的声音',
    path: `/pages/detail/index?id=${soundId.value}`,
    imageUrl: ''
  })
}

function handleReport() {
  uni.showModal({
    title: '举报',
    content: '确定要举报这条声音吗？',
    success(res) {
      if (res.confirm) {
        uni.showToast({ title: '已举报', icon: 'success' })
      }
    }
  })
}

function goPostcard() {
  uni.navigateTo({ url: `/pages/postcard/index?soundId=${soundId.value}` })
}

function goBack() {
  uni.navigateBack()
}

function formatTime(seconds) {
  const m = Math.floor(seconds / 60)
  const s = Math.floor(seconds % 60)
  return `${m}:${s.toString().padStart(2, '0')}`
}

onMounted(() => {
  const pages = getCurrentPages()
  if (pages.length > 0) {
    const options = pages[pages.length - 1].options
    if (options?.id) {
      soundId.value = options.id
      loadDetail(options.id)
    }
  }
})

onShareAppMessage(() => ({
  title: sound.value?.description || '来自城市声音日记的声音',
  path: `/pages/detail/index?id=${soundId.value}`,
  imageUrl: ''
}))

onUnmounted(() => {
  if (audioCtx) {
    audioCtx.destroy()
  }
  clearInterval(progressTimer)
})
</script>

<style lang="scss" scoped>
.page-detail {
  height: 100vh;
  position: relative;
}

.detail-bg {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
}

.detail-drawer {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  max-height: 80vh;
  background: #fff;
  border-radius: 48rpx 48rpx 0 0;
  display: flex;
  flex-direction: column;
  z-index: 10;
}

.drawer-handle {
  width: 64rpx;
  height: 8rpx;
  background: #e2e8f0;
  border-radius: 9999rpx;
  margin: 16rpx auto;
}

.drawer-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16rpx 32rpx;
  border-bottom: 1rpx solid #f1f5f9;
}

.drawer-close {
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  color: #64748b;
}

.drawer-title {
  font-size: 32rpx;
  font-weight: 600;
}

.drawer-flag {
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.flag-icon {
  font-size: 28rpx;
}

.drawer-body {
  flex: 1;
  padding: 40rpx;
  display: flex;
  flex-direction: column;
  gap: 32rpx;
}

/* 标签 */
.tag-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.emotion-tag,
.weather-tag {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 24rpx;
  border-radius: 9999rpx;
}

.weather-tag {
  background: #eff6ff;
}

.tag-emoji {
  font-size: 36rpx;
}

.tag-label {
  font-size: 26rpx;
  color: #1e293b;
}

/* 信息列表 */
.info-list {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.info-item {
  font-size: 26rpx;
  color: #64748b;
}

/* 播放器 */
.player-card {
  background: linear-gradient(135deg, #fffbeb, #fff7ed);
  border-radius: 32rpx;
  padding: 40rpx;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.waveform {
  height: 160rpx;
  display: flex;
  align-items: center;
  gap: 2rpx;
}

.wave-bar {
  flex: 1;
  border-radius: 9999rpx;
  background: #d1d5db;
}

.wave-bar.played {
  background: #f97316;
}

.player-controls {
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.play-btn {
  width: 80rpx;
  height: 80rpx;
  background: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
}

.play-icon {
  font-size: 32rpx;
}

.progress-wrap {
  flex: 1;
}

.progress-track {
  width: 100%;
  height: 8rpx;
  background: #e5e7eb;
  border-radius: 9999rpx;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: #f97316;
  border-radius: 9999rpx;
}

.progress-time {
  display: flex;
  justify-content: space-between;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #6b7280;
}

/* 描述 */
.desc-card {
  background: #f8fafc;
  border-radius: 16rpx;
  padding: 24rpx;
}

.desc-text {
  font-size: 26rpx;
  color: #374151;
  line-height: 1.6;
}

/* 操作按钮 */
.action-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
  padding-bottom: 32rpx;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  padding: 24rpx;
  border-radius: 16rpx;
}

.action-item.purple {
  background: #faf5ff;
}

.action-item.red {
  background: #fef2f2;
}

.action-item.blue {
  background: #eff6ff;
}

.action-icon {
  font-size: 36rpx;
}

.action-text {
  font-size: 22rpx;
}

.action-item.purple .action-text {
  color: #581c87;
}

.action-item.red .action-text {
  color: #7f1d1d;
}

.action-item.blue .action-text {
  color: #1e3a5f;
}

/* 加载/错误状态 */
.loading-state,
.error-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
  padding: 80rpx;
}

.loading-text {
  font-size: 28rpx;
  color: #94a3b8;
}

.error-icon {
  font-size: 80rpx;
}

.error-text {
  font-size: 28rpx;
  color: #64748b;
}
</style>
