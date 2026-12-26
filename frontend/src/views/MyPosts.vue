<script setup>
import { ref, onMounted } from 'vue'
import { api, errText } from '../api'

// AI-assisted: the author's own posts with every status, so a closed or removed post is not a mystery
const data = ref({ items: [], total: 0 })
const err = ref('')
const info = ref('')

async function load() {
  try {
    data.value = (await api.get('/users/me/posts', { params: { page: 1, size: 20 } })).data
  } catch (e) {
    err.value = errText(e)
  }
}

async function close(p) {
  err.value = ''
  info.value = ''
  try {
    await api.post(`/posts/${p.id}/close`)
    info.value = `"${p.title}" closed.`
    await load()
  } catch (e) {
    err.value = errText(e)
  }
}

onMounted(load)
</script>

<template>
  <h1>My posts</h1>
  <p v-if="err" class="err">{{ err }}</p>
  <p v-if="info" class="ok">{{ info }}</p>
  <p v-if="!err && !data.items.length" class="muted">You have not written any posts yet.</p>
  <div v-for="p in data.items" :key="p.id" class="item">
    <div class="item-head">
      <span class="tag">{{ p.status }}</span>
      <RouterLink v-if="p.status === 'ACTIVE'" :to="'/posts/' + p.id"><strong>{{ p.title }}</strong></RouterLink>
      <strong v-else>{{ p.title }}</strong>
    </div>
    <div class="muted">{{ p.category }} – created {{ (p.createdAt || '').slice(0, 10) }}</div>
    <div v-if="p.status === 'REMOVED'" class="err">An admin removed this post because it was reported.</div>
    <div v-if="p.status === 'ACTIVE'" class="row">
      <button class="ghost" @click="close(p)">Close</button>
    </div>
  </div>
</template>
