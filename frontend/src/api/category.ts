import { get } from '@/api/http'
import type { CategoryVO } from '@/api/types'

/** 分类列表（含已发布文章数） */
export function fetchCategories(): Promise<CategoryVO[]> {
  return get<CategoryVO[]>('/categories')
}
