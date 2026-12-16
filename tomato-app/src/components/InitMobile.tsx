import { useEffect } from 'react'
import { Capacitor } from '@capacitor/core'
import { StatusBar, Style } from '@capacitor/status-bar'
import { Haptics, ImpactStyle, NotificationType } from '@capacitor/haptics'
import { useSettingsStore } from '@/stores/settingsStore'

/**
 * Capacitor 移动端初始化组件
 * - 状态栏样式
 * - 深色模式适配
 */
export default function InitMobile() {
  const darkMode = useSettingsStore((s) => s.settings.darkMode)

  useEffect(() => {
    if (!Capacitor.isNativePlatform()) return

    // 状态栏适配
    StatusBar.setOverlaysWebView({ overlay: true })
    if (darkMode) {
      StatusBar.setStyle({ style: Style.Dark })
      StatusBar.setBackgroundColor({ color: '#0f0f1a' })
    } else {
      StatusBar.setStyle({ style: Style.Light })
      StatusBar.setBackgroundColor({ color: '#ffffff' })
    }
    StatusBar.show()
  }, [darkMode])

  return null
}

/** 在专注相关操作时触觉反馈 */
export function hapticTap() {
  if (Capacitor.isNativePlatform()) {
    Haptics.impact({ style: ImpactStyle.Light }).catch(() => {})
  }
}

export function hapticSuccess() {
  if (Capacitor.isNativePlatform()) {
    Haptics.notification({ type: NotificationType.Success }).catch(() => {})
  }
}
