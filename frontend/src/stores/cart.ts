import { defineStore } from 'pinia'
import { api } from '../api'

export const useCartStore = defineStore('cart', {
  state: () => ({
    count: 0,
  }),
  actions: {
    async refresh() {
      try {
        const cart = await api.cart()
        this.count = cart.itemCount
      } catch {
        this.count = 0
      }
    },
    reset() {
      this.count = 0
    },
  },
})
