<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { onBeforeRouteLeave, useRoute, useRouter } from 'vue-router'
import {
  createAdminArticle,
  fetchAdminArticleDetail,
  fetchAdminCategories,
  fetchAdminTags,
  updateAdminArticle,
} from '@/api/admin'
import type { ArticleSaveRequest, CategoryVO, TagVO } from '@/api/types'
import CoverUploader from '@/components/CoverUploader.vue'
import MarkdownView from '@/components/MarkdownView.vue'
import PixelButton from '@/components/pixel/PixelButton.vue'
import PixelCard from '@/components/pixel/PixelCard.vue'
import PixelDateTime from '@/components/pixel/PixelDateTime.vue'
import PixelInput from '@/components/pixel/PixelInput.vue'
import PixelTag from '@/components/pixel/PixelTag.vue'
import { slugify } from '@/utils/format'
import { renderMarkdownToSafeHtml } from '@/utils/markdown'
import { toast } from '@/utils/toast'

const route = useRoute()
const router = useRouter()

const articleId = computed(() => (typeof route.params.id === 'string' ? route.params.id : ''))
const isEdit = computed(() => articleId.value !== '')

const form = reactive({
  title: '',
  slug: '',
  summary: '',
  contentMd: '',
  cover: '',
  categoryId: '',
  status: 'DRAFT' as 'DRAFT' | 'PUBLISHED',
  /** datetime-local 值：yyyy-MM-ddTHH:mm（空表示未设置） */
  publishedAt: '',
})
const selectedTagIds = ref<string[]>([])
const categories = ref<CategoryVO[]>([])
const tags = ref<TagVO[]>([])

const loading = ref(false)
const saving = ref(false)
const errors = reactive({ title: '', slug: '' })

const previewHtml = computed(() => renderMarkdownToSafeHtml(form.contentMd))

// ==================== 未保存离开提醒 ====================
const allowLeave = ref(false)
const leaveModalOpen = ref(false)
const pendingPath = ref('')
const baseline = ref('')

function snapshot(): string {
  return JSON.stringify({
    title: form.title,
    slug: form.slug,
    summary: form.summary,
    contentMd: form.contentMd,
    cover: form.cover,
    categoryId: form.categoryId,
    status: form.status,
    publishedAt: form.publishedAt,
    tagIds: [...selectedTagIds.value].sort(),
  })
}

const isDirty = computed(() => snapshot() !== baseline.value)

function markClean(): void {
  baseline.value = snapshot()
}

onBeforeRouteLeave((to) => {
  if (allowLeave.value || loading.value || !isDirty.value) {
    return true
  }
  pendingPath.value = to.fullPath
  leaveModalOpen.value = true
  return false
})

function confirmLeave(): void {
  allowLeave.value = true
  leaveModalOpen.value = false
  void router.push(pendingPath.value)
}

function onBeforeUnload(event: BeforeUnloadEvent): void {
  if (allowLeave.value || !isDirty.value) {
    return
  }
  event.preventDefault()
  event.returnValue = ''
}

onMounted(() => window.addEventListener('beforeunload', onBeforeUnload))
onBeforeUnmount(() => window.removeEventListener('beforeunload', onBeforeUnload))

function toggleTag(id: string): void {
  const index = selectedTagIds.value.indexOf(id)
  if (index >= 0) {
    selectedTagIds.value.splice(index, 1)
  } else {
    selectedTagIds.value.push(id)
  }
}

function autoSlug(): void {
  form.slug = slugify(form.title)
  errors.slug = ''
}

function validate(): boolean {
  errors.title = ''
  errors.slug = ''
  let valid = true
  if (!form.title.trim()) {
    errors.title = '标题不能为空'
    valid = false
  }
  const slug = form.slug.trim()
  if (!slug) {
    errors.slug = 'slug 不能为空，可点击「由标题生成」'
    valid = false
  } else if (!/^[a-z0-9]+(-[a-z0-9]+)*$/.test(slug)) {
    errors.slug = '仅允许小写字母、数字与连字符（如 hello-pixel-world）'
    valid = false
  }
  if (!form.contentMd.trim()) {
    toast('正文不能为空', 'error')
    valid = false
  }
  return valid
}

