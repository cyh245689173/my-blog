<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { createAdminTag, deleteAdminTag, fetchAdminTags, updateAdminTag } from '@/api/admin'
import type { TagSaveRequest, TagVO } from '@/api/types'
import PixelIcon from '@/components/PixelIcon.vue'
import PixelButton from '@/components/pixel/PixelButton.vue'
import PixelInput from '@/components/pixel/PixelInput.vue'
import PixelModal from '@/components/pixel/PixelModal.vue'
import PixelTag from '@/components/pixel/PixelTag.vue'
import { toast } from '@/utils/toast'

const SLUG_PATTERN = /^[a-z0-9]+(-[a-z0-9]+)*$/

const items = ref<TagVO[]>([])
const loading = ref(false)

const modalOpen = ref(false)
const editing = ref<TagVO | null>(null)
const saving = ref(false)
const formError = ref('')
const form = reactive({ name: '', slug: '' })

const deleteTarget = ref<TagVO | null>(null)
const deleting = ref(false)

async function load(): Promise<void> {
  loading.value = true
  try {
    items.value = await fetchAdminTags()
  } catch (error) {
    toast(error instanceof Error ? error.message : '标签加载失败', 'error')
  } finally {
    loading.value = false
  }
}

function openCreate(): void {
  editing.value = null
  Object.assign(form, { name: '', slug: '' })
  formError.value = ''
  modalOpen.value = true
}

function openEdit(item: TagVO): void {
  editing.value = item
  Object.assign(form, { name: item.name, slug: item.slug })
  formError.value = ''
  modalOpen.value = true
}

async function handleSave(): Promise<void> {
  if (saving.value) {
    return
  }
  const name = form.name.trim()
  const slug = form.slug.trim()
  if (!name || !slug) {
    formError.value = '标签名与 slug 不能为空'
    return
  }
  if (!SLUG_PATTERN.test(slug)) {
    formError.value = 'slug 仅允许小写字母、数字与连字符'
    return
  }
  saving.value = true
  formError.value = ''
  try {
    const payload: TagSaveRequest = { name, slug }
    if (editing.value) {
      await updateAdminTag(editing.value.id, payload)
      toast('标签已更新', 'success')
    } else {
      await createAdminTag(payload)
      toast('标签已创建', 'success')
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
    await deleteAdminTag(deleteTarget.value.id)
    toast('标签已删除', 'success')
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
      <h2 class="font-display text-sm text-pixel-primary">标签管理</h2>
      <PixelButton size="sm" @click="openCreate">
        <PixelIcon name="plus" :size="16" />
        新增标签
      </PixelButton>
    </div>

    <div class="pixel-panel overflow-x-auto">
      <div v-if="loading" class="px-4 py-10 text-center text-pixel-muted">加载中…</div>
      <div v-else-if="items.length === 0" class="px-4 py-10 text-center text-pixel-muted">
        暂无标签。
      </div>
      <table v-else class="w-full min-w-[520px] text-left text-sm">
        <thead>
          <tr class="border-b border-[#e8e8e8] text-xs font-medium text-[color:var(--greyFont)]">
            <th class="px-4 py-3">名称</th>
            <th class="px-4 py-3">Slug</th>
            <th class="px-4 py-3">文章数</th>
            <th class="px-4 py-3">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in items" :key="item.id" class="border-b border-[#f0f0f0] last:border-b-0">
            <td class="px-4 py-3 font-bold text-pixel-text">{{ item.name }}</td>
            <td class="px-4 py-3 text-pixel-muted">{{ item.slug }}</td>
            <td class="px-4 py-3">
              <PixelTag variant="primary">{{ item.articleCount }} 篇</PixelTag>
            </td>
            <td class="px-4 py-3">
              <div class="flex gap-2">
                <PixelButton size="sm" variant="ghost" @click="openEdit(item)">
                  <PixelIcon name="edit" :size="16" /> 编辑
                </PixelButton>
                <PixelButton size="sm" variant="danger" @click="deleteTarget = item">
                  <PixelIcon name="trash" :size="16" /> 删除
                </PixelButton>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <PixelModal v-model:open="modalOpen" :title="editing ? '编辑标签' : '新增标签'">
      <form class="space-y-4" novalidate @submit.prevent="handleSave">
        <PixelInput v-model="form.name" label="标签名" :maxlength="64" placeholder="如：Java" />
        <PixelInput v-model="form.slug" label="Slug" :maxlength="64" placeholder="如：java" />

        <p
          v-if="formError"
          class="border-2 border-pixel-accent bg-pixel-bg px-3 py-2 text-sm text-pixel-accent"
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

    <PixelModal
      :open="deleteTarget !== null"
      title="删除标签"
      @update:open="(open) => { if (!open) deleteTarget = null }"
    >
      <p class="text-sm text-pixel-text">
        确定删除标签「{{ deleteTarget?.name }}」吗？删除后会自动解除与文章的关联。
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
