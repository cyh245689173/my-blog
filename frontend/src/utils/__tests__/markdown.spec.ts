import { describe, expect, it } from 'vitest'
import { renderMarkdownToSafeHtml, sanitizeHtml } from '@/utils/markdown'

describe('markdown utils', () => {
  it('renders headings and bold text', () => {
    const html = renderMarkdownToSafeHtml('# 标题\n\n**加粗**')
    expect(html).toContain('<h1>标题</h1>')
    expect(html).toContain('<strong>加粗</strong>')
  })

  it('keeps code fence language class for highlight', () => {
    const html = renderMarkdownToSafeHtml('```java\nint a = 1;\n```')
    expect(html).toContain('language-java')
    expect(html).toContain('hljs')
  })

  it('strips script tags (XSS)', () => {
    const html = renderMarkdownToSafeHtml('<script>alert(1)</script>\n\n正文')
    expect(html).not.toContain('<script')
    expect(html).not.toContain('alert')
    expect(html).toContain('正文')
  })

  it('removes javascript: href from raw html links (XSS)', () => {
    const html = renderMarkdownToSafeHtml('<a href="javascript:alert(1)">点我</a>')
    expect(html).not.toContain('javascript:')
    expect(html).not.toContain('href')
    expect(html).toContain('点我')
  })

  it('markdown javascript: link is downgraded to plain text without anchor', () => {
    const html = renderMarkdownToSafeHtml('[点我](javascript:alert(1))')
    expect(html).not.toContain('<a')
    expect(html).toContain('点我')
  })

  it('sanitizeHtml strips event handler attributes', () => {
    const html = sanitizeHtml('<img src="/uploads/a.png" onerror="alert(1)">')
    expect(html).not.toContain('onerror')
    expect(html).toContain('/uploads/a.png')
  })
})
