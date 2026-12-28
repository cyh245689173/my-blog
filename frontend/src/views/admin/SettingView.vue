<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { fetchAdminSettings, updateAdminSettings } from '@/api/admin'
import type { SettingsMap } from '@/api/types'
import CoverUploader from '@/components/CoverUploader.vue'
import MarkdownView from '@/components/MarkdownView.vue'
import PixelButton from '@/components/pixel/PixelButton.vue'
import PixelCard from '@/components/pixel/PixelCard.vue'
import PixelInput from '@/components/pixel/PixelInput.vue'
import { useSettingsStore } from '@/stores/settings'
import { renderMarkdownToSafeHtml } from '@/utils/markdown'
import { toast } from '@/utils/toast'

const settingsStore = useSettingsStore()

const form = reactive<SettingsMap>({
  siteName: '',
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
})

const loading = ref(false)
const saving = ref(false)
const aboutPreview = ref(false)

async function load(): Promise<void> {
  loading.value = true
  try {
    const data = await fetchAdminSettings()
    Object.assign(form, data)
  } catch (error) {
    toast(error instanceof Error ? error.message : '设置加载失败', 'error')
  } finally {
    loading.value = false
  }
}

/** 后台背景不透明度：0-100，非法值回退默认 30 */
function clampOpacity(value: string): string {
  const parsed = Number(value)
  if (!Number.isFinite(parsed)) {
    return '30'
  }
  return String(Math.min(100, Math.max(0, Math.round(parsed))))
}

async function handleSave(): Promise<void> {
  if (saving.value) {
    return
  }
  if (!form.siteName.trim()) {
    toast('站点名不能为空', 'error')
    return
  }
  saving.value = true
  try {
    const payload: SettingsMap = {
      siteName: form.siteName.trim(),
      siteSubtitle: form.siteSubtitle.trim(),
      siteUrl: form.siteUrl.trim(),
      backgroundImage: form.backgroundImage.trim(),
      loginBackground: form.loginBackground.trim(),
      adminBackground: form.adminBackground.trim(),
      adminBackgroundOpacity: clampOpacity(form.adminBackgroundOpacity),
      siteBackground: form.siteBackground.trim(),
      siteBackgroundOpacity: clampOpacity(form.siteBackgroundOpacity),
      defaultArticleCover: form.defaultArticleCover.trim(),
      avatar: form.avatar.trim(),
      siteDescription: form.siteDescription.trim(),
      siteKeywords: form.siteKeywords.trim(),
      icp: form.icp.trim(),
      footerText: form.footerText.trim(),
      aboutMd: form.aboutMd,
    }
    await updateAdminSettings(payload)
    // 同步刷新全局设置（页头 / 页脚 / SEO / 关于页即时生效）
    await settingsStore.load(true)
    toast('站点设置已保存', 'success')
  } catch (error) {
    toast(error instanceof Error ? error.message : '保存失败，请稍后重试', 'error')
  } finally {
    saving.value = false
  }
}

onMounted(() => void load())
</script>

