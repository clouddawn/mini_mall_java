<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import { useCartStore } from '../stores/cart'
import type { Product } from '../types'
import { formatPrice } from '../utils/format'

const route = useRoute()
const cart = useCartStore()
const product = ref<Product | null>(null)
const related = ref<Product[]>([])
const quantity = ref(1)

onMounted(async () => {
  const data = await api.productDetail(route.params.slug as string)
  product.value = data.product
  related.value = data.related
})

async function addToCart() {
  if (!product.value) return
  try {
    await api.addCart({ productId: product.value.id, quantity: quantity.value })
    ElMessage.success('已加入购物车')
    await cart.refresh()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '加入购物车失败')
  }
}
</script>

<template>
  <div v-if="product" class="mx-auto max-w-6xl px-4 py-10 sm:px-6">
    <p class="mb-4 text-[10px] tracking-[0.3em] text-ink-faint uppercase">
      <router-link to="/products" class="hover:text-ink">全部商品</router-link>
      <span> / </span>
      <router-link :to="`/products?category=${product.categorySlug}`" class="hover:text-ink">
        {{ product.categoryName }}
      </router-link>
    </p>

    <div class="grid gap-10 lg:grid-cols-5">
      <div class="relative aspect-square overflow-hidden border border-line bg-ink/5 lg:col-span-3">
        <img v-if="product.image" :src="product.image" :alt="product.name" class="h-full w-full object-cover" />
        <div v-else class="flex h-full w-full items-center justify-center">
          <span class="font-display text-8xl text-ink/10">{{ product.name.slice(0, 1) }}</span>
        </div>
        <span
          v-if="product.stock === 0"
          class="absolute top-4 left-4 bg-ink/85 px-3 py-1 text-xs tracking-widest text-paper uppercase"
        >
          售罄
        </span>
      </div>

      <div class="flex flex-col lg:col-span-2">
        <p class="text-xs tracking-[0.25em] text-vermilion uppercase">{{ product.categoryName }}</p>
        <h1 class="font-display mt-2 text-3xl font-semibold">{{ product.name }}</h1>

        <div class="hairline my-6" />

        <div class="flex items-baseline gap-3">
          <span class="num text-4xl font-medium text-vermilion">{{ formatPrice(product.price) }}</span>
          <span class="text-sm text-ink-faint">库存 {{ product.stock }} 件</span>
        </div>

        <p class="mt-6 text-sm leading-7 whitespace-pre-line text-ink-soft">{{ product.description ?? '暂无描述' }}</p>

        <div class="mt-8 flex items-center gap-3">
          <label class="flex items-center gap-2 text-xs text-ink-faint">
            数量
            <input v-model.number="quantity" type="number" min="1" :max="Math.max(1, product.stock)" class="input-base !w-20" />
          </label>
          <button class="btn-primary" :disabled="product.stock === 0" @click="addToCart">加入购物车</button>
        </div>

        <ul class="mt-8 space-y-2 border-t border-line pt-6 text-xs text-ink-faint">
          <li class="flex gap-2">
            <span class="w-20 shrink-0 tracking-widest">编号</span>
            <span class="num text-ink-soft">MM-{{ String(product.id).padStart(4, '0') }}</span>
          </li>
          <li class="flex gap-2">
            <span class="w-20 shrink-0 tracking-widest">支付</span>
            <span class="text-ink-soft">模拟支付，不会产生真实扣款</span>
          </li>
          <li class="flex gap-2">
            <span class="w-20 shrink-0 tracking-widest">退换</span>
            <span class="text-ink-soft">虚拟练习项目，不支持真实退换</span>
          </li>
        </ul>
      </div>
    </div>

    <section v-if="related.length > 0" class="mt-16">
      <div class="mb-6 flex items-baseline justify-between border-b border-line pb-3">
        <h2 class="font-display text-xl font-semibold">同类推荐</h2>
        <router-link :to="`/products?category=${product.categorySlug}`" class="text-xs text-ink-soft hover:text-ink">
          查看全部 →
        </router-link>
      </div>
      <div class="grid grid-cols-2 gap-4 md:grid-cols-4">
        <router-link v-for="p in related" :key="p.id" :to="`/products/${p.slug}`" class="group block">
          <div class="aspect-square overflow-hidden border border-line bg-ink/5">
            <img v-if="p.image" :src="p.image" :alt="p.name" class="h-full w-full object-cover transition-transform duration-500 group-hover:scale-105" />
            <div v-else class="flex h-full w-full items-center justify-center">
              <span class="font-display text-3xl text-ink/10">{{ p.name.slice(0, 1) }}</span>
            </div>
          </div>
          <p class="mt-2 line-clamp-1 text-sm">{{ p.name }}</p>
          <p class="num text-sm text-vermilion">{{ formatPrice(p.price) }}</p>
        </router-link>
      </div>
    </section>
  </div>
</template>
