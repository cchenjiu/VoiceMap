<template>
  <view class="page-onboarding">
    <view class="onboarding-content">
      <!-- 图标区域 -->
      <view class="icon-circle" :style="{ backgroundColor: currentSlide.color }">
        <text class="icon-emoji">{{ currentSlide.icon }}</text>
      </view>

      <!-- 标题与描述 -->
      <view class="text-section">
        <text class="slide-title">{{ currentSlide.title }}</text>
        <text class="slide-desc">{{ currentSlide.description }}</text>
      </view>

      <!-- 指示器 -->
      <view class="indicators">
        <view
          v-for="(s, i) in slides"
          :key="i"
          class="indicator"
          :class="{ active: i === current }"
        ></view>
      </view>

      <!-- 按钮 -->
      <view class="next-btn" @tap="handleNext">
        <text class="btn-text">{{ current < slides.length - 1 ? '下一步' : '开始探索' }}</text>
        <text class="btn-arrow">›</text>
      </view>

      <!-- 权限提示 -->
      <text class="permission-hint" v-if="current === slides.length - 1">
        使用本应用需要授权位置和录音权限
      </text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { wxLogin } from '@/api/index'

const current = ref(0)
const logging = ref(false)

const slides = [
  {
    icon: '📍',
    title: '探索城市声音',
    description: '地图上散落着彩色声音点，点击即可聆听城市角落的真实声音',
    color: '#5DADE2'
  },
  {
    icon: '🎤',
    title: '记录声音瞬间',
    description: '一键录制，标记情绪与天气，让声音带上当时的心情与气候',
    color: '#FFD700'
  },
  {
    icon: '🔗',
    title: '分享声音明信片',
    description: '生成声音明信片，把瞬间分享给朋友',
    color: '#E74C3C'
  }
]

const currentSlide = computed(() => slides[current.value])

function handleNext() {
  if (current.value < slides.length - 1) {
    current.value++
  } else {
    doLogin()
  }
}

async function doLogin() {
  if (logging.value) return
  logging.value = true

  try {
    // 1. 获取微信登录 code
    const loginRes = await new Promise((resolve, reject) => {
      uni.login({
        provider: 'weixin',
        success: resolve,
        fail: reject
      })
    })

    // 2. 发 code 到后端换取 token
    const res = await wxLogin(loginRes.code)
    if (res.code === 200 && res.data?.token) {
      uni.setStorageSync('token', res.data.token)
      uni.setStorageSync('userId', res.data.userId)
      uni.setStorageSync('nickname', res.data.nickname)
    } else {
      throw new Error(res.message || '登录失败')
    }

    // 3. 标记已完成引导
    uni.setStorageSync('hasOnboarded', true)

    // 4. 请求权限
    uni.authorize({
      scope: 'scope.record',
      success() { console.log('录音权限已授权') },
      fail() { console.log('录音权限被拒绝') }
    })
    uni.authorize({
      scope: 'scope.userLocation',
      success() { console.log('位置权限已授权') },
      fail() { console.log('位置权限被拒绝') }
    })

    // 5. 跳转到主页
    uni.switchTab({ url: '/pages/index/index' })
  } catch (e) {
    console.error('登录失败', e)
    uni.showModal({
      title: '登录失败',
      content: e.message || '请检查网络后重试',
      showCancel: false
    })
  } finally {
    logging.value = false
  }
}
</script>

<style lang="scss" scoped>
.page-onboarding {
  height: 100vh;
  background: linear-gradient(135deg, #eff6ff, #faf5ff);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 64rpx;
}

.onboarding-content {
  width: 100%;
  max-width: 600rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  gap: 48rpx;
}

.icon-circle {
  width: 256rpx;
  height: 256rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 16rpx 48rpx rgba(0, 0, 0, 0.12);
}

.icon-emoji {
  font-size: 100rpx;
}

.text-section {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.slide-title {
  font-size: 52rpx;
  font-weight: 600;
  color: #0f172a;
}

.slide-desc {
  font-size: 30rpx;
  color: #64748b;
  line-height: 1.6;
}

.indicators {
  display: flex;
  gap: 12rpx;
}

.indicator {
  width: 12rpx;
  height: 12rpx;
  border-radius: 9999rpx;
  background: #cbd5e1;
  transition: all 0.3s;
}

.indicator.active {
  width: 48rpx;
  background: #1e293b;
}

.next-btn {
  width: 100%;
  padding: 32rpx;
  background: #1e293b;
  border-radius: 9999rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
}

.btn-text {
  font-size: 30rpx;
  color: #fff;
  font-weight: 500;
}

.btn-arrow {
  font-size: 32rpx;
  color: #fff;
}

.permission-hint {
  font-size: 24rpx;
  color: #94a3b8;
  margin-top: 16rpx;
}
</style>
