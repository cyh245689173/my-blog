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

export interface UpdateProfileRequest {
  /** 昵称（允许为空，清空后展示登录名） */
  nickname: string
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
  /** 是否置顶（多篇置顶按置顶时间倒序，置顶文章排最前） */
  pinned: boolean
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
  /** 是否置顶 */
  pinned: boolean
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

// ==================== 管理端计划 ====================

export type PlanType = 'YEAR' | 'MONTH' | 'WEEK' | 'DAY'

export interface PlanVO {
  id: string
  type: PlanType
  title: string
  detail: string | null
  /** 完成时间（null=未完成） */
  completedAt: string | null
  createdAt: string
}

export interface PlanSaveRequest {
  type: PlanType
  title: string
  detail?: string
}

// ==================== 朋友圈 ====================

export interface MomentVO {
  id: string
  /** 作者昵称（昵称未设置时为登录名） */
  author: string | null
  /** 文字内容（纯图片动态为 null） */
  content: string | null
  location: string | null
  /** 图片地址数组（纯文字动态为空数组或 null） */
  images: string[] | null
  createdAt: string
}

export interface MomentSaveRequest {
  content?: string
  location?: string
  images?: string[]
}
