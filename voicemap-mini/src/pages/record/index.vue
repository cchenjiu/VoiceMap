<template>
  <view class="page-record">
    <!-- 录音状态 -->
    <view v-if="!showTagging" class="recording-view">
      <view class="recording-bg">
        <!-- 顶部栏 -->
        <view class="recording-header">
          <view class="header-close" @tap="goBack">
            <text class="close-icon">✕</text>
          </view>
          <text class="header-title">录音中</text>
          <view class="header-placeholder"></view>
        </view>

        <!-- 录音主界面 -->
        <view class="recording-main">
          <!-- 波形动画 -->
          <view class="wave-animation">
            <view
              v-for="(h, i) in waveHeights"
              :key="i"
              class="wave-bar"
              :style="{
                height: h + '%',
                animationDelay: (i * 0.05) + 's'
              }"
            ></view>
          </view>

          <!-- 录音时长 -->
          <view class="time-display">
            <text class="time-text">{{ formattedTime }}</text>
            <text class="time-hint">最长可录制 3 分钟</text>
          </view>

          <!-- 分贝值 -->
          <view class="db-display">
            <view class="db-bars">
              <view
                v-for="i in 5"
                :key="i"
                class="db-bar"
                :class="{ active: i <= activeBars }"
              ></view>
            </view>
            <text class="db-value">{{ decibels }} dB</text>
          </view>

          <!-- 位置信息 -->
          <view class="location-info">
            <text class="loc-icon">📍</text>
            <text class="loc-text">{{ locationText }}</text>
          </view>
        </view>

        <!-- 底部控制按钮 -->
        <view class="recording-footer">
          <view class="stop-btn" @tap="handleStop">
            <view class="stop-square"></view>
          </view>
        </view>
      </view>
    </view>

    <!-- 标注表单 -->
    <view v-else class="tagging-view">
      <!-- 顶部栏 -->
      <view class="tagging-header">
        <view class="tagging-close" @tap="goBack">
          <text class="close-icon">✕</text>
        </view>
        <text class="tagging-title">标注声音</text>
        <view class="tagging-placeholder"></view>
      </view>

      <scroll-view scroll-y class="tagging-body">
        <!-- 情绪选择 -->
        <view class="form-section">
          <text class="form-label">选择情绪</text>
          <view class="emotion-grid">
            <view
              v-for="emotion in emotions"
              :key="emotion.id"
              class="emotion-option"
              :class="{ selected: selectedEmotion === emotion.id }"
              :style="selectedEmotion === emotion.id ? {
                backgroundColor: emotion.color + '20',
                borderColor: emotion.color
              } : {}"
              @tap="selectedEmotion = emotion.id"
            >
              <text class="emotion-emoji">{{ emotion.emoji }}</text>
              <text class="emotion-name">{{ emotion.label }}</text>
            </view>
          </view>
        </view>

        <!-- 天气选择 -->
        <view class="form-section">
          <text class="form-label">选择天气</text>
          <view class="weather-grid">
            <view
              v-for="weather in weathers"
              :key="weather.id"
              class="weather-option"
              :class="{ selected: selectedWeather === weather.id }"
              @tap="selectedWeather = weather.id"
            >
              <text class="weather-icon">{{ weather.icon }}</text>
              <text class="weather-name">{{ weather.label }}</text>
            </view>
          </view>
        </view>

        <!-- 位置信息 -->
        <view class="form-section">
          <text class="form-label">录制位置</text>
          <view class="location-card">
            <text class="loc-card-icon">📍</text>
            <view class="loc-card-info">
              <text class="loc-card-address">{{ locationText }}</text>
            </view>
          </view>
        </view>

        <!-- 隐私设置 -->
        <view class="privacy-section">
          <view class="privacy-info">
            <text class="privacy-icon">🔒</text>
            <view class="privacy-text">
              <text class="privacy-title">仅自己可见</text>
              <text class="privacy-desc">私密声音不会出现在地图上</text>
            </view>
          </view>
          <view
            class="privacy-toggle"
            :class="{ on: isPrivate }"
            @tap="isPrivate = !isPrivate"
          >
            <view class="toggle-dot"></view>
          </view>
        </view>

        <!-- 文字描述 -->
        <view class="form-section">
          <text class="form-label">添加描述（可选）</text>
          <textarea
            class="desc-input"
            placeholder="记录当时的心情..."
            v-model="description"
            maxlength="200"
            :auto-height="true"
          />
          <text class="desc-count">{{ description.length }}/200</text>
        </view>
      </scroll-view>

      <!-- 底部按钮 -->
      <view class="tagging-footer">
        <view class="preview-btn" @tap="handlePreview">
          <text>▶️</text>
          <text>试听录音</text>
        </view>
        <view
          class="save-btn"
          :class="{ disabled: !selectedEmotion || saving }"
          @tap="handleSave"
        >
          <text>{{ saving ? '保存中...' : '保存到地图' }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onUnmounted } from 'vue'
