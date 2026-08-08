<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../../api'
import { ALL_STATUSES, ORDER_STATUS_LABELS, type Order } from '../../types'
import { formatDateTime, formatPrice } from '../../utils/format'
import OrderStatusBadge from '../../components/OrderStatusBadge.vue'

const route = useRoute()
const order = ref<Order | null>(null)

onMounted(async () => {
  order.value = await api.adminOrder(Number(route.params.id))
})

async function changeStatus(status: string) {
  if (!order.value || status === order.value.status) return
  try {
    await ElMessageBox.confirm(
      `将订单状态改为「${ORDER_STATUS_LABELS[status as keyof typeof ORDER_STATUS_LABELS]}」？`,
      '修改状态',
      { confirmButtonText: '确认', cancelButtonText: '取消', type: 'warning' },
    )
    await api.adminUpdateOrderStatus(order.value.id, status)
    ElMessage.success('状态已更新')
    order.value = await api.adminOrder(order.value.id)
  } catch {
    // 取消或失败
  }
}
</script>

<template>
  <div v-if="order">
    <div class="mb-8 flex flex-wrap items-end justify-between gap-4 border-b border-line pb-6">
      <div>
        <p class="text-[10px] tracking-[0.3em] text-ink-faint uppercase">Order Detail</p>
        <h1 class="font-display mt-1 text-3xl font-semibold">订单 #{{ String(order.id).padStart(6, '0') }}</h1>
      </div>
      <div class="flex items-center gap-3">
        <OrderStatusBadge :status="order.status" />
        <el-select :model-value="order.status" size="small" style="width: 120px" @change="changeStatus">
          <el-option v-for="s in ALL_STATUSES" :key="s" :label="ORDER_STATUS_LABELS[s]" :value="s" />
        </el-select>
      </div>
    </div>

    <div class="grid gap-8 md:grid-cols-2">
      <div class="card">
        <p class="border-b border-line px-5 py-3 text-xs tracking-[0.25em] text-ink-faint uppercase">商品清单</p>
        <ul>
          <li v-for="item in order.items" :key="item.id" class="flex items-center justify-between gap-3 border-b border-line/60 px-5 py-3 text-sm last:border-0">
            <span class="flex min-w-0 items-center gap-2">
              <span class="truncate">{{ item.name }}</span>
              <span class="num shrink-0 text-xs text-ink-faint">× {{ item.quantity }}</span>
            </span>
            <span class="num shrink-0 text-xs text-ink-soft">
              {{ formatPrice(item.price) }} / 小计 {{ formatPrice(item.price * item.quantity) }}
            </span>
          </li>
        </ul>
      </div>

      <div class="space-y-6">
        <div class="card p-5">
          <p class="mb-3 text-xs tracking-[0.25em] text-ink-faint uppercase">用户与收货信息</p>
          <dl class="space-y-1.5 text-sm">
            <div class="flex justify-between gap-4">
              <dt class="shrink-0 text-ink-faint">用户</dt>
              <dd>{{ order.user?.name }}</dd>
            </div>
            <div class="flex justify-between gap-4">
              <dt class="shrink-0 text-ink-faint">邮箱</dt>
              <dd class="truncate">{{ order.user?.email }}</dd>
            </div>
            <div class="flex justify-between gap-4">
              <dt class="shrink-0 text-ink-faint">收货人</dt>
              <dd>{{ order.shippingName }}</dd>
            </div>
            <div class="flex justify-between gap-4">
              <dt class="shrink-0 text-ink-faint">电话</dt>
              <dd class="num">{{ order.shippingPhone }}</dd>
            </div>
            <div class="flex justify-between gap-4">
              <dt class="shrink-0 text-ink-faint">地址</dt>
              <dd class="text-right">{{ order.shippingAddress }}</dd>
            </div>
          </dl>
        </div>

        <div class="card p-5">
          <p class="mb-3 text-xs tracking-[0.25em] text-ink-faint uppercase">金额信息</p>
          <dl class="space-y-1.5 text-sm">
            <div class="flex justify-between gap-4">
              <dt class="text-ink-faint">订单金额</dt>
              <dd class="num">{{ formatPrice(order.total) }}</dd>
            </div>
            <template v-if="order.discountAmount > 0 && order.originalTotal != null">
              <div class="flex justify-between gap-4">
                <dt class="text-ink-faint">原价</dt>
                <dd class="num line-through">{{ formatPrice(order.originalTotal) }}</dd>
              </div>
              <div class="flex justify-between gap-4 text-vermilion">
                <dt class="text-ink-faint">折扣</dt>
                <dd class="num">-{{ formatPrice(order.discountAmount) }}</dd>
              </div>
            </template>
            <div class="flex justify-between gap-4">
              <dt class="text-ink-faint">下单时间</dt>
              <dd class="num">{{ formatDateTime(order.createdAt) }}</dd>
            </div>
            <div class="flex justify-between gap-4">
              <dt class="text-ink-faint">更新时间</dt>
              <dd class="num">{{ formatDateTime(order.updatedAt) }}</dd>
            </div>
          </dl>
        </div>
      </div>
    </div>
  </div>
</template>
