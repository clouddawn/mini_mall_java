<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../../api'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => Boolean(route.params.id))
const loading = ref(false)
const error = ref('')

const form = reactive({
  name: '',
  slug: '',
  description: '',
  image: '',
})

onMounted(async () => {
  if (isEdit.value) {
    const category = await api.adminCategory(Number(route.params.id))
    form.name = category.name
    form.slug = category.slug
    form.description = category.description ?? ''
    form.image = category.image ?? ''
  }
})

async function submit() {
  error.value = ''
  loading.value = true
  try {
    const payload = { ...form, description: form.description || null, image: form.image || null }
    if (isEdit.value) {
      await api.adminUpdateCategory(Number(route.params.id), payload)
    } else {
      await api.adminCreateCategory(payload)
    }
    ElMessage.success(isEdit.value ? '已保存修改' : '分类已创建')
    router.push('/admin/categories')
  } catch (e: any) {
    error.value = e.response?.data?.message || '保存失败'
    loading.value = false
  }
}
</script>

<template>
  <div class="max-w-xl">
    <div class="mb-8 border-b border-line pb-6">
      <p class="text-[10px] tracking-[0.3em] text-ink-faint uppercase">Categories / {{ isEdit ? 'Edit' : 'New' }}</p>
      <h1 class="font-display mt-1 text-3xl font-semibold">{{ isEdit ? '编辑分类' : '新增分类' }}</h1>
    </div>

    <p v-if="error" class="mb-4 border border-vermilion/30 bg-vermilion-light px-3 py-2 text-sm text-vermilion">{{ error }}</p>

    <el-form :model="form" label-position="top" @submit.prevent="submit">
      <div class="grid gap-4 sm:grid-cols-2">
        <el-form-item label="分类名称" required>
          <el-input v-model="form.name" maxlength="50" placeholder="如：咖啡器具" />
        </el-form-item>
        <el-form-item label="分类标识（slug）" required>
          <el-input v-model="form.slug" maxlength="100" placeholder="如：coffee-tools" />
        </el-form-item>
      </div>
      <el-form-item label="图片 URL（可选）">
        <el-input v-model="form.image" placeholder="留空则无图" />
      </el-form-item>
      <el-form-item label="分类描述（可选）">
        <el-input v-model="form.description" type="textarea" :rows="3" maxlength="500" />
      </el-form-item>
      <div class="flex gap-3 pt-2">
        <el-button type="primary" :loading="loading" @click="submit">{{ isEdit ? '保存修改' : '创建分类' }}</el-button>
        <el-button @click="router.push('/admin/categories')">取消</el-button>
      </div>
    </el-form>
  </div>
</template>