import { uploadAudio, uploadSound } from '@/api/index'
import { EMOTION_MAP, WEATHER_MAP } from '@/utils/constants'

const showTagging = ref(false)
const recordingTime = ref(0)
const selectedEmotion = ref('')
const selectedWeather = ref('sunny')
const isPrivate = ref(false)
const description = ref('')
const decibels = ref(0)
const activeBars = ref(0)
const locationText = ref('定位中...')
const currentLng = ref(null)
const currentLat = ref(null)
const saving = ref(false)

const audioFilePath = ref('')
let recorderManager = null
let timer = null
let previewAudio = null
let realRecording = false

const emotions = Object.entries(EMOTION_MAP)
  .filter(([id]) => id !== 'energetic' && id !== 'nostalgic')
  .map(([id, v]) => ({ id, ...v }))

const weathers = Object.entries(WEATHER_MAP).map(([id, v]) => ({ id, ...v }))

const waveHeights = ref(
  Array.from({ length: 40 }, () => Math.random() * 80 + 20)
)

const formattedTime = computed(() => {
  const m = Math.floor(recordingTime.value / 60)
  const s = recordingTime.value % 60
  return `${m}:${s.toString().padStart(2, '0')}`
})

function startRecording() {
  // 先请求录音权限
  uni.authorize({
    scope: 'scope.record',
    success() {
      doStartRecording()
    },
    fail() {
      uni.showModal({
        title: '需要录音权限',
        content: '请在设置中开启麦克风权限后重试',
        confirmText: '去设置',
        cancelText: '返回',
        success(res) {
          if (res.confirm) {
            uni.openSetting({
              success(setting) {
                if (setting.authSetting['scope.record']) {
                  doStartRecording()
                } else {
                  uni.switchTab({ url: '/pages/index/index' })
                }
              }
            })
          } else {
            uni.switchTab({ url: '/pages/index/index' })
          }
        }
      })
    }
  })
}

function doStartRecording() {
  recorderManager = uni.getRecorderManager()

  recorderManager.onStart(() => {
    console.log('录音开始')
    realRecording = true
    timer = setInterval(() => {
      recordingTime.value++
      waveHeights.value = waveHeights.value.map(() => Math.random() * 80 + 20)
      decibels.value = +(50 + Math.random() * 30).toFixed(1)
      activeBars.value = Math.min(5, Math.floor(decibels.value / 15))
      if (recordingTime.value >= 180) {
        handleStop()
      }
    }, 1000)
  })

  recorderManager.onStop((res) => {
    console.log('录音停止', res)
    clearInterval(timer)
    timer = null
    if (res.tempFilePath) {
      audioFilePath.value = res.tempFilePath
      showTagging.value = true
    }
  })

  recorderManager.onError((err) => {
    console.error('录音失败', err)
    clearInterval(timer)
    timer = null
    realRecording = false
    uni.showModal({
      title: '录音失败',
      content: err.errMsg || '请检查麦克风是否可用',
      showCancel: false,
      success() {
        uni.switchTab({ url: '/pages/index/index' })
      }
    })
  })

  // AAC 格式，128kbps，3分钟
  recorderManager.start({
    duration: 180000,
    sampleRate: 44100,
    numberOfChannels: 1,
    encodeBitRate: 128000,
    format: 'aac'
  })
}

