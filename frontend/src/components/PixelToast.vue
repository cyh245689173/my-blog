<script setup lang="ts">
import { dismissToast, useToastState } from '@/utils/toast'

const state = useToastState()
</script>

<template>
  <Teleport to="body">
    <div
      class="pointer-events-none fixed left-1/2 top-20 z-[100] flex -translate-x-1/2 flex-col items-center gap-2.5"
      aria-live="polite"
    >
      <button
        v-for="item in state.items"
        :key="item.id"
        type="button"
        class="pointer-events-auto cursor-pointer rounded-lg px-5 py-2.5 text-sm font-semibold text-white shadow-[0_6px_20px_rgba(0,0,0,0.18)] transition-transform hover:scale-[1.02]"
        :class="item.type === 'error'
          ? 'bg-[linear-gradient(to_right,#ff4b2b,#ff416c)]'
          : item.type === 'success'
            ? 'bg-pixel-primary'
            : 'bg-pixel-success'"
        @click="dismissToast(item.id)"
      >
        {{ item.message }}
      </button>
    </div>
  </Teleport>
</template>
