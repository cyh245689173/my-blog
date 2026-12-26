import { get } from '@/api/http'
import type { PhotoVO } from '@/api/types'

/** 照片墙列表（按排序值升序、拍摄日期倒序） */
export function fetchPhotos(): Promise<PhotoVO[]> {
  return get<PhotoVO[]>('/photos')
}
