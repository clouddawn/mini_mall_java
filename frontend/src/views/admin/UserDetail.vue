<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../../api'
import { MEMBERSHIP_TIERS, tierInfo, type UserDetail } from '../../types'
import { discountLabel, formatDateTime, formatPrice } from '../../utils/format'
import OrderStatusBadge from '../../components/OrderStatusBadge.vue'

const route = useRoute()
const router = useRouter()
const data = ref<UserDetail | null>(null)
const selfId = ref(0)
const loading = ref(false)
const error = ref('')

const form = reactive({ name: '', role: 'USER' })
const isSelf = computed(() => data.value?.user.id === selfId.value)

onMounted(async () => {
  const me = await api.me()
  selfId.value = me.id
  data.value = await api.adminUser(Number(route.params.id))
  if (!data.value) return
  form.name = data.value.user.name
  form.role = data.value.user.role
})

const tier = computed(() => (data.value ? tierInfo(data.value.user.membershipLevel) : MEMBERSHIP_TIERS[0]))
const nextTier = computed(() => {
  if (!data.value) return null
  return MEMBERSHIP_TIERS.find((t) => t.level === data.value!.user.membershipLevel + 1) ?? null
})
const progress = computed(() => {
  if (!data.value || !nextTier.value) return 100
  const span = nextTier.value.threshold - tier.value.threshold
  if (span <= 0) return 100
  return Math.min(100, Math.round(((data.value.user.totalSpent - tier.value.threshold) / span) * 100))
})

async function save() {
  if (!data.value) return
  error.value = ''
  loading.value = true
  try {
    await api.adminUpdateUser(data.value.user.id, { name: form.name, role: form.role })
    ElMessage.success('已保存')
    data.value = await api.adminUser(data.value.user.id)
  } catch (e: any) {
    error.value = e.response?.data?.message || '保存失败'
  } finally {
    loading.value = false
  }
}

async function remove() {
  if (!data.value) return
  try {
    await ElMessageBox.confirm(`确定删除用户「${data.value.user.name}」吗？`, '删除用户', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await api.adminDeleteUser(data.value.user.id)
    ElMessage.success('已删除')
    router.push('/admin/users')
  } catch {
    // 取消或失败
  }
}
</script>

<template>
  <div v-if="data">
    <div class="mb-8 flex flex-wrap items-end justify-between gap-4 border-b border-line pb-6">
      <div>
        <p class="text-[10px] tracking-[0.3em] text-ink-faint uppercase">Users / Detail</p>
        <h1 class="font-display mt-1 text-3xl font-semibold">用户 #{{ String(data.user.id).padStart(4, '0') }}</h1>
      </div>
      <el-button v-if="!isSelf" type="danger" plain @click="remove">删除用户</el-button>
    </div>

    <div class="grid gap-8 lg:grid-cols-2">
      <div class="card p-6">
        <p class="mb-4 text-xs tracking-[0.25em] text-ink-faint uppercase">用户信息（可编辑）</p>
        <p v-if="error" class="mb-4 border border-vermilion/30 bg-vermilion-light px-3 py-2 text-sm text-vermilion">{{ error }}</p>
        <el-form :model="form" label-position="top">
          <el-form-item label="昵称" required>
            <el-input v-model="form.name" maxlength="30" />
          </el-form-item>
          <el-form-item label="角色">
            <el-select v-model="form.role" :disabled="isSelf" class="!w-full">
              <el-option label="用户" value="USER" />
              <el-option label="管理员" value="ADMIN" />
            </el-select>
            <p v-if="isSelf" class="mt-1 text-xs text-ink-faint">不能修改自己的角色</p>
          </el-form-item>
          <el-button type="primary" :loading="loading" @click="save">保存修改</el-button>
        </el-form>
        <div class="hairline my-5" />
        <dl class="space-y-1.5 text-sm">
          <div class="flex justify-between gap-4">
            <dt class="shrink-0 text-ink-faint">邮箱</dt>
            <dd class="truncate">{{ data.user.email }}</dd>
          </div>
          <div class="flex justify-between gap-4">
            <dt class="shrink-0 text-ink-faint">注册时间</dt>
            <dd class="num">{{ formatDateTime(data.user.createdAt) }}</dd>
          </div>
        </dl>
      </div>

      <div class="card p-6">
        <p class="mb-4 text-xs tracking-[0.25em] text-ink-faint uppercase">会员信息（只读）</p>
        <div class="flex items-center justify-between">
          <span class="text-sm text-ink-soft">心悦等级</span>
          <el-tag v-if="tier.level > 0" :class="tier.badge" effect="plain">{{ tier.name }}</el-tag>
          <span v-else class="text-sm text-ink-faint">普通用户</span>
        </div>
        <div v-if="tier.level > 0" class="mt-2 flex items-center justify-between">
          <span class="text-sm text-ink-soft">当前折扣</span>
          <span class="num text-lg font-medium text-vermilion">{{ discountLabel(tier.rate) }}</span>
        </div>
        <div class="mt-2 flex items-center justify-between">
          <span class="text-sm text-ink-soft">累计消费</span>
          <span class="num">{{ formatPrice(data.user.totalSpent) }}</span>
        </div>
        <div class="mt-4 h-1.5 overflow-hidden rounded-full bg-ink/10">
          <div class="h-full rounded-full bg-vermilion" :style="{ width: `${progress}%` }" />
        </div>
        <p v-if="nextTier" class="mt-2 text-xs text-ink-faint">
          再消费 <span class="num">{{ formatPrice(Math.max(0, nextTier.threshold - data.user.totalSpent)) }}</span> 升级为
          「{{ nextTier.name }}」（{{ nextTier.discount }}）
        </p>
        <p v-else class="mt-2 text-xs text-ink-faint">已达最高会员等级</p>
      </div>
    </div>

    <div class="mt-10 mb-4 flex items-baseline justify-between">
      <h2 class="font-display text-lg font-semibold">最近订单</h2>
      <p v-if="data.orders.length > 0" class="num text-xs text-ink-faint">仅显示最近 {{ data.orders.length }} 笔</p>
    </div>
    <el-table :data="data.orders" border stripe>
      <el-table-column label="订单号" width="120">
        <template #default="{ row }">
          <router-link :to="`/admin/orders/${row.id}`" class="num hover:text-vermilion">#{{ String(row.id).padStart(6, '0') }}</router-link>
        </template>
      </el-table-column>
      <el-table-column label="件数" width="90">
        <template #default="{ row }">{{ row.items.reduce((s: number, i: any) => s + i.quantity, 0) }} 件</template>
      </el-table-column>
      <el-table-column label="金额" width="120">
        <template #default="{ row }"><span class="num">{{ formatPrice(row.total) }}</span></template>
      </el-table-column>
      <el-table-column label="状态" width="110">
        <template #default="{ row }"><OrderStatusBadge :status="row.status" /></template>
      </el-table-column>
      <el-table-column label="时间">
        <template #default="{ row }"><span class="num text-xs text-ink-faint">{{ formatDateTime(row.createdAt) }}</span></template>
      </el-table-column>
    </el-table>
  </div>
</template>
