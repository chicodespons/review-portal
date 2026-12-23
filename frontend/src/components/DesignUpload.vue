<script setup lang="ts">
import { onUnmounted, ref, useTemplateRef } from 'vue'
import { uploadDesign, type Design } from '@/api/projects'
import { errorMessage } from '@/api/errors'

const props = defineProps<{ projectId: string }>()
const emit = defineEmits<{ uploaded: [design: Design] }>()

const ALLOWED_TYPES = ['image/png', 'image/jpeg', 'image/webp']
const MAX_BYTES = 20 * 1024 * 1024

const fileInput = useTemplateRef('fileInput')
const file = ref<File | null>(null)
const previewUrl = ref<string | null>(null)
const title = ref('')
const error = ref<string | null>(null)
const busy = ref(false)

function setFile(selected: File | null) {
  if (previewUrl.value) {
    URL.revokeObjectURL(previewUrl.value)
  }
  file.value = selected
  previewUrl.value = selected ? URL.createObjectURL(selected) : null
}

function onFileChange() {
  error.value = null
  const selected = fileInput.value?.files?.[0] ?? null

  if (selected && !ALLOWED_TYPES.includes(selected.type)) {
    error.value = 'Alleen PNG, JPEG of WebP.'
    setFile(null)
    return
  }
  if (selected && selected.size >= MAX_BYTES) {
    error.value = 'Het bestand moet kleiner zijn dan 20 MB.'
    setFile(null)
    return
  }
  setFile(selected)
}

async function submit() {
  if (!file.value) {
    return
  }
  error.value = null
  busy.value = true
  try {
    const design = await uploadDesign(props.projectId, file.value, title.value)
    emit('uploaded', design)
    setFile(null)
    title.value = ''
    if (fileInput.value) {
      fileInput.value.value = ''
    }
  } catch (e) {
    error.value = errorMessage(e, {
      413: 'Het bestand is te groot.',
      415: 'Alleen PNG, JPEG of WebP.',
    })
  } finally {
    busy.value = false
  }
}

onUnmounted(() => setFile(null))
</script>

<template>
  <form class="card" @submit.prevent="submit">
    <h2>Design uploaden</h2>
    <label>
      Afbeelding
      <input ref="fileInput" type="file" :accept="ALLOWED_TYPES.join(',')" @change="onFileChange" />
    </label>
    <img v-if="previewUrl" :src="previewUrl" alt="Voorbeeld van de gekozen afbeelding" />
    <label>
      Titel (optioneel)
      <input v-model="title" maxlength="200" />
    </label>
    <button type="submit" :disabled="busy || !file">
      {{ busy ? 'Bezig met uploaden…' : 'Uploaden' }}
    </button>
    <p v-if="error" class="error">{{ error }}</p>
  </form>
</template>

<style scoped>
img {
  max-width: 100%;
  max-height: 240px;
  object-fit: contain;
}
</style>
