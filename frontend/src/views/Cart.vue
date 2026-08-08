<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../api'
import { useCartStore } from '../stores/cart'
import type { CartView } from '../types'
import { discountLabel, formatPrice } from '../utils/format'

const cartStore = useCartStore()
const cart = ref<CartView | null>(null)

async function load() {
  cart.value = await api.cart()
  if (cart.value) cartStore.count = cart.value.itemCount
}

onMounted(load)

async function updateQuantity(id: number, quantity: number) {
  if (quantity < 1) return
  try {
    await api.updateCartItem(id, { quantity })
    await load()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '更新失败')
    await load()
  }
}

async function remove(id: number, name: string) {
  try {
    await ElMessageBox.confirm(`确定移除「${name}」吗？`, '移除商品', {
      confirmButtonText: '移除',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await api.removeCartItem(id)
    await load()
  } catch {
    // 用户取消
  }
}
</script>

<template>
  <div class="mx-auto max-w-6xl px-4 py-10 sm:px-6">
    <div class="mb-8 border-b border-line pb-6">
      <p class="text-[10px] tracking-[0.3em] text-ink-faint uppercase">Cart</p>
      <h1 class="font-display mt-1 text-3xl font-semibold">购物车</h1>
    </div>

    <div v-if="cart && cart.items.length === 0" class="border border-dashed border-line py-24 text-center">
      <p class="font-display text-2xl text-ink-soft">购物车空空如也</p>
      <p class="mt-3 text-sm text-ink-faint">去挑几件心仪的好物吧</p>
      <router-link to="/products" class="btn-ink mt-8">去逛逛 →</router-link>
    </div>

    <div v-else-if="cart" class="grid gap-8 lg:grid-cols-3">
      <div class="lg:col-span-2">
        <ul>
          <li v-for="item in cart.items" :key="item.id" class="flex items-center gap-4 border-b border-line py-5">
            <router-link :to="`/products/${item.slug}`" class="block h-16 w-16 shrink-0 overflow-hidden border border-line bg-ink/5">
              <img v-if="item.image" :src="item.image" :alt="item.name" class="h-full w-full object-cover" />
              <span v-else class="flex h-full w-full items-center justify-center font-display text-lg text-ink/15">
                {{ item.name.slice(0, 1) }}
              </span>
            </router-link>
            <div class="min-w-0 flex-1">
              <router-link :to="`/products/${item.slug}`" class="block truncate text-sm hover:text-vermilion">
                {{ item.name }}
              </router-link>
              <p class="num mt-0.5 text-xs text-ink-faint">{{ formatPrice(item.price) }} / 库存 {{ item.stock }}</p>
            </div>
            <input
              type="number"
              min="1"
              :max="Math.max(1, item.stock)"
              :value="item.quantity"
              class="input-base !w-20"
              @change="updateQuantity(item.id, Number(($event.target as HTMLInputElement).value))"
            />
            <span class="num shrink-0 text-sm">{{ formatPrice(item.price * item.quantity) }}</span>
            <button class="cursor-pointer text-xs text-ink-faint hover:text-vermilion" @click="remove(item.id, item.name)">
              移除
            </button>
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
              <dt>预估合计</dt>
              <dd class="num text-2xl font-medium text-vermilion">{{ formatPrice(cart.discountedTotal) }}</dd>
            </div>
          </dl>
          <router-link to="/checkout" class="btn-ink mt-6 w-full">去结算</router-link>
          <router-link to="/products" class="mt-4 block text-center text-xs text-ink-soft hover:text-ink">
            ← 继续逛逛
          </router-link>
        </div>
      </aside>
    </div>
  </div>
</template>
