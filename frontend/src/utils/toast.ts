import { reactive } from 'vue'

export type ToastType = 'info' | 'success' | 'error'

export interface ToastItem {
  id: number
  type: ToastType
  message: string
}

const DEFAULT_DURATION = 2600

const state = reactive<{ items: ToastItem[] }>({ items: [] })
let nextId = 1

/** 供 PixelToast 组件读取的响应式状态 */
export function useToastState(): { items: ToastItem[] } {
  return state
}

/** 弹出一条轻提示（自动消失，点击可提前关闭） */
export function toast(
  message: string,
  type: ToastType = 'info',
  duration: number = DEFAULT_DURATION,
): void {
  const id = nextId++
  state.items.push({ id, type, message })
  window.setTimeout(() => dismissToast(id), duration)
}

/** 关闭指定提示 */
export function dismissToast(id: number): void {
  const index = state.items.findIndex((item) => item.id === id)
  if (index >= 0) {
    state.items.splice(index, 1)
  }
}
