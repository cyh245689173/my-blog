<script setup lang="ts">
import { computed } from 'vue'
import WaveDivider from '@/components/WaveDivider.vue'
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
    <WaveDivider />
  </section>
</template>
