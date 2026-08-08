<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import { useAuthStore } from '../stores/auth'
import { MEMBERSHIP_TIERS, tierInfo, type User } from '../types'
import { discountLabel, formatPrice } from '../utils/format'

const auth = useAuthStore()
const user = ref<User | null>(null)
const editing = ref(false)
const nickname = ref('')

const tier = computed(() => (user.value ? tierInfo(user.value.membershipLevel) : MEMBERSHIP_TIERS[0]))
const nextTier = computed(() => {
  if (!user.value) return null
  return MEMBERSHIP_TIERS.find((t) => t.level === user.value!.membershipLevel + 1) ?? null
})
const progress = computed(() => {
  if (!user.value || !nextTier.value) return 100
  const span = nextTier.value.threshold - tier.value.threshold
  if (span <= 0) return 100
  return Math.min(100, Math.round(((user.value.totalSpent - tier.value.threshold) / span) * 100))
})

onMounted(async () => {
  user.value = await api.me()
  auth.user = user.value
})

function startEdit() {
  nickname.value = user.value?.name ?? ''
  editing.value = true
}

async function saveNickname() {
  if (!user.value) return
  try {
    user.value = await auth.updateNickname(nickname.value)
    ElMessage.success('昵称已更新')
    editing.value = false
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '修改失败')
  }
}
</script>

<template>
  <div v-if="user" class="mx-auto max-w-4xl px-4 py-10 sm:px-6">
    <div class="mb-8 border-b border-line pb-6">
      <p class="text-[10px] tracking-[0.3em] text-ink-faint uppercase">Profile</p>
      <h1 class="font-display mt-1 text-3xl font-semibold">我的</h1>
    </div>

    <div class="grid gap-8 md:grid-cols-5">
      <div class="md:col-span-3">
        <div class="card p-6">
          <p class="mb-4 text-[10px] tracking-[0.3em] text-ink-faint uppercase">心悦会员</p>
          <div class="flex flex-wrap items-center justify-between gap-4">
            <div>
              <div class="font-display text-2xl font-semibold">
                <template v-if="!editing">
                  {{ user.name }}
                  <span v-if="tier.level > 0" class="ml-2 rounded-full bg-amber-100 px-2 py-0.5 align-middle text-xs font-medium text-amber-800">
                    {{ tier.name }}
                  </span>
                  <button class="ml-2 cursor-pointer text-xs text-ink-faint underline-offset-4 hover:text-ink hover:underline" @click="startEdit">
                    修改昵称
                  </button>
                </template>
                <span v-else class="flex items-center gap-2">
                  <input v-model="nickname" class="input-base !w-44" maxlength="30" />
                  <button class="btn-ink !px-3 !py-1.5 !text-xs" @click="saveNickname">保存</button>
                  <button class="cursor-pointer text-xs text-ink-faint" @click="editing = false">取消</button>
                </span>
              </div>
              <p class="num mt-1 text-sm text-ink-soft">{{ user.email }}</p>
            </div>
            <div v-if="tier.level > 0" class="text-right">
              <p class="text-[10px] tracking-widest text-ink-faint">当前折扣</p>
              <p class="font-display text-3xl font-semibold text-vermilion">{{ discountLabel(tier.rate) }}</p>
            </div>
          </div>

          <div class="hairline my-5" />

          <div class="flex items-baseline justify-between">
            <span class="text-sm text-ink-soft">累计消费</span>
            <span class="num text-xl font-medium">{{ formatPrice(user.totalSpent) }}</span>
          </div>
          <div class="mt-3 h-1.5 overflow-hidden rounded-full bg-ink/10">
            <div class="h-full rounded-full bg-vermilion" :style="{ width: `${progress}%` }" />
          </div>
          <p v-if="nextTier" class="mt-2 text-xs text-ink-faint">
            再消费 <span class="num">{{ formatPrice(Math.max(0, nextTier.threshold - user.totalSpent)) }}</span> 即可升级为
            「{{ nextTier.name }}」<span v-if="nextTier.level > 0">（{{ nextTier.discount }}）</span>
          </p>
          <p v-else class="mt-2 text-xs text-ink-faint">已达最高会员等级</p>
        </div>

        <div class="mt-6 flex gap-4">
          <router-link to="/orders" class="btn-outline flex-1 text-center">我的订单 →</router-link>
          <router-link to="/cart" class="btn-outline flex-1 text-center">购物车 →</router-link>
        </div>
      </div>

      <div class="md:col-span-2">
        <h2 class="font-display mb-3 text-lg font-semibold">等级权益</h2>
        <ul class="border-t border-line">
          <li
            v-for="t in MEMBERSHIP_TIERS.slice(1)"
            :key="t.level"
            class="flex items-center justify-between gap-3 border-b border-line py-4 text-sm"
            :class="user.totalSpent >= t.threshold ? '' : 'text-ink-faint'"
          >
            <div class="flex items-center gap-3">
              <span
                class="flex h-8 w-8 items-center justify-center rounded-full text-xs font-medium"
                :class="user.totalSpent >= t.threshold ? 'bg-amber-100 text-amber-800' : 'bg-ink/5 text-ink-faint'"
              >
                {{ t.level }}
              </span>
              <span>
                <span class="font-medium">{{ t.name }}</span>
                <span class="num mt-0.5 block text-xs text-ink-faint">累计消费 {{ formatPrice(t.threshold) }}</span>
              </span>
            </div>
            <span class="num shrink-0" :class="user.totalSpent >= t.threshold ? 'text-vermilion' : ''">
              {{ t.discount }}
            </span>
          </li>
        </ul>
      </div>
    </div>
  </div>
</template>
