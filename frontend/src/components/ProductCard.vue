<script setup lang="ts">
import type { Product } from '../types'
import { formatPrice } from '../utils/format'

defineProps<{ product: Product }>()
</script>

<template>
  <router-link :to="`/products/${product.slug}`" class="group block">
    <div class="relative aspect-square overflow-hidden border border-line bg-ink/5">
      <img
        v-if="product.image"
        :src="product.image"
        :alt="product.name"
        class="h-full w-full object-cover transition-transform duration-500 group-hover:scale-105"
      />
      <div v-else class="flex h-full w-full items-center justify-center">
        <span class="font-display text-6xl text-ink/10">{{ product.name.slice(0, 1) }}</span>
      </div>
      <span
        v-if="product.stock === 0"
        class="absolute top-3 left-3 bg-ink/85 px-2.5 py-1 text-[10px] tracking-widest text-paper uppercase"
      >
        售罄
      </span>
    </div>
    <p class="mt-2 line-clamp-1 text-sm text-ink-soft">{{ product.categoryName }}</p>
    <p class="mt-0.5 line-clamp-1 text-sm">{{ product.name }}</p>
    <p class="num mt-1 text-sm text-vermilion">{{ formatPrice(product.price) }}</p>
  </router-link>
</template>
