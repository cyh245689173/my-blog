<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue'
import {
  completeAdminPlan,
  createAdminPlan,
  deleteAdminPlan,
  fetchAdminPlans,
  uncompleteAdminPlan,
  updateAdminPlan,
} from '@/api/admin'
import type { PlanSaveRequest, PlanType, PlanVO } from '@/api/types'
import PixelButton from '@/components/pixel/PixelButton.vue'
import PixelInput from '@/components/pixel/PixelInput.vue'
import PixelModal from '@/components/pixel/PixelModal.vue'
import { formatDate } from '@/utils/format'
import { toast } from '@/utils/toast'

const PAGE_SIZE = 50

/** 左滑露出的操作区宽度 */
const ACTION_WIDTH = 168

const TYPES: Array<{ value: PlanType; label: string; icon: string }> = [
  { value: 'YEAR', label: '年计划', icon: '🎯' },
  { value: 'MONTH', label: '月计划', icon: '📅' },
  { value: 'WEEK', label: '周计划', icon: '🗓️' },
  { value: 'DAY', label: '日计划', icon: '⏰' },
]

const activeType = ref<PlanType>('YEAR')
const items = ref<PlanVO[]>([])
const loading = ref(false)
const toggling = ref(false)

async function load(): Promise<void> {
  loading.value = true
  try {
    const result = await fetchAdminPlans({ type: activeType.value, page: 1, size: PAGE_SIZE })
    items.value = result.list
    // 切换类型后重置所有滑动位置
    Object.keys(offsets).forEach((key) => delete offsets[key])
  } catch (error) {
    toast(error instanceof Error ? error.message : '计划加载失败', 'error')
  } finally {
    loading.value = false
  }
}

watch(activeType, () => void load())
onMounted(() => void load())

// ==================== 左滑操作（鼠标拖拽 / 触摸滑动） ====================
const offsets = reactive<Record<string, number>>({})

interface DragState {
  startX: number
  startOffset: number
  dragging: boolean
}

const drag = ref<DragState | null>(null)

function currentOffset(item: PlanVO): number {
  return offsets[item.id] ?? 0
}

function onPointerDown(event: PointerEvent, item: PlanVO): void {
  if (event.button !== 0) {
    return
  }
  drag.value = { startX: event.clientX, startOffset: currentOffset(item), dragging: false }
}

function onPointerMove(event: PointerEvent, item: PlanVO): void {
  const state = drag.value
  if (!state) {
    return
  }
  const delta = event.clientX - state.startX
  if (!state.dragging && Math.abs(delta) > 4) {
    state.dragging = true
  }
  if (state.dragging) {
    offsets[item.id] = Math.min(0, Math.max(-ACTION_WIDTH, state.startOffset + delta))
  }
}

function onPointerEnd(item: PlanVO): void {
  const state = drag.value
  if (!state) {
    return
  }
  // 松手时超过一半则吸附打开，否则回弹关闭
  offsets[item.id] = currentOffset(item) < -ACTION_WIDTH / 2 ? -ACTION_WIDTH : 0
  drag.value = null
}

/** 点击内容区时收起已打开的项 */
function onContentClick(item: PlanVO): void {
  if (currentOffset(item) !== 0 && !drag.value?.dragging) {
    offsets[item.id] = 0
  }
}

// ==================== 新增 / 编辑 ====================
const modalOpen = ref(false)
const editing = ref<PlanVO | null>(null)
const saving = ref(false)
const formError = ref('')
const form = reactive({ title: '', detail: '' })

function openCreate(): void {
  editing.value = null
  Object.assign(form, { title: '', detail: '' })
  formError.value = ''
  modalOpen.value = true
}

function openEdit(item: PlanVO): void {
  editing.value = item
  Object.assign(form, { title: item.title, detail: item.detail ?? '' })
  formError.value = ''
  modalOpen.value = true
}

async function handleSave(): Promise<void> {
  if (saving.value) {
    return
  }
  if (!form.title.trim()) {
    formError.value = '请填写计划标题'
    return
  }
  saving.value = true
  formError.value = ''
  try {
    const payload: PlanSaveRequest = {
      type: activeType.value,
      title: form.title.trim(),
      detail: form.detail.trim() || undefined,
    }
    if (editing.value) {
      await updateAdminPlan(editing.value.id, payload)
      toast('计划已更新', 'success')
    } else {
      await createAdminPlan(payload)
      toast('计划已创建', 'success')
    }
    modalOpen.value = false
    await load()
  } catch (error) {
    formError.value = error instanceof Error ? error.message : '保存失败'
  } finally {
    saving.value = false
  }
}

// ==================== 完成 / 取消完成 ====================
async function toggleComplete(item: PlanVO): Promise<void> {
  if (toggling.value) {
    return
  }
  toggling.value = true
  try {
    if (item.completedAt) {
      await uncompleteAdminPlan(item.id)
      toast('已取消完成', 'success')
    } else {
      await completeAdminPlan(item.id)
      toast('已完成，继续加油！', 'success')
    }
    offsets[item.id] = 0
    await load()
  } catch (error) {
    toast(error instanceof Error ? error.message : '操作失败，请稍后重试', 'error')
  } finally {
    toggling.value = false
  }
}

// ==================== 删除 ====================
const deleteTarget = ref<PlanVO | null>(null)
const deleting = ref(false)

async function confirmDelete(): Promise<void> {
  if (!deleteTarget.value || deleting.value) {
    return
  }
  deleting.value = true
  try {
    await deleteAdminPlan(deleteTarget.value.id)
    toast('计划已删除', 'success')
    deleteTarget.value = null
    await load()
  } catch (error) {
    toast(error instanceof Error ? error.message : '删除失败', 'error')
    deleteTarget.value = null
  } finally {
    deleting.value = false
  }
}

