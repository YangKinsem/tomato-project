import { useCallback, useEffect, useRef, useState } from 'react'
import { Button, Input } from 'antd'
import { SendOutlined, LoadingOutlined, HistoryOutlined, PlusOutlined, DeleteOutlined } from '@ant-design/icons'
import { sendChatMessage, listSessions, getSessionMessages, deleteSession } from '@/api/ai'
import type { Session } from '@/api/ai'
import type { ChatMessage } from '@/types'

const { TextArea } = Input

const TOOL_HINTS: Record<string, string> = {
  get_focus_stats: '正在查询专注统计…',
  list_tasks: '正在查询待办事项…',
  list_tags: '正在查询标签…',
  list_durations: '正在查询时长预设…',
  create_task: '正在添加待办…',
  update_task: '正在更新待办…',
  archive_task: '正在归档待办…',
}

const EXAMPLES = ['我今天专注了多久？', '添加待办：写周报', '我有哪些待办？']

// 会改变业务数据的写工具，执行后需通知页面刷新
const WRITE_NAMES = new Set(['create_task', 'update_task', 'archive_task'])

function genId() {
  return `${Date.now().toString(36)}${Math.random().toString(36).slice(2, 8)}`
}

export default function ChatPanel() {
  const [messages, setMessages] = useState<ChatMessage[]>([])
  const [input, setInput] = useState('')
  const [sending, setSending] = useState(false)
  const [sessionId, setSessionId] = useState<string | null>(null)
  const [sessions, setSessions] = useState<Session[]>([])
  const [historyOpen, setHistoryOpen] = useState(false)
  const controllerRef = useRef<AbortController | null>(null)
  const listRef = useRef<HTMLDivElement>(null)
  const wroteRef = useRef(false)
  const assistantIdRef = useRef<string | null>(null)

  // 新消息时自动滚到底部
  useEffect(() => {
    const el = listRef.current
    if (el) el.scrollTop = el.scrollHeight
  }, [messages])

  const loadSessions = useCallback(async () => {
    try {
      setSessions(await listSessions())
    } catch {
      // 忽略加载失败
    }
  }, [])

  useEffect(() => {
    loadSessions()
  }, [loadSessions])

  const patchMessage = (id: string, updater: (m: ChatMessage) => ChatMessage) => {
    setMessages((prev) => prev.map((m) => (m.id === id ? updater(m) : m)))
  }

  const handleStop = () => {
    controllerRef.current?.abort()
  }

  const handleSend = async (raw?: string) => {
    const text = (raw ?? input).trim()
    if (!text || sending) return

    const userMsg: ChatMessage = { id: genId(), role: 'user', text, status: 'done' }
    const assistantMsg: ChatMessage = { id: genId(), role: 'assistant', text: '', status: 'streaming' }
    assistantIdRef.current = assistantMsg.id
    setMessages((prev) => [...prev, userMsg, assistantMsg])
    setInput('')
    setSending(true)

    const controller = new AbortController()
    controllerRef.current = controller

    try {
      await sendChatMessage(
        text,
        {
          onToolCall: (name) => {
            if (WRITE_NAMES.has(name)) wroteRef.current = true
            patchMessage(assistantMsg.id, (m) => ({ ...m, toolHint: TOOL_HINTS[name] || '正在处理…' }))
          },
          onToolResult: () => {
            patchMessage(assistantMsg.id, (m) => ({ ...m, toolHint: undefined }))
          },
          onSessionId: (id) => {
            setSessionId(id)
            loadSessions()
          },
          onText: (delta) => {
            patchMessage(assistantMsg.id, (m) => ({ ...m, text: m.text + delta, toolHint: undefined }))
          },
          onDone: () => {
            patchMessage(assistantMsg.id, (m) =>
              m.status === 'streaming' ? { ...m, status: 'done', toolHint: undefined } : m,
            )
            if (wroteRef.current) {
              window.dispatchEvent(new CustomEvent('tomato:data-changed'))
              wroteRef.current = false
            }
          },
          onError: (msg) => {
            patchMessage(assistantMsg.id, (m) => ({
              ...m,
              status: 'error',
              text: m.text || msg,
              toolHint: undefined,
            }))
          },
        },
        controller.signal,
        sessionId ?? undefined,
      )
    } catch {
      if (!controller.signal.aborted) {
        patchMessage(assistantMsg.id, (m) =>
          m.status === 'streaming'
            ? { ...m, status: 'error', text: m.text || '请求失败，请稍后重试' }
            : m,
        )
      }
    } finally {
      if (controllerRef.current === controller) {
        setSending(false)
        controllerRef.current = null
        assistantIdRef.current = null
      }
    }
  }

  const switchSession = async (id: string) => {
    if (sending) controllerRef.current?.abort()
    setSessionId(id)
    setHistoryOpen(false)
    try {
      const msgs = await getSessionMessages(id)
      setMessages(msgs.map((m) => ({ id: genId(), role: m.role, text: m.content, status: 'done' as const })))
    } catch {
      setMessages([])
    }
  }

  const newSession = () => {
    if (sending) controllerRef.current?.abort()
    setSessionId(null)
    setMessages([])
    setHistoryOpen(false)
    setSending(false)
  }

  const removeSession = async (id: string) => {
    try {
      await deleteSession(id)
      if (id === sessionId) {
        setSessionId(null)
        setMessages([])
      }
      loadSessions()
    } catch {
      // 忽略删除失败
    }
  }

  return (
    <div className="flex-1 flex flex-col min-h-0">
      {/* 顶部栏 */}
      <div className="flex items-center justify-between px-2 py-1.5 border-b border-gray-100 dark:border-gray-700 shrink-0">
        <Button type="text" size="small" icon={<HistoryOutlined />} onClick={() => setHistoryOpen((v) => !v)} />
        <span className="text-sm font-medium text-gray-700 dark:text-gray-200">AI 助手</span>
        <Button type="text" size="small" icon={<PlusOutlined />} onClick={newSession} />
      </div>

      {/* 会话历史列表 */}
      {historyOpen && (
        <div className="chat-session-list max-h-44 overflow-y-auto border-b border-gray-100 dark:border-gray-700 shrink-0 bg-gray-50 dark:bg-gray-800">
          {sessions.length === 0 ? (
            <div className="py-6 text-center text-gray-400 text-sm">暂无历史会话</div>
          ) : (
            sessions.map((s) => (
              <div
                key={s.id}
                className="flex items-center justify-between px-4 py-2.5 border-b border-gray-100 dark:border-gray-700 cursor-pointer hover:bg-gray-100 dark:hover:bg-gray-700"
                onClick={() => switchSession(s.id)}
              >
                <span className="flex-1 text-sm text-gray-700 dark:text-gray-200 truncate">{s.title}</span>
                <Button
                  type="text"
                  size="small"
                  icon={<DeleteOutlined />}
                  onClick={(e) => {
                    e.stopPropagation()
                    removeSession(s.id)
                  }}
                />
              </div>
            ))
          )}
        </div>
      )}

      {/* 消息列表 */}
      <div ref={listRef} className="flex-1 overflow-y-auto px-4 py-4 space-y-4">
        {messages.length === 0 && (
          <div className="text-center pt-10">
            <p className="text-gray-400 dark:text-gray-500 text-sm mb-6">
              我是你的番茄时钟助手，可以帮你查询专注统计、管理待办事项
            </p>
            <div className="flex flex-wrap gap-2 justify-center">
              {EXAMPLES.map((e) => (
                <button
                  key={e}
                  onClick={() => handleSend(e)}
                  className="px-3 py-1.5 rounded-full text-xs text-primary-600 dark:text-primary-400 bg-primary-50 dark:bg-primary-900/30 border border-primary-100 dark:border-primary-900"
                >
                  {e}
                </button>
              ))}
            </div>
          </div>
        )}

        {messages.map((m) => (
          <div key={m.id} className={`flex ${m.role === 'user' ? 'justify-end' : 'justify-start'}`}>
            <div
              className={`max-w-[80%] px-3.5 py-2.5 rounded-2xl text-sm leading-relaxed whitespace-pre-wrap break-words ${
                m.role === 'user'
                  ? 'bg-primary-600 text-white rounded-br-md'
                  : 'bg-gray-100 dark:bg-gray-700 text-gray-800 dark:text-gray-100 rounded-bl-md'
              }`}
            >
              {m.role === 'assistant' && m.status === 'streaming' && !m.text && !m.toolHint ? (
                <span className="inline-flex items-center gap-2 text-gray-400">
                  <LoadingOutlined /> 正在思考…
                </span>
              ) : (
                m.text
              )}
              {m.role === 'assistant' && m.toolHint && (
                <div className="mt-1 text-xs text-gray-400 italic">{m.toolHint}</div>
              )}
            </div>
          </div>
        ))}
      </div>

      {/* 输入区 */}
      <div className="px-3 pb-3 pt-1 safe-area-bottom border-t border-gray-100 dark:border-gray-700">
        <div className="flex items-end gap-2">
          <TextArea
            value={input}
            onChange={(e) => setInput(e.target.value)}
            onPressEnter={(e) => {
              if (!e.shiftKey) {
                e.preventDefault()
                handleSend()
              }
            }}
            placeholder="输入你的问题…"
            autoSize={{ minRows: 1, maxRows: 4 }}
            disabled={sending}
            className="flex-1 rounded-xl"
          />
          {sending ? (
            <Button icon={<LoadingOutlined />} onClick={handleStop} className="rounded-xl">
              停止
            </Button>
          ) : (
            <Button
              type="primary"
              icon={<SendOutlined />}
              onClick={() => handleSend()}
              disabled={!input.trim()}
              className="rounded-xl"
            />
          )}
        </div>
      </div>
    </div>
  )
}