async function loadOptions(): Promise<void> {
  const [categoryList, tagList] = await Promise.all([fetchAdminCategories(), fetchAdminTags()])
  categories.value = categoryList
  tags.value = tagList
}

async function loadArticle(): Promise<void> {
  if (!isEdit.value) {
    return
  }
  loading.value = true
  try {
    const detail = await fetchAdminArticleDetail(articleId.value)
    form.title = detail.title
    form.slug = detail.slug
    form.summary = detail.summary ?? ''
    form.contentMd = detail.contentMd
    form.cover = detail.cover ?? ''
    form.categoryId = detail.categoryId ?? ''
    form.status = detail.status === 'PUBLISHED' ? 'PUBLISHED' : 'DRAFT'
    form.publishedAt = detail.publishedAt ? detail.publishedAt.slice(0, 16) : ''
    selectedTagIds.value = [...detail.tagIds]
  } catch (error) {
    toast(error instanceof Error ? error.message : '文章加载失败', 'error')
    await router.push('/admin/articles')
  } finally {
    loading.value = false
  }
}

async function handleSave(): Promise<void> {
  if (saving.value || !validate()) {
    return
  }
  saving.value = true
  const payload: ArticleSaveRequest = {
    title: form.title.trim(),
    slug: form.slug.trim(),
    summary: form.summary.trim(),
    contentMd: form.contentMd,
    cover: form.cover.trim(),
    categoryId: form.categoryId || null,
    tagIds: [...selectedTagIds.value],
    status: form.status,
    // datetime-local 只有分钟精度，补上秒
    publishedAt: form.publishedAt ? `${form.publishedAt}:00` : null,
  }
  try {
    if (isEdit.value) {
      await updateAdminArticle(articleId.value, payload)
      toast('文章已更新', 'success')
    } else {
      await createAdminArticle(payload)
      toast('文章已创建', 'success')
    }
    allowLeave.value = true
    await router.push('/admin/articles')
  } catch (error) {
    toast(error instanceof Error ? error.message : '保存失败，请稍后重试', 'error')
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  try {
    await loadOptions()
  } catch (error) {
    toast(error instanceof Error ? error.message : '分类 / 标签加载失败', 'error')
  }
  await loadArticle()
  // 初始化完成后的状态作为「未修改」基线
  markClean()
})
</script>

