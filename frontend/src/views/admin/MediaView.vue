<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { deleteAdminMedia, fetchAdminMedia, uploadImage } from '@/api/admin'
import type { MediaVO } from '@/api/types'
import PixelButton from '@/components/pixel/PixelButton.vue'
import PixelModal from '@/components/pixel/PixelModal.vue'
import PixelPagination from '@/components/pixel/PixelPagination.vue'
import { formatDate } from '@/utils/format'
import { toast } from '@/utils/toast'

const pageSize = 12

const items = ref<MediaVO[]>([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)
const uploading = ref(false)
const fileInput = ref<HTMLInputElement | null>(null)
const deleteTarget = ref<MediaVO | null>(null)
const deleting = ref(false)

async function load(): Promise<void> {
  loading.value = true
  try {
    const result = await fetchAdminMedia({ page: page.value, size: pageSize })
    items.value = result.list
    total.value = result.total
    const maxPage = Math.max(1, Math.ceil(result.total / pageSize))
    if (page.value > maxPage) {
      page.value = maxPage
      void load()
    }
  } catch (error) {
    toast(error instanceof Error ? error.message : '媒体列表加载失败', 'error')
  } finally {
    loading.value = false
  }
}

function onPageChange(next: number): void {
  page.value = next
  void load()
}

function chooseFile(): void {
  fileInput.value?.click()
}

async function onFileChange(event: Event): Promise<void> {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  input.value = ''
  if (!file) {
    return
  }
  uploading.value = true
  try {
    await uploadImage(file)
    toast('上传成功', 'success')
    page.value = 1
    await load()
  } catch (error) {
    toast(error instanceof Error ? error.message : '上传失败，请稍后重试', 'error')
  } finally {
    uploading.value = false
  }
}

async function copyUrl(url: string): Promise<void> {
  try {
    await navigator.clipboard.writeText(url)
    toast('图片地址已复制', 'success')
  } catch {
    toast(`复制失败，地址：${url}`, 'info', 4000)
  }
}

async function confirmDelete(): Promise<void> {
  if (!deleteTarget.value || deleting.value) {
    return
  }
  deleting.value = true
  try {
    await deleteAdminMedia(deleteTarget.value.id)
    toast('已删除', 'success')
    deleteTarget.value = null
    if (items.value.length === 1 && page.value > 1) {
      page.value -= 1
    }
    await load()
  } catch (error) {
    toast(error instanceof Error ? error.message : '删除失败', 'error')
  } finally {
    deleting.value = false
  }
}

function formatSize(size: number): string {
  if (size < 1024) {
    return `${size} B`
  }
  if (size < 1024 * 1024) {
    return `${(size / 1024).toFixed(1)} KB`
  }
  return `${(size / 1024 / 1024).toFixed(2)} MB`
}

onMounted(() => void load())
</script>

<template>
  <div class="space-y-6">
    <div class="flex flex-wrap items-center justify-between gap-4">
      <h2 class="text-lg font-semibold text-[color:var(--fontColor)]">媒体库</h2>
      <div class="flex items-center gap-3">
        <span class="text-xs text-[color:var(--greyFont)]">支持 png / jpg / webp / gif，≤ 5MB</span>
        <input
          ref="fileInput"
          type="file"
          accept="image/png,image/jpeg,image/webp,image/gif"
          class="hidden"
          @change="onFileChange"
        />
        <PixelButton size="sm" :loading="uploading" @click="chooseFile">➕ 上传图片</PixelButton>
      </div>
    </div>

    <div v-if="loading" class="empty-card">加载中…</div>
    <div v-else-if="items.length === 0" class="empty-card">媒体库为空，点击右上角上传第一张图片。</div>
    <div v-else class="grid gap-5 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
      <div v-for="item in items" :key="item.id" class="pixel-panel overflow-hidden">
        <div class="media-thumb">
          <img :src="item.url" :alt="item.originalName" loading="lazy" />
        </div>
        <div class="space-y-2 p-3">
          <p class="truncate text-sm font-medium text-[color:var(--fontColor)]" :title="item.originalName">
            {{ item.originalName }}
          </p>
          <p class="text-xs text-[color:var(--greyFont)]">
            {{ formatSize(item.size) }} · {{ formatDate(item.createdAt) }}
          </p>
          <div class="flex gap-2">
            <PixelButton size="sm" variant="ghost" @click="copyUrl(item.url)">复制地址</PixelButton>
            <PixelButton size="sm" variant="danger" @click="deleteTarget = item">删除</PixelButton>
          </div>
        </div>
      </div>
    </div>

    <PixelPagination :page="page" :total="total" :size="pageSize" @change="onPageChange" />

    <PixelModal
      :open="deleteTarget !== null"
      title="删除图片"
      @update:open="(open) => { if (!open) deleteTarget = null }"
    >
      <p class="text-sm text-[color:var(--maxGreyFont)]">
        确定删除「{{ deleteTarget?.originalName }}」吗？磁盘文件会一并删除；如果它正被用作文章封面或横幅，对应位置将无法显示。
      </p>
      <template #footer>
        <PixelButton variant="ghost" size="sm" @click="deleteTarget = null">取消</PixelButton>
        <PixelButton variant="danger" size="sm" :loading="deleting" @click="confirmDelete">
          确认删除
        </PixelButton>
      </template>
    </PixelModal>
  </div>
</template>
