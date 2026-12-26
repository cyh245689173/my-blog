<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { fetchPhotos } from '@/api/photo'
import type { PhotoVO } from '@/api/types'
import ImageLightbox from '@/components/ImageLightbox.vue'
import PageHero from '@/components/PageHero.vue'
import { formatDate } from '@/utils/format'
import { toast } from '@/utils/toast'

const photos = ref<PhotoVO[]>([])
const loading = ref(true)
const lightboxIndex = ref<number | null>(null)

const lightboxImages = computed(() =>
  photos.value.map((photo) => ({
    src: photo.url,
    title: [photo.title, photo.location, photo.shotAt ? formatDate(photo.shotAt) : '']
      .filter((part) => !!part)
      .join(' · '),
  })),
)

onMounted(async () => {
  try {
    photos.value = await fetchPhotos()
  } catch (error) {
    toast(error instanceof Error ? error.message : '照片加载失败', 'error')
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div>
    <PageHero title="照片" :subtitle="loading ? '正在加载…' : `共 ${photos.length} 张`" />

    <div class="page-body">
      <div class="page-container-wide">
        <p v-if="loading" class="empty-card">加载中…</p>
        <p v-else-if="photos.length === 0" class="empty-card">
          还没有上传照片，去后台「照片管理」添加第一张吧。
        </p>
        <div v-else class="photo-masonry">
          <figure
            v-for="(photo, index) in photos"
            :key="photo.id"
            class="photo-item"
            @click="lightboxIndex = index"
          >
            <img :src="photo.url" :alt="photo.title" loading="lazy" />
            <figcaption>
              <p class="photo-title">{{ photo.title }}</p>
              <p class="photo-meta">
                <span v-if="photo.location">📍 {{ photo.location }}</span>
                <span v-if="photo.shotAt">📅 {{ formatDate(photo.shotAt) }}</span>
              </p>
            </figcaption>
          </figure>
        </div>
      </div>
    </div>

    <ImageLightbox v-model="lightboxIndex" :images="lightboxImages" />
  </div>
</template>
