import { get } from '@/api/http'
import type { PageResult } from '@/api/http'
import type { MomentVO } from '@/api/types'

/** 朋友圈时间轴（按发布时间倒序分页） */
export function fetchMoments(params: { page?: number; size?: number } = {}): Promise<PageResult<MomentVO>> {
  return get<PageResult<MomentVO>>('/moments', params)
}
