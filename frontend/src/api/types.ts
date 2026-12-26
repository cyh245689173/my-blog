/**
 * 当前登录用户
 * 注意：id 为字符串 —— 后端雪花 ID 超出 JS 安全整数范围，已序列化为字符串
 */
export interface UserVO {
  id: string
  username: string
  nickname: string | null
  role: string
}

export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
  token: string
  tokenType: string
  expiresIn: number
  user: UserVO
}

export interface ChangePasswordRequest {
  oldPassword: string
  newPassword: string
}

// ==================== 分类 / 标签 ====================

export interface CategoryVO {
  id: string
  name: string
  slug: string
  description: string | null
  sort: number
  articleCount: number
}

export interface TagVO {
  id: string
  name: string
  slug: string
  articleCount: number
}

export interface CategoryBrief {
  id: string
  name: string
  slug: string
}

export interface TagBrief {
  id: string
  name: string
  slug: string
}

// ==================== 文章（前台） ====================

export interface ArticleListVO {
  id: string
  title: string
  slug: string
  summary: string | null
  cover: string | null
  category: CategoryBrief | null
  tags: TagBrief[]
  publishedAt: string | null
  viewCount: number
}

export interface ArticleAdjacent {
  slug: string
  title: string
}

export interface ArticleDetailVO {
  id: string
  title: string
  slug: string
  summary: string | null
  cover: string | null
  contentHtml: string
  category: CategoryBrief | null
  tags: TagBrief[]
  publishedAt: string | null
  viewCount: number
  /** 上一篇（更早发布） */
  prev: ArticleAdjacent | null
  /** 下一篇（更晚发布） */
  next: ArticleAdjacent | null
}

export interface ArchiveArticleVO {
  id: string
  title: string
  slug: string
  publishedAt: string | null
}

export interface ArchiveYearVO {
  year: number
  count: number
  articles: ArchiveArticleVO[]
}

export interface ArticleQuery {
  page?: number
  size?: number
  keyword?: string
  category?: string
  tag?: string
}

// ==================== 文章（后台） ====================

export interface AdminArticleQuery {
  page?: number
  size?: number
  keyword?: string
  status?: string
  categoryId?: string
}

export interface AdminArticleListVO {
  id: string
  title: string
  slug: string
  status: string
  cover: string | null
  category: CategoryBrief | null
  tags: TagBrief[]
  publishedAt: string | null
  viewCount: number
  createdAt: string
  updatedAt: string
}

export interface AdminArticleDetailVO {
  id: string
  title: string
  slug: string
  summary: string | null
  contentMd: string
  cover: string | null
  categoryId: string | null
  tagIds: string[]
  status: string
  publishedAt: string | null
  createdAt: string
  updatedAt: string
}

export interface ArticleSaveRequest {
  title: string
  slug: string
  summary?: string
  contentMd: string
  cover?: string
  categoryId?: string | null
  tagIds?: string[]
  status: 'DRAFT' | 'PUBLISHED'
  /** yyyy-MM-dd'T'HH:mm:ss */
  publishedAt?: string | null
}

export interface CategorySaveRequest {
  name: string
  slug: string
  description?: string
  sort?: number
}

export interface TagSaveRequest {
  name: string
  slug: string
}

// ==================== 站点设置 / 媒体 ====================

/** 站点设置（白名单键：siteName / siteSubtitle / siteDescription / siteKeywords / icp / footerText / aboutMd） */
export type SettingsMap = Record<string, string>

export interface UploadVO {
  id: string
  url: string
  fileName: string
  originalName: string
  size: number
  mimeType: string
}

export interface MediaVO {
  id: string
  url: string
  fileName: string
  originalName: string
  size: number
  mimeType: string
  createdAt: string
}

// ==================== 照片墙 ====================

export interface PhotoVO {
  id: string
  title: string
  description: string | null
  location: string | null
  /** 拍摄日期 yyyy-MM-dd */
  shotAt: string | null
  url: string
  sort: number
  createdAt: string
}

export interface PhotoSaveRequest {
  title: string
  url: string
  description?: string
  location?: string
  shotAt?: string | null
  sort?: number
}
