<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api } from '../api'
import type { HomeData } from '../types'
import ProductGrid from '../components/ProductGrid.vue'

const data = ref<HomeData>({ featured: [], categories: [] })

onMounted(async () => {
  data.value = await api.home()
})
</script>

<template>
  <div class="mx-auto max-w-6xl px-4 sm:px-6">
    <section class="border-b border-line py-16 sm:py-24">
      <div class="grid items-end gap-10 lg:grid-cols-5">
        <div class="lg:col-span-3">
          <p class="mb-4 text-xs tracking-[0.4em] text-vermilion uppercase">Mini Mall · 微型精品商城</p>
          <h1 class="font-display text-5xl leading-tight font-semibold sm:text-6xl">
            小而美，
            <br />
            值得细看。
          </h1>
          <p class="mt-6 max-w-md text-sm leading-7 text-ink-soft">
            一家练习用微型商城：精选分类、克制选品、完整购物流程。
            所有支付均为模拟，放心体验从浏览到收货的全过程。
          </p>
          <div class="mt-8 flex gap-3">
            <router-link to="/products" class="btn-primary">开始逛逛</router-link>
            <router-link to="/register" class="btn-outline">注册账号</router-link>
            <router-link to="/admin" class="btn-outline">管理后台</router-link>
          </div>
        </div>

        <div class="lg:col-span-2">
          <p class="mb-3 text-[10px] tracking-[0.3em] text-ink-faint uppercase">索引 Index</p>
          <div class="hairline" />
          <router-link
            v-for="(c, i) in data.categories"
            :key="c.id"
            :to="`/products?category=${c.slug}`"
            class="group flex items-baseline gap-4 border-b border-line py-3 transition-colors hover:bg-ink/2"
          >
            <span class="num text-xs text-ink-faint">0{{ i + 1 }}</span>
            <span class="font-display text-lg group-hover:text-vermilion">{{ c.name }}</span>
            <span class="num ml-auto text-xs text-ink-faint">{{ c.productCount }} 件</span>
          </router-link>
          <p v-if="data.categories.length === 0" class="border-b border-line py-3 text-sm text-ink-faint">
            分类筹备中，先看看全部商品
          </p>
        </div>
      </div>
    </section>

    <section class="py-14">
      <div class="mb-6 flex items-baseline justify-between border-b border-line pb-3">
        <h2 class="font-display text-2xl font-semibold">新品上架</h2>
        <router-link to="/products" class="text-xs text-ink-soft transition-colors hover:text-ink">查看全部 →</router-link>
      </div>
      <ProductGrid :products="data.featured" />
    </section>
  </div>
</template>
