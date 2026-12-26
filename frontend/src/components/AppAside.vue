<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { fetchArticles } from '@/api/article'
import { fetchCategories } from '@/api/category'
import { fetchTags } from '@/api/tag'
import type { CategoryVO, TagVO } from '@/api/types'
import { useSettingsStore } from '@/stores/settings'
import { sortColor } from '@/utils/theme'

const route = useRoute()
const router = useRouter()
const settingsStore = useSettingsStore()

const keyword = computed(() => (typeof route.query.keyword === 'string' ? route.query.keyword : ''))
const keywordInput = ref(keyword.value)

watch(keyword, (value) => {
  keywordInput.value = value
})

const articleTotal = ref(0)
const categories = ref<CategoryVO[]>([])
const tags = ref<TagVO[]>([])

onMounted(async () => {
  try {
    const [articlePage, categoryList, tagList] = await Promise.all([
      fetchArticles({ page: 1, size: 1 }),
      fetchCategories(),
      fetchTags(),
    ])
    articleTotal.value = articlePage.total
    categories.value = categoryList
    tags.value = tagList
  } catch {
    // 侧栏统计为非关键路径，失败时保持默认值
  }
})

function handleSearch(): void {
  const value = keywordInput.value.trim()
  void router.push({ path: '/', query: value ? { keyword: value } : {} })
}
</script>

<template>
  <aside class="space-y-6">
    <!-- 博主卡片 -->
    <section class="profile-card shadow-box">
      <img
        v-if="settingsStore.avatar"
        :src="settingsStore.avatar"
        alt="博主头像"
        class="avatar-img"
      />
      <div v-else class="avatar">{{ settingsStore.siteName.slice(0, 1) }}</div>
      <h2 class="mt-3 text-2xl font-bold">{{ settingsStore.siteName }}</h2>
      <p class="mt-1 text-xs text-[color:var(--greyFont)]">
        {{ settingsStore.siteSubtitle || '记录生活，分享热爱' }}
      </p>
      <div class="mt-4 flex w-full justify-around text-center">
        <div>
          <div class="text-base font-bold text-[color:var(--fontColor)]">{{ articleTotal }}</div>
          <div class="text-xs text-[color:var(--greyFont)]">文章</div>
        </div>
        <div>
          <div class="text-base font-bold text-[color:var(--fontColor)]">{{ categories.length }}</div>
          <div class="text-xs text-[color:var(--greyFont)]">分类</div>
        </div>
        <div>
          <div class="text-base font-bold text-[color:var(--fontColor)]">{{ tags.length }}</div>
          <div class="text-xs text-[color:var(--greyFont)]">标签</div>
        </div>
      </div>
    </section>

    <!-- 搜索 -->
    <section class="shadow-box rounded-xl bg-white p-4">
      <h3 class="mb-2 text-base font-bold text-[color:var(--lightGreen)]">搜索</h3>
      <form class="search-box" role="search" @submit.prevent="handleSearch">
        <input
          v-model="keywordInput"
          class="search-input"
          type="text"
          placeholder="搜索文章"
          maxlength="100"
          aria-label="搜索文章"
        />
        <button type="submit" class="search-btn" aria-label="搜索">🔍</button>
      </form>
    </section>

    <!-- 分类速览 -->
    <RouterLink
      v-for="(category, index) in categories.slice(0, 5)"
      :key="category.id"
      :to="`/category/${category.slug}`"
      class="quick-card shadow-box-mini"
      :style="{ background: sortColor(index) }"
    >
      <div class="text-xs opacity-85">速览</div>
      <div class="mt-1 truncate text-xl font-bold">{{ category.name }}</div>
      <div class="mt-3 flex items-center justify-between gap-2 text-sm">
        <span class="truncate opacity-90">{{ category.description || '查看该分类下的文章' }}</span>
        <span class="shrink-0 text-xs opacity-85">{{ category.articleCount }} 篇</span>
      </div>
    </RouterLink>

    <!-- 标签云 -->
    <section v-if="tags.length > 0" class="shadow-box rounded-xl bg-white p-4">
      <h3 class="mb-3 text-base font-bold text-[color:var(--lightGreen)]">标签</h3>
      <div class="flex flex-wrap gap-2">
        <RouterLink
          v-for="tag in tags.slice(0, 15)"
          :key="tag.id"
          :to="`/tag/${tag.slug}`"
          class="rounded-full border border-[#eee] bg-[#fafafa] px-3 py-1 text-xs text-[color:var(--greyFont)] transition-colors hover:border-[color:var(--lightGreen)] hover:bg-[color:var(--lightGreen)] hover:text-white"
        >
          {{ tag.name }}
        </RouterLink>
      </div>
    </section>
  </aside>
</template>
