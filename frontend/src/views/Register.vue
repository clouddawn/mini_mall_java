<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useCartStore } from '../stores/cart'

const auth = useAuthStore()
const cart = useCartStore()
const router = useRouter()
const name = ref('')
const email = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)

async function submit() {
  error.value = ''
  loading.value = true
  try {
    await auth.register(name.value, email.value, password.value)
    await cart.refresh()
    router.push('/')
  } catch (e: any) {
    error.value = e.response?.data?.message || '注册失败，请稍后重试'
    loading.value = false
  }
}
</script>

<template>
  <div>
    <p class="mb-1 text-[10px] tracking-[0.3em] text-ink-faint uppercase">Sign Up</p>
    <h1 class="font-display mb-6 text-2xl font-semibold">注册</h1>
    <p v-if="error" class="mb-4 border border-vermilion/30 bg-vermilion-light px-3 py-2 text-sm text-vermilion">
      {{ error }}
    </p>
    <form class="space-y-4" @submit.prevent="submit">
      <div>
        <label class="mb-1.5 block text-xs font-medium tracking-widest text-ink-soft uppercase">昵称</label>
        <input v-model="name" class="input-base" required maxlength="30" autocomplete="nickname" />
      </div>
      <div>
        <label class="mb-1.5 block text-xs font-medium tracking-widest text-ink-soft uppercase">邮箱</label>
        <input v-model="email" type="email" class="input-base" required autocomplete="email" />
      </div>
      <div>
        <label class="mb-1.5 block text-xs font-medium tracking-widest text-ink-soft uppercase">密码</label>
        <input v-model="password" type="password" class="input-base" required autocomplete="new-password" minlength="6" />
      </div>
      <button type="submit" class="btn-ink w-full" :disabled="loading">{{ loading ? '注册中…' : '注册' }}</button>
    </form>
    <p class="mt-6 text-center text-xs text-ink-faint">
      已有账号？
      <router-link to="/login" class="text-ink-soft underline-offset-4 hover:text-ink hover:underline">去登录</router-link>
    </p>
  </div>
</template>
