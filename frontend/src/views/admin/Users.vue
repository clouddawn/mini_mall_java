<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../../api'
import { tierInfo, type AdminUser } from '../../types'
import { formatPrice } from '../../utils/format'

const users = ref<AdminUser[]>([])
const selfId = ref(0)

onMounted(async () => {
  const me = await api.me()
  selfId.value = me.id
  users.value = await api.adminUsers()
})

async function remove(user: AdminUser) {
  try {
    await ElMessageBox.confirm(`确定删除用户「${user.name}」吗？`, '删除用户', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await api.adminDeleteUser(user.id)
    ElMessage.success('已删除')
    users.value = await api.adminUsers()
  } catch {
    // 取消或失败
  }
}
</script>

<template>
  <div>
    <div class="mb-8 border-b border-line pb-6">
      <p class="text-[10px] tracking-[0.3em] text-ink-faint uppercase">Users</p>
      <h1 class="font-display mt-1 text-3xl font-semibold">用户管理</h1>
      <p class="num mt-1 text-xs text-ink-faint">共 {{ users.length }} 个用户</p>
    </div>

    <el-table :data="users" border stripe>
      <el-table-column prop="id" label="ID" width="70">
        <template #default="{ row }"><span class="num text-xs text-ink-faint">#{{ row.id }}</span></template>
      </el-table-column>
      <el-table-column label="昵称" min-width="130">
        <template #default="{ row }">
          <router-link :to="`/admin/users/${row.id}`" class="font-medium hover:text-vermilion">{{ row.name }}</router-link>
        </template>
      </el-table-column>
      <el-table-column prop="email" label="邮箱" min-width="200" />
      <el-table-column label="角色" width="90">
        <template #default="{ row }">
          <el-tag v-if="row.role === 'ADMIN'" type="danger" effect="dark">管理员</el-tag>
          <el-tag v-else type="info" effect="plain">用户</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="会员" width="90">
        <template #default="{ row }">
          <el-tag v-if="row.membershipLevel > 0" :class="tierInfo(row.membershipLevel).badge" effect="plain">
            {{ tierInfo(row.membershipLevel).name }}
          </el-tag>
          <span v-else class="text-xs text-ink-faint">—</span>
        </template>
      </el-table-column>
      <el-table-column label="累计消费" width="130">
        <template #default="{ row }"><span class="num">{{ formatPrice(row.totalSpent) }}</span></template>
      </el-table-column>
      <el-table-column prop="orderCount" label="订单" width="70" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="$router.push(`/admin/users/${row.id}`)">编辑</el-button>
          <el-button v-if="row.id !== selfId" link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>
