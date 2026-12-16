import { useEffect, useState } from 'react'
import { RobotOutlined, CloseOutlined } from '@ant-design/icons'
import ChatPanel from './ChatPanel'

export default function ChatFAB() {
  const [open, setOpen] = useState(false)

  // 打开面板时锁定背景滚动
  useEffect(() => {
    if (open) {
      document.body.style.overflow = 'hidden'
    } else {
      document.body.style.overflow = ''
    }
    return () => {
      document.body.style.overflow = ''
    }
  }, [open])

  if (!open) {
    return (
      <button
        onClick={() => setOpen(true)}
        aria-label="打开 AI 助手"
        className="fixed right-4 bottom-32 z-40 w-12 h-12 rounded-full text-white shadow-lg shadow-primary-500/40 flex items-center justify-center text-2xl active:scale-95 transition-transform"
        style={{ background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' }}
      >
        <RobotOutlined />
      </button>
    )
  }

  return (
    <div className="fixed inset-0 z-50">
      <div className="absolute inset-0 bg-black/40 chat-mask-enter" onClick={() => setOpen(false)} />
      <div className="absolute bottom-0 left-0 right-0 h-[80%] max-w-lg mx-auto bg-white dark:bg-gray-900 rounded-t-2xl flex flex-col overflow-hidden chat-sheet-enter">
        <div className="flex items-center justify-between px-4 py-3 border-b border-gray-100 dark:border-gray-700">
          <span className="font-medium text-gray-800 dark:text-gray-100">AI 助手</span>
          <button
            onClick={() => setOpen(false)}
            aria-label="关闭"
            className="w-8 h-8 flex items-center justify-center rounded-full text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-700"
          >
            <CloseOutlined />
          </button>
        </div>
        <ChatPanel />
      </div>
    </div>
  )
}
