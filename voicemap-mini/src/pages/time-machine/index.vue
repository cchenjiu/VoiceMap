<template>
  <view class="page-time-machine">
    <!-- 顶部栏 -->
    <view class="header">
      <view class="header-back" @tap="goBack">
        <text class="back-icon">✕</text>
      </view>
      <text class="header-title">时光机</text>
      <view class="header-placeholder"></view>
    </view>

    <scroll-view scroll-y class="body">
      <!-- 时间选择器 -->
      <view class="date-section">
        <view class="section-title">
          <text class="title-icon">📅</text>
          <text>选择日期</text>
        </view>

        <view class="date-inputs">
          <view class="date-field">
            <text class="field-label">开始日期</text>
            <picker mode="date" :value="startDate" @change="onStartChange">
              <view class="picker-value">{{ startDate }}</view>
            </picker>
          </view>
          <view class="date-field">
            <text class="field-label">结束日期</text>
            <picker mode="date" :value="endDate" @change="onEndChange">
              <view class="picker-value">{{ endDate }}</view>
            </picker>
          </view>
        </view>

        <!-- 快捷选择 -->
        <view class="preset-row">
          <view
            v-for="preset in presets"
            :key="preset.value"
            class="preset-btn"
            :class="{ active: activePreset === preset.value }"
            @tap="selectPreset(preset)"
          >
            <text>{{ preset.label }}</text>
          </view>
        </view>

        <view class="search-btn" @tap="handleSearch">
          <text>{{ loading ? '穿越中...' : '开始穿越' }}</text>
        </view>
      </view>

      <!-- 时间轴 -->
      <view class="timeline-section" v-if="sounds.length > 0">
        <view class="timeline-header">
          <text class="timeline-title">找到 {{ sounds.length }} 条声音</text>
          <view class="play-all-btn" @tap="togglePlayAll">
            <text class="play-all-icon">{{ isPlayingAll ? '⏸' : '▶️' }}</text>
            <text>{{ isPlayingAll ? '播放中...' : '连续播放' }}</text>
          </view>
        </view>

        <!-- 声音列表 -->
        <view class="timeline-list">
          <view
            v-for="(sound, index) in sounds"
            :key="sound.id"
            class="timeline-item"
          >
            <view class="timeline-line" v-if="index < sounds.length - 1"></view>
            <view class="timeline-dot" :style="{ backgroundColor: sound.color }"></view>
            <view class="timeline-card" @tap="goDetail(sound.id)">
              <view class="card-top">
                <view class="card-info">
                  <view class="card-emotion">
                    <text class="card-emoji">{{ sound.emotion }}</text>
                    <text class="card-date">{{ sound.date }}</text>
                    <text class="card-time">{{ sound.time }}</text>
                  </view>
                  <text class="card-desc" v-if="sound.description">{{ sound.description }}</text>
                </view>
                <view class="card-play">
                  <text>▶️</text>
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- 空状态 -->
      <view v-else-if="searched && !loading" class="empty-state">
        <text class="empty-icon"> </text>
        <text class="empty-text">这段时间没有找到声音</text>
        <text class="empty-hint">试试其他日期范围</text>
      </view>

      <!-- 提示信息 -->
      <view class="tip-card">
        <text class="tip-text">💡 选择日期范围，穿越回那个时刻，重温当时录制的声音</text>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onUnmounted } from 'vue'
import { getTimeMachineSounds } from '@/api/index'
import { EMOTION_MAP, formatDateShort } from '@/utils/constants'

const today = new Date()
const todayStr = formatDate(today)
const lastWeek = formatDate(new Date(today.getTime() - 7 * 24 * 60 * 60 * 1000))

const startDate = ref(lastWeek)
const endDate = ref(todayStr)
const activePreset = ref('week')
const isPlayingAll = ref(false)
const loading = ref(false)
const searched = ref(false)

const presets = [
  { label: '最近一周', value: 'week' },
  { label: '最近一月', value: 'month' },
  { label: '全部', value: 'all' }
]

const sounds = ref([])
let playAudio = null
let currentIndex = -1

