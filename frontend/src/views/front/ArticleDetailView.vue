<script setup lang="ts">
import { computed, nextTick, ref, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { fetchArticleDetail } from '@/api/article'
import { ApiError } from '@/api/http'
import type { ArticleDetailVO } from '@/api/types'
import ImageLightbox from '@/components/ImageLightbox.vue'
import MarkdownView from '@/components/MarkdownView.vue'
import NotFoundBlock from '@/components/NotFoundBlock.vue'
import PixelButton from '@/components/pixel/PixelButton.vue'
import { useSettingsStore } from '@/stores/settings'
import { formatDate } from '@/utils/format'
import { countWords, plainTextFromHtml, readingMinutes } from '@/utils/reading'

interface TocItem {
  id: string
  text: string
  level: number
}

const route = useRoute()
const router = useRouter()
const settingsStore = useSettingsStore()

const slug = computed(() => String(route.params.slug ?? ''))

const article = ref<ArticleDetailVO | null>(null)
const loading = ref(true)
const notFound = ref(false)
const loadError = ref('')
const coverFailed = ref(false)

// 默认封面：站点设置里的文章默认封面图，留空用内置默认图；加载失败时回退为渐变底
const fallbackCover = computed(() => settingsStore.defaultArticleCover || '/default-cover.svg')
const fallbackFailed = ref(false)
watch(fallbackCover, () => {
  fallbackFailed.value = false
})

const contentRef = ref<HTMLElement | null>(null)
const toc = ref<TocItem[]>([])

// ===== 阅读统计：字数与预计阅读时长 =====
const stats = computed(() => {
  const words = countWords(plainTextFromHtml(article.value?.contentHtml ?? ''))
  return { words, minutes: readingMinutes(words) }
})

// ===== 正文图片灯箱 =====
const lightboxImages = ref<{ src: string; title?: string }[]>([])
const lightboxIndex = ref<number | null>(null)

function onContentClick(event: MouseEvent): void {
  const target = event.target as HTMLElement | null
  if (!target || target.tagName !== 'IMG') {
    return
  }
  const images = Array.from(
    contentRef.value?.querySelectorAll<HTMLImageElement>('.markdown-body img') ?? [],
  )
  lightboxImages.value = images.map((img) => ({
    src: img.getAttribute('src') ?? img.src,
    title: img.alt || undefined,
  }))
  const index = images.indexOf(target as HTMLImageElement)
  lightboxIndex.value = index >= 0 ? index : 0
}

/** 从渲染后的正文 DOM 中收集 h2 / h3 生成目录，并给标题补上锚点 id */
async function buildToc(): Promise<void> {
  await nextTick()
  const root = contentRef.value
  if (!root) {
    toc.value = []
    return
  }
  const headings = Array.from(root.querySelectorAll<HTMLElement>('.markdown-body h2, .markdown-body h3'))
  toc.value = headings.map((element, index) => {
    const id = `toc-${index}`
    element.id = id
    return {
      id,
      text: (element.textContent ?? '').trim(),
      level: element.tagName === 'H2' ? 2 : 3,
    }
  })
}

function scrollToHeading(id: string): void {
  document.getElementById(id)?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

async function load(): Promise<void> {
  loading.value = true
  notFound.value = false
  loadError.value = ''
  article.value = null
  coverFailed.value = false
  fallbackFailed.value = false
  toc.value = []
  lightboxIndex.value = null
  try {
    const data = await fetchArticleDetail(slug.value)
    article.value = data
    document.title = `${data.title} · ${settingsStore.siteName}`
  } catch (error) {
    if (error instanceof ApiError && error.code === 40400) {
      notFound.value = true
    } else {
      loadError.value = error instanceof Error ? error.message : '文章加载失败'
    }
  } finally {
    loading.value = false
  }
  // 正文模板在 loading=false 后才渲染，此时再收集标题生成目录
  if (article.value) {
    await buildToc()
  }
}

watch(slug, () => void load(), { immediate: true })
</script>

<template>
  <div>
    <div v-if="loading" class="page-status" role="status">
      <span class="pixel-blink" aria-hidden="true">●</span>&nbsp; 加载中…
    </div>

    <NotFoundBlock
      v-else-if="notFound"
      message="文章不存在，或已被删除 / 尚未发布。"
    />

    <div v-else-if="loadError" class="page-status">
      <p class="text-[color:var(--lightRed)]">{{ loadError }}</p>
      <PixelButton size="sm" class="mt-4" @click="load">重试</PixelButton>
    </div>

    <template v-else-if="article">
      <!-- 封面头：文章封面 → 默认封面图 → 渐变背景 -->
      <header class="article-head">
        <img
          v-if="article.cover && !coverFailed"
          :src="article.cover"
          :alt="article.title"
          class="article-head-img"
          @error="coverFailed = true"
        />
        <img
          v-else-if="!fallbackFailed"
          :src="fallbackCover"
          :alt="article.title"
          class="article-head-img"
          @error="fallbackFailed = true"
        />
        <div class="article-head-mask" />
        <div class="article-head-info">
          <h1 class="article-title">{{ article.title }}</h1>
          <div class="article-info">
            <RouterLink
              v-if="article.category"
              :to="`/category/${article.category.slug}`"
              class="hover:underline"
            >
              📁 {{ article.category.name }}
            </RouterLink>
            <span v-if="article.category">·</span>
            <span>📅 {{ formatDate(article.publishedAt) }}</span>
            <span>·</span>
            <span>🔥 {{ article.viewCount }} 热度</span>
            <span>·</span>
            <span>📖 约 {{ stats.minutes }} 分钟 · {{ stats.words }} 字</span>
          </div>
        </div>
      </header>

      <!-- 正文 + 右侧目录 -->
      <div class="article-body">
        <div class="article-layout">
          <div class="article-container">
            <!-- 小屏目录（可折叠） -->
            <details v-if="toc.length > 1" class="toc-mobile xl:hidden">
              <summary>📑 目录</summary>
              <ul>
                <li
                  v-for="item in toc"
                  :key="item.id"
                  :class="{ 'toc-sub': item.level === 3 }"
                >
                  <a :href="`#${item.id}`" @click.prevent="scrollToHeading(item.id)">{{ item.text }}</a>
                </li>
              </ul>
            </details>

            <div ref="contentRef" @click="onContentClick">
              <!-- 后端 contentHtml 已经过 jsoup 清洗，展示前再经 DOMPurify 二次清洗 -->
              <MarkdownView :html="article.contentHtml" />
            </div>

            <div v-if="article.tags.length > 0" class="mt-8 flex flex-wrap justify-end gap-2">
              <RouterLink
                v-for="tag in article.tags"
                :key="tag.id"
                :to="`/tag/${tag.slug}`"
                class="article-chip"
              >
                🔖 {{ tag.name }}
              </RouterLink>
            </div>

            <p class="mt-4 text-right text-xs text-[color:var(--greyFont)]">
              发布于 {{ formatDate(article.publishedAt, true) }}
            </p>

            <!-- 上一篇 / 下一篇 -->
            <nav
              v-if="article.prev || article.next"
              class="mt-10 grid gap-4 md:grid-cols-2"
              aria-label="上下篇导航"
            >
              <RouterLink
                v-if="article.prev"
                :to="`/article/${article.prev.slug}`"
                class="post-nav"
              >
                <span class="post-nav-label">← 上一篇</span>
                <span class="post-nav-title">{{ article.prev.title }}</span>
              </RouterLink>
              <RouterLink
                v-if="article.next"
                :to="`/article/${article.next.slug}`"
                class="post-nav md:col-start-2 md:text-right"
              >
                <span class="post-nav-label">下一篇 →</span>
                <span class="post-nav-title">{{ article.next.title }}</span>
              </RouterLink>
            </nav>

            <div class="mt-10 flex flex-wrap justify-center gap-4">
              <PixelButton variant="ghost" size="sm" @click="router.push('/')">← 返回首页</PixelButton>
              <PixelButton size="sm" @click="router.back()">返回上一页</PixelButton>
            </div>
          </div>

          <!-- 大屏右侧目录 -->
          <aside v-if="toc.length > 1" class="hidden w-[230px] shrink-0 xl:block">
            <nav class="toc-card shadow-box" aria-label="文章目录">
              <p class="toc-title">📑 目录</p>
              <ul>
                <li
                  v-for="item in toc"
                  :key="item.id"
                  :class="{ 'toc-sub': item.level === 3 }"
                >
                  <a :href="`#${item.id}`" @click.prevent="scrollToHeading(item.id)">{{ item.text }}</a>
                </li>
              </ul>
            </nav>
          </aside>
        </div>
      </div>
    </template>

    <!-- 正文图片预览灯箱 -->
    <ImageLightbox v-model="lightboxIndex" :images="lightboxImages" />
  </div>
</template>
