<template>
  <view class="page-map">
    <!-- 顶部搜索栏 -->
    <view class="search-bar">
      <view class="search-input-wrap">
        <text class="search-icon">🔍</text>
        <input
          class="search-input"
          placeholder="搜索地点..."
          v-model="searchKeyword"
          @confirm="handleSearch"
        />
      </view>
      <view class="time-machine-btn" @tap="goTimeMachine">
        <text class="tm-icon">⏰</text>
      </view>
    </view>

    <!-- 地图区域 -->
    <view class="map-container">
      <map
        id="voiceMap"
        class="map-view"
        :latitude="mapLat"
        :longitude="mapLng"
        :scale="mapScale"
        :markers="markers"
        :show-location="true"
        :enable-zoom="true"
        :enable-scroll="true"
        :enable-building="false"
        :enable-traffic="false"
        @regionchange="onRegionChange"
        @markertap="onMarkerTap"
      />

      <!-- 位置标签 -->
      <view class="location-label">
        <text>{{ locationText }}</text>
      </view>

      <!-- 空状态 -->
      <view v-if="soundPoints.length === 0 && !loading" class="map-empty">
        <text class="map-empty-icon"> </text>
        <text class="map-empty-text">附近还没有声音</text>
        <text class="map-empty-hint">成为第一个录制者吧</text>
      </view>
    </view>

    <!-- 底部弹出详情卡片 -->
    <view class="detail-overlay" v-if="showDetail" @tap="closeDetail">
      <view class="detail-sheet" @tap.stop>
        <view class="sheet-handle"></view>
        <view class="sheet-header">
          <text class="sheet-title">声音详情</text>
          <view class="sheet-close" @tap="closeDetail">
            <text>✕</text>
          </view>
        </view>
        <scroll-view scroll-y class="sheet-body" v-if="currentSound">
          <view class="detail-tags">
            <view class="detail-emotion-tag" :style="{ backgroundColor: (currentSound.color || '#94a3b8') + '20' }">
              <text class="det-emoji">{{ currentSound.emotionEmoji }}</text>
              <text class="det-label">{{ currentSound.emotionLabel }}</text>
            </view>
            <view class="detail-weather-tag" v-if="currentSound.weatherIcon">
              <text>{{ currentSound.weatherIcon }}</text>
              <text class="det-weather-label">{{ currentSound.weatherLabel }}</text>
            </view>
          </view>
          <view class="detail-info">
            <view class="det-info-row"><text>📅 {{ currentSound.dateTime }}</text></view>
            <view class="det-info-row"><text>⏱️ 时长 {{ currentSound.duration }}</text></view>
            <view class="det-info-row" v-if="currentSound.description"><text> {{ currentSound.description }}</text></view>
          </view>
          <view class="sheet-play-btn" @tap="toggleSheetPlay" v-if="currentSound.audioUrl">
            <text class="sheet-play-icon">{{ isSheetPlaying ? '⏸' : '▶️' }}</text>
            <text>{{ isSheetPlaying ? '暂停' : '播放声音' }}</text>
          </view>
          <view class="detail-actions">
            <view class="det-action purple" @tap="goDetail(currentSound.id)">
              <text class="det-action-icon">▶️</text>
              <text class="det-action-text">查看详情</text>
            </view>
            <view class="det-action red" @tap="goPostcard(currentSound.id)">
              <text class="det-action-icon"> </text>
              <text class="det-action-text">生成明信片</text>
            </view>
          </view>
        </scroll-view>
      </view>
    </view>

    <!-- 底部导航 -->
    <bottom-nav active="map" />

    <!-- 底部占位 -->
    <view class="bottom-placeholder"></view>
  </view>
</template>

