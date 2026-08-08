<script setup lang="ts">
import type { Product } from '../types'
import ProductCard from './ProductCard.vue'

defineProps<{ products: Product[] }>()
</script>

<template>
  <div v-if="products.length > 0" class="grid grid-cols-2 gap-x-4 gap-y-8 md:grid-cols-3 lg:grid-cols-4">
    <ProductCard v-for="product in products" :key="product.id" :product="product" />
  </div>
  <div v-else class="border border-dashed border-line py-20 text-center">
    <p class="font-display text-xl text-ink-soft">没有找到相关商品</p>
  </div>
</template>
