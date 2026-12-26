<script setup lang="ts">
withDefaults(
  defineProps<{
    /** 选中态 */
    active?: boolean
    /** 可点击（指针 + 悬停变橙） */
    clickable?: boolean
    /** 可移除（展示 × 按钮并触发 remove） */
    removable?: boolean
    variant?: 'default' | 'primary' | 'accent'
  }>(),
  {
    active: false,
    clickable: false,
    removable: false,
    variant: 'default',
  },
)

const emit = defineEmits<{
  click: [event: MouseEvent]
  remove: []
}>()
</script>

<template>
  <span
    class="inline-flex items-center gap-1 rounded-lg px-2.5 py-0.5 text-xs leading-5 transition-colors duration-200"
    :class="[
      active
        ? 'bg-pixel-primary text-white'
        : variant === 'primary'
          ? 'bg-pixel-primary text-white'
          : variant === 'accent'
            ? 'bg-pixel-accent text-white'
            : 'bg-[#f0f0f0] text-[color:var(--greyFont)]',
      clickable ? 'cursor-pointer select-none hover:bg-pixel-primary hover:text-white' : '',
    ]"
    @click="clickable && emit('click', $event)"
  >
    <slot />
    <button
      v-if="removable"
      type="button"
      class="cursor-pointer border-0 bg-transparent p-0 font-bold leading-none text-current"
      aria-label="移除"
      @click.stop="emit('remove')"
    >
      ×
    </button>
  </span>
</template>
