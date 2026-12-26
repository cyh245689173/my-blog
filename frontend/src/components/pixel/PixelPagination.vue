<script setup lang="ts">
import { computed } from 'vue'
import PixelIcon from '@/components/PixelIcon.vue'

const props = withDefaults(
  defineProps<{
    page: number
    total: number
    size?: number
  }>(),
  { size: 10 },
)

const emit = defineEmits<{
  'update:page': [value: number]
  change: [value: number]
}>()

const totalPages = computed(() => Math.max(1, Math.ceil(props.total / props.size)))

/** 页码窗口：最多展示 7 个位置（含首尾与省略号） */
const pageItems = computed<Array<number | '...'>>(() => {
  const total = totalPages.value
  const current = props.page
  if (total <= 7) {
    return Array.from({ length: total }, (_, index) => index + 1)
  }
  const items: Array<number | '...'> = [1]
  const start = Math.max(2, current - 1)
  const end = Math.min(total - 1, current + 1)
  if (start > 2) {
    items.push('...')
  }
  for (let i = start; i <= end; i += 1) {
    items.push(i)
  }
  if (end < total - 1) {
    items.push('...')
  }
  items.push(total)
  return items
})

function go(target: number): void {
  if (target < 1 || target > totalPages.value || target === props.page) {
    return
  }
  emit('update:page', target)
  emit('change', target)
}

function goItem(item: number | '...'): void {
  if (typeof item === 'number') {
    go(item)
  }
}
</script>

<template>
  <nav
    v-if="totalPages > 1"
    class="flex flex-wrap items-center justify-center gap-2"
    aria-label="分页"
  >
    <button
      type="button"
      class="pixel-pager-btn"
      :disabled="page <= 1"
      aria-label="上一页"
      @click="go(page - 1)"
    >
      <PixelIcon name="arrow-left" :size="16" />
    </button>

    <template v-for="(item, index) in pageItems" :key="index">
      <span v-if="item === '...'" class="px-1 text-pixel-muted">…</span>
      <button
        v-else
        type="button"
        class="pixel-pager-btn"
        :class="item === page ? 'active' : ''"
        :aria-current="item === page ? 'page' : undefined"
        @click="goItem(item)"
      >
        {{ item }}
      </button>
    </template>

    <button
      type="button"
      class="pixel-pager-btn"
      :disabled="page >= totalPages"
      aria-label="下一页"
      @click="go(page + 1)"
    >
      <PixelIcon name="arrow-right" :size="16" />
    </button>
  </nav>
</template>
