import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import * as authApi from '@/stores/api/auth.ts'
import { ApiError } from '@/stores/api/http.ts'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<authApi.CurrentUser | null>(null)
  const loaded = ref(false)

  const isLoggedIn = computed(() => user.value !== null)
  const isAdmin = computed(() => user.value?.roles.includes('ROLE_ADMIN') ?? false)
  const isClient = computed(() => user.value?.roles.includes('ROLE_CLIENT') ?? false)

  async function refresh() {
    try {
      user.value = await authApi.fetchMe()
    } catch (error) {
      if (error instanceof ApiError && error.status === 401) {
        user.value = null
      } else {
        throw error
      }
    } finally {
      loaded.value = true
    }
  }

  async function ensureLoaded() {
    if (!loaded.value) {
      await refresh()
    }
  }

  async function login(email: string, password: string) {
    await authApi.login(email, password)
    await refresh()
  }

  async function verifyMagicLink(token: string) {
    await authApi.verifyMagicLink(token)
    await refresh()
  }

  async function logout() {
    await authApi.logout()
    user.value = null
  }

  return { user, isLoggedIn, isAdmin, isClient, ensureLoaded, login, verifyMagicLink, logout }
})
