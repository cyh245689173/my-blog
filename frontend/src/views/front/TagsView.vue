<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { fetchTags } from '@/api/tag'
import type { TagVO } from '@/api/types'
import PageHero from '@/components/PageHero.vue'
import { tagColor } from '@/utils/theme'
import { toast } from '@/utils/toast'

const tags = ref<TagVO[]>([])
const loading = ref(true)

onMounted(async () => {
  try {
    tags.value = await fetchTags()
  } catch (error) {
    toast(error instanceof Error ? error.message : '标签加载失败', 'error')
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div>
    <PageHero title="标签" :subtitle="loading ? '正在加载…' : `共 ${tags.length} 个标签`" />

    <div class="page-body">
      <div class="page-container">
        <p v-if="loading" class="empty-card">加载中…</p>
        <p v-else-if="tags.length === 0" class="empty-card">暂无标签。</p>
        <div v-else class="pixel-panel flex flex-wrap gap-3 p-6">
          <RouterLink
            v-for="(tag, index) in tags"
            :key="tag.id"
            :to="`/tag/${tag.slug}`"
            class="tag-pill"
            :style="{ background: tagColor(index) }"
          >
            🔖 {{ tag.name }}
            <span class="text-xs opacity-85">({{ tag.articleCount }})</span>
          </RouterLink>
        </div>
      </div>
    </div>
  </div>
</template>