<template>
  <div class="space-y-6">
    <header class="flex flex-wrap items-center justify-between gap-4">
      <h2 class="font-display text-sm text-pixel-primary">站点设置</h2>
      <PixelButton size="sm" :loading="saving" @click="handleSave">保存设置</PixelButton>
    </header>

    <div v-if="loading" class="pixel-panel px-4 py-10 text-center text-pixel-muted">加载中…</div>

    <form v-else class="space-y-8" novalidate @submit.prevent="handleSave">
      <PixelCard title="基本信息">
        <div class="grid gap-6 md:grid-cols-2">
          <PixelInput
            v-model="form.siteName"
            label="站点名"
            :maxlength="100"
            placeholder="显示在页头与浏览器标题"
          />
          <PixelInput
            v-model="form.siteSubtitle"
            label="副标题（可选）"
            :maxlength="200"
            placeholder="显示在页头站点名旁"
          />
        </div>
      </PixelCard>

      <PixelCard title="外观">
        <div class="grid gap-6 md:grid-cols-2">
          <CoverUploader v-model="form.backgroundImage" label="首页横幅背景图（留空使用默认渐变）" />
          <CoverUploader v-model="form.loginBackground" label="登录页背景图（留空使用默认渐变）" />
          <CoverUploader v-model="form.avatar" label="博主头像（留空使用站点名首字）" />
          <CoverUploader v-model="form.defaultArticleCover" label="文章默认封面图（文章无封面时使用；留空使用内置默认图）" />
          <div>
            <CoverUploader v-model="form.adminBackground" label="后台背景图（留空不显示）" />
            <PixelInput
              v-model="form.adminBackgroundOpacity"
              label="后台背景不透明度（0-100，默认 30）"
              type="number"
              :maxlength="3"
              class="mt-4"
            />
          </div>
          <div>
            <CoverUploader v-model="form.siteBackground" label="前台背景图（留空不显示）" />
            <PixelInput
              v-model="form.siteBackgroundOpacity"
              label="前台背景不透明度（0-100，默认 30）"
              type="number"
              :maxlength="3"
              class="mt-4"
            />
          </div>
        </div>
      </PixelCard>

      <PixelCard title="SEO">
        <div class="grid gap-6">
          <PixelInput
            v-model="form.siteUrl"
            label="站点地址（可选）"
            :maxlength="300"
            placeholder="https://blog.example.com —— RSS / Sitemap / 机器可读接口里的绝对链接用它，留空按访问域名自动生成"
          />
          <PixelInput
            v-model="form.siteDescription"
            label="站点描述（meta description）"
            as="textarea"
            :rows="2"
            :maxlength="300"
            placeholder="一句话介绍你的博客"
          />
          <PixelInput
            v-model="form.siteKeywords"
            label="关键词（meta keywords，逗号分隔）"
            :maxlength="300"
            placeholder="博客,像素风,Java"
          />
        </div>
      </PixelCard>

      <PixelCard title="页脚与备案">
        <div class="grid gap-6 md:grid-cols-2">
          <PixelInput
            v-model="form.footerText"
            label="页脚文案"
            :maxlength="300"
            placeholder="Powered by ..."
          />
          <PixelInput
            v-model="form.icp"
            label="ICP 备案号（留空则前台不展示）"
            :maxlength="100"
            placeholder="如：京ICP备12345678号"
          />
        </div>
      </PixelCard>

      <PixelCard>
        <template #header>
          <div class="flex flex-wrap items-center gap-4">
            <h3 class="font-display text-sm text-pixel-primary">关于页（Markdown）</h3>
            <div class="flex gap-2">
              <PixelButton
                size="sm"
                :variant="!aboutPreview ? 'primary' : 'ghost'"
                @click="aboutPreview = false"
              >
                编辑
              </PixelButton>
              <PixelButton
                size="sm"
                :variant="aboutPreview ? 'primary' : 'ghost'"
                @click="aboutPreview = true"
              >
                预览
              </PixelButton>
            </div>
          </div>
        </template>

        <PixelInput
          v-if="!aboutPreview"
          v-model="form.aboutMd"
          as="textarea"
          :rows="10"
          placeholder="在这里书写关于页 Markdown 内容…"
          aria-label="关于页 Markdown"
        />
        <div v-else class="min-h-[200px] border-2 border-pixel-border bg-pixel-bg p-4">
          <MarkdownView v-if="form.aboutMd.trim()" :html="renderMarkdownToSafeHtml(form.aboutMd)" />
          <p v-else class="text-pixel-muted">暂无可预览内容。</p>
        </div>

        <div class="mt-8 flex flex-wrap gap-4">
          <PixelButton type="submit" :loading="saving">保存设置</PixelButton>
        </div>
      </PixelCard>
    </form>
  </div>
</template>
