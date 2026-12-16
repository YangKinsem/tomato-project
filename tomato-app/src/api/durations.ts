import client from './client'
import type { ApiResponse, DurationCreateDTO, DurationUpdateDTO, DurationVO } from '@/types'

// 获取时长列表
export const getDurations = (params?: { isDefault?: number; isFrequent?: number }) =>
  client.get<ApiResponse<DurationVO[]>>('/durations', { params })

// 创建时长预设
export const createDuration = (data: DurationCreateDTO) =>
  client.post<ApiResponse<DurationVO>>('/durations', data)

// 更新时长预设
export const updateDuration = (id: number, data: DurationUpdateDTO) =>
  client.put<ApiResponse<DurationVO>>(`/durations/${id}`, data)

// 删除时长预设
export const deleteDuration = (id: number) =>
  client.delete<ApiResponse<null>>(`/durations/${id}`)
