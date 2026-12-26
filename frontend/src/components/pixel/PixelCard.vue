<script setup lang="ts">
withDefaults(
  defineProps<{
    /** 卡片标题（也可用 header 插槽自定义） */
    title?: string
    /** 保留参数（浅色主题下与普通卡片一致） */
    bold?: boolean
    /** 悬停抬起效果（列表卡片） */
    hoverable?: boolean
  }>(),
  {
    bold: false,
    hoverable: false,
  },
)
</script>

<template>
  <section
    class="pixel-panel"
    :class="[bold ? 'pixel-panel--bold' : '', hoverable ? 'pixel-card-hover' : '']"
  >
    <header
      v-if="title || $slots.header"
      class="flex items-center justify-between gap-4 border-b border-[#f0f0f0] px-5 py-3.5"
    >
      <slot name="header">
        <h3 class="text-base font-semibold text-[color:var(--fontColor)]">{{ title }}</h3>
      </slot>
    </header>

    <div class="p-5">
      <slot />
    </div>

    <footer v-if="$slots.footer" class="border-t border-[#f0f0f0] px-5 py-3.5">
      <slot name="footer" />
    </footer>
  </section>
</template>
