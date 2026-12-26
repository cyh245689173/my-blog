import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vitest/config'

export default defineConfig({
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  test: {
    // markdown.ts 依赖 DOMPurify（需要 DOM），统一使用 jsdom 环境
    environment: 'jsdom',
    include: ['src/**/*.spec.ts'],
  },
})
