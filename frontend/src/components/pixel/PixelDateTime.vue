<script setup lang="ts">
withDefaults(
  defineProps<{
    /** datetime-local 值：yyyy-MM-ddTHH:mm，空串表示未设置 */
    modelValue: string
    label?: string
    hint?: string
  }>(),
  { label: '', hint: '' },
)

const emit = defineEmits<{
  'update:modelValue': [value: string]
}>()

function onInput(event: Event): void {
  const target = event.target as HTMLInputElement
  emit('update:modelValue', target.value)
}

/** 快捷填入当前时间（本地时区，精确到分钟） */
function setNow(): void {
  const now = new Date()
  const pad = (value: number): string => String(value).padStart(2, '0')
  emit(
    'update:modelValue',
    `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}T${pad(now.getHours())}:${pad(now.getMinutes())}`,
  )
}
</script>

<template>
  <div>
    <span v-if="label" class="mb-1.5 block text-sm font-medium text-[color:var(--maxGreyFont)]">
      {{ label }}
    </span>

    <div class="dt-box">
      <span class="dt-icon" aria-hidden="true">📅</span>
      <input
        :value="modelValue"
        type="datetime-local"
        class="dt-input"
        :aria-label="label || '选择日期时间'"
        @input="onInput"
      />
      <button
        v-if="modelValue"
        type="button"
        class="dt-action dt-clear"
        @click="emit('update:modelValue', '')"
      >
        清除
      </button>
      <button type="button" class="dt-action dt-now" @click="setNow">现在</button>
    </div>

    <p v-if="hint" class="mt-1 text-xs text-[color:var(--greyFont)]">{{ hint }}</p>
  </div>
</template>
