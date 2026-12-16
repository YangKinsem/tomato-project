import client from './client'
import type {
  ApiResponse,
  PageResponse,
  TaskCreateDTO,
  TaskQueryParams,
  TaskUpdateDTO,
  TaskVO,
} from '@/types'

// 获取事项列表（分页）
export const getTasks = (params?: TaskQueryParams) =>
  client.get<ApiResponse<PageResponse<TaskVO>>>('/tasks', { params })

// 创建事项
export const createTask = (data: TaskCreateDTO) =>
  client.post<ApiResponse<TaskVO>>('/tasks', data)

// 更新事项
export const updateTask = (id: number, data: TaskUpdateDTO) =>
  client.put<ApiResponse<TaskVO>>(`/tasks/${id}`, data)

// 删除事项
export const deleteTask = (id: number) =>
  client.delete<ApiResponse<null>>(`/tasks/${id}`)

// 归档事项
export const archiveTask = (id: number) =>
  client.put<ApiResponse<TaskVO>>(`/tasks/${id}/archive`)
