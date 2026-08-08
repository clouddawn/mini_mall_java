<script setup lang="ts">
import { ORDER_STATUS_COLORS, ORDER_STATUS_LABELS, type OrderStatus } from '../types'

defineProps<{ status: OrderStatus }>()
</script>

<template>
  <span class="inline-block rounded-full px-2.5 py-0.5 text-xs font-medium" :class="ORDER_STATUS_COLORS[status]">
    {{ ORDER_STATUS_LABELS[status] }}
  </span>
</template>
