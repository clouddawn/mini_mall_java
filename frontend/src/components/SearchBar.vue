<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const props = defineProps<{ defaultValue?: string }>()
const router = useRouter()
const keyword = ref(props.defaultValue ?? '')

function submit() {
  const q = keyword.value.trim()
  router.push({
    path: '/products',
    query: q ? { q } : {},
  })
}
</script>

<template>
  <form class="flex" @submit.prevent="submit">
    <input
      v-model="keyword"
      class="input-base !border-r-0"
      type="search"
      placeholder="搜索商品…"
      aria-label="搜索商品"
    />
    <button type="submit" class="btn-ink !px-4 !py-2 text-xs">搜索</button>
  </form>
</template>
