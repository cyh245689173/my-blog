<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import AppAside from '@/components/AppAside.vue'
import ArticleListPanel from '@/components/ArticleListPanel.vue'
import WaveDivider from '@/components/WaveDivider.vue'
import { useSettingsStore } from '@/stores/settings'

const route = useRoute()
const settingsStore = useSettingsStore()

const keyword = computed(() => (typeof route.query.keyword === 'string' ? route.query.keyword : ''))

// 站点设置里配置了横幅背景图则铺图（否则用默认渐变）
const heroStyle = computed(() => {
  const bg = settingsStore.backgroundImage
  return bg ? { backgroundImage: `url(${JSON.stringify(bg)})` } : undefined
})

function scrollToContent(): void {
  document.querySelector('.home-content')?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}
</script>

<template>
  <div>
    <!-- Hero 横幅 -->
    <section class="home-hero" :class="{ 'has-bg': !!settingsStore.backgroundImage }" :style="heroStyle">
      <div class="relative z-10 flex flex-col items-center px-4 text-center text-white">
        <h1 class="hero-title">{{ settingsStore.siteName }}</h1>
        <p class="hero-sub">{{ settingsStore.siteSubtitle || '记录生活，分享热爱' }}</p>
      </div>
      <button type="button" class="hero-down" aria-label="向下滚动" @click="scrollToContent">⬇️</button>
      <WaveDivider />
    </section>

    <!-- 内容区：左 aside + 右文章列表 -->
    <div class="home-content">
      <div
        class="mx-auto flex w-full max-w-[1200px] flex-col px-4 md:px-6 lg:flex-row lg:items-start lg:gap-9"
      >
        <div class="mb-8 w-full lg:mb-0 lg:w-[300px] lg:shrink-0">
          <AppAside />
        </div>
        <div class="min-w-0 flex-1">
          <p v-if="keyword" class="mb-5 text-sm text-[color:var(--greyFont)]">
            搜索关键词：
            <span class="font-bold text-[color:var(--themeBackground)]">{{ keyword }}</span>
          </p>
          <ArticleListPanel :keyword="keyword || undefined" heading="发现" />
        </div>
      </div>
    </div>
  </div>
</template>
