<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../../api'
import type { Category } from '../../types'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => Boolean(route.params.id))
const categories = ref<Category[]>([])
const loading = ref(false)
const error = ref('')

const form = reactive({
  name: '',
  slug: '',
  description: '',
  price: 0,
  stock: 0,
  categoryId: undefined as number | undefined,
  image: '',
})

onMounted(async () => {
  categories.value = await api.adminCategories()
  if (isEdit.value) {
    const product = await api.adminProduct(Number(route.params.id))
    form.name = product.name
    form.slug = product.slug
    form.description = product.description ?? ''
    form.price = product.price
    form.stock = product.stock
    form.categoryId = product.categoryId
    form.image = product.image ?? ''
  }
})

async function submit() {
  error.value = ''
  loading.value = true
  try {
    const payload = { ...form, description: form.description || null, image: form.image || null }
    if (isEdit.value) {
      await api.adminUpdateProduct(Number(route.params.id), payload)
    } else {
      await api.adminCreateProduct(payload)
    }
    ElMessage.success(isEdit.value ? '已保存修改' : '商品已创建')
    router.push('/admin/products')
  } catch (e: any) {
    error.value = e.response?.data?.message || '保存失败'
    loading.value = false
  }
}
</script>

<template>
  <div class="max-w-2xl">
    <div class="mb-8 border-b border-line pb-6">
      <p class="text-[10px] tracking-[0.3em] text-ink-faint uppercase">Products / {{ isEdit ? 'Edit' : 'New' }}</p>
      <h1 class="font-display mt-1 text-3xl font-semibold">{{ isEdit ? '编辑商品' : '新增商品' }}</h1>
    </div>

    <p v-if="error" class="mb-4 border border-vermilion/30 bg-vermilion-light px-3 py-2 text-sm text-vermilion">{{ error }}</p>

    <el-form :model="form" label-position="top" @submit.prevent="submit">
      <el-form-item label="商品名称" required>
        <el-input v-model="form.name" maxlength="100" placeholder="如：原木手冲咖啡架" />
      </el-form-item>
      <el-form-item label="商品标识（slug）" required>
        <el-input v-model="form.slug" maxlength="100" placeholder="小写字母、数字、连字符" />
      </el-form-item>
      <div class="grid gap-4 sm:grid-cols-3">
        <el-form-item label="价格（分）" required>
          <el-input-number v-model="form.price" :min="1" :max="99999999" controls-position="right" class="!w-full" />
        </el-form-item>
        <el-form-item label="库存" required>
          <el-input-number v-model="form.stock" :min="0" :max="99999" controls-position="right" class="!w-full" />
        </el-form-item>
        <el-form-item label="分类" required>
          <el-select v-model="form.categoryId" placeholder="选择分类" class="!w-full">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
      </div>
      <el-form-item label="图片 URL（可选）">
        <el-input v-model="form.image" placeholder="留空则显示占位图" />
      </el-form-item>
      <el-form-item label="商品描述（可选）">
        <el-input v-model="form.description" type="textarea" :rows="5" maxlength="2000" />
      </el-form-item>
      <div class="flex gap-3 pt-2">
        <el-button type="primary" :loading="loading" @click="submit">{{ isEdit ? '保存修改' : '创建商品' }}</el-button>
        <el-button @click="router.push('/admin/products')">取消</el-button>
      </div>
    </el-form>
  </div>
</template>
