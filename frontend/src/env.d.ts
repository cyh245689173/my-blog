/// <reference types="vite/client" />

interface ImportMetaEnv {
  /** 后端 API 基础路径，默认 /api */
  readonly VITE_API_BASE_URL?: string
}

declare module '*.vue' {
  import type { DefineComponent } from 'vue'

  const component: DefineComponent<Record<string, unknown>, Record<string, unknown>, unknown>
  export default component
}
