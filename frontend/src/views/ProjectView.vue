<script setup lang="ts">
import { onMounted, ref } from 'vue'
import {
  designImageUrl,
  getProject,
  listDesigns,
  type Design,
  type Project,
} from '@/api/projects'
import { errorMessage } from '@/api/errors'
import DesignUpload from '@/components/DesignUpload.vue'

const props = defineProps<{ id: string }>()

const project = ref<Project | null>(null)
const designs = ref<Design[]>([])
const error = ref<string | null>(null)

onMounted(async () => {
  try {
    const [loadedProject, loadedDesigns] = await Promise.all([
      getProject(props.id),
      listDesigns(props.id),
    ])
    project.value = loadedProject
    designs.value = loadedDesigns
  } catch (e) {
    error.value = errorMessage(e, { 404: 'Dit project bestaat niet.' })
  }
})
</script>

<template>
  <main class="page">
    <RouterLink :to="{ name: 'projects' }">← Alle projecten</RouterLink>

    <p v-if="error" class="error">{{ error }}</p>
    <p v-else-if="!project">Laden…</p>
    <template v-else>
      <h1>{{ project.name }}</h1>
      <p v-if="project.description">{{ project.description }}</p>

      <p v-if="designs.length === 0">Nog geen designs in dit project.</p>
      <div v-else class="designs">
        <figure v-for="design in designs" :key="design.id">
          <img :src="designImageUrl(design.id)" :alt="design.title" loading="lazy" />
          <figcaption>{{ design.title }}</figcaption>
        </figure>
      </div>

      <DesignUpload :project-id="project.id" @uploaded="(design) => designs.push(design)" />
    </template>
  </main>
</template>

<style scoped>
.designs {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 1rem;
}
figure {
  margin: 0;
  border: 1px solid #ddd;
  border-radius: 8px;
  overflow: hidden;
}
figure img {
  display: block;
  width: 100%;
  height: 160px;
  object-fit: cover;
  object-position: top;
}
figcaption {
  padding: 0.5rem 0.75rem;
}
</style>
