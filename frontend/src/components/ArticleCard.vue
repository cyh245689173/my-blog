<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import type { ArticleListVO } from '@/api/types'
import { useSettingsStore } from '@/stores/settings'
import { formatDate } from '@/utils/format'

const props = withDefaults(
  defineProps<{
    article: ArticleListVO
    /** 列表序号：偶数封面在左，奇数封面在右（交错布局） */
    index?: number
  }>(),
  { index: 0 },
)

const router = useRouter()
const settingsStore = useSettingsStore()

const imageOnLeft = computed(() => props.index % 2 === 0)

// 封面加载失败时回退为渐变占位
const coverFailed = ref(false)
watch(
  () => props.article.cover,
  () => {
    coverFailed.value = false
  },
)

// 默认封面：站点设置里的文章默认封面图，留空用内置默认图
const fallbackCover = computed(() => settingsStore.defaultArticleCover || '/default-cover.svg')
const fallbackFailed = ref(false)
watch(fallbackCover, () => {
  fallbackFailed.value = false
})

function goArticle(): void {
  void router.push(`/article/${props.article.slug}`)
}
</script>

<template>
  <article
    class="post-card shadow-box flex flex-col md:flex-row md:items-stretch"
    :class="imageOnLeft ? 'md:flex-row' : 'md:flex-row-reverse'"
    @click="goArticle"
  >
    <!-- 封面：文章封面 → 默认封面图 → 渐变占位 -->
    <div class="h-48 w-full shrink-0 overflow-hidden md:h-full md:w-1/2">
      <img
        v-if="article.cover && !coverFailed"
        :src="article.cover"
        :alt="article.title"
        loading="lazy"
        class="cover-img"
        @error="coverFailed = true"
      />
      <img
        v-else-if="!fallbackFailed"
        :src="fallbackCover"
        :alt="article.title"
        loading="lazy"
        class="cover-img"
        @error="fallbackFailed = true"
      />
      <div v-else class="cover-fallback">
        <span>{{ article.category?.name || '遇事不决，可问春风' }}</span>
      </div>
    </div>

    <!-- 内容 -->
    <div class="flex min-w-0 flex-1 flex-col p-5 md:w-1/2 md:px-8">
      <div class="post-meta">
        <span v-if="article.pinned" class="post-pinned">📌 置顶</span>
        <span>📅 发布于 {{ formatDate(article.publishedAt) }}</span>
        <span>🔥 {{ article.viewCount }} 热度</span>
      </div>

      <h3 class="post-title" :title="article.title">{{ article.title }}</h3>

      <p class="post-desc">
        {{ article.summary || '这篇文章还没有摘要，点击查看全文…' }}
      </p>

      <div class="post-chips">
        <RouterLink
          v-if="article.category"
          :to="`/category/${article.category.slug}`"
          class="chip"
          @click.stop
        >
          📁 {{ article.category.name }}
        </RouterLink>
        <RouterLink
          v-for="tag in article.tags.slice(0, 2)"
          :key="tag.id"
          :to="`/tag/${tag.slug}`"
          class="chip"
          @click.stop
        >
          🔖 {{ tag.name }}
        </RouterLink>
      </div>
    </div>
  </article>
</template>
