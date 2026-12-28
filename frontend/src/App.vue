<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch, watchEffect } from 'vue'
import { RouterLink, RouterView, useRoute } from 'vue-router'
import PixelToast from '@/components/PixelToast.vue'
import WaveDivider from '@/components/WaveDivider.vue'
import { useSettingsStore } from '@/stores/settings'

interface NavItem {
  label: string
  icon: string
  to: string
}

// 分类 / 标签已收纳到首页侧栏，归档入口移除（页面路由保留，可直接访问）
const navItems: NavItem[] = [
  { label: '首页', icon: '🏡', to: '/' },
  { label: '朋友圈', icon: '💬', to: '/moments' },
  { label: '关于', icon: '🌿', to: '/about' },
]

const route = useRoute()
const settingsStore = useSettingsStore()

/** 后台 / 登录页使用空白布局（无公共导航页脚） */
const isBlankLayout = computed(() => route.meta.layout === 'blank')

/** 前台背景图（站点设置可配置，固定层 + 不透明度） */
const siteBgOpacity = computed(() => {
  const parsed = Number(settingsStore.siteBackgroundOpacity)
  return Number.isFinite(parsed) ? Math.min(100, Math.max(0, parsed)) / 100 : 0.3
})

// ===== 吸顶导航：有 Hero 的页面初始透明（叠在 Hero 上），滚动后或页面无 Hero 时为白底 =====
const scrollTop = ref(0)
const backTopVisible = ref(false)
const drawerOpen = ref(false)

const toolbarSolid = computed(() => scrollTop.value > 260 || !route.meta.hero)

function onScroll(): void {
  scrollTop.value = document.documentElement.scrollTop || document.body.scrollTop
  backTopVisible.value = scrollTop.value > window.innerHeight
}

function toTop(): void {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function isNavActive(to: string): boolean {
  if (to === '/') {
    return route.path === '/'
  }
  if (to === '/categories') {
    return route.path === '/categories' || route.path.startsWith('/category/')
  }
  if (to === '/tags') {
    return route.path === '/tags' || route.path.startsWith('/tag/')
  }
  return route.path === to
}

onMounted(() => {
  window.addEventListener('scroll', onScroll, { passive: true })
  onScroll()
  void settingsStore.load()
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', onScroll)
})

watch(
  () => route.fullPath,
  () => {
    drawerOpen.value = false
    onScroll()
  },
)

// 站点名加载 / 变化后同步页面标题（路由切换时的标题由 router.afterEach 处理）
watch(
  () => settingsStore.siteName,
  (name) => {
    document.title = route.meta.title ? `${route.meta.title} · ${name}` : name
  },
)

function setMeta(name: string, content: string): void {
  let element = document.head.querySelector<HTMLMetaElement>(`meta[name="${name}"]`)
  if (!element) {
    element = document.createElement('meta')
    element.setAttribute('name', name)
    document.head.appendChild(element)
  }
  element.setAttribute('content', content)
}

// SEO meta 注入（description / keywords）
watchEffect(() => {
  if (settingsStore.siteDescription) {
    setMeta('description', settingsStore.siteDescription)
  }
  if (settingsStore.siteKeywords) {
    setMeta('keywords', settingsStore.siteKeywords)
  }
})
</script>

<template>
  <!-- 空白布局：后台 / 登录 -->
  <template v-if="isBlankLayout">
    <RouterView />
  </template>

  <!-- 默认布局：前台 -->
  <div v-else class="flex min-h-screen flex-col" :class="{ 'has-site-bg': !!settingsStore.siteBackground }">
    <!-- 前台背景图（固定层，不透明度可调） -->
    <div
      v-if="settingsStore.siteBackground"
      class="site-bg-layer"
      :style="{
        backgroundImage: `url(${JSON.stringify(settingsStore.siteBackground)})`,
        opacity: siteBgOpacity,
      }"
    />

    <!-- 吸顶导航 -->
    <header class="toolbar" :class="{ solid: toolbarSolid }">
      <div
        class="mx-auto flex h-[60px] w-full max-w-[1200px] items-center justify-between px-4 md:px-6"
      >
        <RouterLink to="/" class="toolbar-logo" aria-label="返回首页">
          {{ settingsStore.siteName }}
        </RouterLink>

        <nav class="hidden items-center lg:flex" aria-label="主导航">
          <RouterLink
            v-for="item in navItems"
            :key="item.to"
            :to="item.to"
            class="nav-item"
            :class="{ active: isNavActive(item.to) }"
          >
            <span class="nav-icon" aria-hidden="true">{{ item.icon }}</span>
            <span>{{ item.label }}</span>
          </RouterLink>
          <RouterLink to="/admin/login" class="nav-item">
            <span class="nav-icon" aria-hidden="true">💻</span>
            <span>后台</span>
          </RouterLink>
        </nav>

        <button
          type="button"
          class="toolbar-menu lg:hidden"
          aria-label="打开菜单"
          @click="drawerOpen = true"
        >
          ☰
        </button>
      </div>
    </header>

    <!-- 移动端抽屉菜单 -->
    <div v-if="drawerOpen" class="fixed inset-0 z-[90]">
      <div class="absolute inset-0 bg-black/40" @click="drawerOpen = false" />
      <aside class="drawer-panel">
        <p class="px-5 pb-4 pt-5 font-display text-lg font-bold text-[color:var(--lightGreen)]">
          {{ settingsStore.siteName }}
        </p>
        <RouterLink
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          class="drawer-item"
          @click="drawerOpen = false"
        >
          {{ item.icon }} {{ item.label }}
        </RouterLink>
        <RouterLink to="/admin/login" class="drawer-item" @click="drawerOpen = false">
          💻 后台
        </RouterLink>
      </aside>
    </div>

    <main class="relative z-10 flex-1">
      <RouterView />
    </main>

    <!-- 渐变页脚（顶部动态波浪与内容区衔接） -->
    <footer class="footer-wrap">
      <WaveDivider flip />
      <div class="footer-gradient mx-auto flex w-full max-w-[1200px] flex-col items-center gap-1 px-4 py-4 text-white">
        <p class="text-sm">
          {{ settingsStore.footerText || `Powered by ${settingsStore.siteName}` }}
        </p>
        <p class="text-xs text-white/85">
          <span>© 2026 {{ settingsStore.siteName }}</span>
          <template v-if="settingsStore.icp">
            <span class="mx-1">·</span>
            <a
              href="https://beian.miit.gov.cn/"
              target="_blank"
              rel="noopener noreferrer"
              class="hover:underline"
            >
              {{ settingsStore.icp }}
            </a>
          </template>
        </p>
      </div>
    </footer>

    <!-- 回到顶部 -->
    <button v-show="backTopVisible" type="button" class="back-top" aria-label="回到顶部" @click="toTop">
      ⬆️
    </button>
  </div>

  <PixelToast />
</template>
