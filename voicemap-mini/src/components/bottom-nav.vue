<template>
  <view class="bottom-nav">
    <!-- 发现 -->
    <view class="nav-item" :class="{ active: active === 'map' }" @tap="navigate('map')">
      <view class="nav-icon-wrapper">
        <text class="nav-emoji">🗺️</text>
      </view>
      <text class="nav-text">发现</text>
    </view>

    <!-- 中央录制按钮 -->
    <view class="nav-item nav-record" @tap="navigate('record')">
      <view class="record-btn-outer">
        <view class="record-pulse-ring"></view>
        <view class="record-btn-inner">
          <text class="record-mic">🎤</text>
        </view>
      </view>
    </view>

    <!-- 我的 -->
    <view class="nav-item" :class="{ active: active === 'profile' }" @tap="navigate('profile')">
      <view class="nav-icon-wrapper">
        <text class="nav-emoji">👤</text>
      </view>
      <text class="nav-text">我的</text>
    </view>
  </view>
</template>

<script setup>
const props = defineProps({
  active: {
    type: String,
    default: 'map'
  }
})

function navigate(page) {
  if (page === props.active) return

  if (page === 'map') {
    uni.switchTab({ url: '/pages/index/index' })
  } else if (page === 'record') {
    uni.switchTab({ url: '/pages/record/index' })
  } else if (page === 'profile') {
    uni.switchTab({ url: '/pages/profile/index' })
  }
}
</script>

<style lang="scss" scoped>
.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 120rpx;
  background: #fff;
  border-top: 1rpx solid #e2e8f0;
  display: flex;
  align-items: center;
  justify-content: space-around;
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
  z-index: 100;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.04);
}

.nav-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
}

.nav-icon-wrapper {
  width: 48rpx;
  height: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.nav-emoji {
  font-size: 36rpx;
}

.nav-text {
  font-size: 22rpx;
  color: #94a3b8;
  font-weight: 500;
}

.nav-item.active .nav-text {
  color: #3b82f6;
}

/* 录制按钮 - 突出显示 */
.nav-record {
  position: relative;
  top: -28rpx;
}

.record-btn-outer {
  position: relative;
  width: 120rpx;
  height: 120rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.record-pulse-ring {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  background: linear-gradient(135deg, #ef4444, #ec4899);
  opacity: 0.25;
  animation: navPulse 2s ease-in-out infinite;
}

.record-btn-inner {
  position: relative;
  width: 104rpx;
  height: 104rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #ef4444, #ec4899);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 32rpx rgba(239, 68, 68, 0.45);
}

.record-mic {
  font-size: 44rpx;
}

@keyframes navPulse {
  0% {
    transform: scale(1);
    opacity: 0.25;
  }
  50% {
    transform: scale(1.35);
    opacity: 0;
  }
  100% {
    transform: scale(1);
    opacity: 0.25;
  }
}
</style>