function formatDateObj(date) {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

function formatDate(date) {
  return formatDateObj(date)
}

function onStartChange(e) {
  startDate.value = e.detail.value
  activePreset.value = ''
}

function onEndChange(e) {
  endDate.value = e.detail.value
  activePreset.value = ''
}

function selectPreset(preset) {
  activePreset.value = preset.value
  const now = new Date()
  if (preset.value === 'week') {
    const weekAgo = new Date(now.getTime() - 7 * 24 * 60 * 60 * 1000)
    startDate.value = formatDateObj(weekAgo)
    endDate.value = formatDateObj(now)
  } else if (preset.value === 'month') {
    const monthAgo = new Date(now.getTime() - 30 * 24 * 60 * 60 * 1000)
    startDate.value = formatDateObj(monthAgo)
    endDate.value = formatDateObj(now)
  } else if (preset.value === 'all') {
    startDate.value = '2024-01-01'
    endDate.value = formatDateObj(now)
  }
}

async function handleSearch() {
  loading.value = true
  searched.value = true
  try {
    // Query each day in range
    const allSounds = []
    const start = new Date(startDate.value)
    const end = new Date(endDate.value)
    const current = new Date(start)

    // Limit to max 30 days to avoid too many requests
    let dayCount = 0
    while (current <= end && dayCount < 30) {
      const dateStr = formatDateObj(current)
      try {
        const res = await getTimeMachineSounds({ date: dateStr })
        if (res.code === 200 && res.data) {
          allSounds.push(...res.data)
        }
      } catch (e) {
        // Ignore individual day failures
      }
      current.setDate(current.getDate() + 1)
      dayCount++
    }

    sounds.value = allSounds.map(s => {
      const emotion = EMOTION_MAP[s.emotionTag] || { emoji: ' ', color: '#94a3b8' }
      const d = s.recordedAt || s.createdAt
      const dateObj = d ? new Date(d) : null
      return {
        id: s.id,
        audioUrl: s.audioUrl,
        date: dateObj ? `${dateObj.getMonth() + 1}月${dateObj.getDate()}日` : '',
        time: dateObj ? `${String(dateObj.getHours()).padStart(2, '0')}:${String(dateObj.getMinutes()).padStart(2, '0')}` : '',
        emotion: emotion.emoji,
        color: emotion.color,
        description: s.description
      }
    })
  } catch (e) {
    console.error('时光机查询失败', e)
    uni.showToast({ title: '查询失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

function togglePlayAll() {
  if (isPlayingAll.value) {
    stopPlayback()
    return
  }
  if (sounds.value.length === 0) return
  isPlayingAll.value = true
  currentIndex = 0
  playAtIndex(0)
}

function playAtIndex(index) {
  if (index >= sounds.value.length) {
    stopPlayback()
    uni.showToast({ title: '播放完毕', icon: 'none' })
    return
  }
  currentIndex = index
  const sound = sounds.value[index]
  if (!sound.audioUrl) {
    // Skip sounds without audio, play next
    playAtIndex(index + 1)
    return
  }
  if (playAudio) {
    playAudio.stop()
    playAudio.destroy()
  }
  playAudio = uni.createInnerAudioContext()
  playAudio.obeyMuteSwitch = false
  playAudio.src = sound.audioUrl
  playAudio.onEnded(() => {
    playAtIndex(index + 1)
  })
  playAudio.onError(() => {
    playAtIndex(index + 1)
  })
  playAudio.play()
}

function stopPlayback() {
  isPlayingAll.value = false
  currentIndex = -1
  if (playAudio) {
    playAudio.stop()
    playAudio.destroy()
    playAudio = null
  }
}

function goDetail(id) {
  uni.navigateTo({ url: `/pages/detail/index?id=${id}` })
}

function goBack() {
  stopPlayback()
  uni.navigateBack()
}

onUnmounted(() => {
  stopPlayback()
})
</script>

<style lang="scss" scoped>
.page-time-machine {
  height: 100vh;
  background: #fff;
  display: flex;
  flex-direction: column;
}

.header {
  padding: 16rpx 32rpx;
  padding-top: calc(var(--status-bar-height, 44px) + 16rpx);
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1rpx solid #f1f5f9;
}

.header-back {
  width: 72rpx;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.back-icon {
  font-size: 36rpx;
  color: #1e293b;
}

.header-title {
  font-size: 32rpx;
  font-weight: 600;
}

.header-placeholder {
  width: 72rpx;
}

.body {
  flex: 1;
  padding: 40rpx;
  display: flex;
  flex-direction: column;
  gap: 48rpx;
}

/* 日期选择 */
.date-section {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 12rpx;
  font-size: 30rpx;
  font-weight: 600;
}

.title-icon {
  font-size: 32rpx;
}

.date-inputs {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24rpx;
}

.date-field {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.field-label {
  font-size: 24rpx;
  color: #64748b;
}

.picker-value {
  padding: 16rpx 24rpx;
  background: #f8fafc;
  border-radius: 16rpx;
  border: 1rpx solid #e2e8f0;
  font-size: 26rpx;
}

.preset-row {
  display: flex;
  gap: 16rpx;
}

.preset-btn {
  padding: 12rpx 24rpx;
  background: #f3e8ff;
  color: #7c3aed;
  border-radius: 9999rpx;
  font-size: 24rpx;
}

.preset-btn.active {
  background: #7c3aed;
  color: #fff;
}

.search-btn {
  padding: 24rpx;
  background: #7c3aed;
  color: #fff;
  border-radius: 9999rpx;
  text-align: center;
  font-size: 28rpx;
}

/* 时间轴 */
.timeline-section {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.timeline-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.timeline-title {
  font-size: 30rpx;
  font-weight: 600;
}

.play-all-btn {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 24rpx;
  background: #f3e8ff;
  color: #7c3aed;
  border-radius: 9999rpx;
  font-size: 24rpx;
}

.play-all-icon {
  font-size: 24rpx;
}

.timeline-list {
  display: flex;
  flex-direction: column;
}

.timeline-item {
  position: relative;
  padding-left: 64rpx;
  padding-bottom: 48rpx;
}

.timeline-item:last-child {
  padding-bottom: 0;
}

.timeline-line {
  position: absolute;
  left: 20rpx;
  top: 48rpx;
  width: 4rpx;
  bottom: 0;
  background: #e2e8f0;
}

.timeline-dot {
  position: absolute;
  left: 0;
  top: 8rpx;
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  border: 8rpx solid #fff;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
}

.timeline-card {
  background: #f8fafc;
  border-radius: 16rpx;
  padding: 24rpx;
}

.card-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
}

.card-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.card-emotion {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.card-emoji {
  font-size: 36rpx;
}

.card-date {
  font-size: 24rpx;
  color: #64748b;
}

.card-time {
  font-size: 20rpx;
  color: #94a3b8;
}

.card-desc {
  font-size: 24rpx;
  color: #64748b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-play {
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  flex-shrink: 0;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 0;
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

/* 提示 */
.tip-card {
  background: #f3e8ff;
  border-radius: 16rpx;
  padding: 24rpx;
}

.tip-text {
  font-size: 24rpx;
  color: #581c87;
  line-height: 1.6;
}

.bottom-space {
  height: 48rpx;
}
</style>
