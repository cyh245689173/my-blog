<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(
  defineProps<{
    name: string
    /** 显示尺寸（px） */
    size?: number
  }>(),
  { size: 16 },
)

/** 图标映射（emoji 风格，与 Poetize 整体视觉一致） */
const GLYPHS: Record<string, string> = {
  search: '🔍',
  folder: '📁',
  tag: '🔖',
  calendar: '📅',
  eye: '👁️',
  plus: '➕',
  edit: '✏️',
  trash: '🗑️',
  check: '✔️',
  'arrow-left': '◀',
  'arrow-right': '▶',
  close: '✕',
  doc: '📄',
}

const glyph = computed(() => GLYPHS[props.name] ?? '•')
</script>

<template>
  <span
    class="inline-block shrink-0 leading-none"
    :style="{ fontSize: `${size}px`, lineHeight: 1 }"
    aria-hidden="true"
  >
    {{ glyph }}
  </span>
</template>
