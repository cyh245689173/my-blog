import { fileURLToPath, URL } from 'node:url'
import vue from '@vitejs/plugin-vue'
import { defineConfig } from 'vite'

// https://vitejs.dev/config/
const backend = { target: 'http://localhost:8080', changeOrigin: true }

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    port: 5173,
    // 开发环境代理：API、上传文件与机器可读端点转发到后端 8080，避免跨域
    proxy: {
      '/api': backend,
      '/uploads': backend,
      '/rss.xml': backend,
      '/sitemap.xml': backend,
      '/robots.txt': backend,
      '/llms.txt': backend,
      '/llms-full.txt': backend,
      '/posts.md': backend,
      '/openapi.json': backend,
    },
  },
})
