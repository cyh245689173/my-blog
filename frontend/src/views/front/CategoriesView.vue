<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { fetchCategories } from '@/api/category'
import type { CategoryVO } from '@/api/types'
import PageHero from '@/components/PageHero.vue'
import { sortColor } from '@/utils/theme'
import { toast } from '@/utils/toast'

const categories = ref<CategoryVO[]>([])
const loading = ref(true)

onMounted(async () => {
  try {
    categories.value = await fetchCategories()
  } catch (error) {
    toast(error instanceof Error ? error.message : '分类加载失败', 'error')
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div>
    <PageHero title="分类" :subtitle="loading ? '正在加载…' : `共 ${categories.length} 个分类`" />

    <div class="page-body">
      <div class="page-container-wide">
        <p v-if="loading" class="empty-card">加载中…</p>
        <p v-else-if="categories.length === 0" class="empty-card">暂无分类。</p>
        <div v-else class="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
          <RouterLink
            v-for="(category, index) in categories"
            :key="category.id"
            :to="`/category/${category.slug}`"
            class="quick-card shadow-box-mini"
            :style="{ background: sortColor(index) }"
          >
            <div class="text-xs opacity-85">速览</div>
            <h2 class="mt-1 truncate text-xl font-bold">{{ category.name }}</h2>
            <p class="mt-3 min-h-10 text-sm opacity-90">
              {{ category.description || '查看该分类下的文章' }}
            </p>
            <p class="mt-2 text-xs opacity-85">{{ category.articleCount }} 篇文章</p>
          </RouterLink>
        </div>
      </div>
    </div>
  </div>
</template>
