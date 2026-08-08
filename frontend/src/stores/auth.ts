import { defineStore } from 'pinia'
import { api } from '../api'
import type { User } from '../types'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: null as User | null,
    fetched: false,
  }),
  actions: {
    async fetchMe() {
      try {
        this.user = await api.me()
      } catch {
        this.user = null
      } finally {
        this.fetched = true
      }
    },
    async login(login: string, password: string) {
      this.user = await api.login({ login, password })
      this.fetched = true
    },
    async register(name: string, email: string, password: string) {
      this.user = await api.register({ name, email, password })
      this.fetched = true
    },
    async logout() {
      try {
        await api.logout()
      } finally {
        this.user = null
      }
    },
    async updateNickname(name: string) {
      this.user = await api.updateNickname({ name })
      return this.user
    },
  },
})
