import client from './client'
import type {
  ApiResponse,
  PageResponse,
  RecordCreateDTO,
  RecordQueryParams,
  RecordVO,
  StatsType,
  StatsVO,
} from '@/types'

// 创建专注记录
export const createRecord = (data: RecordCreateDTO) =>
  client.post<ApiResponse<RecordVO>>('/records', data)

// 获取记录列表（分页）
export const getRecords = (params?: RecordQueryParams) =>
  client.get<ApiResponse<PageResponse<RecordVO>>>('/records', { params })

// 获取统计数据
export const getStats = (params: {
  type: StatsType
  startDate?: string
  endDate?: string
}) => client.get<ApiResponse<StatsVO>>('/records/stats', { params })
