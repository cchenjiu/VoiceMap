<template>
  <view class="page-edit">
    <view class="header">
      <view class="header-back" @tap="goBack">
        <text class="back-icon">←</text>
      </view>
      <text class="header-title">编辑资料</text>
      <view class="header-placeholder"></view>
    </view>

    <scroll-view scroll-y class="body">
      <view class="avatar-section">
        <view class="avatar-wrap">
          <image v-if="userInfo.avatarUrl" :src="userInfo.avatarUrl" class="avatar-img" mode="aspectFill" />
          <text v-else class="avatar-icon"> </text>
        </view>
        <text class="avatar-hint">点击更换头像</text>
      </view>

      <view class="form-list">
        <view class="form-item">
          <text class="form-label">昵称</text>
          <text class="form-value">{{ userInfo.nickname || '未设置' }}</text>
        </view>
        <view class="form-item">
          <text class="form-label">用户 ID</text>
          <text class="form-value">{{ userInfo.id || '-' }}</text>
        </view>
      </view>

      <view class="tip-card">
        <text class="tip-text">昵称和头像从微信同步，如需修改请在微信中更改</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getUserInfo } from '@/api/index'

const userInfo = ref({ id: '', nickname: '', avatarUrl: '' })

async function loadData() {
  try {
    const res = await getUserInfo()
    if (res.code === 200) {
      userInfo.value = res.data || {}
    }
  } catch (e) {
    console.error('加载用户信息失败', e)
  }
}

function goBack() {
  uni.navigateBack()
}

onShow(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.page-edit {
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

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
}

.avatar-wrap {
  width: 160rpx;
  height: 160rpx;
  background: #f1f5f9;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.avatar-img {
  width: 100%;
  height: 100%;
}

.avatar-icon {
  font-size: 72rpx;
}

.avatar-hint {
  font-size: 24rpx;
  color: #94a3b8;
}

.form-list {
  display: flex;
  flex-direction: column;
  gap: 1rpx;
  background: #f1f5f9;
  border-radius: 16rpx;
  overflow: hidden;
}

.form-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 32rpx;
  background: #fff;
}

.form-label {
  font-size: 28rpx;
  color: #1e293b;
}

.form-value {
  font-size: 28rpx;
  color: #64748b;
}

.tip-card {
  background: #f8fafc;
  border-radius: 16rpx;
  padding: 24rpx;
}

.tip-text {
  font-size: 24rpx;
  color: #94a3b8;
  line-height: 1.6;
}
</style>
