<script setup lang="ts">
import { useRoute } from 'vue-router'

const route = useRoute()
const navItems = [
  { path: '/admin', label: '仪表盘', icon: '◈' },
  { path: '/admin/products', label: '商品管理', icon: '◻' },
  { path: '/admin/categories', label: '分类管理', icon: '◫' },
  { path: '/admin/orders', label: '订单管理', icon: '◱' },
  { path: '/admin/users', label: '用户管理', icon: '◉' },
]

function isActive(path: string) {
  if (path === '/admin') return route.path === '/admin'
  return route.path.startsWith(path)
}
</script>

<template>
  <div class="flex min-h-screen bg-paper">
    <aside class="w-52 shrink-0 border-r border-line bg-card">
      <div class="sticky top-0 flex h-screen flex-col">
        <router-link to="/" class="border-b border-line px-5 py-5">
          <span class="font-display text-lg font-semibold tracking-[0.15em]">MINI MALL</span>
          <span class="mt-1 block text-[10px] tracking-[0.3em] text-ink-faint uppercase">管理后台</span>
        </router-link>
        <nav class="flex-1 space-y-1 p-4">
          <router-link
            v-for="item in navItems"
            :key="item.path"
            :to="item.path"
            class="flex items-center gap-2.5 px-3 py-2 text-sm transition-colors"
            :class="isActive(item.path) ? 'bg-ink text-paper' : 'text-ink-soft hover:bg-ink/5 hover:text-ink'"
          >
            <span class="text-xs opacity-70">{{ item.icon }}</span>
            {{ item.label }}
          </router-link>
        </nav>
        <router-link to="/" class="border-t border-line px-5 py-4 text-xs text-ink-faint transition-colors hover:text-ink">
          ← 返回商城
        </router-link>
      </div>
    </aside>
    <main class="min-w-0 flex-1 px-6 py-8 sm:px-10">
      <router-view />
    </main>
  </div>
</template>
