<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { ApiError } from '@/api/http'
import PixelButton from '@/components/pixel/PixelButton.vue'
import PixelInput from '@/components/pixel/PixelInput.vue'
import { useAuthStore } from '@/stores/auth'
import { useSettingsStore } from '@/stores/settings'
import { toast } from '@/utils/toast'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const settingsStore = useSettingsStore()

const form = reactive({
  username: '',
  password: '',
})
const submitting = ref(false)
const errorMessage = ref('')

/** 仅允许站内相对路径，防止开放重定向 */
function resolveRedirect(): string {
  const redirect = route.query.redirect
  if (typeof redirect === 'string' && redirect.startsWith('/') && !redirect.startsWith('//')) {
    return redirect
  }
  return '/admin'
}

async function handleSubmit(): Promise<void> {
  if (submitting.value) {
    return
  }
  errorMessage.value = ''
  const username = form.username.trim()
  if (!username || !form.password) {
    errorMessage.value = '请输入用户名和密码'
    return
  }
  submitting.value = true
  try {
    await authStore.login({ username, password: form.password })
    toast('登录成功', 'success')
    await router.replace(resolveRedirect())
  } catch (error) {
    errorMessage.value = error instanceof ApiError ? error.message : '登录失败，请稍后重试'
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  void settingsStore.load()
  // 已登录时直接进入后台
  if (authStore.isLoggedIn) {
    router.replace(resolveRedirect())
  }
})

// 站点设置里配置了登录页背景图则铺图（否则用默认渐变）
const pageStyle = computed(() => {
  const bg = settingsStore.loginBackground
  return bg ? { backgroundImage: `url(${JSON.stringify(bg)})` } : undefined
})
</script>

<template>
  <div class="login-page" :class="{ 'has-bg': !!settingsStore.loginBackground }" :style="pageStyle">
    <div class="login-card shadow-box">
      <p class="text-center text-xs tracking-[4px] text-[color:var(--lightGreen)]">
        {{ settingsStore.siteName }}
      </p>
      <h1 class="mt-2 text-center text-2xl font-bold text-[color:var(--fontColor)]">管理员登录</h1>

      <form class="mt-6 space-y-5" novalidate @submit.prevent="handleSubmit">
        <PixelInput
          v-model="form.username"
          label="用户名"
          name="username"
          placeholder="请输入用户名"
          :maxlength="64"
          autocomplete="username"
        />
        <PixelInput
          v-model="form.password"
          label="密码"
          name="password"
          type="password"
          placeholder="请输入密码"
          :maxlength="100"
          autocomplete="current-password"
        />

        <p
          v-if="errorMessage"
          class="rounded-lg bg-[#fff1f0] px-3 py-2 text-sm text-[color:var(--lightRed)]"
          role="alert"
        >
          {{ errorMessage }}
        </p>

        <PixelButton type="submit" block :loading="submitting">登 录</PixelButton>
      </form>
    </div>

    <RouterLink to="/" class="mt-6 text-sm text-white/90 transition-colors hover:text-white">
      ← 返回博客首页
    </RouterLink>
  </div>
</template>
