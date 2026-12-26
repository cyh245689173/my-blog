<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { fetchCategories } from '@/api/category'
import ArticleListPanel from '@/components/ArticleListPanel.vue'
import PageHero from '@/components/PageHero.vue'

const route = useRoute()
const slug = computed(() => String(route.params.slug ?? ''))

const categoryName = ref('')
const categoryDescription = ref('')

async function loadCategory(): Promise<void> {
  try {
    const list = await fetchCategories()
    const found = list.find((item) => item.slug === slug.value)
    categoryName.value = found?.name ?? slug.value
    categoryDescription.value = found?.description ?? ''
  } catch {
    categoryName.value = slug.value
    categoryDescription.value = ''
  }
}

onMounted(() => void loadCategory())
watch(slug, () => void loadCategory())
</script>

<template>
  <div>
    <PageHero :title="`分类：${categoryName || slug}`" :subtitle="categoryDescription || undefined" />

    <div class="page-body">
      <div class="page-container">
        <ArticleListPanel :category="slug" />
      </div>
    </div>
  </div>
</template>
