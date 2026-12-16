// ========== 通用响应 ==========
export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

// ========== 分页 ==========
export interface PageResponse<T> {
  content: T[]
  totalPages: number
  totalElements: number
  size: number
  number: number
  last: boolean
  first: boolean
  numberOfElements: number
  empty: boolean
}

// ========== 用户 ==========
export interface UserVO {
  id: number
  username: string
  avatar: string | null
  createdTime: string
  token: string | null
}

export interface LoginDTO {
  username: string
  password: string
}

export interface RegisterDTO {
  username: string
  password: string
}

export interface UserUpdateDTO {
  username?: string
  avatar?: string
}

// ========== 用户设置 ==========
export interface UserSettingsVO {
  theme: string
  darkMode: boolean
  fontSize: string
  sound: boolean
  language: string
}

export interface UserSettingsUpdateDTO {
  theme?: string
  darkMode?: boolean
  fontSize?: string
  sound?: boolean
  language?: string
}

// ========== 标签 ==========
export interface TagVO {
  id: number
  name: string
  color: string
  isDefault: number
  createdTime: string
}

export interface TagCreateDTO {
  name: string
  color: string
}

export interface TagUpdateDTO {
  name?: string
  color?: string
}

// ========== 时长 ==========
export interface DurationVO {
  id: number
  duration: number
  isDefault: number
  isFrequent: number
  createdTime: string
}

export interface DurationCreateDTO {
  duration: number
  isFrequent: number
}

export interface DurationUpdateDTO {
  isFrequent: number
}

// ========== 事项 ==========
export interface TaskVO {
  id: number
  title: string
  description: string | null
  tagId: number
  tagName: string
  targetDuration: number
  completedDuration: number
  dueDate: string | null
  reminderTime: string | null
  status: TaskStatus
  createdTime: string
  updatedTime: string
}

export type TaskStatus = 'pending' | 'in_progress' | 'completed' | 'archived'

export interface TaskCreateDTO {
  title: string
  description?: string
  tagId: number
  targetDuration: number
  dueDate?: string
  reminderTime?: string
}

export interface TaskUpdateDTO {
  title?: string
  description?: string
  tagId?: number
  targetDuration?: number
  completedDuration?: number
  dueDate?: string
  reminderTime?: string
  status?: TaskStatus
}

export interface TaskQueryParams {
  status?: TaskStatus
  tagId?: number
  dueDate?: string
  page?: number
  limit?: number
}

// ========== 专注记录 ==========
export interface RecordVO {
  id: number
  tagId: number
  taskId: number | null
  duration: number
  actualDuration: number
  startTime: string
  endTime: string
  status: RecordStatus
  createdTime: string
}

export type RecordStatus = 'completed' | 'interrupted' | 'paused'

export interface RecordCreateDTO {
  tagId: number
  taskId?: number
  duration: number
  actualDuration: number
  startTime: string
  endTime: string
  status: RecordStatus
}

export interface RecordQueryParams {
  startDate?: string
  endDate?: string
  tagId?: number
  taskId?: number
  status?: RecordStatus
  page?: number
  limit?: number
}

// ========== 统计 ==========
export interface TagDistribution {
  tagId: number
  tagName: string
  duration: number
  count: number
}

export interface DailyData {
  date: string
  duration: number
  count: number
}

export interface StatsVO {
  totalDuration: number
  totalCount: number
  completedCount: number
  interruptedCount: number
  tagDistribution: TagDistribution[]
  dailyData: DailyData[]
}

export type StatsType = 'daily' | 'weekly' | 'monthly'

// ========== AI 助手 ==========
export type ChatRole = 'user' | 'assistant'

export type ChatMessageStatus = 'streaming' | 'done' | 'error'

export interface ChatMessage {
  id: string
  role: ChatRole
  text: string
  status: ChatMessageStatus
  /** 工具调用过程提示（如“正在查询专注统计…”） */
  toolHint?: string
}
