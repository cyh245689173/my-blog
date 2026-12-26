import { get } from '@/api/http'
import type { TagVO } from '@/api/types'

/** 标签列表（含已发布文章数） */
export function fetchTags(): Promise<TagVO[]> {
  return get<TagVO[]>('/tags')
}
