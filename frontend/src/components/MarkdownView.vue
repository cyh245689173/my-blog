<script setup lang="ts">
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { sanitizeHtml } from '@/utils/markdown'
import { toast } from '@/utils/toast'

const props = defineProps<{
  /** 待渲染的 HTML（后端 contentHtml 或编辑器预览产物），展示前经 DOMPurify 二次清洗 */
  html: string
}>()

const containerRef = ref<HTMLElement | null>(null)

const safeHtml = computed(() => sanitizeHtml(props.html))

/** 为每个代码块注入「复制」按钮（DOM 后处理，避免改动清洗后的 HTML 结构） */
async function enhanceCodeBlocks(): Promise<void> {
  await nextTick()
  const root = containerRef.value
  if (!root) {
    return
  }
  root.querySelectorAll('pre').forEach((pre) => {
    if (pre.querySelector('.code-copy')) {
      return
    }
    const button = document.createElement('button')
    button.type = 'button'
    button.className = 'code-copy'
    button.textContent = '复制'
    button.setAttribute('aria-label', '复制代码')
    button.addEventListener('click', () => {
      const code = pre.querySelector('code')?.textContent ?? ''
      void copyText(code, button)
    })
    pre.appendChild(button)
  })
}

async function copyText(text: string, button: HTMLButtonElement): Promise<void> {
  try {
    if (navigator.clipboard?.writeText) {
      await navigator.clipboard.writeText(text)
    } else {
      // 非安全上下文（http 非 localhost）回退方案
      const textarea = document.createElement('textarea')
      textarea.value = text
      textarea.style.position = 'fixed'
      textarea.style.opacity = '0'
      document.body.appendChild(textarea)
      textarea.select()
      document.execCommand('copy')
      document.body.removeChild(textarea)
    }
    button.textContent = '已复制'
    toast('代码已复制', 'success')
    window.setTimeout(() => {
      button.textContent = '复制'
    }, 1500)
  } catch {
    toast('复制失败，请手动选中复制', 'error')
  }
}

watch(safeHtml, () => void enhanceCodeBlocks())
onMounted(() => void enhanceCodeBlocks())
</script>

<template>
  <div ref="containerRef">
    <div class="markdown-body" v-html="safeHtml" />
  </div>
</template>
