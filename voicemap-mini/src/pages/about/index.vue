<template>
  <view class="page-about">
    <view class="header">
      <view class="header-back" @tap="goBack">
        <text class="back-icon">←</text>
      </view>
      <text class="header-title">关于我们</text>
      <view class="header-placeholder"></view>
    </view>

    <view class="body">
      <view class="brand">
        <text class="brand-icon"> </text>
        <text class="brand-name">城市声音日记</text>
        <text class="brand-version">v1.0.0</text>
      </view>

      <view class="desc-card">
        <text class="desc-text">
          城市声音日记是一款基于地理位置的声音记录应用。
          在城市的每个角落，用声音记录你的瞬间心情。
          地图上的每一个点，都是一段独特的声音记忆。
        </text>
      </view>

      <view class="feature-list">
        <view class="feature-item">
          <text class="feature-icon"> </text>
          <text class="feature-text">录制并标记你所在位置的声音</text>
        </view>
        <view class="feature-item">
          <text class="feature-icon"> </text>
          <text class="feature-text">在地图上探索城市的声音足迹</text>
        </view>
        <view class="feature-item">
          <text class="feature-icon">⏰</text>
          <text class="feature-text">用时光机回顾过去的声音记忆</text>
        </view>
        <view class="feature-item">
          <text class="feature-icon"> </text>
          <text class="feature-text">生成精美明信片分享给好友</text>
        </view>
      </view>

      <view class="footer-info">
        <text class="footer-text">Made with ❤️</text>
      </view>
    </view>
  </view>
</template>

<script setup>
function goBack() {
  uni.navigateBack()
}
</script>

<style lang="scss" scoped>
.page-about {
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
  padding: 60rpx 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 48rpx;
}

.brand {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
}

.brand-icon {
  font-size: 120rpx;
}

.brand-name {
  font-size: 40rpx;
  font-weight: 700;
  color: #1e293b;
}

.brand-version {
  font-size: 24rpx;
  color: #94a3b8;
}

.desc-card {
  padding: 32rpx;
  background: #f8fafc;
  border-radius: 20rpx;
  width: 100%;
}

.desc-text {
  font-size: 26rpx;
  color: #475569;
  line-height: 1.8;
  text-align: center;
}

.feature-list {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 24rpx;
  background: #faf5ff;
  border-radius: 16rpx;
}

.feature-icon {
  font-size: 36rpx;
  flex-shrink: 0;
}

.feature-text {
  font-size: 26rpx;
  color: #475569;
}

.footer-info {
  margin-top: auto;
  padding-bottom: 48rpx;
}

.footer-text {
  font-size: 24rpx;
  color: #cbd5e1;
}
</style>
