<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../api'
import { useCartStore } from '../stores/cart'
import type { CartView } from '../types'
import { discountLabel, formatPrice } from '../utils/format'

const router = useRouter()
const cartStore = useCartStore()
const cart = ref<CartView | null>(null)
const name = ref('')
const address = ref('')
const phone = ref('')
const error = ref('')
const submitting = ref(false)

onMounted(async () => {
  cart.value = await api.cart()
  if (cart.value && cart.value.items.length === 0) {
    router.replace('/cart')
  }
})

async function submit() {
  error.value = ''
  submitting.value = true
  try {
    const result = await api.placeOrder({ name: name.value, address: address.value, phone: phone.value })
    await cartStore.refresh()
    router.push(`/orders/${result.id}`)
  } catch (e: any) {
    error.value = e.response?.data?.message || '下单失败，请检查收货信息'
    submitting.value = false
  }
}
</script>

<template>
  <div class="mx-auto max-w-6xl px-4 py-10 sm:px-6">
    <div class="mb-8 border-b border-line pb-6">
      <p class="text-[10px] tracking-[0.3em] text-ink-faint uppercase">Checkout</p>
      <h1 class="font-display mt-1 text-3xl font-semibold">结算</h1>
    </div>

    <div v-if="cart" class="grid gap-8 lg:grid-cols-3">
      <div class="lg:col-span-2">
        <h2 class="font-display mb-4 text-lg font-semibold">收货信息</h2>
        <form class="space-y-4" @submit.prevent="submit">
          <p v-if="error" class="border border-vermilion/30 bg-vermilion-light px-3 py-2 text-sm text-vermilion">{{ error }}</p>
          <div>
            <label class="mb-1.5 block text-xs font-medium tracking-widest text-ink-soft uppercase">收货人</label>
            <input v-model="name" class="input-base" required placeholder="收货人姓名" maxlength="30" />
          </div>
          <div>
            <label class="mb-1.5 block text-xs font-medium tracking-widest text-ink-soft uppercase">联系电话</label>
            <input v-model="phone" class="input-base" required placeholder="手机号或座机" maxlength="20" />
          </div>
          <div>
            <label class="mb-1.5 block text-xs font-medium tracking-widest text-ink-soft uppercase">收货地址</label>
            <textarea v-model="address" class="input-base resize-y" rows="3" required placeholder="省市区 + 详细地址" maxlength="200"></textarea>
          </div>
          <button type="submit" class="btn-primary" :disabled="submitting">
            {{ submitting ? '提交中…' : '提交订单' }}
          </button>
        </form>

        <h2 class="font-display mt-10 mb-4 text-lg font-semibold">商品清单</h2>
        <ul class="border-t border-line">
          <li v-for="item in cart.items" :key="item.id" class="flex items-center justify-between gap-4 border-b border-line py-3 text-sm">
            <span class="flex min-w-0 items-center gap-3">
              <span class="truncate">{{ item.name }}</span>
              <span class="num shrink-0 text-xs text-ink-faint">× {{ item.quantity }}</span>
            </span>
            <span class="num shrink-0">{{ formatPrice(item.price * item.quantity) }}</span>
          </li>
        </ul>
      </div>

      <aside>
        <div class="card p-6">
          <p class="mb-4 text-[10px] tracking-[0.3em] text-ink-faint uppercase">订单摘要</p>
          <dl class="space-y-2 text-sm">
            <div class="flex justify-between text-ink-soft">
              <dt>商品件数</dt>
              <dd class="num">{{ cart.itemCount }} 件</dd>
            </div>
            <template v-if="cart.discountAmount > 0">
              <div class="flex justify-between text-ink-soft">
                <dt>商品原价</dt>
                <dd class="num line-through">{{ formatPrice(cart.originalTotal) }}</dd>
              </div>
              <div class="flex justify-between text-vermilion">
                <dt>{{ cart.tier.name }}会员 · {{ discountLabel(cart.tier.rate) }}</dt>
                <dd class="num">-{{ formatPrice(cart.discountAmount) }}</dd>
              </div>
            </template>
            <div class="hairline !my-4" />
            <div class="flex items-baseline justify-between">
              <dt>应付合计</dt>
              <dd class="num text-2xl font-medium text-vermilion">{{ formatPrice(cart.discountedTotal) }}</dd>
            </div>
          </dl>
          <p class="mt-4 text-[10px] leading-4 text-ink-faint">
            提交订单即视为同意模拟支付流程；支付按钮将在订单详情中出现。
          </p>
          <router-link to="/cart" class="mt-4 block text-center text-xs text-ink-soft hover:text-ink">
            ← 返回购物车
          </router-link>
        </div>
      </aside>
    </div>
  </div>
</template>
