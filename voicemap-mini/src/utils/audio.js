/**
 * 全局音频播放管理器（单例）
 * 确保同一时间只播放一个音频
 */
class AudioManager {
  constructor() {
    this._ctx = null
    this._currentSrc = ''
    this._onPlay = null
    this._onPause = null
    this._onStop = null
    this._onEnded = null
    this._onTimeUpdate = null
    this._onError = null
  }

  get context() {
    if (!this._ctx) {
      this._ctx = uni.createInnerAudioContext()
      this._ctx.obeyMuteSwitch = true

      this._ctx.onPlay(() => {
        this._onPlay && this._onPlay()
      })
      this._ctx.onPause(() => {
        this._onPause && this._onPause()
      })
      this._ctx.onStop(() => {
        this._onStop && this._onStop()
      })
      this._ctx.onEnded(() => {
        this._onEnded && this._onEnded()
      })
      this._ctx.onTimeUpdate(() => {
        this._onTimeUpdate && this._onTimeUpdate({
          currentTime: this._ctx.currentTime,
          duration: this._ctx.duration
        })
      })
      this._ctx.onError((err) => {
        this._onError && this._onError(err)
      })
    }
    return this._ctx
  }

  /** 播放音频 */
  play(src) {
    if (src && src !== this._currentSrc) {
      this._currentSrc = src
      this.context.src = src
    }
    this.context.play()
  }

  /** 暂停 */
  pause() {
    this.context.pause()
  }

  /** 停止 */
  stop() {
    this.context.stop()
  }

  /** 跳转到指定位置 */
  seek(position) {
    this.context.seek(position)
  }

  /** 销毁 */
  destroy() {
    if (this._ctx) {
      this._ctx.destroy()
      this._ctx = null
      this._currentSrc = ''
    }
  }

  get currentTime() {
    return this._ctx ? this._ctx.currentTime : 0
  }

  get duration() {
    return this._ctx ? this._ctx.duration : 0
  }

  get paused() {
    return this._ctx ? this._ctx.paused : true
  }

  /** 注册事件回调 */
  on(event, callback) {
    switch (event) {
      case 'play': this._onPlay = callback; break
      case 'pause': this._onPause = callback; break
      case 'stop': this._onStop = callback; break
      case 'ended': this._onEnded = callback; break
      case 'timeUpdate': this._onTimeUpdate = callback; break
      case 'error': this._onError = callback; break
    }
  }
}

// 单例导出
const audioManager = new AudioManager()
export default audioManager
