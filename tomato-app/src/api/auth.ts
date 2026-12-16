import client from './client'
import type {
  ApiResponse,
  LoginDTO,
  RegisterDTO,
  UserSettingsUpdateDTO,
  UserSettingsVO,
  UserUpdateDTO,
  UserVO,
} from '@/types'

// 注册
export const register = (data: RegisterDTO) =>
  client.post<ApiResponse<UserVO>>('/users/register', data)

// 登录
export const login = (data: LoginDTO) =>
  client.post<ApiResponse<UserVO>>('/users/login', data)

// 获取个人信息
export const getProfile = () =>
  client.get<ApiResponse<UserVO>>('/users/profile')

// 更新个人信息
export const updateProfile = (data: UserUpdateDTO) =>
  client.put<ApiResponse<UserVO>>('/users/profile', data)

// 获取用户设置
export const getSettings = () =>
  client.get<ApiResponse<UserSettingsVO>>('/users/settings')

// 更新用户设置
export const updateSettings = (data: UserSettingsUpdateDTO) =>
  client.put<ApiResponse<UserSettingsVO>>('/users/settings', data)
