<script setup lang="ts">
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../api'
import type { Category, Product } from '../types'
import ProductGrid from '../components/ProductGrid.vue'
import SearchBar from '../components/SearchBar.vue'
import CategoryFilter from '../components/CategoryFilter.vue'
import ShopPagination from '../components/ShopPagination.vue'

const route = useRoute()
const router = useRouter()
const products = ref<Product[]>([])
const categories = ref<Category[]>([])
const total = ref(0)
const totalPages = ref(1)
const loading = ref(false)

const search = () => (route.query.q as string) ?? ''
const categorySlug = () => (route.query.category as string) ?? ''
const page = () => Math.max(1, Number(route.query.page ?? 1) || 1)

async function load() {
  loading.value = true
  try {
    const result = await api.products({
      q: search(),
      category: categorySlug(),
      page: page(),
      size: 12,
    })
    products.value = result.list
    total.value = result.total
    totalPages.value = result.totalPages
    if (categories.value.length === 0) {
      categories.value = await api.categories()
    }
  } finally {
    loading.value = false
  }
}

function changePage(p: number) {
  router.push({
    path: '/products',
    query: {
      ...(search() ? { q: search() } : {}),
      ...(categorySlug() ? { category: categorySlug() } : {}),
      ...(p > 1 ? { page: String(p) } : {}),
    },
  })
}

watch(() => route.query, load, { immediate: true })
</script>

<template>
  <div class="mx-auto max-w-6xl px-4 py-10 sm:px-6">
    <div class="mb-8 flex flex-wrap items-end justify-between gap-4 border-b border-line pb-6">
      <div>
        <p class="text-[10px] tracking-[0.3em] text-ink-faint uppercase">
          {{ search() ? '搜索结果' : '全部商品' }} {{ categorySlug() ? `· ${categories.find((c) => c.slug === categorySlug())?.name ?? ''}` : '' }}
        </p>
        <h1 class="font-display mt-1 text-3xl font-semibold">
          {{ search() ? `「${search()}」` : categories.find((c) => c.slug === categorySlug())?.name ?? '全部商品' }}
        </h1>
        <p class="num mt-1 text-xs text-ink-faint">共 {{ total }} 件</p>
      </div>
      <div class="w-full sm:w-72">
        <SearchBar :default-value="search()" />
      </div>
    </div>

    <div class="flex flex-col gap-8 md:flex-row">
      <aside class="w-full shrink-0 md:w-44">
        <CategoryFilter :categories="categories" :active-slug="categorySlug()" :search="search()" />
      </aside>
      <div class="min-w-0 flex-1">
        <p v-if="loading" class="py-16 text-center text-sm text-ink-faint">加载中…</p>
        <template v-else>
          <ProductGrid :products="products" />
          <ShopPagination :current-page="page()" :total-pages="totalPages" @change="changePage" />
        </template>
      </div>
    </div>
  </div>
</template>
