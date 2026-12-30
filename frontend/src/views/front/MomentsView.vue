<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { fetchMoments } from '@/api/moment'
import type { MomentVO } from '@/api/types'
import ImageLightbox from '@/components/ImageLightbox.vue'
import PageHero from '@/components/PageHero.vue'
import { useSettingsStore } from '@/stores/settings'
import { formatDate, formatRelativeTime } from '@/utils/format'
import { toast } from '@/utils/toast'

const PAGE_SIZE = 10

const settingsStore = useSettingsStore()

const moments = ref<MomentVO[]>([])
const page = ref(0)
const total = ref(0)
const initialLoading = ref(true)
const loadingMore = ref(false)
const loadError = ref('')

const hasMore = computed(() => moments.value.length < total.value)

/** 灯箱：把所有动态的图片平铺成一张大列表，可跨动态左右切换 */
const lightboxIndex = ref<number | null>(null)
const lightboxImages = computed(() =>
  moments.value.flatMap((moment) =>
    (moment.images ?? []).map((src) => ({
      src,
      title: [moment.location, formatDate(moment.createdAt, true)].filter((part) => !!part).join(' · '),
    })),
  ),
)

function openLightbox(moment: MomentVO, imageIndex: number): void {
  let offset = 0
  for (const item of moments.value) {
    if (item.id === moment.id) {
      lightboxIndex.value = offset + imageIndex
      return
    }
    offset += (item.images ?? []).length
  }
}

async function loadPage(next: number): Promise<void> {
  if (next === 1) {
    initialLoading.value = true
  } else {
    loadingMore.value = true
  }
  loadError.value = ''
  try {
    const result = await fetchMoments({ page: next, size: PAGE_SIZE })
    moments.value = next === 1 ? result.list : [...moments.value, ...result.list]
    total.value = result.total
    page.value = next
  } catch (error) {
    loadError.value = error instanceof Error ? error.message : '动态加载失败'
    toast(loadError.value, 'error')
  } finally {
    initialLoading.value = false
    loadingMore.value = false
  }
}

function loadMore(): void {
  if (loadingMore.value || initialLoading.value || !hasMore.value) {
    return
  }
  void loadPage(page.value + 1)
}

// ===== 滚动到底自动加载下一页 =====
let observer: IntersectionObserver | null = null
const sentinel = ref<HTMLDivElement | null>(null)

onMounted(async () => {
  observer = new IntersectionObserver(
    (entries) => {
      if (entries.some((entry) => entry.isIntersecting)) {
        loadMore()
      }
    },
    { rootMargin: '200px' },
  )
  if (sentinel.value) {
    observer.observe(sentinel.value)
  }
  await loadPage(1)
})

onBeforeUnmount(() => {
  observer?.disconnect()
  observer = null
})
</script>

<template>
  <div>
    <PageHero
      title="朋友圈"
      :subtitle="initialLoading ? '正在加载…' : `共 ${total} 条动态 · 记录生活的碎碎念`"
    />

    <div class="page-body">
      <div class="moment-container">
        <p v-if="initialLoading" class="empty-card">加载中…</p>
        <p v-else-if="moments.length === 0" class="empty-card">
          还没有动态，去后台「朋友圈管理」发布第一条吧。
        </p>

        <ol v-else class="moment-timeline" aria-label="动态时间轴">
          <li v-for="moment in moments" :key="moment.id" class="moment-item">
            <!-- 时间轴轨道：圆点 + 竖线 -->
            <div class="moment-rail" aria-hidden="true">
              <span class="moment-dot" />
            </div>

            <article class="moment-card shadow-box">
              <header class="moment-head">
                <!-- 博主头像：站点设置配置了头像则显示图片，否则回退为站点名首字（与首页侧栏一致） -->
                <img
                  v-if="settingsStore.avatar"
                  :src="settingsStore.avatar"
                  :alt="moment.author || settingsStore.siteName"
                  class="moment-avatar-img"
                />
                <span v-else class="moment-avatar" aria-hidden="true">
                  {{ (moment.author || settingsStore.siteName).slice(0, 1) }}
                </span>
                <div class="min-w-0">
                  <!-- 作者名：博主昵称（昵称未设置时回退站点名） -->
                  <p class="moment-author">{{ moment.author || settingsStore.siteName }}</p>
                  <p class="moment-time">
                    <time :datetime="moment.createdAt">{{ formatRelativeTime(moment.createdAt) }}</time>
                    <span> · {{ formatDate(moment.createdAt, true) }}</span>
                  </p>
                </div>
              </header>

              <p v-if="moment.content" class="moment-content">{{ moment.content }}</p>

              <div
                v-if="moment.images && moment.images.length > 0"
                class="moment-grid"
                :class="`count-${Math.min(moment.images.length, 9)}`"
              >
                <img
                  v-for="(src, index) in moment.images"
                  :key="src"
                  :src="src"
                  :alt="`${settingsStore.siteName} 的动态图片 ${index + 1}`"
                  loading="lazy"
                  @click="openLightbox(moment, index)"
                />
              </div>

              <footer v-if="moment.location" class="moment-location">📍 {{ moment.location }}</footer>
            </article>
          </li>
        </ol>

        <!-- 底部哨兵：加载更多 / 到底提示 -->
        <div ref="sentinel" class="moment-load" aria-live="polite">
          <span v-if="loadError" class="text-[color:var(--lightRed)]">
            {{ loadError }}
            <button type="button" class="underline" @click="loadMore">重试</button>
          </span>
          <span v-else-if="loadingMore">正在加载更多…</span>
          <span v-else-if="!hasMore && moments.length > 0">—— 已经到底啦 ——</span>
        </div>
      </div>
    </div>

    <ImageLightbox v-model="lightboxIndex" :images="lightboxImages" />
  </div>
</template>
