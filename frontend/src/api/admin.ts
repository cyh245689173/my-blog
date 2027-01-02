import { del, get, post, put } from '@/api/http'
import type { PageResult } from '@/api/http'
import type {
  AdminArticleDetailVO,
  AdminArticleListVO,
  AdminArticleQuery,
  ArticleSaveRequest,
  CategorySaveRequest,
  CategoryVO,
  MediaVO,
  MomentSaveRequest,
  MomentVO,
  PlanSaveRequest,
  PlanVO,
  SettingsMap,
  TagSaveRequest,
  TagVO,
  UploadVO,
} from '@/api/types'

// ==================== 文章管理 ====================

export function fetchAdminArticles(
  params: AdminArticleQuery = {},
): Promise<PageResult<AdminArticleListVO>> {
  return get<PageResult<AdminArticleListVO>>('/admin/articles', params)
}

export function fetchAdminArticleDetail(id: string): Promise<AdminArticleDetailVO> {
  return get<AdminArticleDetailVO>(`/admin/articles/${encodeURIComponent(id)}`)
}

export function createAdminArticle(payload: ArticleSaveRequest): Promise<AdminArticleDetailVO> {
  return post<AdminArticleDetailVO>('/admin/articles', payload)
}

export function updateAdminArticle(
  id: string,
  payload: ArticleSaveRequest,
): Promise<AdminArticleDetailVO> {
  return put<AdminArticleDetailVO>(`/admin/articles/${encodeURIComponent(id)}`, payload)
}

export function deleteAdminArticle(id: string): Promise<void> {
  return del<void>(`/admin/articles/${encodeURIComponent(id)}`)
}

export function pinAdminArticle(id: string): Promise<void> {
  return put<void>(`/admin/articles/${encodeURIComponent(id)}/pin`)
}

export function unpinAdminArticle(id: string): Promise<void> {
  return put<void>(`/admin/articles/${encodeURIComponent(id)}/unpin`)
}

// ==================== 分类管理 ====================

export function fetchAdminCategories(): Promise<CategoryVO[]> {
  return get<CategoryVO[]>('/admin/categories')
}

export function createAdminCategory(payload: CategorySaveRequest): Promise<CategoryVO> {
  return post<CategoryVO>('/admin/categories', payload)
}

export function updateAdminCategory(id: string, payload: CategorySaveRequest): Promise<CategoryVO> {
  return put<CategoryVO>(`/admin/categories/${encodeURIComponent(id)}`, payload)
}

export function deleteAdminCategory(id: string): Promise<void> {
  return del<void>(`/admin/categories/${encodeURIComponent(id)}`)
}

// ==================== 标签管理 ====================

export function fetchAdminTags(): Promise<TagVO[]> {
  return get<TagVO[]>('/admin/tags')
}

export function createAdminTag(payload: TagSaveRequest): Promise<TagVO> {
  return post<TagVO>('/admin/tags', payload)
}

export function updateAdminTag(id: string, payload: TagSaveRequest): Promise<TagVO> {
  return put<TagVO>(`/admin/tags/${encodeURIComponent(id)}`, payload)
}

export function deleteAdminTag(id: string): Promise<void> {
  return del<void>(`/admin/tags/${encodeURIComponent(id)}`)
}

// ==================== 站点设置 ====================

export function fetchAdminSettings(): Promise<SettingsMap> {
  return get<SettingsMap>('/admin/settings')
}

export function updateAdminSettings(values: SettingsMap): Promise<SettingsMap> {
  return put<SettingsMap>('/admin/settings', values)
}

// ==================== 媒体上传 ====================

export function uploadImage(file: File): Promise<UploadVO> {
  const formData = new FormData()
  formData.append('file', file)
  return post<UploadVO>('/admin/upload', formData)
}

export function fetchAdminMedia(params: { page?: number; size?: number } = {}): Promise<PageResult<MediaVO>> {
  return get<PageResult<MediaVO>>('/admin/media', params)
}

export function deleteAdminMedia(id: string): Promise<void> {
  return del<void>(`/admin/media/${encodeURIComponent(id)}`)
}

// ==================== 计划管理 ====================

export function fetchAdminPlans(
  params: { page?: number; size?: number; type?: string } = {},
): Promise<PageResult<PlanVO>> {
  return get<PageResult<PlanVO>>('/admin/plans', params)
}

export function createAdminPlan(payload: PlanSaveRequest): Promise<PlanVO> {
  return post<PlanVO>('/admin/plans', payload)
}

export function updateAdminPlan(id: string, payload: PlanSaveRequest): Promise<PlanVO> {
  return put<PlanVO>(`/admin/plans/${encodeURIComponent(id)}`, payload)
}

export function deleteAdminPlan(id: string): Promise<void> {
  return del<void>(`/admin/plans/${encodeURIComponent(id)}`)
}

export function completeAdminPlan(id: string): Promise<void> {
  return put<void>(`/admin/plans/${encodeURIComponent(id)}/complete`)
}

export function uncompleteAdminPlan(id: string): Promise<void> {
  return put<void>(`/admin/plans/${encodeURIComponent(id)}/uncomplete`)
}

// ==================== 朋友圈管理 ====================

export function fetchAdminMoments(params: { page?: number; size?: number } = {}): Promise<PageResult<MomentVO>> {
  return get<PageResult<MomentVO>>('/admin/moments', params)
}

export function createAdminMoment(payload: MomentSaveRequest): Promise<MomentVO> {
  return post<MomentVO>('/admin/moments', payload)
}

export function updateAdminMoment(id: string, payload: MomentSaveRequest): Promise<MomentVO> {
  return put<MomentVO>(`/admin/moments/${encodeURIComponent(id)}`, payload)
}

export function deleteAdminMoment(id: string): Promise<void> {
  return del<void>(`/admin/moments/${encodeURIComponent(id)}`)
}