function handleStop() {
  clearInterval(timer)
  timer = null
  if (recorderManager && realRecording) {
    realRecording = false
    recorderManager.stop()
  }
}

function handlePreview() {
  if (!audioFilePath.value) {
    uni.showToast({ title: '没有录音', icon: 'none' })
    return
  }
  console.log('试听文件:', audioFilePath.value)
  if (previewAudio) {
    previewAudio.stop()
    previewAudio.destroy()
    previewAudio = null
  }
  // 强制从扬声器播放
  wx.setInnerAudioOption({ mixWithOther: true, obeyMuteSwitch: false, speakerOn: true })
  previewAudio = uni.createInnerAudioContext()
  previewAudio.volume = 1
  previewAudio.obeyMuteSwitch = false
  previewAudio.onCanplay(() => {
    console.log('音频可播放, duration:', previewAudio.duration)
  })
  previewAudio.onPlay(() => {
    console.log('开始播放, currentTime:', previewAudio.currentTime, 'paused:', previewAudio.paused)
  })
  previewAudio.onTimeUpdate(() => {
    console.log('播放进度:', previewAudio.currentTime, '/', previewAudio.duration)
  })
  previewAudio.onEnded(() => {
    console.log('播放结束')
    uni.showToast({ title: '试听结束', icon: 'none' })
  })
  previewAudio.onError((err) => {
    console.error('播放失败', JSON.stringify(err))
    uni.showToast({ title: '播放失败', icon: 'none' })
  })
  previewAudio.src = audioFilePath.value
  previewAudio.play()
}

async function handleSave() {
  if (!selectedEmotion.value) {
    uni.showToast({ title: '请选择情绪', icon: 'none' })
    return
  }
  if (!audioFilePath.value) {
    uni.showToast({ title: '没有录音文件', icon: 'none' })
    return
  }
  if (saving.value) return
  saving.value = true

  try {
    // 1. 上传音频文件
    uni.showLoading({ title: '上传中...' })
    console.log('开始上传音频:', audioFilePath.value)
    const uploadRes = await uploadAudio(audioFilePath.value)
    console.log('上传结果:', JSON.stringify(uploadRes))
    if (uploadRes.code !== 200 || !uploadRes.data?.url) {
      throw new Error(uploadRes.message || '上传失败')
    }
    const audioUrl = uploadRes.data.url
    console.log('音频URL:', audioUrl)

    // 2. 保存声音元数据
    uni.showLoading({ title: '保存中...' })
    const payload = {
      lng: currentLng.value,
      lat: currentLat.value,
      emotionTag: selectedEmotion.value,
      weather: selectedWeather.value,
      description: description.value,
      audioUrl: audioUrl,
      duration: recordingTime.value,
      decibel: decibels.value,
      isPrivate: isPrivate.value
    }
    console.log('保存数据:', JSON.stringify(payload))
    const saveRes = await uploadSound(payload)
    console.log('保存结果:', JSON.stringify(saveRes))

    uni.hideLoading()
    if (saveRes.code === 200) {
      uni.showToast({ title: '保存成功', icon: 'success' })
      setTimeout(() => {
        uni.switchTab({ url: '/pages/index/index' })
      }, 1500)
    } else {
      uni.showToast({ title: saveRes.message || '保存失败', icon: 'none' })
    }
  } catch (e) {
    uni.hideLoading()
    console.error('保存失败', e)
    uni.showToast({ title: e.message || '保存失败', icon: 'none' })
  } finally {
    saving.value = false
  }
}

