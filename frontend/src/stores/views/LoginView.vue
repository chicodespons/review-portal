vue
<script setup lang="ts">
import { useAuthStore } from '@/stores/auth.ts'
import { useRoute, useRouter } from 'vue-router'
import { ref } from 'vue'
import { ApiError } from '@/stores/api/http.ts'
import { requestMagicLink } from '@/stores/api/auth.ts'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()

const mode = ref<'client' | 'admin'>('client')
const email = ref('')
const password = ref('')
const error = ref<string | null>(null)
const linkSent = ref(false)
const busy = ref(false)

async function submitAdmin() {
  error.value = null
  busy.value = true
  try {
    await auth.login(email.value, password.value)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    await router.push(redirect)
  } catch (err) {
    error.value =
      err instanceof ApiError && err.status === 401
        ? 'Invalid email or password'
        : 'An error occurred'
  } finally {
    busy.value = false
  }
}

async function submitClient() {
  error.value = null
  busy.value = true
  try {
    await requestMagicLink(email.value)
    linkSent.value = true
  } catch {
    error.value = 'An error occurred, try again'
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <main class="login">
  <h1>Review portal</h1>
  <div class="tabs">
    <button :class="{ active: mode === 'client' }" @click="mode = 'client'">Klant</button>
    <button :class="{ active: mode === 'admin' }" @click="mode = 'admin'">Admin</button>
  </div>

  <form v-if="mode === 'client' && !linkSent" @submit.prevent="submitClient">
    <label>
      E-mail
      <input v-model="email" type="email" required autocomplete="email" />
    </label>
    <button type="submit" :disabled="busy">Stuur mij een loginlink</button>
  </form>

  <p v-else-if="mode === 'client'" class="info">
    Als dit adres bij ons gekend is, ontvang je binnen enkele minuten een loginlink. De link is 15 minuten geldig.
  </p>

  <form v-else @submit.prevent="submitAdmin">
    <label>
      E-mail
      <input v-model="email" type="email" required autocomplete="username" />
    </label>
    <label>
      Wachtwoord
      <input v-model="password" type="password" required autocomplete="current-password" />
    </label>
    <button type="submit" :disabled="busy">Inloggen</button>
  </form>

  <p v-if="error" class="error">{{ error }}</p>
  </main>
</template>

<style scoped>
.login {
  max-width: 360px;
  margin: 10vh auto;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}
.tabs {
  display: flex;
  gap: 0.5rem;
}
.tabs button.active {
  font-weight: bold;
  border-bottom: 2px solid currentColor;
}
form {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}
label {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}
.error {
  color: #b00020;
}
</style>
