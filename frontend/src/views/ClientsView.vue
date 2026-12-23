<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { createClient, listClients, type Client } from '@/api/clients'
import { errorMessage } from '@/api/errors'

const clients = ref<Client[]>([])
const loading = ref(true)
const loadError = ref<string | null>(null)

const name = ref('')
const email = ref('')
const formError = ref<string | null>(null)
const busy = ref(false)

onMounted(async () => {
  try {
    clients.value = await listClients()
  } catch (e) {
    loadError.value = errorMessage(e)
  } finally {
    loading.value = false
  }
})

async function submit() {
  formError.value = null
  busy.value = true
  try {
    const created = await createClient(name.value, email.value)
    clients.value.push(created)
    name.value = ''
    email.value = ''
  } catch (e) {
    formError.value = errorMessage(e, { 409: 'Er bestaat al een klant met dit e-mailadres.' })
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <main class="page">
    <h1>Klanten</h1>

    <p v-if="loading">Laden…</p>
    <p v-else-if="loadError" class="error">{{ loadError }}</p>
    <p v-else-if="clients.length === 0">Nog geen klanten.</p>
    <ul v-else class="list">
      <li v-for="client in clients" :key="client.id">
        <strong>{{ client.name }}</strong>
        <span>{{ client.email }}</span>
      </li>
    </ul>

    <form class="card" @submit.prevent="submit">
      <h2>Nieuwe klant</h2>
      <label>
        Naam
        <input v-model="name" required maxlength="200" />
      </label>
      <label>
        E-mail
        <input v-model="email" type="email" required maxlength="320" />
      </label>
      <button type="submit" :disabled="busy">Klant toevoegen</button>
      <p v-if="formError" class="error">{{ formError }}</p>
    </form>
  </main>
</template>
