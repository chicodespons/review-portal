<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { createProject, listProjects, type Project } from '@/api/projects'
import { errorMessage } from '@/api/errors'

const projects = ref<Project[]>([])
const loading = ref(true)
const loadError = ref<string | null>(null)

const name = ref('')
const description = ref('')
const formError = ref<string | null>(null)
const busy = ref(false)

onMounted(async () => {
  try {
    projects.value = await listProjects()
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
    const created = await createProject(name.value, description.value)
    projects.value.push(created)
    name.value = ''
    description.value = ''
  } catch (e) {
    formError.value = errorMessage(e)
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <main class="page">
    <h1>Projecten</h1>

    <p v-if="loading">Laden…</p>
    <p v-else-if="loadError" class="error">{{ loadError }}</p>
    <p v-else-if="projects.length === 0">Nog geen projecten. Maak hieronder je eerste aan.</p>
    <ul v-else class="list">
      <li v-for="project in projects" :key="project.id">
        <RouterLink :to="{ name: 'project', params: { id: project.id } }">
          {{ project.name }}
        </RouterLink>
        <span v-if="project.description">{{ project.description }}</span>
      </li>
    </ul>

    <form class="card" @submit.prevent="submit">
      <h2>Nieuw project</h2>
      <label>
        Naam
        <input v-model="name" required maxlength="200" />
      </label>
      <label>
        Omschrijving (optioneel)
        <input v-model="description" />
      </label>
      <button type="submit" :disabled="busy">Project aanmaken</button>
      <p v-if="formError" class="error">{{ formError }}</p>
    </form>
  </main>
</template>
