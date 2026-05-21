import { get, post, del, BASE_URL } from '../utils/request'

// ==================== 声音相关 ====================

/** 获取区域声音点列表（公开） */
export function getSoundPoints(params) {
  return get('/api/public/sounds', params)
}

/** 获取声音详情（公开） */
export function getSoundDetail(id) {
  return get(`/api/public/sounds/${id}`)
}

/** 获取声音详情（需登录，可查看自己的私密声音） */
export function getSoundDetailAuth(id) {
  return get(`/api/sounds/${id}`)
}

/** 上传声音 */
export function uploadSound(data) {
  return post('/api/sounds', data)
}

/** 删除声音 */
export function deleteSound(id) {
  return del(`/api/sounds/${id}`)
}

/** 举报声音 */
export function reportSound(soundId, data) {
  return post('/api/reports', { soundId, ...data })
}

// ==================== 时光机相关 ====================

/** 按日期查询时光机声音 */
export function getTimeMachineSounds(params) {
  return get('/api/timemachine/date', params)
}

/** 查询用户时间线 */
export function getUserTimeline(userId) {
  return get(`/api/timemachine/user/${userId}`)
}

// ==================== 明信片相关 ====================

/** 生成明信片 */
export function createPostcard(data) {
  return post('/api/postcards', data)
}

/** 获取我的明信片列表 */
export function getMyPostcards(params) {
  return get('/api/postcards/my', params)
}

// ==================== 用户相关 ====================

/** 微信登录 */
export function wxLogin(code) {
  return post('/api/auth/login', { code })
}

/** 获取用户信息 */
export function getUserInfo() {
  return get('/api/user/info')
}

/** 获取用户声音足迹 */
export function getUserSounds(params) {
  return get('/api/user/sounds', params)
}

/** 获取用户统计数据 */
export function getUserStats() {
  return get('/api/user/stats')
}

// ==================== 草稿相关 ====================

/** 获取草稿列表 */
export function getDrafts() {
  return get('/api/drafts')
}

/** 删除草稿 */
export function deleteDraft(id) {
  return del(`/api/drafts/${id}`)
}

// ==================== 录音相关 ====================

/** 上传音频文件 */
export function uploadAudio(filePath) {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token')
    uni.uploadFile({
      url: BASE_URL + '/api/upload/audio',
      filePath,
      name: 'file',
      header: token ? { Authorization: `Bearer ${token}` } : {},
      success(res) {
        if (res.statusCode === 200) {
          try {
            resolve(JSON.parse(res.data))
          } catch (e) {
            reject(new Error('上传响应解析失败'))
          }
        } else {
          reject(new Error('上传失败'))
        }
      },
      fail(err) {
        reject(err)
      }
    })
  })
}
