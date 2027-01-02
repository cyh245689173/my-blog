<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { RouterLink, RouterView, useRoute, useRouter } from 'vue-router'
import { changePassword } from '@/api/auth'
import PixelButton from '@/components/pixel/PixelButton.vue'
import PixelInput from '@/components/pixel/PixelInput.vue'
import PixelModal from '@/components/pixel/PixelModal.vue'
import PixelTag from '@/components/pixel/PixelTag.vue'
import { useAuthStore } from '@/stores/auth'
import { useSettingsStore } from '@/stores/settings'
import { toast } from '@/utils/toast'

interface AdminNavItem {
  label: string
  to: string
}

const navItems: AdminNavItem[] = [
  { label: '控制台', to: '/admin' },
  { label: '文章管理', to: '/admin/articles' },
  { label: '分类管理', to: '/admin/categories' },
  { label: '标签管理', to: '/admin/tags' },
  { label: '媒体库', to: '/admin/media' },
  { label: '朋友圈管理', to: '/admin/moments' },
  { label: '计划管理', to: '/admin/plans' },
  { label: '站点设置', to: '/admin/settings' },
]

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const settingsStore = useSettingsStore()

const displayName = computed(() => authStore.user?.nickname || authStore.user?.username || '管理员')

/** 后台背景不透明度（0-1，非法值回退 0.3） */
const bgOpacity = computed(() => {
  const parsed = Number(settingsStore.adminBackgroundOpacity)
  return Number.isFinite(parsed) ? Math.min(100, Math.max(0, parsed)) / 100 : 0.3
})

function isActive(item: AdminNavItem): boolean {
  if (item.to === '/admin') {
    return route.path === '/admin' || route.path === '/admin/'
  }
  return route.path === item.to || route.path.startsWith(`${item.to}/`)
}

function handleLogout(): void {
  authStore.logout()
  toast('已退出登录', 'info')
  router.push({ name: 'admin-login' })
}

// ==================== 修改密码 ====================
const pwdModalOpen = ref(false)
const pwdSaving = ref(false)
const pwdError = ref('')
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

function openPasswordModal(): void {
  Object.assign(pwdForm, { oldPassword: '', newPassword: '', confirmPassword: '' })
  pwdError.value = ''
  pwdModalOpen.value = true
}

async function submitPassword(): Promise<void> {
  if (pwdSaving.value) {
    return
  }
  pwdError.value = ''
  if (!pwdForm.oldPassword || !pwdForm.newPassword) {
    pwdError.value = '请填写原密码与新密码'
    return
  }
  if (pwdForm.newPassword.length < 8 || pwdForm.newPassword.length > 64) {
    pwdError.value = '新密码长度需为 8-64 位'
    return
  }
  if (pwdForm.newPassword === pwdForm.oldPassword) {
    pwdError.value = '新密码不能与原密码相同'
    return
  }
  if (pwdForm.newPassword !== pwdForm.confirmPassword) {
    pwdError.value = '两次输入的新密码不一致'
    return
  }
  pwdSaving.value = true
  try {
    await changePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    pwdModalOpen.value = false
    toast('密码已修改，请重新登录', 'success')
    authStore.logout()
    router.push({ name: 'admin-login' })
  } catch (error) {
    pwdError.value = error instanceof Error ? error.message : '修改失败，请稍后重试'
  } finally {
    pwdSaving.value = false
  }
}
</script>

<template>
  <div class="admin-shell" :class="{ 'has-admin-bg': !!settingsStore.adminBackground }">
    <!-- 后台背景图（站点设置可配置，固定层 + 不透明度） -->
    <div
      v-if="settingsStore.adminBackground"
      class="admin-bg-layer"
      :style="{
        backgroundImage: `url(${JSON.stringify(settingsStore.adminBackground)})`,
        opacity: bgOpacity,
      }"
    />

    <div class="relative z-10 flex min-h-screen flex-col md:flex-row">
    <!-- 侧边栏：≥md 固定左侧；窄屏折叠为顶部导航 -->
    <aside
      class="border-b border-[#eef0f3] bg-white/85 backdrop-blur-sm md:min-h-screen md:w-60 md:shrink-0 md:border-b-0 md:border-r"
    >
      <div class="flex items-center justify-between gap-3 px-4 py-4">
        <RouterLink
          to="/"
          class="truncate font-display text-lg font-bold text-[color:var(--lightGreen)]"
        >
          {{ settingsStore.siteName }}
        </RouterLink>
        <PixelTag variant="primary">ADMIN</PixelTag>
      </div>

      <nav
        class="flex flex-wrap gap-2 px-4 pb-4 md:flex-col md:flex-nowrap md:gap-1.5"
        aria-label="后台导航"
      >
        <RouterLink
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          class="rounded-lg px-3 py-2 text-sm font-medium transition-colors"
          :class="isActive(item)
            ? 'bg-pixel-primary text-white shadow-[0_3px_10px_rgba(57,197,187,0.35)]'
            : 'text-[color:var(--maxGreyFont)] hover:bg-[#e8faf7] hover:text-pixel-primary'"
        >
          {{ item.label }}
        </RouterLink>
      </nav>
    </aside>

    <div class="flex min-w-0 flex-1 flex-col">
      <header
        class="flex flex-wrap items-center justify-between gap-3 border-b border-[#eef0f3] bg-white/85 px-4 py-3 backdrop-blur-sm"
      >
        <h1 class="text-base font-semibold text-[color:var(--fontColor)]">
          {{ route.meta.title ?? '后台管理' }}
        </h1>
        <div class="flex items-center gap-2">
          <span class="mr-1 text-sm text-[color:var(--greyFont)]">{{ displayName }}</span>
          <PixelButton variant="ghost" size="sm" @click="openPasswordModal">修改密码</PixelButton>
          <PixelButton variant="ghost" size="sm" @click="handleLogout">退出登录</PixelButton>
        </div>
      </header>

      <main class="flex-1 p-4 md:p-8">
        <RouterView />
      </main>
    </div>

    <!-- 修改密码弹窗 -->
    <PixelModal v-model:open="pwdModalOpen" title="修改密码" width="400px">
      <form class="space-y-4" novalidate @submit.prevent="submitPassword">
        <PixelInput
          v-model="pwdForm.oldPassword"
          label="原密码"
          type="password"
          :maxlength="64"
          autocomplete="current-password"
        />
        <PixelInput
          v-model="pwdForm.newPassword"
          label="新密码（8-64 位）"
          type="password"
          :maxlength="64"
          autocomplete="new-password"
        />
        <PixelInput
          v-model="pwdForm.confirmPassword"
          label="确认新密码"
          type="password"
          :maxlength="64"
          autocomplete="new-password"
        />

        <p
          v-if="pwdError"
          class="rounded-lg bg-[#fff1f0] px-3 py-2 text-sm text-[color:var(--lightRed)]"
          role="alert"
        >
          {{ pwdError }}
        </p>
        <p class="text-xs text-[color:var(--greyFont)]">修改成功后需要重新登录。</p>
      </form>
      <template #footer>
        <PixelButton variant="ghost" size="sm" @click="pwdModalOpen = false">取消</PixelButton>
        <PixelButton size="sm" :loading="pwdSaving" @click="submitPassword">确认修改</PixelButton>
      </template>
    </PixelModal>
    </div>
  </div>
</template>
