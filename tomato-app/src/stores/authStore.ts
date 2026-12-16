import { create } from 'zustand'
import type { UserVO, UserSettingsVO } from '@/types'

interface AuthState {
  user: UserVO | null
  settings: UserSettingsVO | null
  token: string | null
  isLoggedIn: boolean
  setUser: (user: UserVO) => void
  setSettings: (settings: UserSettingsVO) => void
  setToken: (token: string) => void
  logout: () => void
}

export const useAuthStore = create<AuthState>((set) => ({
  user: null,
  settings: null,
  token: localStorage.getItem('token'),
  isLoggedIn: !!localStorage.getItem('token'),

  setUser: (user) => set({ user }),

  setSettings: (settings) => set({ settings }),

  setToken: (token) => {
    localStorage.setItem('token', token)
    set({ token, isLoggedIn: true })
  },

  logout: () => {
    localStorage.removeItem('token')
    set({ user: null, settings: null, token: null, isLoggedIn: false })
  },
}))
