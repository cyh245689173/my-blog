<script setup lang="ts">
import { computed } from 'vue'
import { useSettingsStore } from '@/stores/settings'

defineProps<{
  title: string
  subtitle?: string
}>()

// 与首页 Hero 共用同一套背景：配置了横幅背景图则铺图，否则默认渐变（导航透明时视觉统一）
const settingsStore = useSettingsStore()
const heroStyle = computed(() => {
  const bg = settingsStore.backgroundImage
  return bg ? { backgroundImage: `url(${JSON.stringify(bg)})` } : undefined
})
</script>

<template>
  <section class="page-hero" :class="{ 'has-bg': !!settingsStore.backgroundImage }" :style="heroStyle">
    <div class="relative z-10 px-4 text-center text-white">
      <h1 class="page-hero-title">{{ title }}</h1>
      <p v-if="subtitle" class="page-hero-sub">{{ subtitle }}</p>
    </div>
    <svg class="hero-wave" viewBox="0 0 1440 90" preserveAspectRatio="none" aria-hidden="true">
      <path
        d="M0,48 C180,88 360,8 540,28 C720,48 900,88 1080,68 C1260,48 1380,28 1440,38 L1440,90 L0,90 Z"
        fill="var(--background)"
      />
    </svg>
  </section>
</template>
