<script setup lang="ts">
import { onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useCartStore } from '../stores/cart'
import { tierInfo } from '../types'

const auth = useAuthStore()
const cart = useCartStore()
const router = useRouter()

async function refreshCart() {
  if (auth.user) {
    await cart.refresh()
  } else {
    cart.reset()
  }
}

onMounted(refreshCart)
watch(() => auth.user, refreshCart)

async function logout() {
  await auth.logout()
  cart.reset()
  router.push('/')
}
</script>

<template>
  <div class="flex min-h-screen flex-col">
    <header class="sticky top-0 z-40 border-b border-line bg-paper/95 backdrop-blur">
      <div class="mx-auto flex h-16 max-w-6xl items-center justify-between px-4 sm:px-6">
        <router-link to="/" class="flex items-baseline gap-2">
          <span class="font-display text-xl font-semibold tracking-[0.15em]">MINI MALL</span>
          <span class="hidden text-[10px] tracking-[0.3em] text-ink-faint uppercase md:inline">精选好物</span>
        </router-link>

        <nav class="flex items-center gap-5 sm:gap-6">
          <router-link to="/products" class="text-xs tracking-widest text-ink-soft transition-colors hover:text-ink">
            全部商品
          </router-link>

          <router-link to="/cart" class="group relative flex items-center gap-1.5 text-ink-soft transition-colors hover:text-ink" aria-label="购物车">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <path d="M6 7h12l1.2 13H4.8L6 7Z" />
              <path d="M9 10V6a3 3 0 0 1 6 0v4" />
            </svg>
            <span v-if="cart.count > 0" class="num absolute -top-1.5 -right-2 flex h-4 min-w-4 items-center justify-center rounded-full bg-vermilion px-1 text-[10px] text-white">
              {{ cart.count }}
            </span>
            <span class="hidden text-xs sm:inline">购物车</span>
          </router-link>

          <template v-if="auth.user">
            <router-link v-if="auth.user.role === 'ADMIN'" to="/admin" class="text-xs tracking-widest text-vermilion transition-colors hover:text-vermilion-dark">
              后台
            </router-link>
            <router-link to="/profile" class="flex items-center gap-1.5" title="我的">
              <span class="hidden text-xs text-ink-soft transition-colors hover:text-ink sm:inline">{{ auth.user.name }}</span>
              <span v-if="tierInfo(auth.user.membershipLevel).level > 0" class="rounded-full bg-amber-100 px-1.5 py-0.5 text-[10px] font-medium text-amber-800">
                {{ tierInfo(auth.user.membershipLevel).name }}
              </span>
            </router-link>
            <button @click="logout" class="cursor-pointer text-xs text-ink-faint transition-colors hover:text-ink">退出</button>
          </template>
          <template v-else>
            <router-link to="/login" class="text-xs tracking-widest text-ink-soft transition-colors hover:text-ink">登录</router-link>
            <router-link to="/register" class="btn-ink px-3 py-1.5 text-xs">注册</router-link>
          </template>
        </nav>
      </div>
    </header>

    <main class="flex-1">
      <router-view />
    </main>

    <footer class="border-t border-line py-10">
      <div class="mx-auto max-w-6xl px-4 text-center sm:px-6">
        <p class="font-display text-sm tracking-[0.3em] text-ink-faint">MINI MALL · 微型精品商城</p>
        <p class="mt-2 text-xs text-ink-faint">练习项目 · 所有支付均为模拟 · 从浏览到收货的完整体验</p>
      </div>
    </footer>
  </div>
</template>
