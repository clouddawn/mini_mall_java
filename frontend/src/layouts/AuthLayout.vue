<template>
  <div class="flex min-h-screen items-center justify-center bg-paper px-4">
    <div class="w-full max-w-md">
      <router-link to="/" class="mb-8 block text-center">
        <span class="font-display text-2xl font-semibold tracking-[0.15em]">MINI MALL</span>
      </router-link>
      <div class="card animate-fade-up p-8">
        <router-view />
      </div>
    </div>
  </div>
</template>