function goBack() {
  clearInterval(timer)
  if (recorderManager) {
    try { recorderManager.stop() } catch (e) { /* ignore */ }
  }
  uni.switchTab({ url: '/pages/index/index' })
}

function getLocation() {
  uni.getLocation({
    type: 'gcj02',
    success(res) {
      currentLng.value = res.longitude
      currentLat.value = res.latitude
      locationText.value = `${res.longitude.toFixed(4)}, ${res.latitude.toFixed(4)}`
      uni.request({
        url: `https://nominatim.openstreetmap.org/reverse?format=json&lat=${res.latitude}&lon=${res.longitude}&zoom=18&addressdetails=1`,
        success(geoRes) {
          if (geoRes.data?.display_name) {
            const parts = geoRes.data.display_name.split(',')
            locationText.value = parts.slice(0, 2).join('').trim()
          }
        }
      })
    },
    fail() {
      locationText.value = '未开启定位'
    }
  })
}

getLocation()
startRecording()

onUnmounted(() => {
  clearInterval(timer)
  if (previewAudio) {
    previewAudio.stop()
    previewAudio.destroy()
  }
})
</script>

<style lang="scss" scoped>
.page-record {
  height: 100vh;
  overflow: hidden;
  touch-action: pan-y;
}

/* ===== 录音状态 ===== */
.recording-view {
  height: 100%;
}

