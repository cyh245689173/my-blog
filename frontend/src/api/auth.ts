import { put } from '@/api/http'
import type { ChangePasswordRequest, UpdateProfileRequest, UserVO } from '@/api/types'

/** 修改当前登录用户密码（需登录；校验原密码，新密码 8-64 位） */
export function changePassword(payload: ChangePasswordRequest): Promise<void> {
  return put<void>('/auth/password', payload)
}

/** 修改当前登录用户昵称（需登录；允许清空，返回更新后的用户信息） */
export function updateProfile(payload: UpdateProfileRequest): Promise<UserVO> {
  return put<UserVO>('/auth/profile', payload)
}
