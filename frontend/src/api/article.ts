import { get } from '@/api/http'
import type { PageResult } from '@/api/http'
import type {
  ArchiveYearVO,
  ArticleDetailVO,
  ArticleListVO,
  ArticleQuery,
} from '@/api/types'

/** 前台文章列表（仅已发布；分页 + 关键词 / 分类 slug / 标签 slug 筛选） */
export function fetchArticles(params: ArticleQuery = {}): Promise<PageResult<ArticleListVO>> {
  return get<PageResult<ArticleListVO>>('/articles', params)
}

/** 文章详情（按 slug，浏览量 +1） */
export function fetchArticleDetail(slug: string): Promise<ArticleDetailVO> {
  return get<ArticleDetailVO>(`/articles/${encodeURIComponent(slug)}`)
}

/** 文章归档（按年分组） */
export function fetchArchives(): Promise<ArchiveYearVO[]> {
  return get<ArchiveYearVO[]>('/articles/archives')
}
