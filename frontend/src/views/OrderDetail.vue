<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../api'
import type { Order, OrderStatus } from '../types'
import { ORDER_STATUS_LABELS } from '../types'
import { formatPrice, formatDateTime } from '../utils/format'
import OrderStatusBadge from '../components/OrderStatusBadge.vue'

const route = useRoute()
const order = ref<Order | null>(null)

const steps: OrderStatus[] = ['PENDING', 'PAID', 'SHIPPED', 'DELIVERED']

const currentStep = computed(() => {
  if (!order.value) return -1
  return steps.indexOf(order.value.status)
})

onMounted(load)

async function load() {
  order.value = await api.orderDetail(Number(route.params.id))
}

async function pay() {
  try {
    await ElMessageBox.confirm(`确认支付 ¥${((order.value?.total ?? 0) / 100).toFixed(2)} 吗？（模拟支付）`, '模拟支付', {
      confirmButtonText: '确认支付',
      cancelButtonText: '取消',
      type: 'info',
    })
    await api.payOrder(order.value!.id)
    ElMessage.success('支付成功')
    await load()
  } catch {
    // 取消或失败
  }
}

async function cancel() {
  try {
    await ElMessageBox.confirm('确定取消该订单吗？库存将自动归还。', '取消订单', {
      confirmButtonText: '取消订单',
      cancelButtonText: '再想想',
      type: 'warning',
    })
    await api.cancelOrder(order.value!.id)
    ElMessage.success('订单已取消')
    await load()
  } catch {
    // 取消或失败
  }
}
</script>

<template>
  <div v-if="order" class="mx-auto max-w-4xl px-4 py-10 sm:px-6">
    <div class="mb-8 flex flex-wrap items-end justify-between gap-4 border-b border-line pb-6">
      <div>
        <p class="text-[10px] tracking-[0.3em] text-ink-faint uppercase">Order Detail</p>
        <h1 class="font-display mt-1 text-3xl font-semibold">订单 #{{ String(order.id).padStart(6, '0') }}</h1>
      </div>
      <OrderStatusBadge :status="order.status" />
    </div>

    <div v-if="order.status !== 'CANCELLED'" class="card mb-8 px-6 py-5">
      <div class="flex items-center">
        <div v-for="(step, i) in steps" :key="step" class="flex items-center" :class="i < steps.length - 1 ? 'flex-1' : ''">
          <div class="flex flex-col items-center gap-1.5">
            <span
              class="num flex h-7 w-7 items-center justify-center rounded-full text-xs"
              :class="i <= currentStep ? 'bg-vermilion text-white' : 'bg-ink/10 text-ink-faint'"
            >
              {{ i + 1 }}
            </span>
            <span class="text-[10px] whitespace-nowrap" :class="i <= currentStep ? 'text-ink' : 'text-ink-faint'">
              {{ ORDER_STATUS_LABELS[step] }}
            </span>
          </div>
          <div v-if="i < steps.length - 1" class="mx-2 mb-5 h-px flex-1" :class="i < currentStep ? 'bg-vermilion' : 'bg-line'" />
        </div>
      </div>
    </div>
    <p v-else class="mb-8 border border-vermilion/20 bg-vermilion-light/60 px-4 py-3 text-sm text-vermilion">
      该订单已取消，库存已归还。
    </p>

    <div v-if="order.status === 'PENDING' || order.status === 'PAID'" class="card mb-8 flex flex-wrap items-center justify-between gap-4 p-5">
      <div>
        <p class="text-sm text-ink-soft">待处理订单</p>
        <p class="num mt-0.5 text-2xl font-medium text-vermilion">{{ formatPrice(order.total) }}</p>
      </div>
      <div class="flex gap-3">
        <button v-if="order.status === 'PENDING'" class="btn-primary" @click="pay">模拟支付</button>
        <button class="btn-outline" @click="cancel">取消订单</button>
      </div>
    </div>

    <div class="grid gap-8 md:grid-cols-5">
      <div class="md:col-span-3">
        <h2 class="font-display mb-3 text-lg font-semibold">商品清单</h2>
        <ul class="border-t border-line">
          <li v-for="item in order.items" :key="item.id" class="flex gap-4 border-b border-line py-4">
            <router-link :to="`/products/${item.slug}`" class="block h-14 w-14 shrink-0 overflow-hidden border border-line bg-ink/5">
              <img v-if="item.image" :src="item.image" :alt="item.name" class="h-full w-full object-cover" />
              <span v-else class="flex h-full w-full items-center justify-center font-display text-lg text-ink/15">
                {{ item.name.slice(0, 1) }}
              </span>
            </router-link>
            <div class="flex min-w-0 flex-1 items-center justify-between gap-3">
              <div class="min-w-0">
                <router-link :to="`/products/${item.slug}`" class="block truncate text-sm hover:text-vermilion">
                  {{ item.name }}
                </router-link>
                <p class="num mt-0.5 text-xs text-ink-faint">{{ formatPrice(item.price) }} × {{ item.quantity }}</p>
              </div>
              <span class="num shrink-0 text-sm">{{ formatPrice(item.price * item.quantity) }}</span>
            </div>
          </li>
        </ul>
      </div>

      <div class="md:col-span-2">
        <h2 class="font-display mb-3 text-lg font-semibold">订单信息</h2>
        <div class="card p-5">
          <dl class="space-y-2 text-sm">
            <div class="flex justify-between gap-4">
              <dt class="shrink-0 text-ink-faint">下单时间</dt>
              <dd class="num text-right">{{ formatDateTime(order.createdAt) }}</dd>
            </div>
            <div class="flex justify-between gap-4">
              <dt class="shrink-0 text-ink-faint">收货人</dt>
              <dd class="text-right">{{ order.shippingName }}</dd>
            </div>
            <div class="flex justify-between gap-4">
              <dt class="shrink-0 text-ink-faint">联系电话</dt>
              <dd class="num text-right">{{ order.shippingPhone }}</dd>
            </div>
            <div class="flex justify-between gap-4">
              <dt class="shrink-0 text-ink-faint">收货地址</dt>
              <dd class="text-right">{{ order.shippingAddress }}</dd>
            </div>
          </dl>
          <div class="hairline my-4" />
          <template v-if="order.discountAmount > 0 && order.originalTotal != null">
            <div class="mb-2 flex items-baseline justify-between text-sm text-ink-soft">
              <span>商品原价</span>
              <span class="num line-through">{{ formatPrice(order.originalTotal) }}</span>
            </div>
            <div class="mb-2 flex items-baseline justify-between text-sm text-vermilion">
              <span>会员折扣</span>
              <span class="num">-{{ formatPrice(order.discountAmount) }}</span>
            </div>
          </template>
          <div class="flex items-baseline justify-between">
            <span class="text-sm">订单金额</span>
            <span class="num text-2xl font-medium text-vermilion">{{ formatPrice(order.total) }}</span>
          </div>
        </div>
        <router-link to="/orders" class="mt-4 block text-center text-xs text-ink-soft hover:text-ink">
          ← 返回订单列表
        </router-link>
      </div>
    </div>
  </div>
</template>
