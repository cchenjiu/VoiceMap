<template>
  <view class="page-drafts">
    <view class="header">
      <view class="header-back" @tap="goBack">
        <text class="back-icon">←</text>
      </view>
      <text class="header-title">草稿箱</text>
      <view class="header-placeholder"></view>
    </view>

    <scroll-view scroll-y class="body">
      <view v-if="drafts.length > 0" class="draft-list">
        <view
          v-for="draft in drafts"
          :key="draft.id"
          class="draft-item"
        >
          <view class="draft-emoji-wrap" :style="{ backgroundColor: (emotionColor(draft.emotionTag) || '#94a3b8') + '30' }">
            <text class="draft-emoji">{{ emotionEmoji(draft.emotionTag) }}</text>
          </view>
          <view class="draft-info">
            <view class="draft-meta">
              <text class="draft-date">{{ formatDate(draft.createdAt) }}</text>
              <text class="draft-duration" v-if="draft.duration">{{ formatDuration(draft.duration) }}</text>
            </view>
            <text class="draft-desc">{{ draft.description || '暂无描述' }}</text>
          </view>
          <view class="draft-actions">
            <view class="draft-action-btn" @tap="publishDraft(draft)">
              <text class="action-text publish">发布</text>
            </view>
            <view class="draft-action-btn" @tap="handleDelete(draft.id)">
              <text class="action-text delete">删除</text>
            </view>
          </view>
        </view>
      </view>
      <view v-else-if="!loading" class="empty-state">
        <text class="empty-icon"> </text>
        <text class="empty-text">暂无草稿</text>
        <text class="empty-hint">录音中断时会自动保存为草稿</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getDrafts, deleteDraft } from '@/api/index'
import { EMOTION_MAP, formatDateShort, formatDuration } from '@/utils/constants'

const drafts = ref([])
const loading = ref(false)

function emotionEmoji(tag) {
  return EMOTION_MAP[tag]?.emoji || ' '
}

function emotionColor(tag) {
  return EMOTION_MAP[tag]?.color || '#94a3b8'
}

function formatDate(dateStr) {
  return dateStr ? formatDateShort(dateStr) : ''
}

async function loadDrafts() {
  loading.value = true
  try {
    const res = await getDrafts()
    if (res.code === 200) {
      drafts.value = res.data || []
    }
  } catch (e) {
    console.error('加载草稿失败', e)
  } finally {
    loading.value = false
  }
}

function publishDraft(draft) {
  // 带着草稿数据跳转到标注页面
  uni.navigateTo({
    url: `/pages/record/index?draftId=${draft.id}`
  })
}

function handleDelete(id) {
  uni.showModal({
    title: '确认删除',
    content: '确定要删除这个草稿吗？',
    confirmText: '删除',
    confirmColor: '#ef4444',
    async success(res) {
      if (res.confirm) {
        try {
          await deleteDraft(id)
          drafts.value = drafts.value.filter(d => d.id !== id)
          uni.showToast({ title: '已删除', icon: 'success' })
        } catch (e) {
          uni.showToast({ title: e.message || '删除失败', icon: 'none' })
        }
      }
    }
  })
}

function goBack() {
  uni.navigateBack()
}

onShow(() => {
  loadDrafts()
})
</script>

<style lang="scss" scoped>
.page-drafts {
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
  padding: 32rpx;
}

.draft-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.draft-item {
  display: flex;
  align-items: center;
  gap: 24rpx;
  padding: 24rpx;
  background: #f8fafc;
  border-radius: 16rpx;
}

.draft-emoji-wrap {
  width: 80rpx;
  height: 80rpx;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.draft-emoji {
  font-size: 40rpx;
}

.draft-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  min-width: 0;
}

.draft-meta {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.draft-date {
  font-size: 26rpx;
  color: #1e293b;
}

.draft-duration {
  font-size: 22rpx;
  color: #94a3b8;
}

.draft-desc {
  font-size: 22rpx;
  color: #94a3b8;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.draft-actions {
  display: flex;
  gap: 12rpx;
  flex-shrink: 0;
}

.draft-action-btn {
  padding: 12rpx 20rpx;
  border-radius: 12rpx;
}

.action-text {
  font-size: 22rpx;
}

.action-text.publish {
  color: #2563eb;
}

.action-text.delete {
  color: #ef4444;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 120rpx 0;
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
</style>
