import { EMOTION_MAP } from './constants'

const cache = new Map()
let generating = null

/**
 * Generate a single marker icon PNG file.
 * Draws a colored circle with white center dot at 72x72 (2x retina → 36x36 on map).
 */
function generateSingleIcon(emotionKey, colorHex) {
  try {
    const canvas = wx.createOffscreenCanvas({ type: '2d', width: 72, height: 72 })
    const ctx = canvas.getContext('2d')

    // Clear canvas
    ctx.clearRect(0, 0, 72, 72)

    // Outer colored circle with shadow
    ctx.beginPath()
    ctx.arc(36, 36, 18, 0, 2 * Math.PI)
    ctx.shadowColor = 'rgba(0, 0, 0, 0.15)'
    ctx.shadowBlur = 8
    ctx.shadowOffsetX = 0
    ctx.shadowOffsetY = 2
    ctx.fillStyle = colorHex
    ctx.fill()

    // Reset shadow
    ctx.shadowColor = 'transparent'
    ctx.shadowBlur = 0
    ctx.shadowOffsetY = 0

    // White inner dot
    ctx.beginPath()
    ctx.arc(36, 36, 9, 0, 2 * Math.PI)
    ctx.fillStyle = 'rgba(255, 255, 255, 0.85)'
    ctx.fill()

    const dataUrl = canvas.toDataURL()
    const base64 = dataUrl.replace(/^data:image\/\w+;base64,/, '')
    const filePath = `${wx.env.USER_DATA_PATH}/marker_${emotionKey}.png`
    const fs = wx.getFileSystemManager()
    fs.writeFileSync(filePath, base64, 'base64')

    return filePath
  } catch (e) {
    console.warn(`Failed to generate marker icon for "${emotionKey}":`, e)
    return ''
  }
}

/**
 * Generate all emotion-colored marker icons and cache their file paths.
 * Subsequent calls return the cached result immediately.
 */
export function generateMarkerIcons() {
  if (generating) return generating

  generating = (async () => {
    const emotions = Object.entries(EMOTION_MAP)

    for (const [key, value] of emotions) {
      const path = generateSingleIcon(key, value.color)
      if (path) cache.set(key, path)
    }

    return cache
  })()

  return generating
}

/**
 * Get the cached marker icon file path for a given emotion key.
 * Returns '' if icons haven't been generated or this emotion has no icon.
 */
export function getMarkerIconPath(emotionKey) {
  return cache.get(emotionKey) || ''
}

/**
 * Whether marker icons have been generated.
 */
export function hasMarkerIcons() {
  return cache.size > 0
}
