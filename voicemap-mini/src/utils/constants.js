export const EMOTION_MAP = {
  happy: { emoji: '😊', label: '快乐', color: '#FFD700' },
  calm: { emoji: '😌', label: '平静', color: '#5DADE2' },
  sad: { emoji: '😢', label: '悲伤', color: '#7F8C8D' },
  energetic: { emoji: ' ', label: '活力', color: '#E74C3C' },
  nostalgic: { emoji: ' ', label: '怀旧', color: '#AF7AC5' }
}

export const WEATHER_MAP = {
  sunny: { icon: '☀️', label: '晴天' },
  cloudy: { icon: '⛅', label: '多云' },
  rainy: { icon: '🌧️', label: '雨天' },
  snowy: { icon: '❄️', label: '雪天' },
  windy: { icon: '🌬️', label: '大风' },
  foggy: { icon: '🌫️', label: '雾天' }
}

export function formatDuration(seconds) {
  const s = Math.round(Number(seconds) || 0)
  const m = Math.floor(s / 60)
  const sec = s % 60
  return `${m}:${sec.toString().padStart(2, '0')}`
}

export function formatDate(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日`
}

export function formatDateTime(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  const h = d.getHours().toString().padStart(2, '0')
  const m = d.getMinutes().toString().padStart(2, '0')
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 ${h}:${m}`
}

export function formatDateShort(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getMonth() + 1}月${d.getDate()}日`
}
