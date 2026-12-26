import axios from 'axios'
import type { AxiosError, AxiosResponse, InternalAxiosRequestConfig } from 'axios'

/** 后端统一返回结构：{ code, message, data } */
export interface ApiResult<T = unknown> {
  code: number
  message: string
  data: T
}

/** 统一分页结构 */
export interface PageResult<T> {
  list: T[]
  total: number
  page: number
  size: number
}

/** 业务错误：code != 0 或网络异常 */
export class ApiError extends Error {
  readonly code: number

  constructor(code: number, message: string) {
    super(message)
    this.name = 'ApiError'
    this.code = code
  }
}

/** 业务码：未登录 / 登录已过期 */
export const UNAUTHORIZED_CODE = 40100

const TOKEN_STORAGE_KEY = 'pixel_blog_token'
const LOGIN_URL = '/auth/login'

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_STORAGE_KEY)
}

export function setToken(token: string): void {
  localStorage.setItem(TOKEN_STORAGE_KEY, token)
}

export function clearToken(): void {
  localStorage.removeItem(TOKEN_STORAGE_KEY)
}

let unauthorizedHandler: (() => void) | null = null

/** 注册 40100 全局处理器（由 main.ts 注入：清理登录态并跳转登录页） */
export function setUnauthorizedHandler(handler: () => void): void {
  unauthorizedHandler = handler
}

export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000,
})

function isApiResult(payload: unknown): payload is ApiResult {
  return (
    typeof payload === 'object' &&
    payload !== null &&
    typeof (payload as { code?: unknown }).code === 'number'
  )
}

/** 把统一返回结构转换为 ApiError；40100 时触发全局登出（登录接口本身除外） */
function toApiError(payload: ApiResult, requestUrl: string | undefined): ApiError {
  if (payload.code === UNAUTHORIZED_CODE && requestUrl !== LOGIN_URL) {
    clearToken()
    unauthorizedHandler?.()
  }
  return new ApiError(payload.code, payload.message)
}

// 请求拦截：附带 Bearer Token（token 存于 localStorage，刷新后仍可用）
http.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截：统一把业务错误 / HTTP 错误转换为 ApiError
http.interceptors.response.use(
  (response: AxiosResponse<unknown>) => {
    const payload = response.data
    if (isApiResult(payload) && payload.code !== 0) {
      return Promise.reject(toApiError(payload, response.config.url))
    }
    return response
  },
  (error: AxiosError<unknown>) => {
    const payload = error.response?.data
    if (isApiResult(payload)) {
      return Promise.reject(toApiError(payload, error.config?.url))
    }
    return Promise.reject(new ApiError(-1, error.message || '网络异常，请稍后重试'))
  },
)

/** GET 请求，直接返回 data 字段 */
export async function get<T>(url: string, params?: object): Promise<T> {
  const response = await http.get<ApiResult<T>>(url, { params })
  return response.data.data
}

/** POST 请求，直接返回 data 字段 */
export async function post<T>(url: string, data?: unknown): Promise<T> {
  const response = await http.post<ApiResult<T>>(url, data)
  return response.data.data
}

/** PUT 请求，直接返回 data 字段 */
export async function put<T>(url: string, data?: unknown): Promise<T> {
  const response = await http.put<ApiResult<T>>(url, data)
  return response.data.data
}

/** DELETE 请求，直接返回 data 字段 */
export async function del<T>(url: string, params?: object): Promise<T> {
  const response = await http.delete<ApiResult<T>>(url, { params })
  return response.data.data
}
