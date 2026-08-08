<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useCartStore } from '../stores/cart'

const auth = useAuthStore()
const cart = useCartStore()
const route = useRoute()
const router = useRouter()
const login = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)

async function submit() {
  error.value = ''
  loading.value = true
  try {
    await auth.login(login.value, password.value)
    await cart.refresh()
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    router.push(redirect.startsWith('/') ? redirect : '/')
  } catch (e: any) {
    error.value = e.response?.data?.message || '登录失败，请稍后重试'
    loading.value = false
  }
}
</script>

<template>
  <div>
    <p class="mb-1 text-[10px] tracking-[0.3em] text-ink-faint uppercase">Sign In</p>
    <h1 class="font-display mb-6 text-2xl font-semibold">登录</h1>
    <p v-if="error" class="mb-4 border border-vermilion/30 bg-vermilion-light px-3 py-2 text-sm text-vermilion">
      {{ error }}
    </p>
    <form class="space-y-4" @submit.prevent="submit">
      <div>
        <label class="mb-1.5 block text-xs font-medium tracking-widest text-ink-soft uppercase">邮箱或昵称</label>
        <input v-model="login" class="input-base" required autocomplete="username" />
      </div>
      <div>
        <label class="mb-1.5 block text-xs font-medium tracking-widest text-ink-soft uppercase">密码</label>
        <input v-model="password" type="password" class="input-base" required autocomplete="current-password" minlength="6" />
      </div>
      <button type="submit" class="btn-ink w-full" :disabled="loading">{{ loading ? '登录中…' : '登录' }}</button>
    </form>
    <p class="mt-6 text-center text-xs text-ink-faint">
      还没有账号？
      <router-link to="/register" class="text-ink-soft underline-offset-4 hover:text-ink hover:underline">立即注册</router-link>
    </p>
  </div>
</template>
