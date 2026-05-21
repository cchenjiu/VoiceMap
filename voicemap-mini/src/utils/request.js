// 开发环境：真机调试时改为电脑局域网 IP（ipconfig 查看），手机连同一 WiFi
export const BASE_URL = 'http://localhost:8082'
const TIMEOUT = 15000

/**
 * 网络请求封装
 * 支持 token 自动注入、错误统一处理
 */
function request(options) {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token')

    uni.request({
      url: (options.baseUrl || BASE_URL) + options.url,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
        ...(options.header || {})
      },
      timeout: options.timeout || TIMEOUT,
      success(res) {
        if (res.statusCode === 401) {
          uni.removeStorageSync('token')
          uni.removeStorageSync('hasOnboarded')
          uni.reLaunch({ url: '/pages/onboarding/index' })
          reject(new Error('登录已过期'))
          return
        }
        if (res.statusCode === 200 && res.data?.code === 401) {
          uni.removeStorageSync('token')
          uni.removeStorageSync('hasOnboarded')
          uni.reLaunch({ url: '/pages/onboarding/index' })
          reject(new Error(res.data?.message || '登录已过期'))
          return
        }
        if (res.statusCode === 200) {
          resolve(res.data)
        } else {
          reject(new Error(res.data?.message || `请求失败(${res.statusCode})`))
        }
      },
      fail(err) {
        reject(new Error(err.errMsg || '网络请求失败'))
      }
    })
  })
}

export function get(url, data, options = {}) {
  return request({ ...options, url, method: 'GET', data })
}

export function post(url, data, options = {}) {
  return request({ ...options, url, method: 'POST', data })
}

export function put(url, data, options = {}) {
  return request({ ...options, url, method: 'PUT', data })
}

export function del(url, data, options = {}) {
  return request({ ...options, url, method: 'DELETE', data })
}

export default { get, post, put, del }
