<script setup lang="ts">
import { reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import PixelButton from '@/components/pixel/PixelButton.vue'
import PixelCard from '@/components/pixel/PixelCard.vue'
import PixelInput from '@/components/pixel/PixelInput.vue'
import PixelModal from '@/components/pixel/PixelModal.vue'
import PixelTag from '@/components/pixel/PixelTag.vue'
import { useAuthStore } from '@/stores/auth'
import { toast } from '@/utils/toast'

const authStore = useAuthStore()

const quickLinks = [
  { label: '➕ 写文章', to: '/admin/articles/new' },
  { label: '📄 文章管理', to: '/admin/articles' },
  { label: '📁 分类管理', to: '/admin/categories' },
  { label: '🔖 标签管理', to: '/admin/tags' },
  { label: '⚙️ 站点设置', to: '/admin/settings' },
]

// ==================== 修改昵称 ====================
const nicknameModalOpen = ref(false)
const nicknameSaving = ref(false)
const nicknameError = ref('')
const nicknameForm = reactive({ nickname: '' })

function openNicknameModal(): void {
  nicknameForm.nickname = authStore.user?.nickname ?? ''
  nicknameError.value = ''
  nicknameModalOpen.value = true
}

async function submitNickname(): Promise<void> {
  if (nicknameSaving.value) {
    return
  }
  nicknameError.value = ''
  nicknameSaving.value = true
  try {
    await authStore.updateNickname({ nickname: nicknameForm.nickname.trim() })
    nicknameModalOpen.value = false
    toast('昵称已更新', 'success')
  } catch (error) {
    nicknameError.value = error instanceof Error ? error.message : '保存失败，请稍后重试'
  } finally {
    nicknameSaving.value = false
  }
}
</script>

<template>
  <div class="space-y-8">
    <PixelCard title="控制台">
      <div class="space-y-5">
        <p class="text-[color:var(--maxGreyFont)]">
          欢迎回来，{{ authStore.user?.nickname || authStore.user?.username }}。
          可以从下方快捷入口管理文章、分类、标签与站点设置。
        </p>

        <dl class="grid gap-3 text-sm md:grid-cols-2">
          <div class="rounded-lg bg-[#f7f9fe] px-3 py-2">
            <dt class="text-[color:var(--greyFont)]">当前账号</dt>
            <dd class="font-semibold text-[color:var(--fontColor)]">{{ authStore.user?.username }}</dd>
          </div>
          <div class="rounded-lg bg-[#f7f9fe] px-3 py-2">
            <div class="flex items-center justify-between gap-2">
              <dt class="text-[color:var(--greyFont)]">昵称</dt>
              <PixelButton size="sm" variant="ghost" @click="openNicknameModal">修改</PixelButton>
            </div>
            <dd class="font-semibold text-[color:var(--fontColor)]">
              {{ authStore.user?.nickname || '-' }}
            </dd>
          </div>
          <div class="rounded-lg bg-[#f7f9fe] px-3 py-2">
            <dt class="text-[color:var(--greyFont)]">角色</dt>
            <dd><PixelTag variant="primary">{{ authStore.user?.role }}</PixelTag></dd>
          </div>
          <div class="rounded-lg bg-[#f7f9fe] px-3 py-2">
            <dt class="text-[color:var(--greyFont)]">用户 ID</dt>
            <dd class="font-semibold text-[color:var(--fontColor)]">{{ authStore.user?.id }}</dd>
          </div>
        </dl>

        <div class="flex flex-wrap gap-3 pt-1">
          <RouterLink v-for="link in quickLinks" :key="link.to" :to="link.to" class="quick-link">
            {{ link.label }}
          </RouterLink>
        </div>
      </div>
    </PixelCard>

    <!-- 修改昵称弹窗 -->
    <PixelModal v-model:open="nicknameModalOpen" title="修改昵称" width="400px">
      <form class="space-y-4" novalidate @submit.prevent="submitNickname">
        <PixelInput
          v-model="nicknameForm.nickname"
          label="昵称"
          :maxlength="50"
          placeholder="留空则展示登录名"
        />
        <p class="text-xs text-[color:var(--greyFont)]">
          昵称会展示在后台顶部与前台朋友圈动态的作者位置。
        </p>
        <p
          v-if="nicknameError"
          class="rounded-lg bg-[#fff1f0] px-3 py-2 text-sm text-[color:var(--lightRed)]"
          role="alert"
        >
          {{ nicknameError }}
        </p>
      </form>
      <template #footer>
        <PixelButton variant="ghost" size="sm" @click="nicknameModalOpen = false">取消</PixelButton>
        <PixelButton size="sm" :loading="nicknameSaving" @click="submitNickname">保存</PixelButton>
      </template>
    </PixelModal>
  </div>
</template>
