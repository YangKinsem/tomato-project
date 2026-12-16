import { create } from 'zustand'

export type TimerStatus = 'idle' | 'running' | 'paused' | 'completed'

interface TimerState {
  status: TimerStatus
  duration: number // 计划时长（分钟）
  remainingSeconds: number
  elapsedSeconds: number
  tagId: number | null
  tagName: string
  taskId: number | null
  startTime: string | null // ISO8601

  setDuration: (minutes: number) => void
  setTag: (id: number | null, name: string) => void
  setTaskId: (id: number | null) => void
  start: () => void
  pause: () => void
  resume: () => void
  complete: () => void
  tick: () => void
  reset: () => void
}

export const useTimerStore = create<TimerState>((set, get) => ({
  status: 'idle',
  duration: 25,
  remainingSeconds: 25 * 60,
  elapsedSeconds: 0,
  tagId: null,
  tagName: '',
  taskId: null,
  startTime: null,

  setDuration: (minutes) =>
    set({ duration: minutes, remainingSeconds: minutes * 60, elapsedSeconds: 0 }),

  setTag: (id, name) => set({ tagId: id, tagName: name }),

  setTaskId: (id) => set({ taskId: id }),

  start: () => {
    const { duration } = get()
    set({
      status: 'running',
      remainingSeconds: duration * 60,
      startTime: new Date().toISOString(),
      elapsedSeconds: 0,
    })
  },

  pause: () => set({ status: 'paused' }),

  resume: () => set({ status: 'running' }),

  complete: () => set({ status: 'completed' }),

  tick: () => {
    const { status, remainingSeconds } = get()
    if (status !== 'running') return
    if (remainingSeconds <= 1) {
      set({ remainingSeconds: 0, elapsedSeconds: get().duration * 60, status: 'completed' })
    } else {
      set({ remainingSeconds: remainingSeconds - 1, elapsedSeconds: get().elapsedSeconds + 1 })
    }
  },

  reset: () =>
    set({
      status: 'idle',
      duration: 25,
      remainingSeconds: 25 * 60,
      elapsedSeconds: 0,
      tagId: null,
      tagName: '',
      taskId: null,
      startTime: null,
    }),
}))
