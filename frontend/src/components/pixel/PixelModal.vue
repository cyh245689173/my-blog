<script setup lang="ts">
import { nextTick, onBeforeUnmount, ref, watch } from 'vue'

const props = withDefaults(
  defineProps<{
    open: boolean
    title?: string
    /** 面板最大宽度，如 '440px'、'32rem' */
    width?: string
    closable?: boolean
  }>(),
  {
    closable: true,
    width: '440px',
  },
)

const emit = defineEmits<{
  'update:open': [value: boolean]
  close: []
}>()

const panelRef = ref<HTMLElement | null>(null)

function close(): void {
  if (!props.closable) {
    return
  }
  emit('update:open', false)
  emit('close')
}

function onKeydown(event: KeyboardEvent): void {
  if (event.key === 'Escape') {
    close()
  }
}

watch(
  () => props.open,
  async (open) => {
    if (open) {
      await nextTick()
      panelRef.value?.focus()
      document.addEventListener('keydown', onKeydown)
    } else {
      document.removeEventListener('keydown', onKeydown)
    }
  },
)

onBeforeUnmount(() => {
  document.removeEventListener('keydown', onKeydown)
})
</script>

<template>
  <Teleport to="body">
    <div
      v-if="open"
      class="fixed inset-0 z-50 flex items-center justify-center p-4"
      role="dialog"
      aria-modal="true"
      :aria-label="title || '弹窗'"
    >
      <!-- 半透明遮罩；点击遮罩关闭 -->
      <div class="absolute inset-0 bg-black/40" @click="close" />

      <div
        ref="panelRef"
        tabindex="-1"
        class="relative w-full rounded-2xl bg-white shadow-[0_20px_60px_-15px_rgba(0,0,0,0.4)] outline-none"
        :style="{ maxWidth: width }"
      >
        <header
          v-if="title || $slots.header"
          class="flex items-center justify-between gap-4 border-b border-[#f0f0f0] px-5 py-3.5"
        >
          <slot name="header">
            <h3 class="text-base font-semibold text-[color:var(--fontColor)]">{{ title }}</h3>
          </slot>
          <button
            v-if="closable"
            type="button"
            class="flex h-8 w-8 cursor-pointer items-center justify-center rounded-full text-[color:var(--greyFont)] transition-colors hover:bg-[#f5f5f5] hover:text-pixel-primary"
            aria-label="关闭"
            @click="close"
          >
            ✕
          </button>
        </header>

        <div class="p-5">
          <slot />
        </div>

        <footer
          v-if="$slots.footer"
          class="flex justify-end gap-3 border-t border-[#f0f0f0] px-5 py-3.5"
        >
          <slot name="footer" />
        </footer>
      </div>
    </div>
  </Teleport>
</template>
