<script setup lang="ts">
import { useRouter } from 'vue-router'
import PixelButton from '@/components/pixel/PixelButton.vue'

withDefaults(defineProps<{ message?: string }>(), { message: '页面走丢了，可能已被移除或尚未开放。' })

const router = useRouter()
</script>

<template>
  <div class="page-status">
    <p class="font-display text-7xl font-bold tracking-widest text-[color:var(--themeBackground)]">
      404
    </p>
    <h1 class="mt-4 text-xl font-bold text-[color:var(--fontColor)]">页面走丢了</h1>
    <p class="mt-2 text-sm">{{ message }}</p>
    <PixelButton class="mt-6" @click="router.push('/')">返回首页</PixelButton>
  </div>
</template>
