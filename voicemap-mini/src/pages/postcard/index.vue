<template>
  <view class="page-postcard">
    <!-- 顶部栏 -->
    <view class="header">
      <view class="header-back" @tap="goBack">
        <text class="back-icon">✕</text>
      </view>
      <text class="header-title">生成明信片</text>
      <view class="header-placeholder"></view>
    </view>

    <scroll-view scroll-y class="body">
      <!-- 明信片预览 -->
      <view class="postcard-preview">
        <view class="postcard-card" :style="{ background: selectedBgStyle }">
          <!-- 顶部标签 -->
          <view class="postcard-tags">
            <view class="postcard-tag" v-if="soundData.emotionEmoji">
              <text>{{ soundData.emotionEmoji }}</text>
              <text>{{ soundData.emotionLabel }}</text>
            </view>
            <view class="postcard-tag" v-if="soundData.weatherIcon">
              <text>{{ soundData.weatherIcon }}</text>
              <text>{{ soundData.weatherLabel }}</text>
            </view>
          </view>

          <!-- 中间文字 -->
          <view class="postcard-center">
            <text class="postcard-text">{{ customText }}</text>
            <!-- 声波装饰 -->
            <view class="postcard-wave">
              <view
                v-for="(h, i) in postcardWaves"
                :key="i"
                class="pw-bar"
                :style="{ height: h + '%' }"
              ></view>
            </view>
          </view>

          <!-- 底部信息 -->
          <view class="postcard-footer">
            <text class="postcard-date">{{ soundData.dateLocation }}</text>
            <text class="postcard-brand">城市声音日记</text>
          </view>
        </view>
      </view>

      <!-- 编辑选项 -->
      <view class="edit-section">
        <!-- 背景选择 -->
        <view class="edit-group">
          <view class="edit-label">
            <text class="label-icon">🎨</text>
            <text>背景样式</text>
          </view>
          <view class="bg-options">
            <view
              v-for="bg in backgrounds"
              :key="bg.id"
              class="bg-option"
              :class="{ selected: selectedBg === bg.id }"
              @tap="selectedBg = bg.id"
            >
              <view class="bg-preview" :style="{ background: bg.gradient }"></view>
            </view>
            <view class="bg-option camera-option" @tap="choosePhoto">
              <text class="camera-icon">📷</text>
            </view>
          </view>
        </view>

        <!-- 文字编辑 -->
        <view class="edit-group">
          <view class="edit-label">
            <text class="label-icon">🖼️</text>
            <text>明信片文字</text>
          </view>
          <textarea
            class="text-input"
            v-model="customText"
            maxlength="30"
            placeholder="写点什么..."
          />
          <text class="text-count">{{ customText.length }}/30</text>
        </view>
      </view>
    </scroll-view>

    <!-- 底部按钮 -->
    <view class="footer">
      <view class="share-btn" @tap="handleShare" :class="{ disabled: submitting }">
        <text class="share-icon">🔗</text>
        <text>{{ submitting ? '生成中...' : '生成并分享' }}</text>
      </view>
      <text class="footer-hint">好友将收到一张精美的声音明信片</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShareAppMessage } from '@dcloudio/uni-app'
import { getSoundDetail, createPostcard } from '@/api/index'
import { EMOTION_MAP, WEATHER_MAP, formatDate } from '@/utils/constants'

const soundId = ref(null)
const submitting = ref(false)
const selectedBg = ref('gradient1')
const customText = ref('')

const soundData = ref({
  emotionEmoji: '',
  emotionLabel: '',
  weatherIcon: '',
  weatherLabel: '',
  dateLocation: ''
})

const backgrounds = [
  {
    id: 'gradient1',
    gradient: 'linear-gradient(135deg, #fde68a, #fdba74, #f9a8d4)',
    value: 'from-yellow-200 via-orange-200 to-pink-200'
  },
  {
    id: 'gradient2',
    gradient: 'linear-gradient(135deg, #bfdbfe, #c4b5fd, #f9a8d4)',
    value: 'from-blue-200 via-purple-200 to-pink-200'
  },
  {
    id: 'gradient3',
    gradient: 'linear-gradient(135deg, #bbf7d0, #99f6e4, #bfdbfe)',
    value: 'from-green-200 via-teal-200 to-blue-200'
  }
]

const selectedBgStyle = computed(() => {
  const bg = backgrounds.find(b => b.id === selectedBg.value)
  return bg ? bg.gradient : backgrounds[0].gradient
})

const postcardWaves = ref(Array.from({ length: 30 }, () => Math.random() * 60 + 20))

async function loadSoundData(id) {
  try {
    const res = await getSoundDetail(id)
    if (res.code === 200 && res.data) {
      const s = res.data
      const emotion = EMOTION_MAP[s.emotionTag] || {}
      const weather = WEATHER_MAP[s.weather] || {}
      const date = s.recordedAt || s.createdAt

      soundData.value = {
        emotionEmoji: emotion.emoji || '',
        emotionLabel: emotion.label || '',
        weatherIcon: weather.icon || '',
        weatherLabel: weather.label || '',
        dateLocation: date ? formatDate(date) : ''
      }

      // Set default text from description
      if (s.description) {
        customText.value = s.description.substring(0, 30)
      }
    }
  } catch (e) {
    console.error('加载声音数据失败', e)
  }
}

