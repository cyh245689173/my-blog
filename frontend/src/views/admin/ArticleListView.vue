<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  deleteAdminArticle,
  fetchAdminArticles,
  fetchAdminCategories,
  pinAdminArticle,
  unpinAdminArticle,
} from '@/api/admin'
import type { AdminArticleListVO, CategoryVO } from '@/api/types'
import PixelIcon from '@/components/PixelIcon.vue'
import PixelButton from '@/components/pixel/PixelButton.vue'
import PixelInput from '@/components/pixel/PixelInput.vue'
import PixelModal from '@/components/pixel/PixelModal.vue'
import PixelPagination from '@/components/pixel/PixelPagination.vue'
import PixelTag from '@/components/pixel/PixelTag.vue'
import { formatDate } from '@/utils/format'
import { toast } from '@/utils/toast'

const router = useRouter()
const pageSize = 10

const items = ref<AdminArticleListVO[]>([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)
const keywordInput = ref('')
const keyword = ref('')
const status = ref('')
const categoryId = ref('')
const categories = ref<CategoryVO[]>([])
const deleteTarget = ref<AdminArticleListVO | null>(null)
const deleting = ref(false)

let requestSeq = 0

async function load(): Promise<void> {
  const seq = ++requestSeq
  loading.value = true
  try {
    const result = await fetchAdminArticles({
      page: page.value,
      size: pageSize,
      keyword: keyword.value || undefined,
      status: status.value || undefined,
      categoryId: categoryId.value || undefined,
    })
    if (seq !== requestSeq) {
      return
    }
    items.value = result.list
    total.value = result.total
    const maxPage = Math.max(1, Math.ceil(result.total / pageSize))
    if (page.value > maxPage) {
      page.value = maxPage
      void load()
    }
  } catch (error) {
    if (seq !== requestSeq) {
      return
    }
    toast(error instanceof Error ? error.message : '文章列表加载失败', 'error')
  } finally {
    if (seq === requestSeq) {
      loading.value = false
    }
  }
}

function handleSearch(): void {
  keyword.value = keywordInput.value.trim()
  page.value = 1
  void load()
}

function handleStatusChange(): void {
  page.value = 1
  void load()
}

function onPageChange(next: number): void {
  page.value = next
  void load()
}

function tagNames(item: AdminArticleListVO): string {
  return item.tags.length > 0 ? item.tags.map((tag) => tag.name).join('、') : '-'
}

function openDelete(item: AdminArticleListVO): void {
  deleteTarget.value = item
}

const pinning = ref(false)

async function togglePin(item: AdminArticleListVO): Promise<void> {
  if (pinning.value) {
    return
  }
  pinning.value = true
  try {
    if (item.pinned) {
      await unpinAdminArticle(item.id)
      toast('已取消置顶', 'success')
    } else {
      await pinAdminArticle(item.id)
      toast('已置顶，置顶文章将排在最前', 'success')
    }
    await load()
  } catch (error) {
    toast(error instanceof Error ? error.message : '操作失败，请稍后重试', 'error')
  } finally {
    pinning.value = false
  }
}

async function confirmDelete(): Promise<void> {
  if (!deleteTarget.value || deleting.value) {
    return
  }
  deleting.value = true
  try {
    await deleteAdminArticle(deleteTarget.value.id)
    toast('文章已删除', 'success')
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

onMounted(() => {
  void load()
  // 分类筛选选项（加载失败不影响文章列表）
  fetchAdminCategories()
    .then((list) => {
      categories.value = list
    })
    .catch(() => {})
})
</script>

<template>
  <div class="space-y-6">
    <div class="flex flex-wrap items-center justify-between gap-4">
      <h2 class="font-display text-sm text-pixel-primary">文章管理</h2>
      <PixelButton size="sm" @click="router.push('/admin/articles/new')">
        <PixelIcon name="plus" :size="16" />
        新建文章
      </PixelButton>
    </div>

    <form class="flex flex-wrap items-center gap-3" @submit.prevent="handleSearch">
      <div class="w-64 max-w-full">
        <PixelInput
          v-model="keywordInput"
          placeholder="按标题搜索…"
          :maxlength="100"
          aria-label="搜索文章标题"
        />
      </div>
      <PixelButton type="submit" size="sm" variant="ghost">
        <PixelIcon name="search" :size="16" />
        搜索
      </PixelButton>
      <select
        v-model="status"
        class="pixel-select rounded-lg border border-[#e3e3e3] bg-white pl-3 pr-9 py-2 text-sm text-[color:var(--fontColor)] outline-none"
        aria-label="按状态筛选"
        @change="handleStatusChange"
      >
        <option value="">全部状态</option>
        <option value="DRAFT">草稿</option>
        <option value="PUBLISHED">已发布</option>
      </select>
      <select
        v-model="categoryId"
        class="pixel-select rounded-lg border border-[#e3e3e3] bg-white pl-3 pr-9 py-2 text-sm text-[color:var(--fontColor)] outline-none"
        aria-label="按分类筛选"
        @change="handleStatusChange"
      >
        <option value="">全部分类</option>
        <option v-for="category in categories" :key="category.id" :value="category.id">
          {{ category.name }}
        </option>
      </select>
    </form>

    <div class="pixel-panel overflow-x-auto">
      <div v-if="loading" class="px-4 py-10 text-center text-pixel-muted">加载中…</div>
      <div v-else-if="items.length === 0" class="px-4 py-10 text-center text-pixel-muted">
        暂无文章。
      </div>
      <table v-else class="w-full min-w-[860px] text-left text-sm">
        <thead>
          <tr class="border-b border-[#e8e8e8] text-xs font-medium text-[color:var(--greyFont)]">
            <th class="px-4 py-3">标题</th>
            <th class="px-4 py-3">状态</th>
            <th class="px-4 py-3">分类</th>
            <th class="px-4 py-3">标签</th>
            <th class="px-4 py-3">发布时间</th>
            <th class="px-4 py-3">浏览</th>
            <th class="px-4 py-3">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in items" :key="item.id" class="border-b border-[#f0f0f0] last:border-b-0">
            <td class="max-w-[260px] px-4 py-3">
              <p class="truncate font-bold text-pixel-text" :title="item.title">
                <span v-if="item.pinned" class="mr-1" title="已置顶">📌</span>{{ item.title }}
              </p>
              <p class="truncate text-xs text-pixel-muted">{{ item.slug }}</p>
            </td>
            <td class="px-4 py-3">
              <PixelTag :variant="item.status === 'PUBLISHED' ? 'primary' : 'default'">
                {{ item.status === 'PUBLISHED' ? '已发布' : '草稿' }}
              </PixelTag>
            </td>
            <td class="px-4 py-3 text-pixel-muted">{{ item.category?.name ?? '-' }}</td>
            <td class="max-w-[160px] px-4 py-3">
              <span class="block truncate text-pixel-muted" :title="tagNames(item)">
                {{ tagNames(item) }}
              </span>
            </td>
            <td class="px-4 py-3 text-pixel-muted">{{ formatDate(item.publishedAt, true) }}</td>
            <td class="px-4 py-3 text-pixel-muted">{{ item.viewCount }}</td>
            <td class="px-4 py-3">
              <div class="flex flex-wrap gap-2">
                <PixelButton
                  size="sm"
                  variant="ghost"
                  :loading="pinning"
                  @click="togglePin(item)"
                >
                  {{ item.pinned ? '📌 取消置顶' : '📌 置顶' }}
                </PixelButton>
                <PixelButton
                  size="sm"
                  variant="ghost"
                  @click="router.push(`/admin/articles/${item.id}/edit`)"
                >
                  <PixelIcon name="edit" :size="16" /> 编辑
                </PixelButton>
                <PixelButton size="sm" variant="danger" @click="openDelete(item)">
                  <PixelIcon name="trash" :size="16" /> 删除
                </PixelButton>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <PixelPagination :page="page" :total="total" :size="pageSize" @change="onPageChange" />

    <PixelModal
      :open="deleteTarget !== null"
      title="删除文章"
      @update:open="(open) => { if (!open) deleteTarget = null }"
    >
      <p class="text-sm text-pixel-text">
        确定删除文章「{{ deleteTarget?.title }}」吗？删除后前台将不再展示。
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
