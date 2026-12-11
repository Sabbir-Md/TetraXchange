<template>
  <section class="notifications">
    <header><h1>Notifications</h1><p>Stay updated with your marketplace activity.</p></header>
    <div class="actions">
      <el-checkbox v-model="unreadOnly" @change="reset">Unread only</el-checkbox>
      <el-button :disabled="busy" @click="load">Refresh</el-button>
      <el-button type="primary" :disabled="busy" @click="markAll">Mark all as read</el-button>
    </div>
    <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon />
    <div v-loading="busy">
      <el-empty v-if="!busy && !error && !records.length" description="No notifications" />
      <article v-for="item in records" :key="item.id" :class="{ unread: !item.read }">
        <div><small>{{ item.type.replace(/_/g, ' ') }} · {{ item.createdAt }}</small>
        <h3>{{ item.title }}</h3><p>{{ item.message }}</p></div>
        <div class="actions">
          <el-button v-if="!item.read" :disabled="busy" @click="mark(item.id)">Mark read</el-button>
          <el-button type="danger" plain :disabled="busy" @click="remove(item.id)">Delete</el-button>
        </div>
      </article>
    </div>
    <el-pagination v-model:current-page="page" :page-size="20" :total="total" layout="prev, pager, next" @current-change="load" />
  </section>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import api from '@/services/api/client'
const records = ref([])
const page = ref(1)
const total = ref(0)
const unreadOnly = ref(false)
const busy = ref(false)
const error = ref('')
async function load() {
  busy.value = true
  error.value = ''
  try {
    const data = await api.get('/notifications/' + (unreadOnly.value ? 'Unread' : 'MyNotifications'), { params: { page: page.value, size: 20 } })
    records.value = data.records || []
    total.value = data.total || 0
  } catch (e) { error.value = e.message; records.value = []; total.value = 0 }
  finally { busy.value = false }
}
function reset() { page.value = 1; return load() }
async function mutate(action) {
  if (busy.value) return
  busy.value = true
  error.value = ''
  try { await action(); await reset() }
  catch (e) { error.value = e.message }
  finally { busy.value = false }
}
const mark = id => mutate(() => api.put('/notifications/' + id + '/read'))
const markAll = () => mutate(() => api.put('/notifications/ReadAll'))
const remove = id => { if (window.confirm('Delete this notification?')) return mutate(() => api.delete('/notifications/' + id)) }
onMounted(load)
</script>
<style scoped>
.notifications { max-width: 960px; margin: auto; padding: 32px 20px; }
.actions { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; margin: 16px 0; }
article { border: 1px solid #8885; border-radius: 12px; padding: 18px; margin: 12px 0; display: flex; flex-wrap: wrap; justify-content: space-between; gap: 12px; }
article.unread { border-left: 4px solid #6366f1; }
article p { white-space: pre-wrap; overflow-wrap: anywhere; }
small { opacity: .75; }
</style>
