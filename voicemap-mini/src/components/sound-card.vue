<template>
  <view class="sound-card" @tap="$emit('tap')">
    <!-- 情绪与天气标签 -->
    <view class="tag-row">
      <view class="emotion-tag" :style="{ backgroundColor: sound.emotionColor + '20' }">
        <text class="emotion-emoji">{{ sound.emotionEmoji }}</text>
        <text class="emotion-label">{{ sound.emotionLabel }}</text>
      </view>
      <view class="weather-tag" v-if="sound.weather">
        <text class="weather-icon">{{ weatherIcon }}</text>
        <text class="weather-label">{{ sound.weather }}</text>
      </view>
    </view>

    <!-- 时间与位置 -->
    <view class="info-section">
      <view class="info-row">
        <text class="info-icon">📅</text>
        <text class="info-text">{{ sound.date }} {{ sound.time }}</text>
      </view>
      <view class="info-row">
        <text class="info-icon">📍</text>
        <text class="info-text">{{ sound.distance ? `距你 ${sound.distance} · ` : '' }}{{ sound.location }}</text>
      </view>
      <view class="info-row">
        <text class="info-icon">⏱️</text>
        <text class="info-text">时长 {{ sound.duration }}</text>
      </view>
    </view>

    <!-- 播放器 -->
    <view class="player-section">
      <!-- 波形 -->
      <view class="waveform">
        <view
          v-for="(h, i) in waveforms"
          :key="i"
          class="wave-bar"
          :class="{ played: i < playedBars }"
          :style="{ height: h + '%' }"
        ></view>
      </view>

      <!-- 播放控制 -->
      <view class="player-controls">
        <view class="play-btn" @tap.stop="togglePlay">
          <text class="play-icon">{{ isPlaying ? '⏸' : '▶️' }}</text>
        </view>
        <view class="progress-bar">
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
    <view class="desc-section" v-if="sound.description">
      <text class="desc-text">{{ sound.description }}</text>
    </view>

    <!-- 操作按钮 -->
    <view class="action-row">
      <view class="action-btn purple" @tap.stop="$emit('postcard')">
        <text class="action-icon">🖼️</text>
        <text class="action-text">生成明信片</text>
      </view>
      <view class="action-btn red" @tap.stop="$emit('favorite')">
        <text class="action-icon">{{ sound.isFavorited ? '❤️' : '🤍' }}</text>
        <text class="action-text">收藏</text>
      </view>
      <view class="action-btn blue" @tap.stop="$emit('share')">
        <text class="action-icon">🔗</text>
        <text class="action-text">分享</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'

const props = defineProps({
  sound: {
    type: Object,
    required: true
  }
})

defineEmits(['tap', 'postcard', 'favorite', 'share'])

const isPlaying = ref(false)
const progress = ref(35)
const currentTime = ref(0)

// 生成随机波形
const waveforms = ref([])
onMounted(() => {
  waveforms.value = Array.from({ length: 60 }, () => Math.random() * 60 + 20)
})

const playedBars = computed(() => Math.floor((progress.value / 100) * 60))

const weatherIcon = computed(() => {
  const map = { '晴天': '☀️', '多云': '⛅', '雨天': '🌧️' }
  return map[props.sound.weather] || '☀️'
})

function togglePlay() {
  isPlaying.value = !isPlaying.value
  if (isPlaying.value) {
    // 模拟播放进度
    const timer = setInterval(() => {
      if (!isPlaying.value || progress.value >= 100) {
        clearInterval(timer)
        if (progress.value >= 100) {
          isPlaying.value = false
          progress.value = 0
        }
        return
      }
      progress.value += 0.5
    }, 100)
  }
}

function formatTime(seconds) {
  const m = Math.floor(seconds / 60)
  const s = Math.floor(seconds % 60)
  return `${m}:${s.toString().padStart(2, '0')}`
}
</script>

<style lang="scss" scoped>
.sound-card {
  background: #fff;
  border-radius: 24rpx;
  padding: 40rpx;
  display: flex;
  flex-direction: column;
  gap: 32rpx;
}

.tag-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.emotion-tag {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 24rpx;
  border-radius: 9999rpx;
}

.emotion-emoji {
  font-size: 36rpx;
}

.emotion-label {
  font-size: 26rpx;
  color: #1e293b;
}

.weather-tag {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 24rpx;
  border-radius: 9999rpx;
  background: #eff6ff;
}

.weather-icon {
  font-size: 28rpx;
}

.weather-label {
  font-size: 26rpx;
  color: #1e293b;
}

.info-section {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  font-size: 26rpx;
  color: #64748b;
}

.info-icon {
  font-size: 24rpx;
}

.info-text {
  font-size: 26rpx;
}

/* 播放器 */
.player-section {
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
  transition: background 0.2s;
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

.progress-bar {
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
  transition: width 0.1s;
}

.progress-time {
  display: flex;
  justify-content: space-between;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #6b7280;
}

/* 描述 */
.desc-section {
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
.action-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
}

.action-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  padding: 24rpx;
  border-radius: 16rpx;
}

.action-btn.purple {
  background: #faf5ff;
}

.action-btn.red {
  background: #fef2f2;
}

.action-btn.blue {
  background: #eff6ff;
}

.action-icon {
  font-size: 36rpx;
}

.action-text {
  font-size: 22rpx;
}

.action-btn.purple .action-text {
  color: #581c87;
}

.action-btn.red .action-text {
  color: #7f1d1d;
}

.action-btn.blue .action-text {
  color: #1e3a5f;
}
</style>
