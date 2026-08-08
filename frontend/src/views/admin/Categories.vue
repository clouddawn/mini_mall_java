<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../../api'
import type { Category } from '../../types'

const categories = ref<Category[]>([])

onMounted(async () => {
  categories.value = await api.adminCategories()
})

async function remove(category: Category) {
  try {
    await ElMessageBox.confirm(`确定删除分类「${category.name}」吗？（分类下不能有商品）`, '删除分类', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await api.adminDeleteCategory(category.id)
    ElMessage.success('已删除')
    categories.value = await api.adminCategories()
  } catch {
    // 取消或失败
  }
}
</script>

<template>
  <div>
    <div class="mb-8 flex flex-wrap items-end justify-between gap-4 border-b border-line pb-6">
      <div>
        <p class="text-[10px] tracking-[0.3em] text-ink-faint uppercase">Categories</p>
        <h1 class="font-display mt-1 text-3xl font-semibold">分类管理</h1>
        <p class="num mt-1 text-xs text-ink-faint">共 {{ categories.length }} 个分类</p>
      </div>
      <router-link to="/admin/categories/new" class="btn-primary">＋ 新增分类</router-link>
    </div>

    <el-table :data="categories" border stripe>
      <el-table-column prop="name" label="分类" min-width="140" />
      <el-table-column prop="slug" label="标识" min-width="140">
        <template #default="{ row }"><span class="num text-xs text-ink-faint">{{ row.slug }}</span></template>
      </el-table-column>
      <el-table-column prop="description" label="描述" min-width="220">
        <template #default="{ row }">
          <span class="line-clamp-1 text-xs text-ink-soft">{{ row.description || '—' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="productCount" label="商品数" width="90" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="$router.push(`/admin/categories/${row.id}/edit`)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>
