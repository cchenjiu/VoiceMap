<script setup>
import { onLaunch } from '@dcloudio/uni-app'

onLaunch(() => {
  // 检查是否已登录
  const hasOnboarded = uni.getStorageSync('hasOnboarded')
  const token = uni.getStorageSync('token')
  if (!hasOnboarded || !token) {
    uni.reLaunch({ url: '/pages/onboarding/index' })
  }
})
</script>

<style lang="scss">
@import './uni.scss';

page {
  height: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial,
    'Noto Sans', sans-serif, 'Apple Color Emoji', 'Segoe UI Emoji';
  font-size: 28rpx;
  color: #1e293b;
  background-color: #f8fafc;
}

/* 全局动画 */
@keyframes pulse-ping {
  0% {
    transform: scale(1);
    opacity: 0.4;
  }
  75%, 100% {
    transform: scale(2);
    opacity: 0;
  }
}

@keyframes wave {
  0%, 100% {
    transform: scaleY(1);
  }
  50% {
    transform: scaleY(1.5);
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-16rpx);
  }
}
</style>
