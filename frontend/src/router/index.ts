import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useSettingsStore } from '@/stores/settings'

declare module 'vue-router' {
  interface RouteMeta {
    title?: string
    /** default：前台公共布局（吸顶导航 + 页脚）；blank：后台 / 登录等独立布局 */
    layout?: 'default' | 'blank'
    /** 仅 ADMIN 可访问（后台路由） */
    requiresAdmin?: boolean
    /** 页面顶部自带 Hero 横幅（吸顶导航初始透明叠在其上） */
    hero?: boolean
  }
}

const routes: RouteRecordRaw[] = [
  // ==================== 前台 ====================
  {
    path: '/',
    name: 'home',
    component: () => import('@/views/front/HomeView.vue'),
    meta: { title: '首页', hero: true },
  },
  {
    path: '/article/:slug',
    name: 'article-detail',
    component: () => import('@/views/front/ArticleDetailView.vue'),
    meta: { title: '文章详情', hero: true },
  },
  {
    path: '/categories',
    name: 'categories',
    component: () => import('@/views/front/CategoriesView.vue'),
    meta: { title: '分类', hero: true },
  },
  {
    path: '/category/:slug',
    name: 'category',
    component: () => import('@/views/front/CategoryView.vue'),
    meta: { title: '分类文章', hero: true },
  },
  {
    path: '/tags',
    name: 'tags',
    component: () => import('@/views/front/TagsView.vue'),
    meta: { title: '标签', hero: true },
  },
  {
    path: '/tag/:slug',
    name: 'tag',
    component: () => import('@/views/front/TagView.vue'),
    meta: { title: '标签文章', hero: true },
  },
  {
    path: '/archives',
    name: 'archives',
    component: () => import('@/views/front/ArchivesView.vue'),
    meta: { title: '归档', hero: true },
  },
  {
    path: '/moments',
    name: 'moments',
    component: () => import('@/views/front/MomentsView.vue'),
    meta: { title: '朋友圈', hero: true },
  },
  // 兼容旧「照片」入口
  { path: '/photos', redirect: '/moments' },
  {
    path: '/about',
    name: 'about',
    component: () => import('@/views/front/AboutView.vue'),
    meta: { title: '关于', hero: true },
  },

  // ==================== 后台 ====================
  {
    path: '/admin/login',
    name: 'admin-login',
    component: () => import('@/views/admin/LoginView.vue'),
    meta: { title: '管理员登录', layout: 'blank' },
  },
  {
    path: '/admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { title: '后台管理', layout: 'blank', requiresAdmin: true },
    children: [
      {
        path: '',
        name: 'admin-home',
        component: () => import('@/views/admin/AdminHomeView.vue'),
        meta: { title: '控制台', layout: 'blank', requiresAdmin: true },
      },
      {
        path: 'articles',
        name: 'admin-articles',
        component: () => import('@/views/admin/ArticleListView.vue'),
        meta: { title: '文章管理', layout: 'blank', requiresAdmin: true },
      },
      {
        path: 'articles/new',
        name: 'admin-article-create',
        component: () => import('@/views/admin/ArticleEditView.vue'),
        meta: { title: '新建文章', layout: 'blank', requiresAdmin: true },
      },
      {
        path: 'articles/:id/edit',
        name: 'admin-article-edit',
        component: () => import('@/views/admin/ArticleEditView.vue'),
        meta: { title: '编辑文章', layout: 'blank', requiresAdmin: true },
      },
      {
        path: 'categories',
        name: 'admin-categories',
        component: () => import('@/views/admin/CategoryManageView.vue'),
        meta: { title: '分类管理', layout: 'blank', requiresAdmin: true },
      },
      {
        path: 'tags',
        name: 'admin-tags',
        component: () => import('@/views/admin/TagManageView.vue'),
        meta: { title: '标签管理', layout: 'blank', requiresAdmin: true },
      },
      {
        path: 'settings',
        name: 'admin-settings',
        component: () => import('@/views/admin/SettingView.vue'),
        meta: { title: '站点设置', layout: 'blank', requiresAdmin: true },
      },
      {
        path: 'media',
        name: 'admin-media',
        component: () => import('@/views/admin/MediaView.vue'),
        meta: { title: '媒体库', layout: 'blank', requiresAdmin: true },
      },
      {
        path: 'moments',
        name: 'admin-moments',
        component: () => import('@/views/admin/MomentManageView.vue'),
        meta: { title: '朋友圈管理', layout: 'blank', requiresAdmin: true },
      },
      {
        path: 'plans',
        name: 'admin-plans',
        component: () => import('@/views/admin/PlanManageView.vue'),
        meta: { title: '计划管理', layout: 'blank', requiresAdmin: true },
      },
    ],
  },

  // ==================== 404 ====================
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('@/views/front/NotFoundView.vue'),
    meta: { title: '页面不存在' },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

/**
 * 后台路由守卫：
 * 1. 未登录 -> 跳登录页并携带 redirect
 * 2. 未校验过 token -> 调 /api/auth/me 校验（校验失败视为登录失效）
 * 3. 非 ADMIN 角色 -> 清理登录态并跳登录页
 */
router.beforeEach(async (to) => {
  if (!to.meta.requiresAdmin) {
    return true
  }
  const authStore = useAuthStore()
  if (!authStore.isLoggedIn) {
    return { name: 'admin-login', query: { redirect: to.fullPath } }
  }
  if (!authStore.validated) {
    try {
      await authStore.fetchCurrentUser()
    } catch {
      authStore.logout()
      return { name: 'admin-login', query: { redirect: to.fullPath } }
    }
  }
  if (!authStore.isAdmin) {
    authStore.logout()
    return { name: 'admin-login' }
  }
  return true
})

router.afterEach((to) => {
  const siteName = useSettingsStore().siteName
  document.title = to.meta.title ? `${to.meta.title} · ${siteName}` : siteName
})

export default router
