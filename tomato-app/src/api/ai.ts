import { fetchEventSource } from '@microsoft/fetch-event-source'

// AI 服务走 nginx 反代（生产）或 vite 代理（开发），相对路径 /ai
const AI_BASE_URL = '/ai'

export interface Session {
  id: string
  title: string
  updated_at: number
}

export interface SessionMessage {
  role: 'user' | 'assistant'
  content: string
}

export interface ChatCallbacks {
  onToolCall?: (name: string, args: Record<string, unknown>) => void
  onToolResult?: (name: string) => void
  onText?: (delta: string) => void
  onDone?: () => void
  onError?: (msg: string) => void
  onSessionId?: (id: string) => void
}

/**
 * 通过 SSE 发送聊天消息，流式接收回复。
 * 后端事件协议：tool_call / tool_result / text / done / error
 */
export async function sendChatMessage(
  message: string,
  callbacks: ChatCallbacks,
  signal: AbortSignal,
  sessionId?: string,
): Promise<void> {
  const token = localStorage.getItem('token') || ''

  await fetchEventSource(`${AI_BASE_URL}/chat`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      token,
    },
    body: JSON.stringify({ message, session_id: sessionId }),
    signal,
    openWhenHidden: true,
    async onopen(response) {
      if (!response.ok) {
        throw new Error(`请求失败：HTTP ${response.status}`)
      }
    },
    onmessage(ev) {
      switch (ev.event) {
        case 'tool_call': {
          try {
            const payload = JSON.parse(ev.data)
            callbacks.onToolCall?.(payload.name, payload.args)
          } catch {
            // 忽略无法解析的数据
          }
          break
        }
        case 'tool_result': {
          try {
            const payload = JSON.parse(ev.data)
            callbacks.onToolResult?.(payload.name)
          } catch {
            // ignore
          }
          break
        }
        case 'text':
          callbacks.onText?.(ev.data)
          break
        case 'done':
          callbacks.onDone?.()
          break
        case 'session_id': {
          try {
            const payload = JSON.parse(ev.data)
            callbacks.onSessionId?.(payload.session_id)
          } catch {
            // ignore
          }
          break
        }
        case 'error':
          callbacks.onError?.(ev.data)
          break
        default:
          break
      }
    },
    onerror(err) {
      // 用户主动停止（abort）不视为错误
      if (signal.aborted) {
        throw err
      }
      callbacks.onError?.(err instanceof Error ? err.message : '连接失败，请稍后重试')
      throw err // 抛出以停止自动重试
    },
  })
}

/**
 * 前端确认/取消一个待确认的工具调用。
 * 后端会挂起等待该确认（15s 超时）。
 */
/** 统一的 AI 服务 JSON 请求封装（返回 body.data） */
async function aiFetch<T>(path: string, init?: RequestInit): Promise<T> {
  const token = localStorage.getItem('token') || ''
  const res = await fetch(`${AI_BASE_URL}${path}`, {
    ...init,
    headers: {
      'Content-Type': 'application/json',
      token,
      ...(init?.headers ?? {}),
    },
  })
  if (!res.ok) {
    throw new Error(`请求失败：HTTP ${res.status}`)
  }
  const body = await res.json()
  if (body.code && body.code !== 200) {
    throw new Error(body.message || '请求失败')
  }
  return body.data as T
}

export function listSessions(): Promise<Session[]> {
  return aiFetch('/sessions')
}

export function getSessionMessages(sessionId: string): Promise<SessionMessage[]> {
  return aiFetch(`/sessions/${sessionId}/messages`)
}

export function deleteSession(sessionId: string): Promise<void> {
  return aiFetch(`/sessions/${sessionId}`, { method: 'DELETE' })
}
