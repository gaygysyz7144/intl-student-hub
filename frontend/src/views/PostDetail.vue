<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api, auth, errText } from '../api'

const id = useRoute().params.id
const router = useRouter()
const post = ref(null)
const tags = ref([])
const allTags = ref([])
const chosen = ref([])
const msg = ref('')
const err = ref('')
const info = ref('')
const match = ref(null)
const target = ref(null)
const reply = ref('')
const reporting = ref(false)
const editing = ref(false)
const form = ref({ category: 'HOUSING', title: '', content: '', price: '', city: '' })
const categories = ['HOUSING', 'SECONDHAND', 'EVENT', 'HELP', 'LANGUAGE']
const reportReason = ref('')
const isOwner = computed(() => post.value && post.value.authorId === auth.user?.id)

onMounted(async () => {
  try {
    post.value = (await api.get(`/posts/${id}`)).data
  } catch (e) {
    err.value = errText(e)
    return
  }
  await loadTags()
})

async function loadTags() {
  try {
    tags.value = (await api.get(`/posts/${id}/tags`)).data
    chosen.value = tags.value.map((t) => t.id)
    if (isOwner.value && !allTags.value.length) allTags.value = (await api.get('/tags')).data
  } catch (e) { /* tags are optional */ }
}

function toggle(tid) {
  const i = chosen.value.indexOf(tid)
  if (i >= 0) chosen.value.splice(i, 1)
  else chosen.value.push(tid)
}

async function saveTags() {
  err.value = ''
  info.value = ''
  try {
    await api.put(`/posts/${id}/tags`, { tagIds: chosen.value })
    info.value = 'Tags saved.'
    tags.value = allTags.value.filter((t) => chosen.value.includes(t.id))
  } catch (e) {
    err.value = errText(e)
  }
}

async function fav(add) {
  err.value = ''
  info.value = ''
  try {
    if (add) await api.post(`/favorites/${id}`)
    else await api.delete(`/favorites/${id}`)
    info.value = add ? 'Added to favorites.' : 'Removed from favorites.'
  } catch (e) {
    err.value = errText(e)
  }
}

// AI-assisted: asks the backend for senior students that fit this help request
async function findSeniors() {
  err.value = ''
  info.value = ''
  target.value = null
  try {
    match.value = (await api.get(`/help-requests/${id}/matches`)).data
  } catch (e) {
    err.value = errText(e)
  }
}

async function sendToSenior() {
  err.value = ''
  info.value = ''
  try {
    await api.post('/messages', { receiverId: target.value.userId, content: reply.value })
    info.value = `Message sent to ${target.value.username}.`
    reply.value = ''
    target.value = null
  } catch (e) {
    err.value = errText(e)
  }
}

// AI-assisted: the author edits or deletes the own post (the API checks the owner again)
function startEdit() {
  const p = post.value
  form.value = { category: p.category, title: p.title, content: p.content, price: p.price ?? '', city: p.city || '' }
  editing.value = true
}

async function saveEdit() {
  err.value = ''
  info.value = ''
  try {
    const body = {
      category: form.value.category,
      title: form.value.title.trim(),
      content: form.value.content.trim(),
      price: form.value.price === '' ? null : Number(form.value.price),
      city: form.value.city.trim() || null,
    }
    post.value = (await api.put(`/posts/${id}`, body)).data
    editing.value = false
    info.value = 'Post saved.'
  } catch (e) {
    err.value = errText(e)
  }
}

async function deletePost() {
  if (!confirm('Delete this post for good?')) return
  err.value = ''
  try {
    await api.delete(`/posts/${id}`)
    router.push('/my-posts')
  } catch (e) {
    err.value = errText(e)
  }
}

// AI-assisted: report a post of someone else to the admins
async function sendReport() {
  err.value = ''
  info.value = ''
  try {
    await api.post(`/posts/${id}/report`, { reason: reportReason.value })
    info.value = 'Thank you. An admin will look at this post.'
    reportReason.value = ''
    reporting.value = false
  } catch (e) {
    err.value = errText(e)
  }
}

async function send() {
  err.value = ''
  info.value = ''
  try {
    await api.post('/messages', { receiverId: post.value.authorId, content: msg.value })
    msg.value = ''
    info.value = 'Message sent.'
  } catch (e) {
    err.value = errText(e)
  }
}
</script>

