<script setup lang="ts">
import type { Category } from '../types'

defineProps<{
  categories: Category[]
  activeSlug: string
  search: string
}>()
</script>

<template>
  <ul class="border-t border-line">
    <li>
      <router-link
        :to="{ path: '/products', query: search ? { q: search } : {} }"
        class="block border-b border-line py-2.5 text-sm transition-colors"
        :class="!activeSlug ? 'font-medium text-ink' : 'text-ink-soft hover:text-ink'"
      >
        全部
      </router-link>
    </li>
    <li v-for="c in categories" :key="c.id">
      <router-link
        :to="{ path: '/products', query: { category: c.slug, ...(search ? { q: search } : {}) } }"
        class="flex items-baseline justify-between border-b border-line py-2.5 text-sm transition-colors"
        :class="activeSlug === c.slug ? 'font-medium text-ink' : 'text-ink-soft hover:text-ink'"
      >
        <span>{{ c.name }}</span>
        <span class="num text-xs text-ink-faint">{{ c.productCount }}</span>
      </router-link>
    </li>
  </ul>
</template>