<template>
  <div class="space-y-6">
    <header class="flex flex-wrap items-center justify-between gap-4">
      <h2 class="text-lg font-semibold text-[color:var(--fontColor)]">
        {{ isEdit ? '编辑文章' : '新建文章' }}
      </h2>
      <PixelButton variant="ghost" size="sm" @click="router.push('/admin/articles')">
        ← 返回列表
      </PixelButton>
    </header>

    <div v-if="loading" class="pixel-panel px-4 py-10 text-center text-pixel-muted">加载中…</div>

    <form v-else class="space-y-8" novalidate @submit.prevent="handleSave">
      <PixelCard title="基本信息">
        <div class="grid gap-6 md:grid-cols-2">
          <PixelInput
            v-model="form.title"
            label="标题"
            placeholder="文章标题"
            :maxlength="200"
            :error="errors.title"
          />
          <div>
            <PixelInput
              v-model="form.slug"
              label="Slug（URL 标识）"
              placeholder="hello-pixel-world"
              :maxlength="200"
              :error="errors.slug"
            />
            <PixelButton variant="ghost" size="sm" class="mt-2" @click="autoSlug">
              由标题生成
            </PixelButton>
          </div>
        </div>

        <div class="mt-6 space-y-6">
          <PixelInput
            v-model="form.summary"
            label="摘要"
            as="textarea"
            :rows="2"
            :maxlength="500"
            placeholder="留空将自动截取正文渲染后的前 160 字"
          />
          <CoverUploader v-model="form.cover" />
        </div>
      </PixelCard>

      <PixelCard>
        <template #header>
          <div class="flex w-full flex-wrap items-center justify-between gap-2">
            <h3 class="text-base font-semibold text-[color:var(--fontColor)]">正文（Markdown）</h3>
            <span class="text-xs text-[color:var(--greyFont)]">左侧编辑 · 右侧实时预览</span>
          </div>
        </template>

        <!-- 编辑与预览左右分栏（窄屏自动上下堆叠），实时联动 -->
        <div class="grid gap-5 lg:grid-cols-2">
          <div class="min-w-0">
            <div class="mb-1.5 text-xs font-medium text-[color:var(--greyFont)]">编辑</div>
            <PixelInput
              v-model="form.contentMd"
              as="textarea"
              :rows="20"
              class="md-editor"
              placeholder="在这里书写 Markdown…"
              aria-label="Markdown 正文"
            />
          </div>
          <div class="min-w-0">
            <div class="mb-1.5 text-xs font-medium text-[color:var(--greyFont)]">预览</div>
            <div class="md-preview">
              <MarkdownView v-if="form.contentMd.trim()" :html="previewHtml" />
              <p v-else class="text-sm text-[color:var(--greyFont)]">预览区会实时显示渲染效果。</p>
            </div>
          </div>
        </div>

        <div class="mt-8 flex flex-wrap gap-4">
          <PixelButton type="submit" :loading="saving">保存文章</PixelButton>
          <PixelButton variant="ghost" @click="router.push('/admin/articles')">取消</PixelButton>
        </div>
      </PixelCard>

      <PixelCard title="分类、标签与发布">
        <div class="grid gap-6 md:grid-cols-2">
          <label class="block">
            <span class="mb-1 block text-sm font-bold text-pixel-text">分类</span>
            <select
              v-model="form.categoryId"
              class="w-full rounded-lg border border-[#e3e3e3] bg-white px-3 py-2 text-sm text-[color:var(--fontColor)] outline-none focus:border-[color:var(--lightGreen)]"
            >
              <option value="">无分类</option>
              <option v-for="category in categories" :key="category.id" :value="category.id">
                {{ category.name }}
              </option>
            </select>
          </label>

          <div>
            <span class="mb-2 block text-sm font-bold text-pixel-text">状态</span>
            <div class="flex gap-3">
              <PixelTag
                :active="form.status === 'DRAFT'"
                clickable
                @click="form.status = 'DRAFT'"
              >
                草稿
              </PixelTag>
              <PixelTag
                :active="form.status === 'PUBLISHED'"
                clickable
                variant="primary"
                @click="form.status = 'PUBLISHED'"
              >
                发布
              </PixelTag>
            </div>
          </div>
        </div>

        <div class="mt-6">
          <span class="mb-2 block text-sm font-bold text-pixel-text">标签（可多选）</span>
          <p v-if="tags.length === 0" class="text-sm text-pixel-muted">
            暂无标签，可先到「标签管理」创建。
          </p>
          <div v-else class="flex flex-wrap gap-2">
            <PixelTag
              v-for="tag in tags"
              :key="tag.id"
              :active="selectedTagIds.includes(tag.id)"
              clickable
              @click="toggleTag(tag.id)"
            >
              {{ tag.name }}
            </PixelTag>
          </div>
        </div>

        <div class="mt-6 max-w-xs">
          <PixelDateTime
            v-model="form.publishedAt"
            label="发布时间（可选）"
            hint="状态为「发布」且留空时，保存时自动取当前时间；草稿不会自动设置。"
          />
        </div>
      </PixelCard>
    </form>

    <!-- 未保存离开确认 -->
    <PixelModal v-model:open="leaveModalOpen" title="离开编辑页？" width="400px">
      <p class="text-sm text-[color:var(--maxGreyFont)]">
        当前有未保存的修改，离开后将丢失。确定要离开吗？
      </p>
      <template #footer>
        <PixelButton variant="ghost" size="sm" @click="leaveModalOpen = false">继续编辑</PixelButton>
        <PixelButton variant="danger" size="sm" @click="confirmLeave">放弃修改并离开</PixelButton>
      </template>
    </PixelModal>
  </div>
</template>
