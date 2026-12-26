/** 阅读速度：每分钟约 300 字（与后端 TextStats 口径一致） */
const WORDS_PER_MINUTE = 300

const HAN_PATTERN = /\p{Script=Han}/u
const LATIN_WORD_PATTERN = /[A-Za-z0-9]/

/** 中文按字、英文 / 数字按词统计字数 */
export function countWords(text: string): number {
  if (!text) {
    return 0
  }
  let count = 0
  let inWord = false
  for (const ch of text) {
    if (HAN_PATTERN.test(ch)) {
      count += 1
      inWord = false
    } else if (LATIN_WORD_PATTERN.test(ch)) {
      if (!inWord) {
        count += 1
        inWord = true
      }
    } else {
      inWord = false
    }
  }
  return count
}

export function readingMinutes(wordCount: number): number {
  if (wordCount <= 0) {
    return 1
  }
  return Math.max(1, Math.ceil(wordCount / WORDS_PER_MINUTE))
}

/** 用 inert 的 DOMParser 从 HTML 提取纯文本（不会执行脚本，也不会触发图片加载） */
export function plainTextFromHtml(html: string): string {
  if (!html) {
    return ''
  }
  const doc = new DOMParser().parseFromString(html, 'text/html')
  return doc.body.textContent ?? ''
}
