vue
<script setup lang="ts">
import { useAuthStore } from '@/stores/auth.ts'
import { useRoute, useRouter } from 'vue-router'
import { onMounted, ref } from 'vue'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
const failed = ref(false)

onMounted(async () => {
  const token = route.query.token
  if (typeof token !== 'string' || token === '') {
    failed.value = true
    return
  }
  try {
    await auth.verifyMagicLink(token)
    await router.replace({name: 'home'})
  } catch {
    failed.value = true
  }
})
</script>

<template>
  <main class="verify">
    <template v-if="failed">
      <h1>Deze link werkt niet meer</h1>
      <p>De link is verlopen of al gebruikt. Vraag een nieuwe aan.</p>
      <RouterLink to="/login">Naar de loginpagina</RouterLink>
    </template>
    <p v-else>Even geduld, je wordt ingelogd…</p>
  </main>
</template>

<style scoped>
.verify {
  max-width: 360px;
  margin: 10vh auto;
}
</style>
