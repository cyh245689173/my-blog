<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import {
  createAdminMoment,
  deleteAdminMoment,
  fetchAdminMoments,
  updateAdminMoment,
} from '@/api/admin'
import type { MomentSaveRequest, MomentVO } from '@/api/types'
import MultiImageUploader from '@/components/MultiImageUploader.vue'
import PixelButton from '@/components/pixel/PixelButton.vue'
import PixelInput from '@/components/pixel/PixelInput.vue'
import PixelModal from '@/components/pixel/PixelModal.vue'
import PixelPagination from '@/components/pixel/PixelPagination.vue'
import { formatDate } from '@/utils/format'
import { toast } from '@/utils/toast'

const PAGE_SIZE = 10
const MAX_IMAGES = 9

const items = ref<MomentVO[]>([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)

const modalOpen = ref(false)
const editing = ref<MomentVO | null>(null)
const saving = ref(false)
const formError = ref('')
const form = reactive({ content: '', location: '', images: [] as string[] })

const deleteTarget = ref<MomentVO | null>(null)
const deleting = ref(false)

async function load(): Promise<void> {
  loading.value = true
  try {
    const result = await fetchAdminMoments({ page: page.value, size: PAGE_SIZE })
    items.value = result.list
    total.value = result.total
  } catch (error) {
    toast(error instanceof Error ? error.message : '动态加载失败', 'error')
  } finally {
    loading.value = false
  }
}

function onPageChange(next: number): void {
  page.value = next
  void load()
}

function openCreate(): void {
  editing.value = null
  Object.assign(form, { content: '', location: '', images: [] })
  formError.value = ''
  modalOpen.value = true
}

function openEdit(item: MomentVO): void {
  editing.value = item
  Object.assign(form, {
    content: item.content ?? '',
    location: item.location ?? '',
    images: [...(item.images ?? [])],
  })
  formError.value = ''
  modalOpen.value = true
}

async function handleSave(): Promise<void> {
  if (saving.value) {
    return
  }
  if (!form.content.trim() && form.images.length === 0) {
    formError.value = '写点什么或配张图吧（文字与图片至少填写一项）'
    return
  }
  saving.value = true
  formError.value = ''
  try {
    const payload: MomentSaveRequest = {
      content: form.content.trim() || undefined,
      location: form.location.trim() || undefined,
      images: form.images.length > 0 ? form.images : undefined,
    }
    if (editing.value) {
      await updateAdminMoment(editing.value.id, payload)
      toast('动态已更新', 'success')
    } else {
      await createAdminMoment(payload)
      toast('动态已发布', 'success')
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
    await deleteAdminMoment(deleteTarget.value.id)
    toast('动态已删除', 'success')
    deleteTarget.value = null
    // 删掉当前页最后一条时回退一页
    if (items.value.length === 1 && page.value > 1) {
      page.value -= 1
    }
    await load()
  } catch (error) {
    toast(error instanceof Error ? error.message : '删除失败', 'error')
    deleteTarget.value = null
  } finally {
    deleting.value = false
  }
}

/** 列表缩略：仅展示前 3 张 + 剩余数量 */
function previewImages(item: MomentVO): { list: string[]; more: number } {
  const images = item.images ?? []
  return { list: images.slice(0, 3), more: Math.max(0, images.length - 3) }
}

function summary(item: MomentVO): string {
  const text = (item.content ?? '').trim()
  if (text) {
    return text.length > 60 ? `${text.slice(0, 60)}…` : text
  }
  return '[图片动态]'
}

onMounted(() => void load())
</script>

<template>
  <div class="space-y-6">
    <div class="flex flex-wrap items-center justify-between gap-4">
      <h2 class="text-lg font-semibold text-[color:var(--fontColor)]">朋友圈管理</h2>
      <PixelButton size="sm" @click="openCreate">➕ 发布动态</PixelButton>
    </div>

    <div v-if="loading" class="empty-card">加载中…</div>
    <div v-else-if="items.length === 0" class="empty-card">
      还没有动态，点击右上角「发布动态」写下第一条吧。
    </div>

    <div v-else class="space-y-4">
      <div v-for="item in items" :key="item.id" class="pixel-panel flex gap-4 p-4">
        <div class="flex min-w-0 flex-1 flex-col justify-between gap-3">
          <div class="space-y-1.5">
            <p class="break-words text-sm leading-relaxed text-[color:var(--fontColor)]">
              {{ summary(item) }}
            </p>
            <p class="truncate text-xs text-[color:var(--greyFont)]">
              <span v-if="item.location">📍 {{ item.location }} · </span>
              {{ formatDate(item.createdAt, true) }}
              <span v-if="(item.images ?? []).length > 0"> · 🖼 {{ item.images!.length }} 张</span>
            </p>
          </div>
          <div class="flex gap-2">
            <PixelButton size="sm" variant="ghost" @click="openEdit(item)">编辑</PixelButton>
            <PixelButton size="sm" variant="danger" @click="deleteTarget = item">删除</PixelButton>
          </div>
        </div>

        <div v-if="previewImages(item).list.length > 0" class="flex shrink-0 gap-1.5 self-center">
          <img
            v-for="src in previewImages(item).list"
            :key="src"
            :src="src"
            alt="动态图片缩略"
            loading="lazy"
            class="h-16 w-16 rounded-lg border border-pixel-border object-cover"
          />
          <span
            v-if="previewImages(item).more > 0"
            class="flex h-16 w-16 items-center justify-center rounded-lg border border-pixel-border bg-[#f8f8f8] text-xs text-[color:var(--greyFont)]"
          >
            +{{ previewImages(item).more }}
          </span>
        </div>
      </div>

      <PixelPagination :page="page" :total="total" :size="PAGE_SIZE" @change="onPageChange" />
    </div>

    <!-- 发布 / 编辑动态 -->
    <PixelModal v-model:open="modalOpen" :title="editing ? '编辑动态' : '发布动态'" width="640px">
      <form class="space-y-4" novalidate @submit.prevent="handleSave">
        <label class="block">
          <span class="mb-1.5 block text-sm font-medium text-[color:var(--maxGreyFont)]">
            想说的话（可选，与图片至少填一项）
          </span>
          <textarea
            v-model="form.content"
            rows="4"
            :maxlength="2000"
            placeholder="分享此刻的心情…"
            class="w-full resize-none rounded-lg border border-[#e3e3e3] bg-white px-3.5 py-2.5 text-sm leading-relaxed text-[color:var(--fontColor)] outline-none focus:border-[color:var(--lightGreen)]"
          />
          <span class="mt-1 block text-right text-xs text-[color:var(--greyFont)]">
            {{ form.content.length }}/2000
          </span>
        </label>

        <div>
          <span class="mb-1.5 block text-sm font-medium text-[color:var(--maxGreyFont)]">
            图片（可选，最多 {{ MAX_IMAGES }} 张）
          </span>
          <MultiImageUploader v-model="form.images" :max="MAX_IMAGES" />
        </div>

        <PixelInput v-model="form.location" label="位置（可选）" :maxlength="100" placeholder="如：杭州 · 西湖" />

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
        <PixelButton size="sm" :loading="saving" @click="handleSave">
          {{ editing ? '保存修改' : '发布' }}
        </PixelButton>
      </template>
    </PixelModal>

    <!-- 删除确认 -->
    <PixelModal
      :open="deleteTarget !== null"
      title="删除动态"
      @update:open="(open) => { if (!open) deleteTarget = null }"
    >
      <p class="text-sm text-[color:var(--maxGreyFont)]">
        确定删除这条动态吗？删除后前台朋友圈将不再展示（图片文件仍保留在媒体库）。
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
