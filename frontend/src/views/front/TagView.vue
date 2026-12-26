<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { fetchTags } from '@/api/tag'
import ArticleListPanel from '@/components/ArticleListPanel.vue'
import PageHero from '@/components/PageHero.vue'

const route = useRoute()
const slug = computed(() => String(route.params.slug ?? ''))
const tagName = ref('')

async function loadTag(): Promise<void> {
  try {
    const list = await fetchTags()
    const found = list.find((item) => item.slug === slug.value)
    tagName.value = found?.name ?? slug.value
  } catch {
    tagName.value = slug.value
  }
}

onMounted(() => void loadTag())
watch(slug, () => void loadTag())
</script>

<template>
  <div>
    <PageHero :title="`标签：#${tagName || slug}`" />

    <div class="page-body">
      <div class="page-container">
        <ArticleListPanel :tag="slug" />
      </div>
    </div>
  </div>
</template>
