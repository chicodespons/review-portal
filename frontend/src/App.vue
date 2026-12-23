<script setup lang="ts">
import AppHeader from '@/components/AppHeader.vue'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
</script>

<template>
  <AppHeader v-if="auth.isLoggedIn" />
  <RouterView />
</template>

<style>
body {
  margin: 0;
  font-family: system-ui, sans-serif;
  color: #1d1d1f;
}
input,
button {
  font: inherit;
  padding: 0.5rem 0.75rem;
}
.page {
  max-width: 960px;
  margin: 2rem auto;
  padding: 0 1.5rem;
}
.list {
  list-style: none;
  padding: 0;
}
.list li {
  display: flex;
  gap: 1rem;
  padding: 0.75rem 0;
  border-bottom: 1px solid #eee;
}
.card {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  max-width: 420px;
  margin-top: 2rem;
  padding: 1rem 1.25rem;
  border: 1px solid #ddd;
  border-radius: 8px;
}
.card h2 {
  margin: 0;
  font-size: 1.1rem;
}
.card label {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}
.error {
  color: #b00020;
}
</style>