const activeTypeLabel = () => TYPES.find((item) => item.value === activeType.value)?.label ?? ''
</script>

<template>
  <div class="space-y-6">
    <div class="flex flex-wrap items-center justify-between gap-4">
      <h2 class="text-lg font-semibold text-[color:var(--fontColor)]">计划管理</h2>
      <PixelButton size="sm" @click="openCreate">➕ 新增{{ activeTypeLabel() }}</PixelButton>
    </div>

    <!-- 计划类型 Tab -->
    <div class="flex flex-wrap gap-2">
      <button
        v-for="tab in TYPES"
        :key="tab.value"
        type="button"
        class="rounded-full px-4 py-1.5 text-[15px] font-medium transition-colors"
        :class="activeType === tab.value
          ? 'bg-pixel-primary font-semibold text-white shadow-[0_3px_10px_rgba(57,197,187,0.35)]'
          : 'bg-white text-[color:var(--greyFont)] hover:text-pixel-primary'"
        @click="activeType = tab.value"
      >
        {{ tab.icon }} {{ tab.label }}
      </button>
    </div>

    <div v-if="loading" class="empty-card text-base">加载中…</div>
    <div v-else-if="items.length === 0" class="empty-card text-base">
      还没有{{ activeTypeLabel() }}，点击右上角「新增{{ activeTypeLabel() }}」制定一个吧。
    </div>

    <div v-else class="space-y-3">
      <div v-for="item in items" :key="item.id" class="plan-swipe">
        <!-- 左滑露出的操作按钮（底层） -->
        <div class="plan-swipe-actions">
          <button
            type="button"
            class="plan-swipe-btn plan-swipe-complete"
            :disabled="toggling"
            @click="toggleComplete(item)"
          >
            {{ item.completedAt ? '↩ 取消完成' : '✓ 完成' }}
          </button>
          <button
            type="button"
            class="plan-swipe-btn plan-swipe-delete"
            @click="deleteTarget = item"
          >
            🗑 删除
          </button>
        </div>

        <!-- 计划内容（可左滑） -->
        <div
          class="plan-swipe-content pixel-panel flex gap-4 p-4"
          :style="{ transform: `translateX(${currentOffset(item)}px)` }"
          @pointerdown="onPointerDown($event, item)"
          @pointermove="onPointerMove($event, item)"
          @pointerup="onPointerEnd(item)"
          @pointercancel="onPointerEnd(item)"
          @click="onContentClick(item)"
        >
          <!-- 完成勾选（圆角方框） -->
          <button
            type="button"
            class="mt-0.5 h-6 w-6 shrink-0 rounded-md border-2 text-xs font-bold leading-none transition-colors"
            :class="item.completedAt
              ? 'border-pixel-success bg-pixel-success text-white'
              : 'border-[#c9ced6] bg-white text-transparent hover:border-pixel-success'"
            :aria-label="item.completedAt ? '取消完成' : '标记完成'"
            :disabled="toggling"
            @click.stop="toggleComplete(item)"
          >
            ✓
          </button>

          <div class="flex min-w-0 flex-1 flex-col justify-between gap-3">
            <div class="space-y-1.5">
              <p
                class="break-words text-base font-bold leading-snug"
                :class="item.completedAt
                  ? 'text-[color:var(--greyFont)] line-through'
                  : 'text-[color:var(--fontColor)]'"
              >
                {{ item.title }}
              </p>
              <p
                v-if="item.detail"
                class="break-words text-sm leading-relaxed text-[color:var(--maxGreyFont)]"
              >
                {{ item.detail }}
              </p>
            </div>
            <p class="text-[13px] text-[color:var(--greyFont)]">
              🕐 创建于 {{ formatDate(item.createdAt, true) }}
              <template v-if="item.completedAt">
                · <span class="font-medium text-pixel-success">✓ 完成于 {{ formatDate(item.completedAt, true) }}</span>
              </template>
            </p>
          </div>

          <!-- 编辑快捷入口 -->
          <button
            type="button"
            class="shrink-0 self-center rounded-lg px-2 py-1 text-sm text-[color:var(--greyFont)] transition-colors hover:bg-[#e8faf7] hover:text-pixel-primary"
            @click.stop="openEdit(item)"
          >
            ✏️
          </button>
        </div>
      </div>
    </div>

    <!-- 新增 / 编辑弹窗 -->
    <PixelModal
      v-model:open="modalOpen"
      :title="`${editing ? '编辑' : '新增'}${activeTypeLabel()}`"
      width="480px"
    >
      <form class="space-y-4" novalidate @submit.prevent="handleSave">
        <PixelInput v-model="form.title" label="计划标题" :maxlength="200" placeholder="如：完成一次旅行" />
        <PixelInput
          v-model="form.detail"
          label="计划详情（可选）"
          as="textarea"
          :rows="4"
          :maxlength="2000"
          placeholder="补充说明、拆解步骤或备注…"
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
        <PixelButton size="sm" :loading="saving" @click="handleSave">
          {{ editing ? '保存修改' : '创建' }}
        </PixelButton>
      </template>
    </PixelModal>

    <!-- 删除确认 -->
    <PixelModal
      :open="deleteTarget !== null"
      title="删除计划"
      @update:open="(open) => { if (!open) deleteTarget = null }"
    >
      <p class="text-sm text-[color:var(--maxGreyFont)]">
        确定删除计划「{{ deleteTarget?.title }}」吗？删除后不可恢复。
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
