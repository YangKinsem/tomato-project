import client from './client'
import type { ApiResponse, TagCreateDTO, TagUpdateDTO, TagVO } from '@/types'

// 获取标签列表
export const getTags = (isDefault?: number, includeDeleted?: boolean) =>
  client.get<ApiResponse<TagVO[]>>('/tags', {
    params: {
      ...(isDefault !== undefined ? { is_default: isDefault } : {}),
      ...(includeDeleted !== undefined ? { include_deleted: includeDeleted } : {}),
    },
  })

// 创建标签
export const createTag = (data: TagCreateDTO) =>
  client.post<ApiResponse<TagVO>>('/tags', data)

// 更新标签
export const updateTag = (id: number, data: TagUpdateDTO) =>
  client.put<ApiResponse<TagVO>>(`/tags/${id}`, data)

// 删除标签
export const deleteTag = (id: number) =>
  client.delete<ApiResponse<null>>(`/tags/${id}`)
