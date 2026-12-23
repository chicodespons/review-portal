<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()

async function logout() {
  await auth.logout()
  await router.push({ name: 'login' })
}
</script>

<template>
  <header>
    <strong>Review portal</strong>
    <nav v-if="auth.isAdmin">
      <RouterLink :to="{ name: 'projects' }">Projecten</RouterLink>
      <RouterLink :to="{ name: 'clients' }">Klanten</RouterLink>
    </nav>
    <button @click="logout">Uitloggen</button>
  </header>
</template>

<style scoped>
header {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  padding: 0.75rem 1.5rem;
  border-bottom: 1px solid #ddd;
}
nav {
  display: flex;
  gap: 1rem;
}
nav a.router-link-active {
  font-weight: bold;
}
button {
  margin-left: auto;
}
</style>
