<script setup>
import { watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { api, auth } from './api'

const router = useRouter()
const route = useRoute()

// AI-assisted: reminder count for the menu, refreshed after login and on every page change
watch(() => [auth.token, route.fullPath], async () => {
  if (!auth.token) return
  try {
    auth.outdated = (await api.get('/users/me/outdated-posts', { params: { page: 1, size: 1 } })).data.total
  } catch (e) { /* the reminder is optional */ }
}, { immediate: true })
function logout() {
  auth.token = null
  auth.user = null
  auth.outdated = 0
  router.push('/login')
}
</script>

<template>
  <header v-if="auth.token" class="nav">
    <strong class="brand">Intl Student Hub</strong>
    <nav>
      <RouterLink to="/posts">Posts</RouterLink>
      <RouterLink to="/posts/new">New post</RouterLink>
      <RouterLink to="/recommendations">For you</RouterLink>
      <RouterLink to="/favorites">Favorites</RouterLink>
      <RouterLink to="/inbox">Inbox</RouterLink>
      <RouterLink to="/tags">My tags</RouterLink>
      <RouterLink v-if="auth.outdated" to="/outdated">Outdated ({{ auth.outdated }})</RouterLink>
    </nav>
    <span class="who">{{ auth.user?.username }}
      <button class="ghost" @click="logout">Log out</button>
    </span>
  </header>
  <main><RouterView :key="$route.fullPath" /></main>
</template>
