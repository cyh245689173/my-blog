import { put } from '@/api/http'
import type { ChangePasswordRequest } from '@/api/types'

/** 修改当前登录用户密码（需登录；校验原密码，新密码 8-64 位） */
export function changePassword(payload: ChangePasswordRequest): Promise<void> {
  return put<void>('/auth/password', payload)
}
