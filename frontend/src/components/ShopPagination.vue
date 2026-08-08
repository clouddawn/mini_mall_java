<script setup lang="ts">
const props = defineProps<{ currentPage: number; totalPages: number }>()
const emit = defineEmits<{ change: [page: number] }>()

function pages(): number[] {
  const total = Math.max(1, props.totalPages)
  const current = Math.min(Math.max(1, props.currentPage), total)
  const result: number[] = []
  const start = Math.max(1, current - 2)
  const end = Math.min(total, start + 4)
  for (let i = start; i <= end; i++) result.push(i)
  return result
}
</script>

<template>
  <nav v-if="totalPages > 1" class="mt-10 flex items-center justify-center gap-1">
    <button
      class="btn border border-line px-3 py-1.5 text-xs disabled:opacity-40"
      :disabled="currentPage <= 1"
      @click="emit('change', currentPage - 1)"
    >
      上一页
    </button>
    <button
      v-for="p in pages()"
      :key="p"
      class="btn border px-3 py-1.5 text-xs"
      :class="p === currentPage ? 'border-ink bg-ink text-paper' : 'border-line hover:border-ink'"
      @click="emit('change', p)"
    >
      {{ p }}
    </button>
    <button
      class="btn border border-line px-3 py-1.5 text-xs disabled:opacity-40"
      :disabled="currentPage >= totalPages"
      @click="emit('change', currentPage + 1)"
    >
      下一页
    </button>
  </nav>
</template>
