<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { fetchArticles } from '@/api/article'
import type { ArticleListVO } from '@/api/types'
import ArticleCard from '@/components/ArticleCard.vue'
import PixelButton from '@/components/pixel/PixelButton.vue'
import PixelPagination from '@/components/pixel/PixelPagination.vue'

const props = withDefaults(
  defineProps<{
    keyword?: string
    category?: string
    tag?: string
    size?: number
    /** 列表顶部小标题（首页传「发现」，分类/标签页有 Hero 标题可不传） */
    heading?: string
  }>(),
  { size: 10 },
)

const page = ref(1)
const total = ref(0)
const items = ref<ArticleListVO[]>([])
const loading = ref(false)
const loadError = ref('')

// 请求序号：丢弃过期响应（快速切换筛选条件时避免竞态）
let requestSeq = 0

async function load(): Promise<void> {
  const seq = ++requestSeq
  loading.value = true
  loadError.value = ''
  try {
    const result = await fetchArticles({
      page: page.value,
      size: props.size,
      keyword: props.keyword || undefined,
      category: props.category || undefined,
      tag: props.tag || undefined,
    })
    if (seq !== requestSeq) {
      return
    }
    items.value = result.list
    total.value = result.total
    // 页码越界时回退到最后一页
    const maxPage = Math.max(1, Math.ceil(result.total / props.size))
    if (page.value > maxPage) {
      page.value = maxPage
      void load()
    }
  } catch (error) {
    if (seq !== requestSeq) {
      return
    }
    loadError.value = error instanceof Error ? error.message : '文章加载失败'
  } finally {
    if (seq === requestSeq) {
      loading.value = false
    }
  }
}

function onPageChange(next: number): void {
  page.value = next
  void load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

watch(
  () => [props.keyword, props.category, props.tag],
  () => {
    page.value = 1
    void load()
  },
)

onMounted(() => {
  void load()
})

defineExpose({ reload: load })
</script>

<template>
  <div>
    <div
      v-if="heading"
      class="mb-8 flex items-center justify-between border-b border-dashed border-[#ddd] pb-2 text-[color:var(--greyFont)]"
    >
      <span class="text-base">🌿 {{ heading }}</span>
    </div>

    <div v-if="loading" class="empty-card" role="status">
      <span class="pixel-blink" aria-hidden="true">●</span> 加载中…
    </div>

    <div v-else-if="loadError" class="empty-card">
      <p class="text-[color:var(--lightRed)]">{{ loadError }}</p>
      <PixelButton size="sm" class="mt-4" @click="load">重试</PixelButton>
    </div>

    <div v-else-if="items.length === 0" class="empty-card">没有找到相关文章。</div>

    <template v-else>
      <div class="flex flex-col gap-10">
        <ArticleCard v-for="(item, index) in items" :key="item.id" :article="item" :index="index" />
      </div>
      <div class="mt-10">
        <PixelPagination :page="page" :total="total" :size="size" @change="onPageChange" />
      </div>
    </template>
  </div>
</template>
