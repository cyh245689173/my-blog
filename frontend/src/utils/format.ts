/** 日期格式化：yyyy-MM-dd（withTime 时附带 HH:mm）；非法或空值返回 '-' */
export function formatDate(value: string | null | undefined, withTime = false): string {
  if (!value) {
    return '-'
  }
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return value
  }
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  if (!withTime) {
    return `${year}-${month}-${day}`
  }
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

/** 月-日（归档列表用） */
export function formatMonthDay(value: string | null | undefined): string {
  if (!value) {
    return '--'
  }
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return '--'
  }
  return `${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

/**
 * 相对时间（朋友圈时间轴用）：刚刚 / x 分钟前 / x 小时前 / 昨天 / x 天前；
 * 超过 7 天回退为完整日期时间；非法或空值返回 '-'
 */
export function formatRelativeTime(value: string | null | undefined, now = new Date()): string {
  if (!value) {
    return '-'
  }
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return value
  }
  const diffMinutes = Math.floor((now.getTime() - date.getTime()) / 60000)
  if (diffMinutes < 1) {
    return '刚刚'
  }
  if (diffMinutes < 60) {
    return `${diffMinutes} 分钟前`
  }
  const diffHours = Math.floor(diffMinutes / 60)
  if (diffHours < 24) {
    return `${diffHours} 小时前`
  }
  const diffDays = Math.floor(diffHours / 24)
  if (diffDays === 1) {
    return '昨天'
  }
  if (diffDays < 7) {
    return `${diffDays} 天前`
  }
  return formatDate(value, true)
}

/** 由标题生成 slug；结果为空（如纯中文标题）时回退为 post-<时间戳36进制> */
export function slugify(input: string): string {
  const slug = input
    .trim()
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-+|-+$/g, '')
  if (slug) {
    return slug
  }
  return `post-${Date.now().toString(36)}`
}
