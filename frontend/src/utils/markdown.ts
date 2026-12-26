import DOMPurify from 'dompurify'
import hljs from 'highlight.js/lib/common'
import MarkdownIt from 'markdown-it'

function escapeHtml(text: string): string {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
}

/**
 * 编辑器预览用 Markdown 渲染器：markdown-it + highlight.js
 * 输出 HTML 必须再经 DOMPurify 清洗（见 renderMarkdownToSafeHtml）
 */
const md = new MarkdownIt({
  html: true,
  linkify: true,
  breaks: false,
  highlight(code: string, lang: string): string {
    if (lang && hljs.getLanguage(lang)) {
      try {
        return hljs.highlight(code, { language: lang, ignoreIllegals: true }).value
      } catch {
        // 高亮失败时回退为纯转义文本
      }
    }
    return escapeHtml(code)
  },
})

/** DOMPurify 清洗：过滤 script、事件属性、javascript: 协议等 XSS 载荷 */
export function sanitizeHtml(html: string): string {
  return DOMPurify.sanitize(html || '')
}

/** Markdown -> 安全 HTML（编辑器预览用） */
export function renderMarkdownToSafeHtml(markdown: string): string {
  return sanitizeHtml(md.render(markdown || ''))
}
