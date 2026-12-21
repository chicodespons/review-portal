vue
<script setup lang="ts">
import { useAuthStore } from '@/stores/auth.ts'
import { useRouter } from 'vue-router'

const auth = useAuthStore()
const router = useRouter()

async function logout() {
  await auth.logout()
  await router.push({ name: 'login' })
}
</script>

<template>
  <main class="home">
    <h1>Welkom</h1>
    <p>
      Ingelogd als <strong>{{ auth.user?.name }}</strong>
      <span v-if="auth.isAdmin"> (Admin) </span>
      <span v-else-if="auth.isClient"> (Klant) </span>
    </p>
    <button @click="logout">Uitloggen</button>
  </main>
</template>

<style scoped>
.home {
  max-width: 720px;
  margin: 5vh auto;
}
</style>
