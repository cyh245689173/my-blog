<script setup lang="ts">
import { computed, useAttrs } from 'vue'

defineOptions({ inheritAttrs: false })

const props = withDefaults(
  defineProps<{
    modelValue?: string
    label?: string
    /** 错误信息；非空时边框变红并展示提示 */
    error?: string
    /** 渲染为单行输入框或文本域 */
    as?: 'input' | 'textarea'
    rows?: number
    type?: string
    placeholder?: string
    maxlength?: number
    disabled?: boolean
  }>(),
  {
    modelValue: '',
    as: 'input',
    rows: 4,
    type: 'text',
    disabled: false,
  },
)

const emit = defineEmits<{
  'update:modelValue': [value: string]
}>()

// 透传未声明的属性（name、autocomplete、id 等）到实际输入元素
const attrs = useAttrs()

const fieldClass = computed(() => [
  'w-full rounded-lg border bg-white px-3.5 py-2.5 text-sm text-[color:var(--fontColor)] outline-none transition-all duration-200 placeholder:text-[#b9b9b9]',
  props.error
    ? 'border-[color:var(--lightRed)]'
    : 'border-[#e3e3e3] focus:border-[color:var(--lightGreen)] focus:shadow-[0_0_0_3px_rgba(57,197,187,0.15)]',
])

function onInput(event: Event): void {
  const target = event.target as HTMLInputElement | HTMLTextAreaElement
  emit('update:modelValue', target.value)
}
</script>

<template>
  <label class="block">
    <span v-if="label" class="mb-1.5 block text-sm font-medium text-[color:var(--maxGreyFont)]">
      {{ label }}
    </span>

    <textarea
      v-if="as === 'textarea'"
      :value="modelValue"
      :rows="rows"
      :placeholder="placeholder"
      :maxlength="maxlength"
      :disabled="disabled"
      :aria-invalid="error ? 'true' : undefined"
      class="resize-y"
      :class="fieldClass"
      v-bind="attrs"
      @input="onInput"
    />
    <input
      v-else
      :type="type"
      :value="modelValue"
      :placeholder="placeholder"
      :maxlength="maxlength"
      :disabled="disabled"
      :aria-invalid="error ? 'true' : undefined"
      :class="fieldClass"
      v-bind="attrs"
      @input="onInput"
    />

    <span v-if="error" class="mt-1 block text-xs text-[color:var(--lightRed)]">{{ error }}</span>
  </label>
</template>
