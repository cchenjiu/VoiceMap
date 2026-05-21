<template>
  <view class="tab-bar">
    <!-- 发现 -->
    <view class="tab-item" :class="{ active: currentIndex === 0 }" @tap="switchTab(0)">
      <view class="tab-icon">
        <text class="iconfont">📍</text>
      </view>
      <text class="tab-label">发现</text>
    </view>

    <!-- 中央录制按钮 -->
    <view class="tab-item record-item" @tap="switchTab(1)">
      <view class="record-btn">
        <view class="record-pulse"></view>
        <view class="record-circle">
          <text class="record-icon">🎤</text>
        </view>
      </view>
      <text class="tab-label record-label">录制</text>
    </view>

    <!-- 我的 -->
    <view class="tab-item" :class="{ active: currentIndex === 2 }" @tap="switchTab(2)">
      <view class="tab-icon">
        <text class="iconfont">👤</text>
      </view>
      <text class="tab-label">我的</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'

const currentIndex = ref(0)

const pages = [
  'pages/index/index',
  'pages/record/index',
  'pages/profile/index'
]

function switchTab(index) {
  if (currentIndex.value === index) return
  currentIndex.value = index
  uni.switchTab({ url: '/' + pages[index] })
}

// 暴露给外部更新状态
defineExpose({ setCurrentIndex(idx) { currentIndex.value = idx } })
</script>

<style lang="scss" scoped>
.tab-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 110rpx;
  background: #ffffff;
  border-top: 1rpx solid #e2e8f0;
  display: flex;
  align-items: center;
  justify-content: space-around;
  padding-bottom: env(safe-area-inset-bottom, 0px);
  z-index: 999;
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4rpx;
  position: relative;
}

.tab-icon {
  width: 48rpx;
  height: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
}

.tab-label {
  font-size: 20rpx;
  color: #94a3b8;
}

.tab-item.active .tab-label {
  color: #3b82f6;
}

/* 中央录制按钮 */
.record-item {
  position: relative;
  top: -24rpx;
}

.record-btn {
  position: relative;
  width: 110rpx;
  height: 110rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.record-pulse {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  background: linear-gradient(135deg, #ef4444, #ec4899);
  opacity: 0.2;
  animation: tabBarPulse 2s ease-in-out infinite;
}

.record-circle {
  position: relative;
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #ef4444, #ec4899);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 24rpx rgba(239, 68, 68, 0.4);
}

.record-icon {
  font-size: 40rpx;
  color: #fff;
}

.record-label {
  color: #ef4444 !important;
  font-weight: 500;
}

@keyframes tabBarPulse {
  0%, 100% {
    transform: scale(1);
    opacity: 0.2;
  }
  50% {
    transform: scale(1.3);
    opacity: 0;
  }
}
</style>
