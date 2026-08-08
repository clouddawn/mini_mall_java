<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../../api'
import type { PageResult, Product } from '../../types'
import { formatPrice } from '../../utils/format'

const result = ref<PageResult<Product> | null>(null)
const page = ref(1)

async function load() {
  result.value = await api.adminProducts({ page: page.value, size: 10 })
}

onMounted(load)

async function remove(product: Product) {
  try {
    await ElMessageBox.confirm(`确定删除商品「${product.name}」吗？`, '删除商品', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await api.adminDeleteProduct(product.id)
    ElMessage.success('已删除')
    await load()
  } catch {
    // 取消或失败（错误已提示）
  }
}
</script>

<template>
  <div>
    <div class="mb-8 flex flex-wrap items-end justify-between gap-4 border-b border-line pb-6">
      <div>
        <p class="text-[10px] tracking-[0.3em] text-ink-faint uppercase">Products</p>
        <h1 class="font-display mt-1 text-3xl font-semibold">商品管理</h1>
        <p class="num mt-1 text-xs text-ink-faint">共 {{ result?.total ?? 0 }} 件商品</p>
      </div>
      <router-link to="/admin/products/new" class="btn-primary">＋ 新增商品</router-link>
    </div>

    <el-table v-if="result" :data="result.list" border stripe>
      <el-table-column label="商品" min-width="220">
        <template #default="{ row }">
          <div class="flex items-center gap-3">
            <img v-if="row.image" :src="row.image" alt="" class="h-10 w-10 border border-line object-cover" />
            <span v-else class="flex h-10 w-10 items-center justify-center border border-line bg-ink/5 font-display text-sm text-ink/20">
              {{ row.name.slice(0, 1) }}
            </span>
            <span class="line-clamp-1 font-medium">{{ row.name }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="categoryName" label="分类" width="120" />
      <el-table-column label="价格" width="120">
        <template #default="{ row }"><span class="num">{{ formatPrice(row.price) }}</span></template>
      </el-table-column>
      <el-table-column label="库存" width="90">
        <template #default="{ row }">
          <span class="num" :class="row.stock === 0 ? 'text-vermilion' : ''">{{ row.stock }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="slug" label="标识" min-width="140">
        <template #default="{ row }"><span class="num text-xs text-ink-faint">{{ row.slug }}</span></template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="$router.push(`/admin/products/${row.id}/edit`)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div v-if="result" class="mt-6 flex justify-end">
      <el-pagination
        layout="prev, pager, next"
        :total="result.total"
        :page-size="10"
        :current-page="page"
        @current-change="(p: number) => { page = p; load() }"
      />
    </div>
  </div>
</template>
