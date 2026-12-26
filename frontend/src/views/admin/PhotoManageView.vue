<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import {
  createAdminPhoto,
  deleteAdminPhoto,
  fetchAdminPhotos,
  updateAdminPhoto,
} from '@/api/admin'
import type { PhotoSaveRequest, PhotoVO } from '@/api/types'
import CoverUploader from '@/components/CoverUploader.vue'
import PixelButton from '@/components/pixel/PixelButton.vue'
import PixelInput from '@/components/pixel/PixelInput.vue'
import PixelModal from '@/components/pixel/PixelModal.vue'
import { formatDate } from '@/utils/format'
import { toast } from '@/utils/toast'

const items = ref<PhotoVO[]>([])
const loading = ref(false)

const modalOpen = ref(false)
const editing = ref<PhotoVO | null>(null)
const saving = ref(false)
const formError = ref('')
const form = reactive({ url: '', title: '', location: '', shotAt: '', description: '', sort: '0' })

const deleteTarget = ref<PhotoVO | null>(null)
const deleting = ref(false)

async function load(): Promise<void> {
  loading.value = true
  try {
    items.value = await fetchAdminPhotos()
  } catch (error) {
    toast(error instanceof Error ? error.message : '照片加载失败', 'error')
  } finally {
    loading.value = false
  }
}

function openCreate(): void {
  editing.value = null
  Object.assign(form, { url: '', title: '', location: '', shotAt: '', description: '', sort: '0' })
  formError.value = ''
  modalOpen.value = true
}

function openEdit(item: PhotoVO): void {
  editing.value = item
  Object.assign(form, {
    url: item.url,
    title: item.title,
    location: item.location ?? '',
    shotAt: item.shotAt ?? '',
    description: item.description ?? '',
    sort: String(item.sort),
  })
  formError.value = ''
  modalOpen.value = true
}

async function handleSave(): Promise<void> {
  if (saving.value) {
    return
  }
  if (!form.url.trim()) {
    formError.value = '请上传照片或填写图片地址'
    return
  }
  if (!form.title.trim()) {
    formError.value = '标题不能为空'
    return
  }
  saving.value = true
  formError.value = ''
  try {
    const payload: PhotoSaveRequest = {
      title: form.title.trim(),
      url: form.url.trim(),
      location: form.location.trim() || undefined,
      description: form.description.trim() || undefined,
      shotAt: form.shotAt || null,
      sort: Number(form.sort) || 0,
    }
    if (editing.value) {
      await updateAdminPhoto(editing.value.id, payload)
      toast('照片已更新', 'success')
    } else {
      await createAdminPhoto(payload)
      toast('照片已添加', 'success')
    }
    modalOpen.value = false
    await load()
  } catch (error) {
    formError.value = error instanceof Error ? error.message : '保存失败'
  } finally {
    saving.value = false
  }
}

async function confirmDelete(): Promise<void> {
  if (!deleteTarget.value || deleting.value) {
    return
  }
  deleting.value = true
  try {
    await deleteAdminPhoto(deleteTarget.value.id)
    toast('照片已删除', 'success')
    deleteTarget.value = null
    await load()
  } catch (error) {
    toast(error instanceof Error ? error.message : '删除失败', 'error')
    deleteTarget.value = null
  } finally {
    deleting.value = false
  }
}

onMounted(() => void load())
</script>

<template>
  <div class="space-y-6">
    <div class="flex flex-wrap items-center justify-between gap-4">
      <h2 class="text-lg font-semibold text-[color:var(--fontColor)]">照片管理</h2>
      <PixelButton size="sm" @click="openCreate">➕ 添加照片</PixelButton>
    </div>

    <div v-if="loading" class="empty-card">加载中…</div>
    <div v-else-if="items.length === 0" class="empty-card">
      还没有照片，点击右上角「添加照片」。
    </div>
    <div v-else class="grid gap-5 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
      <div v-for="item in items" :key="item.id" class="pixel-panel overflow-hidden">
        <div class="media-thumb">
          <img :src="item.url" :alt="item.title" loading="lazy" />
        </div>
        <div class="space-y-2 p-3">
          <p class="truncate text-sm font-medium text-[color:var(--fontColor)]" :title="item.title">
            {{ item.title }}
          </p>
          <p class="truncate text-xs text-[color:var(--greyFont)]">
            <span v-if="item.location">📍 {{ item.location }} · </span>
            <span v-if="item.shotAt">📅 {{ formatDate(item.shotAt) }} · </span>
            排序 {{ item.sort }}
          </p>
          <div class="flex gap-2">
            <PixelButton size="sm" variant="ghost" @click="openEdit(item)">编辑</PixelButton>
            <PixelButton size="sm" variant="danger" @click="deleteTarget = item">删除</PixelButton>
          </div>
        </div>
      </div>
    </div>

    <!-- 新增 / 编辑照片 -->
    <PixelModal v-model:open="modalOpen" :title="editing ? '编辑照片' : '添加照片'" width="560px">
      <form class="space-y-4" novalidate @submit.prevent="handleSave">
        <CoverUploader v-model="form.url" label="照片" />
        <div class="grid gap-4 md:grid-cols-2">
          <PixelInput v-model="form.title" label="标题" :maxlength="100" placeholder="如：西湖日落" />
          <PixelInput
            v-model="form.location"
            label="拍摄地点（可选）"
            :maxlength="100"
            placeholder="如：杭州"
          />
        </div>
        <div class="grid gap-4 md:grid-cols-2">
          <label class="block">
            <span class="mb-1.5 block text-sm font-medium text-[color:var(--maxGreyFont)]">
              拍摄日期（可选）
            </span>
            <input
              v-model="form.shotAt"
              type="date"
              class="w-full rounded-lg border border-[#e3e3e3] bg-white px-3.5 py-2.5 text-sm text-[color:var(--fontColor)] outline-none focus:border-[color:var(--lightGreen)]"
            />
          </label>
          <PixelInput v-model="form.sort" label="排序（越小越靠前）" type="number" />
        </div>
        <PixelInput
          v-model="form.description"
          label="描述（可选）"
          as="textarea"
          :rows="2"
          :maxlength="255"
        />

        <p
          v-if="formError"
          class="rounded-lg bg-[#fff1f0] px-3 py-2 text-sm text-[color:var(--lightRed)]"
          role="alert"
        >
          {{ formError }}
        </p>
      </form>
      <template #footer>
        <PixelButton variant="ghost" size="sm" @click="modalOpen = false">取消</PixelButton>
        <PixelButton size="sm" :loading="saving" @click="handleSave">保存</PixelButton>
      </template>
    </PixelModal>

    <!-- 删除确认 -->
    <PixelModal
      :open="deleteTarget !== null"
      title="删除照片"
      @update:open="(open) => { if (!open) deleteTarget = null }"
    >
      <p class="text-sm text-[color:var(--maxGreyFont)]">
        确定删除照片「{{ deleteTarget?.title }}」吗？删除后前台照片墙将不再展示（图片文件仍保留在媒体库）。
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
