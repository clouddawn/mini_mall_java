<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api } from '../../api'
import type { AdminStats } from '../../types'
import { formatDate, formatPrice } from '../../utils/format'
import OrderStatusBadge from '../../components/OrderStatusBadge.vue'

const stats = ref<AdminStats | null>(null)

onMounted(async () => {
  stats.value = await api.adminStats()
})

const cards = (s: AdminStats) => [
  { label: '商品总数', value: String(s.productCount) },
  { label: '分类数', value: String(s.categoryCount) },
  { label: '注册用户', value: String(s.userCount) },
  { label: '订单总数', value: String(s.orderCount) },
  { label: '待支付', value: String(s.pendingOrders) },
  { label: '累计营收（非取消）', value: formatPrice(s.revenue), accent: true },
]
</script>

<template>
  <div v-if="stats">
    <div class="mb-8 border-b border-line pb-6">
      <p class="text-[10px] tracking-[0.3em] text-ink-faint uppercase">Dashboard</p>
      <h1 class="font-display mt-1 text-3xl font-semibold">仪表盘</h1>
    </div>

    <div class="grid grid-cols-2 gap-4 md:grid-cols-3">
      <div v-for="c in cards(stats)" :key="c.label" class="card p-5">
        <p class="text-xs text-ink-faint">{{ c.label }}</p>
        <p class="num mt-2 text-2xl font-medium" :class="c.accent ? 'text-vermilion' : ''">{{ c.value }}</p>
      </div>
    </div>

    <h2 class="font-display mt-10 mb-4 text-lg font-semibold">最近订单</h2>
    <el-table :data="stats.recentOrders" border stripe class="card">
      <el-table-column label="订单号" width="120">
        <template #default="{ row }">
          <router-link :to="`/admin/orders/${row.id}`" class="num text-ink hover:text-vermilion">
            #{{ String(row.id).padStart(6, '0') }}
          </router-link>
        </template>
      </el-table-column>
      <el-table-column prop="user.name" label="用户" width="140" />
      <el-table-column label="件数" width="90">
        <template #default="{ row }">{{ row.items.reduce((s: number, i: any) => s + i.quantity, 0) }}</template>
      </el-table-column>
      <el-table-column label="金额" width="120">
        <template #default="{ row }">
          <span class="num">{{ formatPrice(row.total) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="110">
        <template #default="{ row }"><OrderStatusBadge :status="row.status" /></template>
      </el-table-column>
      <el-table-column label="时间">
        <template #default="{ row }">
          <span class="num text-xs text-ink-faint">{{ formatDate(row.createdAt) }}</span>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>
