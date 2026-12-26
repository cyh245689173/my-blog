<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { fetchArchives } from '@/api/article'
import type { ArchiveYearVO } from '@/api/types'
import PageHero from '@/components/PageHero.vue'
import { formatMonthDay } from '@/utils/format'
import { toast } from '@/utils/toast'

const years = ref<ArchiveYearVO[]>([])
const loading = ref(true)

const totalCount = computed(() => years.value.reduce((sum, group) => sum + group.count, 0))

onMounted(async () => {
  try {
    years.value = await fetchArchives()
  } catch (error) {
    toast(error instanceof Error ? error.message : '归档加载失败', 'error')
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div>
    <PageHero title="归档" :subtitle="loading ? '正在加载…' : `共 ${totalCount} 篇文章`" />

    <div class="page-body">
      <div class="page-container">
        <p v-if="loading" class="empty-card">加载中…</p>
        <p v-else-if="years.length === 0" class="empty-card">暂无文章。</p>
        <div v-else class="space-y-8">
          <section
            v-for="group in years"
            :key="group.year"
            class="pixel-panel p-5 md:p-6"
          >
            <h2
              class="flex items-baseline gap-3 border-b border-dashed border-[#e0e0e0] pb-3 text-2xl font-bold text-[color:var(--lightGreen)]"
            >
              {{ group.year }}
              <span class="text-sm font-normal text-[color:var(--greyFont)]">
                {{ group.count }} 篇
              </span>
            </h2>
            <ul class="mt-4">
              <li v-for="item in group.articles" :key="item.id">
                <RouterLink :to="`/article/${item.slug}`" class="archive-item">
                  <span class="w-12 shrink-0 text-sm text-[color:var(--greyFont)]">
                    {{ formatMonthDay(item.publishedAt) }}
                  </span>
                  <span class="archive-dot" />
                  <span class="truncate transition-colors hover:text-[color:var(--themeBackground)]">
                    {{ item.title }}
                  </span>
                </RouterLink>
              </li>
            </ul>
          </section>
        </div>
      </div>
    </div>
  </div>
</template>
