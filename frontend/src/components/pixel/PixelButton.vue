<script setup lang="ts">
import { computed } from 'vue'

type Variant = 'primary' | 'accent' | 'ghost' | 'danger'
type Size = 'sm' | 'md' | 'lg'

const props = withDefaults(
  defineProps<{
    variant?: Variant
    size?: Size
    loading?: boolean
    disabled?: boolean
    block?: boolean
    type?: 'button' | 'submit'
  }>(),
  {
    variant: 'primary',
    size: 'md',
    loading: false,
    disabled: false,
    block: false,
    type: 'button',
  },
)

const emit = defineEmits<{
  click: [event: MouseEvent]
}>()

const isDisabled = computed(() => props.disabled || props.loading)

const variantClass = computed(() => {
  switch (props.variant) {
    case 'accent':
      return 'bg-pixel-success text-white shadow-[0_4px_12px_-2px_rgba(57,197,187,0.5)] hover:opacity-90'
    case 'ghost':
      return 'border border-pixel-border bg-white text-pixel-muted hover:border-pixel-primary hover:text-pixel-primary'
    case 'danger':
      return 'bg-pixel-accent text-white shadow-[0_4px_12px_-2px_rgba(230,116,116,0.45)] hover:opacity-90'
    default:
      return 'bg-pixel-primary text-white shadow-[0_4px_12px_-2px_rgba(57,197,187,0.45)] hover:opacity-90'
  }
})

const sizeClass = computed(() => {
  switch (props.size) {
    case 'sm':
      return 'px-3 py-1.5 text-xs'
    case 'lg':
      return 'px-7 py-2.5 text-base'
    default:
      return 'px-5 py-2 text-sm'
  }
})

function handleClick(event: MouseEvent): void {
  if (isDisabled.value) {
    return
  }
  emit('click', event)
}
</script>

<template>
  <button
    :type="type"
    :disabled="isDisabled"
    class="pixel-btn inline-flex select-none items-center justify-center gap-1.5 font-medium disabled:cursor-not-allowed disabled:opacity-55"
    :class="[variantClass, sizeClass, block ? 'w-full' : '']"
    @click="handleClick"
  >
    <span v-if="loading" class="pixel-blink" aria-hidden="true">●</span>
    <slot />
  </button>
</template>
