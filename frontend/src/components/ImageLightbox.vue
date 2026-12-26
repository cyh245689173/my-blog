<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, watch } from 'vue'

const props = withDefaults(
  defineProps<{
    images?: { src: string; title?: string }[]
    /** 当前图片下标；null 表示关闭 */
    modelValue: number | null
  }>(),
  { images: () => [] },
)

const emit = defineEmits<{
  'update:modelValue': [value: number | null]
}>()

const current = computed(() => {
  if (props.modelValue === null || props.modelValue < 0 || props.modelValue >= props.images.length) {
    return null
  }
  return props.images[props.modelValue]
})

const indexText = computed(() =>
  props.modelValue === null ? '' : `${props.modelValue + 1} / ${props.images.length}`,
)

function close(): void {
  emit('update:modelValue', null)
}

function prev(): void {
  if (props.modelValue === null || props.images.length < 2) {
    return
  }
  emit('update:modelValue', (props.modelValue - 1 + props.images.length) % props.images.length)
}

function next(): void {
  if (props.modelValue === null || props.images.length < 2) {
    return
  }
  emit('update:modelValue', (props.modelValue + 1) % props.images.length)
}

function onKeydown(event: KeyboardEvent): void {
  if (props.modelValue === null) {
    return
  }
  if (event.key === 'Escape') {
    close()
  } else if (event.key === 'ArrowLeft') {
    prev()
  } else if (event.key === 'ArrowRight') {
    next()
  }
}

// 打开时锁定页面滚动
watch(
  () => props.modelValue,
  (value) => {
    document.body.style.overflow = value === null ? '' : 'hidden'
  },
)

onMounted(() => window.addEventListener('keydown', onKeydown))
onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKeydown)
  document.body.style.overflow = ''
})
</script>

<template>
  <Teleport to="body">
    <div
      v-if="current"
      class="lightbox-overlay"
      role="dialog"
      aria-modal="true"
      aria-label="图片预览"
      @click="close"
    >
      <button type="button" class="lightbox-close" aria-label="关闭" @click.stop="close">✕</button>

      <template v-if="images.length > 1">
        <button type="button" class="lightbox-btn lightbox-prev" aria-label="上一张" @click.stop="prev">
          ‹
        </button>
        <button type="button" class="lightbox-btn lightbox-next" aria-label="下一张" @click.stop="next">
          ›
        </button>
      </template>

      <img :src="current.src" :alt="current.title || ''" class="lightbox-img" @click.stop />

      <p v-if="current.title || images.length > 1" class="lightbox-caption">
        <span v-if="current.title">{{ current.title }}</span>
        <span v-if="images.length > 1" class="lightbox-count">{{ indexText }}</span>
      </p>
    </div>
  </Teleport>
</template>
