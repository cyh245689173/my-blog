import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { updateProfile } from '@/api/auth'
import { clearToken, get, getToken, post, setToken } from '@/api/http'
import type { LoginRequest, LoginResponse, UpdateProfileRequest, UserVO } from '@/api/types'

const USER_STORAGE_KEY = 'pixel_blog_user'

function readStoredUser(): UserVO | null {
  const raw = localStorage.getItem(USER_STORAGE_KEY)
  if (!raw) {
    return null
  }
  try {
    return JSON.parse(raw) as UserVO
  } catch {
    return null
  }
}

/**
 * 登录态：token + 当前用户
 * - token 同步写入 localStorage（http.ts 请求拦截器直接读取），刷新页面后保持登录态
 * - validated：本次会话是否已向后端校验过 token（登录成功或 /auth/me 成功）
 */
export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(getToken())
  const user = ref<UserVO | null>(readStoredUser())
  const validated = ref(false)

  const isLoggedIn = computed(() => token.value !== null)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')

  async function login(payload: LoginRequest): Promise<void> {
    const result = await post<LoginResponse>('/auth/login', payload)
    token.value = result.token
    user.value = result.user
    validated.value = true
    setToken(result.token)
    localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(result.user))
  }

  async function fetchCurrentUser(): Promise<void> {
    const result = await get<UserVO>('/auth/me')
    user.value = result
    validated.value = true
    localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(result))
  }

  async function updateNickname(payload: UpdateProfileRequest): Promise<void> {
    const result = await updateProfile(payload)
    user.value = result
    localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(result))
  }

  function logout(): void {
    token.value = null
    user.value = null
    validated.value = false
    clearToken()
    localStorage.removeItem(USER_STORAGE_KEY)
  }

  return {
    token,
    user,
    validated,
    isLoggedIn,
    isAdmin,
    login,
    fetchCurrentUser,
    updateNickname,
    logout,
  }
})
