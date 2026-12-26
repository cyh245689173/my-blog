import { describe, expect, it } from 'vitest'
import { formatDate, formatMonthDay, formatRelativeTime, slugify } from '@/utils/format'

describe('format utils', () => {
  it('formatDate formats date without time', () => {
    expect(formatDate('2026-12-26T08:30:00')).toBe('2026-12-26')
  })

  it('formatDate withTime appends HH:mm', () => {
    expect(formatDate('2026-12-26T08:30:00', true)).toBe('2026-12-26 08:30')
  })

  it('formatDate returns dash for empty and original value for invalid date', () => {
    expect(formatDate(null)).toBe('-')
    expect(formatDate(undefined)).toBe('-')
    expect(formatDate('not-a-date')).toBe('not-a-date')
  })

  it('formatMonthDay returns MM-DD', () => {
    expect(formatMonthDay('2026-03-05T10:00:00')).toBe('03-05')
    expect(formatMonthDay(undefined)).toBe('--')
  })

  it('slugify converts english title to kebab case', () => {
    expect(slugify('Hello Pixel World!')).toBe('hello-pixel-world')
    expect(slugify('  --A  b--C--  ')).toBe('a-b-c')
  })

  it('slugify falls back to post-xxx for chinese-only title', () => {
    expect(slugify('你好世界')).toMatch(/^post-[a-z0-9]+$/)
  })

  it('formatRelativeTime returns human readable relative time', () => {
    const now = new Date('2026-12-26T12:00:00')
    expect(formatRelativeTime('2026-12-26T11:59:40', now)).toBe('刚刚')
    expect(formatRelativeTime('2026-12-26T11:30:00', now)).toBe('30 分钟前')
    expect(formatRelativeTime('2026-12-26T05:00:00', now)).toBe('7 小时前')
    expect(formatRelativeTime('2026-12-25T12:00:00', now)).toBe('昨天')
    expect(formatRelativeTime('2026-12-23T12:00:00', now)).toBe('3 天前')
  })

  it('formatRelativeTime falls back to full date beyond 7 days and dash for empty', () => {
    const now = new Date('2026-12-26T12:00:00')
    expect(formatRelativeTime('2026-12-01T08:30:00', now)).toBe('2026-12-01 08:30')
    expect(formatRelativeTime(null, now)).toBe('-')
    expect(formatRelativeTime('not-a-date', now)).toBe('not-a-date')
  })
})