.recording-bg {
  height: 100%;
  background: linear-gradient(135deg, #ef4444, #ec4899);
  display: flex;
  flex-direction: column;
  color: #fff;
}

.recording-header {
  padding: 16rpx 32rpx;
  padding-top: calc(var(--status-bar-height, 44px) + 16rpx);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-close,
.tagging-close {
  width: 72rpx;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-icon {
  font-size: 36rpx;
  color: #fff;
}

.tagging-close .close-icon {
  color: #1e293b;
}

.header-title {
  font-size: 28rpx;
  opacity: 0.9;
}

.header-placeholder,
.tagging-placeholder {
  width: 72rpx;
}

.recording-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 0 64rpx;
  gap: 64rpx;
}

/* 波形动画 */
.wave-animation {
  width: 100%;
  height: 240rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4rpx;
}

.wave-bar {
  flex: 1;
  border-radius: 9999rpx;
  background: rgba(255, 255, 255, 0.8);
  animation: wave 0.8s ease-in-out infinite alternate;
}

@keyframes wave {
  0% { transform: scaleY(1); }
  100% { transform: scaleY(1.5); }
}

/* 时间显示 */
.time-display {
  text-align: center;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.time-text {
  font-size: 120rpx;
  font-family: 'SF Mono', 'Courier New', monospace;
  font-weight: 300;
}

.time-hint {
  font-size: 24rpx;
  opacity: 0.8;
}

/* 分贝 */
.db-display {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.db-bars {
  display: flex;
  gap: 4rpx;
}

.db-bar {
  width: 8rpx;
  height: 56rpx;
  border-radius: 9999rpx;
  background: rgba(255, 255, 255, 0.3);
}

.db-bar.active {
  background: #fff;
}

.db-value {
  font-size: 24rpx;
  opacity: 0.9;
}

/* 位置 */
.location-info {
  display: flex;
  align-items: center;
  gap: 8rpx;
  opacity: 0.9;
}

.loc-icon {
  font-size: 24rpx;
}

.loc-text {
  font-size: 24rpx;
}

/* 停止按钮 */
.recording-footer {
  padding: 64rpx;
  display: flex;
  justify-content: center;
}

.stop-btn {
  width: 128rpx;
  height: 128rpx;
  background: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 16rpx 48rpx rgba(0, 0, 0, 0.2);
}

.stop-square {
  width: 48rpx;
  height: 48rpx;
  background: #ef4444;
  border-radius: 8rpx;
}

/* ===== 标注表单 ===== */
.tagging-view {
  height: 100%;
  background: #fff;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.tagging-header {
  padding: 16rpx 32rpx;
  padding-top: calc(var(--status-bar-height, 44px) + 16rpx);
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1rpx solid #f1f5f9;
}

.tagging-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #1e293b;
}

.tagging-body {
  box-sizing: border-box;
  flex: 1;
  padding: 40rpx;
  display: flex;
  flex-direction: column;
  gap: 48rpx;
}

.form-section {
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.form-label {
  font-size: 28rpx;
  font-weight: 600;
  color: #1e293b;
}

/* 情绪选择 */
.emotion-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
  overflow: hidden;
}

.emotion-option {
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  padding: 24rpx 8rpx;
  border-radius: 16rpx;
  background: #f3f4f6;
  border: 2rpx solid transparent;
  opacity: 0.6;
  transition: all 0.2s;
}

.emotion-option.selected {
  opacity: 1;
  transform: scale(1.05);
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.1);
}

.emotion-emoji {
  font-size: 48rpx;
}

.emotion-name {
  font-size: 22rpx;
  color: #475569;
}

/* 天气选择 */
.weather-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.weather-option {
  box-sizing: border-box;
  flex: 0 0 calc(33.33% - 12rpx);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  padding: 32rpx;
  border-radius: 16rpx;
  border: 2rpx solid #e2e8f0;
  background: #f8fafc;
}

.weather-option.selected {
  border-color: #3b82f6;
  background: #eff6ff;
}

.weather-icon {
  font-size: 48rpx;
}

.weather-name {
  font-size: 26rpx;
}

/* 位置卡片 */
.location-card {
  box-sizing: border-box;
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  padding: 32rpx;
  background: #f8fafc;
  border-radius: 16rpx;
}

.loc-card-icon {
  font-size: 32rpx;
  flex-shrink: 0;
}

.loc-card-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.loc-card-address {
  font-size: 26rpx;
  color: #1e293b;
}

.loc-card-hint {
  font-size: 22rpx;
  color: #94a3b8;
}

/* 隐私设置 */
.privacy-section {
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 32rpx;
  background: #f8fafc;
  border-radius: 16rpx;
}

.privacy-info {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.privacy-icon {
  font-size: 32rpx;
}

.privacy-text {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.privacy-title {
  font-size: 26rpx;
  color: #1e293b;
}

.privacy-desc {
  font-size: 22rpx;
  color: #94a3b8;
}

.privacy-toggle {
  width: 96rpx;
  height: 48rpx;
  border-radius: 9999rpx;
  background: #d1d5db;
  padding: 4rpx;
  transition: background 0.2s;
}

.privacy-toggle.on {
  background: #3b82f6;
}

.toggle-dot {
  width: 40rpx;
  height: 40rpx;
  background: #fff;
  border-radius: 50%;
  transition: transform 0.2s;
  box-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.15);
}

.privacy-toggle.on .toggle-dot {
  transform: translateX(48rpx);
}

/* 描述输入 */
.desc-input {
  box-sizing: border-box;
  width: 100%;
  min-height: 160rpx;
  padding: 24rpx;
  background: #f8fafc;
  border-radius: 16rpx;
  border: 1rpx solid #e2e8f0;
  font-size: 26rpx;
  color: #1e293b;
}

.desc-count {
  font-size: 22rpx;
  color: #94a3b8;
  text-align: right;
}

/* 底部按钮 */
.tagging-footer {
  padding: 24rpx 40rpx;
  padding-bottom: calc(24rpx + env(safe-area-inset-bottom));
  border-top: 1rpx solid #f1f5f9;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.preview-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 24rpx;
  background: #f1f5f9;
  border-radius: 9999rpx;
  font-size: 28rpx;
  color: #475569;
}

.save-btn {
  padding: 24rpx;
  background: #2563eb;
  border-radius: 9999rpx;
  text-align: center;
  font-size: 28rpx;
  color: #fff;
}

.save-btn.disabled {
  opacity: 0.5;
}
</style>
