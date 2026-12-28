import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { fetchSettings } from '@/api/setting'
import type { SettingsMap } from '@/api/types'

const DEFAULT_SETTINGS: SettingsMap = {
  siteName: '像素博客',
  siteSubtitle: '',
  siteUrl: '',
  backgroundImage: '',
  loginBackground: '',
  adminBackground: '',
  adminBackgroundOpacity: '30',
  siteBackground: '',
  siteBackgroundOpacity: '30',
  defaultArticleCover: '',
  avatar: '',
  siteDescription: '',
  siteKeywords: '',
  icp: '',
  footerText: '',
  aboutMd: '',
}

/**
 * 站点设置：全局共享（页头 / 页脚 / SEO / 关于页）
 * load() 幂等；加载失败时静默沿用默认值（设置非关键路径）
 */
export const useSettingsStore = defineStore('settings', () => {
  const settings = ref<SettingsMap>({ ...DEFAULT_SETTINGS })
  const loaded = ref(false)

  const siteName = computed(() => settings.value.siteName || DEFAULT_SETTINGS.siteName)
  const siteSubtitle = computed(() => settings.value.siteSubtitle)
  const backgroundImage = computed(() => settings.value.backgroundImage)
  const loginBackground = computed(() => settings.value.loginBackground)
  const adminBackground = computed(() => settings.value.adminBackground)
  const adminBackgroundOpacity = computed(() => settings.value.adminBackgroundOpacity)
  const siteBackground = computed(() => settings.value.siteBackground)
  const siteBackgroundOpacity = computed(() => settings.value.siteBackgroundOpacity)
  const defaultArticleCover = computed(() => settings.value.defaultArticleCover)
  const avatar = computed(() => settings.value.avatar)
  const siteDescription = computed(() => settings.value.siteDescription)
  const siteKeywords = computed(() => settings.value.siteKeywords)
  const icp = computed(() => settings.value.icp)
  const footerText = computed(() => settings.value.footerText)
  const aboutMd = computed(() => settings.value.aboutMd)

  async function load(force = false): Promise<void> {
    if (loaded.value && !force) {
      return
    }
    try {
      const data = await fetchSettings()
      settings.value = { ...DEFAULT_SETTINGS, ...data }
      loaded.value = true
    } catch {
      // 静默失败：沿用默认值
    }
  }

  return {
    settings,
    loaded,
    siteName,
    siteSubtitle,
    backgroundImage,
    loginBackground,
    adminBackground,
    adminBackgroundOpacity,
    siteBackground,
    siteBackgroundOpacity,
    defaultArticleCover,
    avatar,
    siteDescription,
    siteKeywords,
    icp,
    footerText,
    aboutMd,
    load,
  }
})
