<script setup lang="ts">
import { ref } from 'vue'
import { fetchAdminMedia, uploadImage } from '@/api/admin'
import type { MediaVO } from '@/api/types'
import PixelIcon from '@/components/PixelIcon.vue'
import PixelButton from '@/components/pixel/PixelButton.vue'
import PixelInput from '@/components/pixel/PixelInput.vue'
import PixelModal from '@/components/pixel/PixelModal.vue'
import { toast } from '@/utils/toast'

withDefaults(defineProps<{ modelValue: string; label?: string }>(), { label: '封面图' })
const emit = defineEmits<{ 'update:modelValue': [value: string] }>()

const MAX_SIZE = 5 * 1024 * 1024
const ALLOWED_EXTENSIONS = ['png', 'jpg', 'jpeg', 'webp', 'gif']

const fileInput = ref<HTMLInputElement | null>(null)
const uploading = ref(false)

function chooseFile(): void {
  fileInput.value?.click()
}

async function onFileChange(event: Event): Promise<void> {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  // 清空 value，允许重复选择同一文件
  input.value = ''
  if (!file) {
    return
  }
  const dot = file.name.lastIndexOf('.')
  const extension = dot >= 0 ? file.name.slice(dot + 1).toLowerCase() : ''
  if (!ALLOWED_EXTENSIONS.includes(extension)) {
    toast('仅支持 png / jpg / jpeg / webp / gif 图片', 'error')
    return
  }
  if (file.size > MAX_SIZE) {
    toast('图片大小不能超过 5MB', 'error')
    return
  }
  uploading.value = true
  try {
    const result = await uploadImage(file)
    emit('update:modelValue', result.url)
    toast('图片上传成功', 'success')
  } catch (error) {
    toast(error instanceof Error ? error.message : '上传失败，请稍后重试', 'error')
  } finally {
    uploading.value = false
  }
}

// ==================== 从媒体库选择 ====================
const pickerOpen = ref(false)
const pickerLoading = ref(false)
const mediaList = ref<MediaVO[]>([])

async function openPicker(): Promise<void> {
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

function pickMedia(media: MediaVO): void {
  emit('update:modelValue', media.url)
  pickerOpen.value = false
}
</script>

<template>
  <div class="space-y-3">
    <PixelInput
      :model-value="modelValue"
      :label="label"
      placeholder="/uploads/... 或 https://...，也可点击下方按钮上传"
      :maxlength="500"
      @update:model-value="(value) => emit('update:modelValue', value)"
    />

    <div class="flex flex-wrap items-center gap-3">
      <input
        ref="fileInput"
        type="file"
        accept="image/png,image/jpeg,image/webp,image/gif"
        class="hidden"
        @change="onFileChange"
      />
      <PixelButton size="sm" variant="ghost" :loading="uploading" @click="chooseFile">
        <PixelIcon name="plus" :size="16" /> 上传图片
      </PixelButton>
      <PixelButton size="sm" variant="ghost" @click="openPicker">
        <PixelIcon name="folder" :size="16" /> 从媒体库选择
      </PixelButton>
      <PixelButton
        v-if="modelValue"
        size="sm"
        variant="danger"
        @click="emit('update:modelValue', '')"
      >
        清除
      </PixelButton>
      <span class="text-xs text-pixel-muted">支持 png / jpg / jpeg / webp / gif，≤ 5MB</span>
    </div>

    <img
      v-if="modelValue"
      :src="modelValue"
      alt="预览"
      class="h-36 w-full max-w-sm border border-pixel-border object-cover"
    />

    <!-- 媒体库选择弹窗 -->
    <PixelModal v-model:open="pickerOpen" title="从媒体库选择" width="720px">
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
          class="media-cell"
          :title="media.originalName"
          @click="pickMedia(media)"
        >
          <img :src="media.url" :alt="media.originalName" loading="lazy" />
        </button>
      </div>
    </PixelModal>
  </div>
</template>
