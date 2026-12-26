import { describe, expect, it } from 'vitest'
import { countWords, plainTextFromHtml, readingMinutes } from '@/utils/reading'

describe('reading utils', () => {
  it('countWords counts han chars and latin words', () => {
    expect(countWords('你好世界')).toBe(4)
    expect(countWords('Hello world 你好')).toBe(4)
    expect(countWords('')).toBe(0)
  })

  it('readingMinutes is at least 1 and ceil by 300', () => {
    expect(readingMinutes(0)).toBe(1)
    expect(readingMinutes(300)).toBe(1)
    expect(readingMinutes(301)).toBe(2)
  })

  it('plainTextFromHtml strips tags', () => {
    expect(plainTextFromHtml('<h2>标题</h2><p>正文 <strong>加粗</strong></p>')).toBe('标题正文 加粗')
    expect(plainTextFromHtml('')).toBe('')
  })
})
