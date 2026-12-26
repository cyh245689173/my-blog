<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import {
  createAdminCategory,
  deleteAdminCategory,
  fetchAdminCategories,
  updateAdminCategory,
} from '@/api/admin'
import type { CategorySaveRequest, CategoryVO } from '@/api/types'
import PixelIcon from '@/components/PixelIcon.vue'
import PixelButton from '@/components/pixel/PixelButton.vue'
import PixelInput from '@/components/pixel/PixelInput.vue'
import PixelModal from '@/components/pixel/PixelModal.vue'
import PixelTag from '@/components/pixel/PixelTag.vue'
import { toast } from '@/utils/toast'

const SLUG_PATTERN = /^[a-z0-9]+(-[a-z0-9]+)*$/

const items = ref<CategoryVO[]>([])
const loading = ref(false)

const modalOpen = ref(false)
const editing = ref<CategoryVO | null>(null)
const saving = ref(false)
const formError = ref('')
const form = reactive({ name: '', slug: '', description: '', sort: '0' })

const deleteTarget = ref<CategoryVO | null>(null)
const deleting = ref(false)

async function load(): Promise<void> {
  loading.value = true
  try {
    items.value = await fetchAdminCategories()
  } catch (error) {
    toast(error instanceof Error ? error.message : '分类加载失败', 'error')
  } finally {
    loading.value = false
  }
}

function openCreate(): void {
  editing.value = null
  Object.assign(form, { name: '', slug: '', description: '', sort: '0' })
  formError.value = ''
  modalOpen.value = true
}

function openEdit(item: CategoryVO): void {
  editing.value = item
  Object.assign(form, {
    name: item.name,
    slug: item.slug,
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
  const name = form.name.trim()
  const slug = form.slug.trim()
  if (!name || !slug) {
    formError.value = '分类名与 slug 不能为空'
    return
  }
  if (!SLUG_PATTERN.test(slug)) {
    formError.value = 'slug 仅允许小写字母、数字与连字符'
    return
  }
  saving.value = true
  formError.value = ''
  try {
    const payload: CategorySaveRequest = {
      name,
      slug,
      description: form.description.trim() || undefined,
      sort: Number(form.sort) || 0,
    }
    if (editing.value) {
      await updateAdminCategory(editing.value.id, payload)
      toast('分类已更新', 'success')
    } else {
      await createAdminCategory(payload)
      toast('分类已创建', 'success')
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
    await deleteAdminCategory(deleteTarget.value.id)
    toast('分类已删除', 'success')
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
      <h2 class="font-display text-sm text-pixel-primary">分类管理</h2>
      <PixelButton size="sm" @click="openCreate">
        <PixelIcon name="plus" :size="16" />
        新增分类
      </PixelButton>
    </div>

    <div class="pixel-panel overflow-x-auto">
      <div v-if="loading" class="px-4 py-10 text-center text-pixel-muted">加载中…</div>
      <div v-else-if="items.length === 0" class="px-4 py-10 text-center text-pixel-muted">
        暂无分类。
      </div>
      <table v-else class="w-full min-w-[680px] text-left text-sm">
        <thead>
          <tr class="border-b border-[#e8e8e8] text-xs font-medium text-[color:var(--greyFont)]">
            <th class="px-4 py-3">名称</th>
            <th class="px-4 py-3">Slug</th>
            <th class="px-4 py-3">描述</th>
            <th class="px-4 py-3">排序</th>
            <th class="px-4 py-3">文章数</th>
            <th class="px-4 py-3">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in items" :key="item.id" class="border-b border-[#f0f0f0] last:border-b-0">
            <td class="px-4 py-3 font-bold text-pixel-text">{{ item.name }}</td>
            <td class="px-4 py-3 text-pixel-muted">{{ item.slug }}</td>
            <td class="max-w-[220px] px-4 py-3">
              <span class="block truncate text-pixel-muted" :title="item.description ?? ''">
                {{ item.description || '-' }}
              </span>
            </td>
            <td class="px-4 py-3 text-pixel-muted">{{ item.sort }}</td>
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

    <PixelModal v-model:open="modalOpen" :title="editing ? '编辑分类' : '新增分类'">
      <form class="space-y-4" novalidate @submit.prevent="handleSave">
        <PixelInput v-model="form.name" label="分类名" :maxlength="64" placeholder="如：技术" />
        <PixelInput v-model="form.slug" label="Slug" :maxlength="64" placeholder="如：tech" />
        <PixelInput
          v-model="form.description"
          label="描述（可选）"
          as="textarea"
          :rows="2"
          :maxlength="255"
        />
        <PixelInput v-model="form.sort" label="排序（越小越靠前）" type="number" />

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
      title="删除分类"
      @update:open="(open) => { if (!open) deleteTarget = null }"
    >
      <p class="text-sm text-pixel-text">
        确定删除分类「{{ deleteTarget?.name }}」吗？分类下仍有文章时无法删除。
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