<template>
  <RouterLink to="/posts" class="muted">Back to posts</RouterLink>
  <p v-if="err" class="err">{{ err }}</p>
  <p v-if="info" class="ok">{{ info }}</p>
  <article v-if="post">
    <h1>{{ post.title }}</h1>
    <p class="muted">
      {{ post.category }} – {{ post.city || 'No city' }}
      <span v-if="post.price != null"> – {{ post.price }}</span>
      – by {{ post.authorName }}
    </p>
    <p class="body">{{ post.content }}</p>
    <p v-if="tags.length">
      <span v-for="t in tags" :key="t.id" class="tag">{{ t.name }}</span>
    </p>
    <div class="row">
      <button @click="fav(true)">Add to favorites</button>
      <button class="ghost" @click="fav(false)">Remove from favorites</button>
    </div>

    <div v-if="isOwner" class="box">
      <h2>Tags for this post</h2>
      <div class="chips">
        <button v-for="t in allTags" :key="t.id" :class="['chip', { on: chosen.includes(t.id) }]" @click="toggle(t.id)">
          {{ t.name }}
        </button>
      </div>
      <button :disabled="chosen.length > 10" @click="saveTags">Save tags</button>
    </div>

    <div v-else class="box">
      <h2>Message {{ post.authorName }}</h2>
      <textarea v-model="msg" rows="3" maxlength="1000" placeholder="Write your message"></textarea>
      <button :disabled="!msg.trim()" @click="send">Send message</button>
    </div>

    <!-- AI-assisted -->
    <div v-if="isOwner && post.category === 'HELP'" class="box">
      <h2>Find a senior student</h2>
      <p class="muted">We compare your post with the interests of senior students (keyword rules, no AI model).</p>
      <button @click="findSeniors">Find a senior student</button>
      <template v-if="match">
        <p v-if="match.detectedTags.length" class="muted">
          Topics found: <span v-for="t in match.detectedTags" :key="t" class="tag">{{ t }}</span>
        </p>
        <p v-if="match.message" class="muted">{{ match.message }}</p>
        <div v-for="m in match.matches" :key="m.userId" class="item">
          <strong>{{ m.username }}</strong>
          <span class="muted"> – {{ m.city || 'No city' }}<span v-if="m.nationality"> – {{ m.nationality }}</span></span>
          <div>
            <span v-for="t in m.matchedTags" :key="t" class="tag">{{ t }}</span>
          </div>
          <button class="ghost" @click="target = m">Write a message</button>
        </div>
        <div v-if="target" class="box">
          <h2>Message {{ target.username }}</h2>
          <textarea v-model="reply" rows="3" maxlength="1000" placeholder="Describe what you need"></textarea>
          <button :disabled="!reply.trim()" @click="sendToSenior">Send message</button>
        </div>
      </template>
    </div>

    <!-- AI-assisted -->
    <div v-if="isOwner" class="box">
      <div v-if="!editing" class="row">
        <button class="ghost" @click="startEdit">Edit post</button>
        <button class="ghost" @click="deletePost">Delete post</button>
      </div>
      <div v-else class="narrow wide">
        <label>Category
          <select v-model="form.category"><option v-for="c in categories" :key="c" :value="c">{{ c }}</option></select>
        </label>
        <label>Title<input v-model="form.title" maxlength="100" /></label>
        <label>Text<textarea v-model="form.content" rows="5" maxlength="5000"></textarea></label>
        <label>Price<input v-model="form.price" type="number" min="0" step="0.01" /></label>
        <label>City<input v-model="form.city" maxlength="50" /></label>
        <div class="row">
          <button :disabled="form.title.trim().length < 3 || !form.content.trim()" @click="saveEdit">Save</button>
          <button class="ghost" @click="editing = false">Cancel</button>
        </div>
      </div>
    </div>

    <!-- AI-assisted -->
    <div v-if="auth.token && !isOwner" class="row">
      <button v-if="!reporting" class="ghost" @click="reporting = true">Report this post</button>
      <template v-else>
        <input v-model="reportReason" maxlength="255" placeholder="What is wrong with this post?" />
        <button :disabled="reportReason.trim().length < 3" @click="sendReport">Send report</button>
        <button class="ghost" @click="reporting = false">Cancel</button>
      </template>
    </div>
  </article>
</template>
