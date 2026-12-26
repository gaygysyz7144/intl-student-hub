<script setup>
import { ref, onMounted } from 'vue'
import { api, errText } from '../api'

// AI-assisted: admin page. Open reports, oldest first. The backend checks the ADMIN role again on every call.
const data = ref({ items: [], total: 0 })
const err = ref('')
const info = ref('')

async function load() {
  try {
    data.value = (await api.get('/admin/reports', { params: { status: 'OPEN', page: 1, size: 20 } })).data
  } catch (e) {
    err.value = errText(e)
  }
}

async function removePost(r) {
  if (!confirm(`Remove "${r.postTitle}"? It will disappear for everybody.`)) return
  await act(`/admin/posts/${r.postId}/remove`, `"${r.postTitle}" removed.`)
}

async function dismiss(r) {
  await act(`/admin/reports/${r.id}/dismiss`, 'Report dismissed.')
}

async function act(url, okText) {
  err.value = ''
  info.value = ''
  try {
    await api.post(url)
    info.value = okText
    await load()
  } catch (e) {
    err.value = errText(e)
  }
}

onMounted(load)
</script>

<template>
  <h1>Reported posts</h1>
  <p class="muted">Remove a post that breaks the rules, or dismiss a report that is wrong. Removing a post closes all open reports about it.</p>
  <p v-if="err" class="err">{{ err }}</p>
  <p v-if="info" class="ok">{{ info }}</p>
  <p v-if="!err && !data.items.length" class="muted">No open reports.</p>
  <div v-for="r in data.items" :key="r.id" class="item">
    <div class="item-head">
      <RouterLink :to="'/posts/' + r.postId"><strong>{{ r.postTitle }}</strong></RouterLink>
      <span class="muted">by {{ r.postAuthorName }}</span>
    </div>
    <div>Reason: {{ r.reason }}</div>
    <div class="muted">Reported by {{ r.reporterName }} on {{ (r.createdAt || '').replace('T', ' ').slice(0, 10) }}</div>
    <div class="row">
      <button @click="removePost(r)">Remove post</button>
      <button class="ghost" @click="dismiss(r)">Dismiss report</button>
    </div>
  </div>
</template>
