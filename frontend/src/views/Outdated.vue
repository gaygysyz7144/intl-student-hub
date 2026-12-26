<script setup>
import { ref, onMounted } from 'vue'
import { api, auth, errText } from '../api'

// AI-assisted: the reminder page. Own posts that were not edited or renewed for a long time.
const data = ref({ items: [], total: 0 })
const err = ref('')
const info = ref('')

async function load() {
  try {
    data.value = (await api.get('/users/me/outdated-posts', { params: { page: 1, size: 20 } })).data
    auth.outdated = data.value.total
  } catch (e) {
    err.value = errText(e)
  }
}

async function act(post, action) {
  err.value = ''
  info.value = ''
  try {
    await api.post(`/posts/${post.id}/${action}`)
    info.value = action === 'renew' ? `"${post.title}" renewed.` : `"${post.title}" closed.`
    await load()
  } catch (e) {
    err.value = errText(e)
  }
}

onMounted(load)
</script>

<template>
  <h1>Outdated posts</h1>
  <p class="muted">These posts have not been edited or renewed for a long time. Renew a post if it is still valid, or close it.</p>
  <p v-if="err" class="err">{{ err }}</p>
  <p v-if="info" class="ok">{{ info }}</p>
  <p v-if="!data.items.length" class="muted">Nothing to review. All your posts are up to date.</p>
  <div v-for="p in data.items" :key="p.id" class="item">
    <div class="item-head">
      <span class="tag">{{ p.category }}</span>
      <RouterLink :to="'/posts/' + p.id"><strong>{{ p.title }}</strong></RouterLink>
    </div>
    <div class="muted">Last updated {{ (p.updatedAt || '').replace('T', ' ').slice(0, 10) }}</div>
    <div class="row">
      <button @click="act(p, 'renew')">Still valid, renew</button>
      <button class="ghost" @click="act(p, 'close')">Close</button>
    </div>
  </div>
</template>