function choosePhoto() {
  uni.chooseImage({
    count: 1,
    sourceType: ['album', 'camera'],
    success(res) {
      console.log('选择图片:', res.tempFilePaths)
    }
  })
}

async function handleShare() {
  if (submitting.value) return

  if (!soundId.value) {
    uni.showToast({ title: '未关联声音', icon: 'none' })
    return
  }

  submitting.value = true
  try {
    const res = await createPostcard({
      soundId: soundId.value,
      textContent: customText.value
    })
    if (res.code === 200) {
      const shareCode = res.data?.shareCode || ''
      uni.showToast({ title: '明信片已生成', icon: 'success' })

      // 触发微信分享
      if (shareCode) {
        wx.shareAppMessage({
          title: customText.value || '给你寄来一张声音明信片',
          path: `/pages/postcard/view?shareCode=${shareCode}`,
          imageUrl: ''
        })
      }

      setTimeout(() => {
        uni.navigateBack()
      }, 2000)
    } else {
      uni.showToast({ title: res.message || '生成失败', icon: 'none' })
    }
  } catch (e) {
    uni.showToast({ title: '生成失败', icon: 'none' })
  } finally {
    submitting.value = false
  }
}

function goBack() {
  uni.navigateBack()
}

onMounted(() => {
  const pages = getCurrentPages()
  if (pages.length > 0) {
    const options = pages[pages.length - 1].options
    if (options?.soundId) {
      soundId.value = options.soundId
      loadSoundData(options.soundId)
    }
  }
})

onShareAppMessage(() => ({
  title: customText.value || '给你寄来一张声音明信片',
  path: `/pages/postcard/view?soundId=${soundId.value}`,
  imageUrl: ''
}))
</script>

<style lang="scss" scoped>
.page-postcard {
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

/* 明信片预览 */
.postcard-preview {
  border-radius: 32rpx;
  overflow: hidden;
  box-shadow: 0 16rpx 48rpx rgba(0, 0, 0, 0.12);
  aspect-ratio: 4/3;
}

.postcard-card {
  width: 100%;
  height: 100%;
  padding: 48rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.postcard-tags {
  display: flex;
  gap: 12rpx;
}

.postcard-tag {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 8rpx 20rpx;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(8rpx);
  border-radius: 9999rpx;
  font-size: 24rpx;
}

.postcard-center {
  text-align: center;
  display: flex;
  flex-direction: column;
  gap: 32rpx;
}

.postcard-text {
  font-size: 36rpx;
  line-height: 1.6;
  color: #1e293b;
  font-weight: 500;
}

.postcard-wave {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4rpx;
  height: 100rpx;
}

.pw-bar {
  width: 4rpx;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 9999rpx;
}

.postcard-footer {
  text-align: center;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.postcard-date {
  font-size: 24rpx;
  color: #374151;
}

.postcard-brand {
  font-size: 20rpx;
  color: #6b7280;
}

/* 编辑选项 */
.edit-section {
  display: flex;
  flex-direction: column;
  gap: 40rpx;
}

.edit-group {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.edit-label {
  display: flex;
  align-items: center;
  gap: 12rpx;
  font-size: 28rpx;
  font-weight: 600;
}

.label-icon {
  font-size: 32rpx;
}

.bg-options {
  display: flex;
  gap: 16rpx;
}

.bg-option {
  flex: 1;
  height: 110rpx;
  border-radius: 16rpx;
  border: 4rpx solid #e2e8f0;
  overflow: hidden;
  transition: all 0.2s;
}

.bg-option.selected {
  border-color: #7c3aed;
  transform: scale(1.05);
}

.bg-preview {
  width: 100%;
  height: 100%;
  border-radius: 12rpx;
}

.camera-option {
  display: flex;
  align-items: center;
  justify-content: center;
  border-style: dashed;
  background: transparent;
}

.camera-icon {
  font-size: 40rpx;
}

.text-input {
  width: 100%;
  min-height: 160rpx;
  padding: 24rpx;
  background: #f8fafc;
  border-radius: 16rpx;
  border: 1rpx solid #e2e8f0;
  font-size: 26rpx;
}

.text-count {
  font-size: 22rpx;
  color: #94a3b8;
  text-align: right;
}

/* 底部按钮 */
.footer {
  padding: 24rpx 40rpx;
  padding-bottom: calc(24rpx + env(safe-area-inset-bottom));
  border-top: 1rpx solid #f1f5f9;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.share-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 24rpx;
  background: #7c3aed;
  color: #fff;
  border-radius: 9999rpx;
  font-size: 28rpx;
}

.share-btn.disabled {
  opacity: 0.6;
}

.share-icon {
  font-size: 28rpx;
}

.footer-hint {
  font-size: 22rpx;
  color: #94a3b8;
  text-align: center;
}
</style>