<script setup>
import { ref, onUnmounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import BottomNav from '@/components/bottom-nav.vue'
import { getSoundPoints } from '@/api/index'
import { EMOTION_MAP, WEATHER_MAP, formatDuration, formatDateTime } from '@/utils/constants'
import { generateMarkerIcons, getMarkerIconPath } from '@/utils/markerIcons'

const searchKeyword = ref('')
const showDetail = ref(false)
const currentSound = ref(null)
const loading = ref(false)
const locationText = ref('定位中...')
const mapLat = ref(31.23)
const mapLng = ref(121.47)
const mapScale = ref(15)

const soundPoints = ref([])
const markers = ref([])
const isSheetPlaying = ref(false)
const sheetPlayId = ref(null)

let debounceTimer = null
let mapCtx = null
let sheetAudio = null

async function loadSoundsInRegion() {
  if (!mapCtx) return
  loading.value = true
  try {
    const region = await getMapRegion()
    if (!region) return

    const params = {
      lng1: region.southwest.longitude,
      lat1: region.southwest.latitude,
      lng2: region.northeast.longitude,
      lat2: region.northeast.latitude,
      size: 50
    }

    const res = await getSoundPoints(params)
    if (res.code === 200 && res.data) {
      soundPoints.value = res.data.map(s => {
        const emotion = EMOTION_MAP[s.emotionTag] || { emoji: ' ', label: '未知', color: '#94a3b8' }
        const weather = WEATHER_MAP[s.weather] || { icon: '', label: '' }
        return {
          id: s.id,
          lng: Number(s.lng),
          lat: Number(s.lat),
          emotion: s.emotionTag,
          color: emotion.color,
          emotionEmoji: emotion.emoji,
          emotionLabel: emotion.label,
          weatherIcon: weather.icon,
          weatherLabel: weather.label,
          dateTime: formatDateTime(s.recordedAt || s.createdAt),
          duration: formatDuration(s.duration),
          description: s.description,
          audioUrl: s.audioUrl
        }
      })

      // 生成地图 markers
      await generateMarkerIcons()
      markers.value = soundPoints.value.map(p => ({
        id: p.id,
        latitude: p.lat,
        longitude: p.lng,
        iconPath: getMarkerIconPath(p.emotion),
        width: 36,
        height: 36,
        callout: {
          content: p.emotionEmoji,
          color: '#333',
          fontSize: 14,
          borderRadius: 20,
          padding: 6,
          bgColor: '#fff',
          display: 'ALWAYS'
        }
      }))
    }
  } catch (e) {
    console.error('加载声音失败', e)
  } finally {
    loading.value = false
  }
}

function getMapRegion() {
  return new Promise((resolve) => {
    mapCtx.getRegion({
      success(res) {
        resolve(res)
      },
      fail() {
        resolve(null)
      }
    })
  })
}

function onRegionChange(e) {
  // 防抖 500ms
  clearTimeout(debounceTimer)
  debounceTimer = setTimeout(() => {
    loadSoundsInRegion()
  }, 500)
}

function onMarkerTap(e) {
  const markerId = e.markerId
  const point = soundPoints.value.find(p => p.id === markerId)
  if (point) {
    showSoundDetail(point)
  }
}

function getLocation() {
  uni.getLocation({
    type: 'gcj02',
    success(res) {
      mapLat.value = res.latitude
      mapLng.value = res.longitude
      locationText.value = `${res.latitude.toFixed(2)}, ${res.longitude.toFixed(2)}`
      // 逆地理编码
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

onShow(() => {
  getLocation()
  generateMarkerIcons().catch(err => console.warn('Marker icon generation failed:', err))
  setTimeout(() => {
    mapCtx = uni.createMapContext('voiceMap')
    loadSoundsInRegion()
  }, 300)
})

function handleSearch() {
  if (!searchKeyword.value) return
  uni.showLoading({ title: '搜索中...' })
  uni.request({
    url: `https://nominatim.openstreetmap.org/search?format=json&q=${encodeURIComponent(searchKeyword.value)}&limit=1`,
    success(res) {
      uni.hideLoading()
      if (res.data && res.data.length > 0) {
        const place = res.data[0]
        mapLat.value = parseFloat(place.lat)
        mapLng.value = parseFloat(place.lon)
        mapScale.value = 14
        locationText.value = place.display_name.split(',').slice(0, 2).join('').trim()
      } else {
        uni.showToast({ title: '未找到该地点', icon: 'none' })
      }
    },
    fail() {
      uni.hideLoading()
      uni.showToast({ title: '搜索失败', icon: 'none' })
    }
  })
}

function goTimeMachine() {
  uni.navigateTo({ url: '/pages/time-machine/index' })
}

function showSoundDetail(point) {
  currentSound.value = point
  showDetail.value = true
}

function closeDetail() {
  showDetail.value = false
  stopSheetAudio()
}

function toggleSheetPlay() {
  if (!currentSound.value?.audioUrl) {
    uni.showToast({ title: '暂无音频', icon: 'none' })
    return
  }
  if (isSheetPlaying.value) {
    stopSheetAudio()
    return
  }
  isSheetPlaying.value = true
  sheetPlayId.value = currentSound.value.id
  if (sheetAudio) { sheetAudio.stop(); sheetAudio.destroy() }
  sheetAudio = uni.createInnerAudioContext()
  sheetAudio.obeyMuteSwitch = false
  sheetAudio.src = currentSound.value.audioUrl
  sheetAudio.onEnded(() => { stopSheetAudio() })
  sheetAudio.onError(() => { stopSheetAudio(); uni.showToast({ title: '播放失败', icon: 'none' }) })
  sheetAudio.play()
}

function stopSheetAudio() {
  isSheetPlaying.value = false
  sheetPlayId.value = null
  if (sheetAudio) { sheetAudio.stop(); sheetAudio.destroy(); sheetAudio = null }
}

function goDetail(id) {
  showDetail.value = false
  uni.navigateTo({ url: `/pages/detail/index?id=${id}` })
}

function goPostcard(id) {
  showDetail.value = false
  uni.navigateTo({ url: `/pages/postcard/index?soundId=${id}` })
}

onUnmounted(() => {
  stopSheetAudio()
})
</script>

<style lang="scss" scoped>
.page-map {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

/* 搜索栏 */
.search-bar {
  padding: 16rpx 32rpx;
  padding-top: calc(var(--status-bar-height, 44px) + 16rpx);
  background: #fff;
  border-bottom: 1rpx solid #e2e8f0;
  display: flex;
  align-items: center;
  gap: 16rpx;
  z-index: 10;
}

.search-input-wrap {
  flex: 1;
  position: relative;
  display: flex;
  align-items: center;
}

.search-icon {
  position: absolute;
  left: 24rpx;
  font-size: 28rpx;
  z-index: 1;
}

.search-input {
  width: 100%;
  height: 72rpx;
  padding-left: 72rpx;
  padding-right: 24rpx;
  background: #f1f5f9;
  border-radius: 9999rpx;
  font-size: 28rpx;
  border: none;
  outline: none;
}

.time-machine-btn {
  width: 72rpx;
  height: 72rpx;
  background: #f3e8ff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.tm-icon {
  font-size: 32rpx;
}

/* 地图区域 */
.map-container {
  flex: 1;
  position: relative;
  overflow: hidden;
}

.map-view {
  width: 100%;
  height: 100%;
}

/* 位置标签 */
.location-label {
  position: absolute;
  top: 16rpx;
  left: 32rpx;
  background: #fff;
  padding: 12rpx 24rpx;
  border-radius: 16rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
  font-size: 26rpx;
  color: #475569;
  z-index: 8;
}

/* 空状态 */
.map-empty {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  z-index: 4;
  background: rgba(255,255,255,0.9);
  padding: 40rpx;
  border-radius: 24rpx;
}

.map-empty-icon {
  font-size: 80rpx;
}

.map-empty-text {
  font-size: 28rpx;
  color: #64748b;
  font-weight: 500;
}

.map-empty-hint {
  font-size: 24rpx;
  color: #94a3b8;
}

/* 底部弹出详情 */
.detail-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 200;
}

.detail-sheet {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  max-height: 60vh;
  background: #fff;
  border-radius: 48rpx 48rpx 0 0;
  display: flex;
  flex-direction: column;
}

.sheet-handle {
  width: 64rpx;
  height: 8rpx;
  background: #e2e8f0;
  border-radius: 9999rpx;
  margin: 16rpx auto;
}

.sheet-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16rpx 32rpx;
  border-bottom: 1rpx solid #f1f5f9;
}

.sheet-title {
  font-size: 32rpx;
  font-weight: 600;
}

.sheet-close {
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  color: #64748b;
}

.sheet-body {
  flex: 1;
  padding: 32rpx;
  display: flex;
  flex-direction: column;
  gap: 32rpx;
}

.detail-tags {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.detail-emotion-tag {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 24rpx;
  border-radius: 9999rpx;
}

.det-emoji {
  font-size: 36rpx;
}

.det-label {
  font-size: 26rpx;
}

.detail-weather-tag {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 24rpx;
  border-radius: 9999rpx;
  background: #eff6ff;
  font-size: 26rpx;
}

.det-weather-label {
  font-size: 26rpx;
}

.sheet-play-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 24rpx;
  background: #f3e8ff;
  color: #7c3aed;
  border-radius: 9999rpx;
  font-size: 28rpx;
}

.sheet-play-icon {
  font-size: 28rpx;
}

.detail-info {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.det-info-row {
  font-size: 26rpx;
  color: #64748b;
}

.detail-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16rpx;
  padding-bottom: 32rpx;
}

.det-action {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  padding: 24rpx;
  border-radius: 16rpx;
}

.det-action.purple {
  background: #faf5ff;
}

.det-action.red {
  background: #fef2f2;
}

.det-action-icon {
  font-size: 36rpx;
}

.det-action-text {
  font-size: 22rpx;
}

.bottom-placeholder {
  height: 120rpx;
}
</style>
