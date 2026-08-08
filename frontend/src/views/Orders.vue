<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api } from '../api'
import type { Order } from '../types'
import { formatPrice, formatDateTime } from '../utils/format'
import OrderStatusBadge from '../components/OrderStatusBadge.vue'

const orders = ref<Order[]>([])

onMounted(async () => {
  orders.value = await api.myOrders()
})
</script>

<template>
  <div class="mx-auto max-w-4xl px-4 py-10 sm:px-6">
    <div class="mb-8 border-b border-line pb-6">
      <p class="text-[10px] tracking-[0.3em] text-ink-faint uppercase">Orders</p>
      <h1 class="font-display mt-1 text-3xl font-semibold">我的订单</h1>
    </div>

    <div v-if="orders.length === 0" class="border border-dashed border-line py-24 text-center">
      <p class="font-display text-2xl text-ink-soft">还没有订单</p>
      <p class="mt-3 text-sm text-ink-faint">完成第一笔模拟购物吧</p>
      <router-link to="/products" class="btn-ink mt-8">去逛逛 →</router-link>
    </div>

    <ul v-else class="space-y-6">
      <li v-for="order in orders" :key="order.id" class="card">
        <div class="flex flex-wrap items-center justify-between gap-3 border-b border-line px-5 py-3">
          <div class="flex items-center gap-4">
            <router-link :to="`/orders/${order.id}`" class="num text-sm font-medium hover:text-vermilion">
              订单 #{{ String(order.id).padStart(6, '0') }}
            </router-link>
            <span class="text-xs text-ink-faint">{{ formatDateTime(order.createdAt) }}</span>
          </div>
          <OrderStatusBadge :status="order.status" />
        </div>
        <div class="flex items-center gap-4 px-5 py-4">
          <div class="flex -space-x-3">
            <span
              v-for="item in order.items.slice(0, 3)"
              :key="item.id"
              class="flex h-12 w-12 items-center justify-center overflow-hidden rounded-full border-2 border-card bg-ink/5"
            >
              <img v-if="item.image" :src="item.image" alt="" class="h-full w-full object-cover" />
              <span v-else class="font-display text-base text-ink/20">{{ item.name.slice(0, 1) }}</span>
            </span>
          </div>
          <p class="min-w-0 flex-1 truncate text-sm text-ink-soft">
            {{ order.items.map((i) => i.name).join('、') }}
          </p>
          <span class="num shrink-0 text-base font-medium">{{ formatPrice(order.total) }}</span>
          <router-link :to="`/orders/${order.id}`" class="btn-outline shrink-0 !px-3 !py-1.5 !text-xs">
            详情
          </router-link>
        </div>
      </li>
    </ul>
  </div>
</template>
