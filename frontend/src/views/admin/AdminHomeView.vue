<script setup lang="ts">
import { RouterLink } from 'vue-router'
import PixelCard from '@/components/pixel/PixelCard.vue'
import PixelTag from '@/components/pixel/PixelTag.vue'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()

const quickLinks = [
  { label: '➕ 写文章', to: '/admin/articles/new' },
  { label: '📄 文章管理', to: '/admin/articles' },
  { label: '📁 分类管理', to: '/admin/categories' },
  { label: '🔖 标签管理', to: '/admin/tags' },
  { label: '⚙️ 站点设置', to: '/admin/settings' },
]
</script>

<template>
  <div class="space-y-8">
    <PixelCard bold title="控制台">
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
            <dt class="text-[color:var(--greyFont)]">昵称</dt>
            <dd class="font-semibold text-[color:var(--fontColor)]">{{ authStore.user?.nickname || '-' }}</dd>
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
  </div>
</template>
