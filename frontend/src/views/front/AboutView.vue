<script setup lang="ts">
import { computed, onMounted } from 'vue'
import MarkdownView from '@/components/MarkdownView.vue'
import PageHero from '@/components/PageHero.vue'
import { useSettingsStore } from '@/stores/settings'
import { renderMarkdownToSafeHtml } from '@/utils/markdown'

const settingsStore = useSettingsStore()

const html = computed(() => renderMarkdownToSafeHtml(settingsStore.aboutMd || ''))

onMounted(() => {
  void settingsStore.load()
})
</script>

<template>
  <div>
    <PageHero title="关于" :subtitle="settingsStore.siteSubtitle || undefined" />

    <div class="page-body">
      <div class="page-container">
        <div class="pixel-panel p-5 md:p-9">
          <MarkdownView v-if="html" :html="html" />
          <p v-else class="py-6 text-center text-[color:var(--greyFont)]">
            站长还没有填写关于页内容，可以在后台「站点设置」中编辑。
          </p>
        </div>
      </div>
    </div>
  </div>
</template>
