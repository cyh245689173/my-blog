<script setup lang="ts">
import { computed, ref } from 'vue'
import { fetchAdminMedia, uploadImage } from '@/api/admin'
import type { MediaVO } from '@/api/types'
import PixelButton from '@/components/pixel/PixelButton.vue'
import PixelModal from '@/components/pixel/PixelModal.vue'
import { toast } from '@/utils/toast'

/** 朋友圈动态图片（多图，最多 max 张） */
const props = withDefaults(defineProps<{ modelValue: string[]; max?: number }>(), { max: 9 })
const emit = defineEmits<{ 'update:modelValue': [value: string[]] }>()

const MAX_SIZE = 5 * 1024 * 1024
const ALLOWED_EXTENSIONS = ['png', 'jpg', 'jpeg', 'webp', 'gif']

const fileInput = ref<HTMLInputElement | null>(null)
const uploading = ref(false)

const remaining = computed(() => props.max - props.modelValue.length)

function updateImages(value: string[]): void {
  emit('update:modelValue', value)
}

function removeAt(index: number): void {
  updateImages(props.modelValue.filter((_, i) => i !== index))
}

function isValidFile(file: File): boolean {
  const dot = file.name.lastIndexOf('.')
  const extension = dot >= 0 ? file.name.slice(dot + 1).toLowerCase() : ''
  if (!ALLOWED_EXTENSIONS.includes(extension)) {
    toast(`「${file.name}」不是支持的图片格式（png / jpg / jpeg / webp / gif）`, 'error')
    return false
  }
  if (file.size > MAX_SIZE) {
    toast(`「${file.name}」超过 5MB 大小限制`, 'error')
    return false
  }
  return true
}

async function onFileChange(event: Event): Promise<void> {
  const input = event.target as HTMLInputElement
  const files = Array.from(input.files ?? [])
  // 清空 value，允许重复选择同一文件
  input.value = ''
  if (files.length === 0 || uploading.value) {
    return
  }
  const available = remaining.value
  if (files.length > available) {
    toast(`最多还能添加 ${available} 张图片`, 'error')
    return
  }
  const valid = files.filter(isValidFile)
  if (valid.length === 0) {
    return
  }
  if (valid.length > available) {
    toast(`最多还能添加 ${available} 张图片`, 'error')
    return
  }
  uploading.value = true
  const uploaded: string[] = []
  try {
    // 逐个顺序上传，保证顺序稳定
    for (const file of valid) {
      const result = await uploadImage(file)
      uploaded.push(result.url)
    }
    updateImages([...props.modelValue, ...uploaded])
    toast(`已上传 ${uploaded.length} 张图片`, 'success')
  } catch (error) {
    toast(error instanceof Error ? error.message : '上传失败，请稍后重试', 'error')
  } finally {
    uploading.value = false
  }
}

// ==================== 从媒体库多选 ====================
const pickerOpen = ref(false)
const pickerLoading = ref(false)
const mediaList = ref<MediaVO[]>([])
const selectedUrls = ref<string[]>([])

async function openPicker(): Promise<void> {
  selectedUrls.value = []
  pickerOpen.value = true
  pickerLoading.value = true
  try {
    const result = await fetchAdminMedia({ page: 1, size: 24 })
    mediaList.value = result.list
  } catch (error) {
    toast(error instanceof Error ? error.message : '媒体库加载失败', 'error')
  } finally {
    pickerLoading.value = false
  }
}

function toggleSelect(media: MediaVO): void {
  const index = selectedUrls.value.indexOf(media.url)
  if (index >= 0) {
    selectedUrls.value = selectedUrls.value.filter((_, i) => i !== index)
  } else if (selectedUrls.value.length + props.modelValue.length >= props.max) {
    toast(`最多只能添加 ${props.max} 张图片`, 'error')
  } else {
    selectedUrls.value = [...selectedUrls.value, media.url]
  }
}

function confirmPick(): void {
  if (selectedUrls.value.length > 0) {
    updateImages([...props.modelValue, ...selectedUrls.value])
  }
  pickerOpen.value = false
}
</script>

<template>
  <div class="space-y-3">
    <div v-if="modelValue.length > 0" class="grid grid-cols-3 gap-2 sm:grid-cols-4">
      <div v-for="(url, index) in modelValue" :key="`${url}-${index}`" class="relative aspect-square">
        <img :src="url" :alt="`图片 ${index + 1}`" class="h-full w-full rounded-lg border border-pixel-border object-cover" />
        <button
          type="button"
          class="absolute -right-2 -top-2 flex h-6 w-6 items-center justify-center rounded-full bg-[color:var(--lightRed)] text-xs font-bold text-white shadow hover:opacity-80"
          :aria-label="`移除图片 ${index + 1}`"
          @click="removeAt(index)"
        >
          ✕
        </button>
      </div>
    </div>

    <div class="flex flex-wrap items-center gap-3">
      <input
        ref="fileInput"
        type="file"
        accept="image/png,image/jpeg,image/webp,image/gif"
        multiple
        class="hidden"
        @change="onFileChange"
      />
      <PixelButton
        size="sm"
        variant="ghost"
        :loading="uploading"
        :disabled="remaining <= 0"
        @click="fileInput?.click()"
      >
        ➕ 上传图片
      </PixelButton>
      <PixelButton size="sm" variant="ghost" :disabled="remaining <= 0" @click="openPicker">
        📁 从媒体库选择
      </PixelButton>
      <span class="text-xs text-pixel-muted">
        {{ modelValue.length }}/{{ max }} 张 · png / jpg / jpeg / webp / gif，≤ 5MB
      </span>
    </div>

    <!-- 媒体库多选弹窗 -->
    <PixelModal v-model:open="pickerOpen" title="从媒体库选择（可多选）" width="720px">
      <div v-if="pickerLoading" class="py-10 text-center text-sm text-[color:var(--greyFont)]">
        加载中…
      </div>
      <div
        v-else-if="mediaList.length === 0"
        class="py-10 text-center text-sm text-[color:var(--greyFont)]"
      >
        媒体库为空，先上传一张图片吧。
      </div>
      <div v-else class="media-grid">
        <button
          v-for="media in mediaList"
          :key="media.id"
          type="button"
          class="media-cell relative"
          :class="selectedUrls.includes(media.url) ? 'ring-2 ring-[color:var(--lightGreen)]' : ''"
          :title="media.originalName"
          @click="toggleSelect(media)"
        >
          <img :src="media.url" :alt="media.originalName" loading="lazy" />
          <span
            v-if="selectedUrls.includes(media.url)"
            class="absolute right-1.5 top-1.5 flex h-5 w-5 items-center justify-center rounded-full bg-[color:var(--lightGreen)] text-xs font-bold text-white"
          >
            ✓
          </span>
        </button>
      </div>
      <template #footer>
        <span class="mr-auto text-xs text-[color:var(--greyFont)]">已选 {{ selectedUrls.length }} 张</span>
        <PixelButton variant="ghost" size="sm" @click="pickerOpen = false">取消</PixelButton>
        <PixelButton size="sm" @click="confirmPick">确定添加</PixelButton>
      </template>
    </PixelModal>
  </div>
</template>
