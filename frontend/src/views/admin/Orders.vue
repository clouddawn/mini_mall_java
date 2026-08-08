<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../../api'
import { ALL_STATUSES, ORDER_STATUS_LABELS, type Order } from '../../types'
import { formatDateTime, formatPrice } from '../../utils/format'
import OrderStatusBadge from '../../components/OrderStatusBadge.vue'

const orders = ref<Order[]>([])

onMounted(async () => {
  orders.value = await api.adminOrders()
})

async function changeStatus(order: Order, status: string) {
  if (status === order.status) return
  try {
    await ElMessageBox.confirm(
      `将订单 #${String(order.id).padStart(6, '0')} 状态改为「${ORDER_STATUS_LABELS[status as keyof typeof ORDER_STATUS_LABELS]}」？`,
      '修改状态',
      { confirmButtonText: '确认', cancelButtonText: '取消', type: 'warning' },
    )
    await api.adminUpdateOrderStatus(order.id, status)
    ElMessage.success('状态已更新')
    orders.value = await api.adminOrders()
  } catch (e: any) {
    if (e !== 'cancel' && e !== 'close') {
      ElMessage.error(e.response?.data?.message || '修改失败')
    }
    orders.value = await api.adminOrders()
  }
}
</script>

<template>
  <div>
    <div class="mb-8 border-b border-line pb-6">
      <p class="text-[10px] tracking-[0.3em] text-ink-faint uppercase">Orders</p>
      <h1 class="font-display mt-1 text-3xl font-semibold">订单管理</h1>
      <p class="num mt-1 text-xs text-ink-faint">共 {{ orders.length }} 笔订单</p>
    </div>

    <el-table :data="orders" border stripe>
      <el-table-column label="订单号" width="120">
        <template #default="{ row }">
          <router-link :to="`/admin/orders/${row.id}`" class="num hover:text-vermilion">
            #{{ String(row.id).padStart(6, '0') }}
          </router-link>
        </template>
      </el-table-column>
      <el-table-column prop="user.name" label="用户" width="120" />
      <el-table-column label="件数" width="80">
        <template #default="{ row }">{{ row.items.reduce((s: number, i: any) => s + i.quantity, 0) }} 件</template>
      </el-table-column>
      <el-table-column label="金额" width="120">
        <template #default="{ row }"><span class="num">{{ formatPrice(row.total) }}</span></template>
      </el-table-column>
      <el-table-column label="状态" width="110">
        <template #default="{ row }"><OrderStatusBadge :status="row.status" /></template>
      </el-table-column>
      <el-table-column label="时间" min-width="150">
        <template #default="{ row }"><span class="num text-xs text-ink-faint">{{ formatDateTime(row.createdAt) }}</span></template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-select :model-value="row.status" size="small" style="width: 110px" @change="(v: string) => changeStatus(row, v)">
            <el-option v-for="s in ALL_STATUSES" :key="s" :label="ORDER_STATUS_LABELS[s]" :value="s" />
          </el-select>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>
