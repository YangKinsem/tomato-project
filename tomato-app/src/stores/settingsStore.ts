import { create } from 'zustand'
import type { UserSettingsVO } from '@/types'

interface SettingsState {
  settings: UserSettingsVO
  setSettings: (s: UserSettingsVO) => void
  toggleDarkMode: () => void
  toggleSound: () => void
}

const defaults: UserSettingsVO = {
  theme: 'light',
  darkMode: false,
  fontSize: 'medium',
  sound: true,
  language: 'zh_CN',
}

/** 从 localStorage 读取 darkMode，刷新后立即可用 */
function getInitialDarkMode(): boolean {
  try {
    const raw = localStorage.getItem('tomato_dark_mode')
    if (raw !== null) return raw === 'true'
  } catch { /* ignore */ }
  return defaults.darkMode
}

function applyDarkMode(enabled: boolean) {
  if (enabled) {
    document.documentElement.classList.add('dark')
  } else {
    document.documentElement.classList.remove('dark')
  }
  localStorage.setItem('tomato_dark_mode', String(enabled))
}

export const useSettingsStore = create<SettingsState>((set, get) => ({
  settings: { ...defaults, darkMode: getInitialDarkMode() },

  setSettings: (s) => {
    set({ settings: s })
    applyDarkMode(s.darkMode)
  },

  toggleDarkMode: () => {
    const next = !get().settings.darkMode
    get().setSettings({ ...get().settings, darkMode: next })
  },

  toggleSound: () => {
    get().setSettings({ ...get().settings, sound: !get().settings.sound })
  },
}))

// 立即应用初始 darkMode，避免页面闪烁
applyDarkMode(getInitialDarkMode())
