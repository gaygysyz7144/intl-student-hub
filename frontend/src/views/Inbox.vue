<script setup>
import { ref, onMounted } from 'vue'
import { api, auth, errText } from '../api'

// AI-assisted: inbox with unread marks, "mark as read" and a reply box per message
const data = ref({ items: [], total: 0 })
const err = ref('')
const info = ref('')
const replyTo = ref(null)
const reply = ref('')

async function load() {
  try {
    data.value = (await api.get('/messages', { params: { page: 1, size: 20 } })).data
  } catch (e) {
    err.value = errText(e)
  }
}

async function markRead(m) {
  err.value = ''
  try {
    await api.post(`/messages/${m.id}/read`)
    m.isRead = true
    auth.unread = Math.max(0, auth.unread - 1)
  } catch (e) {
    err.value = errText(e)
  }
}

function openReply(m) {
  replyTo.value = m.id
  reply.value = ''
}

async function sendReply(m) {
  err.value = ''
  info.value = ''
  try {
    await api.post('/messages', { receiverId: m.senderId, content: reply.value })
    info.value = `Reply sent to ${m.senderName}.`
    replyTo.value = null
    if (!m.isRead) await markRead(m)
  } catch (e) {
    err.value = errText(e)
  }
}

onMounted(load)
</script>

<template>
  <h1>Inbox</h1>
  <p v-if="err" class="err">{{ err }}</p>
  <p v-if="info" class="ok">{{ info }}</p>
  <p v-if="!err && !data.items.length" class="muted">No messages yet.</p>
  <div v-for="m in data.items" :key="m.id" class="item">
    <strong>{{ m.senderName }}</strong>
    <span v-if="!m.isRead" class="tag">new</span>
    <span class="muted"> – {{ (m.createdAt || '').replace('T', ' ').slice(0, 16) }}</span>
    <div class="body">{{ m.content }}</div>
    <div class="row">
      <button v-if="!m.isRead" class="ghost" @click="markRead(m)">Mark as read</button>
      <button class="ghost" @click="openReply(m)">Reply</button>
    </div>
    <div v-if="replyTo === m.id" class="row">
      <textarea v-model="reply" rows="2" maxlength="1000" placeholder="Write your reply"></textarea>
      <button :disabled="!reply.trim()" @click="sendReply(m)">Send</button>
    </div>
  </div>
</template>
