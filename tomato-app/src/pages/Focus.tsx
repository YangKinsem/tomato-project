import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { App } from 'antd'
import {
  PauseCircleOutlined,
  PlayCircleOutlined,
  StopOutlined,
  CheckCircleOutlined,
} from '@ant-design/icons'
import { Capacitor } from '@capacitor/core'
import { Haptics, NotificationType } from '@capacitor/haptics'
import { LocalNotifications } from '@capacitor/local-notifications'
import { useTimerStore } from '@/stores/timerStore'
import { createRecord } from '@/api/records'
import { hapticTap, hapticSuccess } from '@/components/InitMobile'
import dayjs from 'dayjs'

function formatTime(seconds: number) {
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

// 环形进度条
function RingProgress({
  progress,
  size = 240,
  strokeWidth = 8,
  color = '#4c6ef5',
  children,
}: {
  progress: number
  size?: number
  strokeWidth?: number
  color?: string
  children: React.ReactNode
}) {
  const radius = (size - strokeWidth) / 2
  const circumference = 2 * Math.PI * radius
  const offset = circumference * (1 - progress)

  return (
    <div className="relative inline-flex items-center justify-center" style={{ width: size, height: size }}>
      <svg className="absolute" width={size} height={size}>
        <circle
          cx={size / 2}
          cy={size / 2}
          r={radius}
          fill="none"
          stroke="#e5e7eb"
          strokeWidth={strokeWidth}
        />
        <circle
          cx={size / 2}
          cy={size / 2}
          r={radius}
          fill="none"
          stroke={color}
          strokeWidth={strokeWidth}
          strokeLinecap="round"
          strokeDasharray={circumference}
          strokeDashoffset={offset}
          transform={`rotate(-90 ${size / 2} ${size / 2})`}
          className="ring-animate"
          style={
            {
              '--circumference': circumference,
              '--offset': offset,
            } as React.CSSProperties
          }
        />
      </svg>
      {children}
    </div>
  )
}

/** 发送专注完成通知 */
async function sendCompleteNotification(duration: number, tagName: string) {
  if (!Capacitor.isNativePlatform()) return
  try {
    // 请求通知权限
    await LocalNotifications.requestPermissions()
    await LocalNotifications.schedule({
      notifications: [
        {
          id: Date.now(),
          title: '番茄专注完成',
          body: `${tagName || '专注'} - ${duration} 分钟`,
          smallIcon: 'ic_launcher',
          channelId: 'focus',
        },
      ],
    })
    Haptics.notification({ type: NotificationType.Success })
  } catch {
    // 权限拒绝时静默
  }
}

export default function Focus() {
  const navigate = useNavigate()
  const { message, modal } = App.useApp()
  const timer = useTimerStore()
  const intervalRef = useRef<ReturnType<typeof setInterval> | null>(null)
  const [saving, setSaving] = useState(false)

  // 倒计时 tick
  useEffect(() => {
    if (timer.status === 'running') {
      intervalRef.current = setInterval(() => {
        timer.tick()
      }, 1000)
    }
    return () => {
      if (intervalRef.current) clearInterval(intervalRef.current)
    }
  }, [timer.status])

  // 完成后保存记录并发送通知
  useEffect(() => {
    if (timer.status === 'completed' && timer.startTime) {
      saveRecord('completed')
      sendCompleteNotification(timer.duration, timer.tagName)
    }
  }, [timer.status])

  const saveRecord = async (status: 'completed' | 'interrupted' | 'paused') => {
    if (saving) return
    if (!timer.tagId) return

    setSaving(true)
    try {
      const now = dayjs().toISOString()
      const actualDuration = Math.ceil(timer.elapsedSeconds / 60)
      await createRecord({
        tagId: timer.tagId,
        taskId: timer.taskId ?? undefined,
        duration: timer.duration,
        actualDuration: Math.max(actualDuration, 1),
        startTime: timer.startTime!,
        endTime: now,
        status,
      })
      if (status === 'completed') {
        message.success('专注完成！')
      }
    } catch {
      message.error('记录保存失败')
    } finally {
      setSaving(false)
    }
  }

  const handlePause = () => {
    hapticTap()
    timer.pause()
  }

  const handleResume = () => {
    hapticTap()
    timer.resume()
  }

  const handleStop = () => {
    hapticTap()
    modal.confirm({
      title: '提前结束',
      content: '确定要结束本次专注吗？已专注的时间将被记录。',
      okText: '确定结束',
      cancelText: '继续专注',
      okButtonProps: { danger: true },
      onOk: () => {
        if (intervalRef.current) clearInterval(intervalRef.current)
        saveRecord('interrupted').then(() => {
          navigate('/home', { replace: true })
        })
      },
    })
  }

  const handleDone = () => {
    hapticSuccess()
    navigate('/home', { replace: true })
  }

  // 离开页面时清理
  useEffect(() => {
    return () => {
      if (intervalRef.current) clearInterval(intervalRef.current)
    }
  }, [])

  const progress =
    timer.duration > 0 ? (timer.elapsedSeconds / (timer.duration * 60)) : 0
  const remaining = timer.remainingSeconds
  const tagName = timer.tagName

  return (
    <div className="min-h-screen flex flex-col items-center justify-center bg-gradient-to-b from-focus-light via-white to-focus-light dark:from-gray-900 dark:via-gray-800 dark:to-gray-900 p-6 safe-area-top safe-area-bottom">
      {/* 标签 */}
      {tagName && (
        <span className="px-4 py-1.5 rounded-full bg-primary-100 dark:bg-primary-900/40 text-primary-700 dark:text-primary-300 text-sm font-medium mb-8">
          {tagName}
        </span>
      )}

      {/* 环形进度 + 时间 */}
      <RingProgress
        progress={progress}
        size={260}
        strokeWidth={10}
        color={timer.status === 'completed' ? '#22c55e' : '#4c6ef5'}
      >
        <div className="text-center">
          <div className="timer-display text-6xl font-bold text-gray-900 dark:text-white tracking-wider">
            {formatTime(remaining)}
          </div>
          <div className="text-sm text-gray-400 dark:text-gray-500 mt-1">
            / {timer.duration} 分钟
          </div>
        </div>
      </RingProgress>

      {/* 状态文字 */}
      <div className="mt-6 text-center">
        {timer.status === 'running' && (
          <span className="text-gray-500 dark:text-gray-400">专注中...</span>
        )}
        {timer.status === 'paused' && (
          <span className="text-orange-500 font-medium">已暂停</span>
        )}
        {timer.status === 'completed' && (
          <span className="text-green-500 font-medium text-lg">专注完成！</span>
        )}
      </div>

      {/* 按钮区 */}
      <div className="mt-12 flex items-center gap-6">
        {timer.status === 'running' && (
          <>
            <button
              onClick={handleStop}
              className="w-14 h-14 rounded-full bg-red-100 dark:bg-red-900/30 text-red-500 flex items-center justify-center text-2xl transition-all active:scale-95 hover:bg-red-200"
            >
              <StopOutlined />
            </button>
            <button
              onClick={handlePause}
              className="w-20 h-20 rounded-full bg-primary-500 text-white flex items-center justify-center text-3xl shadow-xl shadow-primary-500/40 transition-all active:scale-95 hover:bg-primary-600"
            >
              <PauseCircleOutlined />
            </button>
          </>
        )}

        {timer.status === 'paused' && (
          <>
            <button
              onClick={handleStop}
              className="w-14 h-14 rounded-full bg-red-100 dark:bg-red-900/30 text-red-500 flex items-center justify-center text-2xl transition-all active:scale-95 hover:bg-red-200"
            >
              <StopOutlined />
            </button>
            <button
              onClick={handleResume}
              className="w-20 h-20 rounded-full bg-primary-500 text-white flex items-center justify-center text-3xl shadow-xl shadow-primary-500/40 transition-all active:scale-95 hover:bg-primary-600"
            >
              <PlayCircleOutlined />
            </button>
          </>
        )}

        {timer.status === 'completed' && (
          <button
            onClick={handleDone}
            className="w-20 h-20 rounded-full bg-green-500 text-white flex items-center justify-center text-3xl shadow-xl shadow-green-500/40 transition-all active:scale-95"
          >
            <CheckCircleOutlined />
          </button>
        )}
      </div>
    </div>
  )
}
