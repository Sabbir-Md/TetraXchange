<template>
  <div class="chat-page">
    <div class="intro"><div><small>YOUR MARKETPLACE INBOX</small><h1>Messages</h1><p>Connect with buyers and sellers about your listings.</p></div><span class="connection" :class="{ online: connected }">{{ connected ? 'Live connection' : 'Reconnecting / offline' }}</span></div>
    <div v-if="error" class="notice" role="alert">{{ error }} <button @click="refresh">Refresh</button></div>
    <div class="workspace">
      <aside class="inbox">
        <div class="inbox-top"><h2>Conversations</h2><input v-model="search" placeholder="Search conversations" aria-label="Search conversations" /></div>
        <p v-if="loading" class="empty">Loading conversations…</p>
        <p v-else-if="!filtered.length" class="empty">No conversations found. Start one from a product page.</p>
        <button v-for="c in filtered" :key="c.id" class="thread" :class="{ selected: same(c.id, selectedId) }" @click="select(c.id)">
          <div class="avatar">{{ name(c).slice(0,1).toUpperCase() }}</div>
          <div class="thread-text"><strong>{{ name(c) }}</strong><small>{{ productName(c) }}</small><span>{{ c.lastMessage || 'Start a conversation' }}</span></div>
          <b v-if="c.unreadCount" class="count">{{ c.unreadCount }}</b>
        </button>
      </aside>
      <section v-if="current" class="conversation">
        <header class="conversation-top"><div class="avatar">{{ name(current).slice(0,1).toUpperCase() }}</div><div><strong>{{ name(current) }}</strong><router-link :to="{ name:'product-details', params:{id:current.productId} }">{{ productName(current) }} ↗</router-link></div><router-link class="profile" :to="{name:'user-profile',params:{id:current.otherUserId}}">View profile</router-link></header>
        <div class="product-strip"><img v-if="image(current)" :src="image(current)" alt="" @error="hideImage" /><div><small>ABOUT THIS LISTING</small><strong>{{ productName(current) }}</strong><span v-if="products[current.productId]">¥{{ products[current.productId].price }}</span></div></div>
        <div ref="historyBox" class="history" aria-label="Message history">
          <button v-if="more" class="older" :disabled="historyLoading" @click="older">Load older messages</button>
          <p v-if="historyLoading && !messages.length" class="empty">Loading messages…</p>
          <p v-else-if="!messages.length" class="empty">Say hello! Ask about the product, condition or delivery.</p>
          <div v-for="m in messages" :key="m.id" class="message" :class="{ mine: same(m.senderId, account.userId) }">
            <div class="bubble">{{ m.content }}</div><small>{{ formatTime(m.createdAt) }} <span v-if="same(m.senderId,account.userId)"> · {{ m.isRead ? 'Read' : 'Sent' }}</span></small>
          </div>
        </div>
        <div class="composer"><div v-if="pending" class="pending">{{ pending.failed ? 'Delivery not confirmed. Retry the same message.' : 'Sending…' }} <button v-if="pending.failed" :disabled="!connected" @click="retry">Retry</button><button v-if="pending.failed" @click="discard">Dismiss</button></div>
          <form @submit.prevent="send"><textarea v-model="draft" maxlength="2000" rows="2" placeholder="Write a message…" aria-label="Message" @keydown.enter.exact.prevent="send"></textarea><button class="send" :disabled="!connected || !draft.trim() || !!pending">Send</button></form><small>{{ draft.length }}/2000 · Enter to send, Shift+Enter for a new line</small>
        </div>
      </section>
      <section v-else class="welcome"><div class="welcome-icon">✉</div><h2>Your conversations start here</h2><p>Select a conversation or discover a product to message its seller.</p><router-link :to="{name:'product-catalog'}">Explore marketplace</router-link></section>
    </div>
  </div>
</template>
<script setup>
import { ref, computed, watch, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Client } from '@stomp/stompjs'
import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'
import { chatApi } from '../api/chatApi'
import { userApi } from '@/features/user/api/userApi'
import { productApi } from '@/features/product/api/productApi'
import { mediaApi } from '@/features/media/api/mediaApi'
const auth = useAuthStore(), account = useAccountStore(), route = useRoute(), router = useRouter()
const conversations = ref([]), current = ref(null), selectedId = ref(null), messages = ref([]), users = ref({}), products = ref({})
const search = ref(''), draft = ref(''), error = ref(''), connected = ref(false), loading = ref(false), historyLoading = ref(false), more = ref(false), pending = ref(null), historyBox = ref(null)
let alive = true, client, poll, ackTimer, listVersion = 0, selectionVersion = 0, readBusy = false
const session = auth.sessionVersion
const valid = () => alive && auth.isAuthenticated && auth.sessionVersion === session
const same = (a,b) => String(a) === String(b)
const name = c => users.value[c.otherUserId]?.username || ('User #' + c.otherUserId)
const productName = c => products.value[c.productId]?.name || ('Product #' + c.productId)
const image = c => { const id = products.value[c.productId]?.imageId; return id ? mediaApi.getImageUrl(id) : '' }
const hideImage = e => { e.target.style.display = 'none' }
const filtered = computed(() => conversations.value.filter(c => (name(c)+' '+productName(c)+' '+(c.lastMessage||'')).toLowerCase().includes(search.value.toLowerCase())))
const formatTime = value => value ? String(value).replace('T',' ').slice(0,16) : ''
function changed() { window.dispatchEvent(new Event('tx-chat-changed')) }
function merge(items) {
  const map = new Map(messages.value.map(m => [String(m.id),m]))
  for (const m of items) { const old = map.get(String(m.id)); map.set(String(m.id), old?.isRead && !m.isRead ? {...m,isRead:true,readAt:old.readAt} : m) }
  messages.value = [...map.values()].sort((a,b) => Number(a.id)-Number(b.id))
}
async function bottom() { await nextTick(); if(historyBox.value) historyBox.value.scrollTop=historyBox.value.scrollHeight }
async function enrich(c) {
  const [u,p] = await Promise.allSettled([users.value[c.otherUserId] ? Promise.resolve(users.value[c.otherUserId]) : userApi.getUserById(c.otherUserId), products.value[c.productId] ? Promise.resolve(products.value[c.productId]) : productApi.getProductById(c.productId)])
  if (!valid()) return
  if(u.status==='fulfilled' && u.value) users.value[c.otherUserId]=u.value
  if(p.status==='fulfilled' && p.value) products.value[c.productId]=p.value
}
async function refresh() {
  if(!valid()) return
  const version=++listVersion
  loading.value=!conversations.value.length
  try {
    const list=await chatApi.list()
    if(!valid()||version!==listVersion) return
    conversations.value=Array.isArray(list)?list:[]
    for(let i=0;i<conversations.value.length && valid() && version===listVersion;i+=5) await Promise.all(conversations.value.slice(i,i+5).map(enrich))
  } catch(e) { if(valid()&&version===listVersion) error.value=e.message }
  finally { if(valid()&&version===listVersion) loading.value=false }
}
async function markRead() {
  if(!valid()||!current.value||readBusy||document.visibilityState!=='visible') return
  const id=current.value.id
  readBusy=true
  try { await chatApi.read(id); if(valid()) { changed(); refresh() } } catch { /* history remains available */ } finally { readBusy=false }
}
async function select(id) {
  if(pending.value) { error.value='Finish or dismiss the pending message before switching conversations.'; return }
  const version=++selectionVersion
  selectedId.value=id; current.value=null; messages.value=[]; draft.value=''; more.value=false; historyLoading.value=true; error.value=''
  try {
    const [c,items]=await Promise.all([chatApi.detail(id),chatApi.history(id)])
    if(!valid()||version!==selectionVersion) return
    current.value=c; merge(items); more.value=items.length===50
    enrich(c); await bottom(); markRead()
  } catch(e) { if(valid()&&version===selectionVersion) error.value=e.message }
  finally { if(valid()&&version===selectionVersion) historyLoading.value=false }
}
async function older() {
  if(historyLoading.value||!messages.value.length) return
  const version=selectionVersion, id=selectedId.value, box=historyBox.value, height=box?.scrollHeight||0
  historyLoading.value=true
  try { const items=await chatApi.history(id,messages.value[0].id); if(!valid()||version!==selectionVersion)return; merge(items);more.value=items.length===50;await nextTick();if(box)box.scrollTop+=box.scrollHeight-height }
  catch(e){if(valid()&&version===selectionVersion)error.value=e.message}
  finally{if(valid()&&version===selectionVersion)historyLoading.value=false}
}
async function syncHistory() {
  const id=selectedId.value, version=selectionVersion
  if(!id||!current.value||!valid())return
  try { const items=await chatApi.history(id);if(!valid()||version!==selectionVersion)return;merge(items);if(items.some(m=>!m.isRead&&!same(m.senderId,account.userId)))markRead() } catch { /* next poll retries */ }
}
function receive(frame, kind) {
  if(!valid())return
  try {
    const m=JSON.parse(frame.body)
    if(kind==='error'){error.value=m.message||'Message rejected';if(pending.value){pending.value.failed=true;clearTimeout(ackTimer)}return}
    if(kind==='read'){if(same(m.conversationId,selectedId.value))messages.value=messages.value.map(x=>!same(x.senderId,m.readerId)&&Number(x.id)<=Number(m.lastReadMessageId)?{...x,isRead:true,readAt:m.readAt}:x);changed();return}
    if(pending.value && same(m.requestId,pending.value.requestId) && same(m.senderId,account.userId) && same(m.conversationId,pending.value.conversationId)){clearTimeout(ackTimer);pending.value=null;draft.value=''}
    if(same(m.conversationId,selectedId.value)){merge([m]);bottom();if(!same(m.senderId,account.userId))markRead()}
    refresh();changed()
  } catch { error.value='Unable to process a chat update.' }
}
function connect() {
  const url=process.env.VUE_APP_CHAT_WS_URL || 'ws://localhost:8082/ws/chat'
  client=new Client({brokerURL:url,reconnectDelay:5000,connectionTimeout:10000,heartbeatIncoming:10000,heartbeatOutgoing:10000,debug:()=>{}})
  client.beforeConnect=()=>{if(!valid()){client.deactivate();return}client.connectHeaders={Authorization:'Bearer '+auth.accessToken}}
  client.onConnect=()=>{if(!valid()){client.deactivate();return}connected.value=true;for(const [queue,kind] of [['messages','message'],['ack','ack'],['read','read'],['errors','error']])client.subscribe('/user/queue/chat/'+queue,f=>receive(f,kind));refresh();syncHistory()}
  client.onWebSocketClose=()=>{connected.value=false;if(pending.value)pending.value.failed=true}
  client.onStompError=()=>{connected.value=false;error.value='Chat connection rejected. Check your session and Chat Service.'}
  client.activate()
}
function publish() {
  if(!valid()||!connected.value||!pending.value)return
  pending.value.failed=false;clearTimeout(ackTimer)
  try { const {conversationId,requestId,content}=pending.value;client.publish({destination:'/app/chat/send',body:JSON.stringify({conversationId,requestId,content})});ackTimer=setTimeout(()=>{if(pending.value)pending.value.failed=true},10000) }
  catch { pending.value.failed=true }
}
function send(){if(!valid()||!connected.value||!current.value||pending.value||!draft.value.trim())return;pending.value={conversationId:current.value.id,requestId:crypto.randomUUID(),content:draft.value.trim(),failed:false};publish()}
function retry(){publish()}
function discard(){clearTimeout(ackTimer);pending.value=null}
async function openProduct() {
  const id=String(route.query.product||'')
  if(!/^[1-9][0-9]*$/.test(id)||!valid())return
  try { const c=await chatApi.create(Number(id));if(!valid())return;await router.replace({name:'my-messages',query:{conversation:String(c.id)}});if(valid()){await refresh();await select(c.id)} }
  catch(e){if(valid())error.value=e.message}
}
function cleanup(){alive=false;connected.value=false;clearInterval(poll);clearTimeout(ackTimer);client?.deactivate();conversations.value=[];messages.value=[];current.value=null;pending.value=null;draft.value='';users.value={};products.value={}}
watch(()=>auth.sessionVersion,cleanup,{flush:'sync'})
watch(()=>route.query.product,()=>{if(route.name==='my-messages')openProduct()})
onMounted(async()=>{connect();await refresh();if(!valid())return;if(route.query.product)await openProduct();else if(route.query.conversation)await select(route.query.conversation);poll=setInterval(()=>{refresh();syncHistory()},15000)})
onBeforeUnmount(cleanup)
</script>
<style scoped>
.chat-page{max-width:1440px;margin:auto;padding:32px;color:var(--tx-text-primary)}
.intro{display:flex;justify-content:space-between;align-items:center;gap:16px;margin-bottom:24px}.intro small,.product-strip small{font-size:11px;letter-spacing:1.5px;color:var(--tx-accent);font-weight:700}.intro h1{font-family:var(--tx-font-heading);font-size:42px;margin:8px 0}.intro p{color:var(--tx-text-muted);margin:0}.connection{font-size:12px;border:1px solid var(--tx-border);padding:8px 12px;border-radius:24px}.online{color:var(--tx-success)}
.workspace{display:grid;grid-template-columns:minmax(240px,330px) minmax(0,1fr);border:1px solid var(--tx-border);border-radius:18px;background:var(--tx-surface-white);overflow:hidden;min-height:620px}.inbox{border-right:1px solid var(--tx-border);max-height:720px;overflow:auto}.inbox-top{padding:20px}.inbox h2{font-family:var(--tx-font-heading);margin:0 0 14px;font-size:22px}.inbox input,.composer textarea{box-sizing:border-box;width:100%;border:1px solid var(--tx-border);border-radius:10px;padding:12px;background:var(--tx-input-background);color:var(--tx-text-primary);font:inherit}.thread{width:100%;display:flex;align-items:center;gap:12px;text-align:left;border:0;border-bottom:1px solid var(--tx-border);background:transparent;padding:16px;color:inherit;cursor:pointer}.thread:hover,.selected{background:var(--tx-surface-hover)}.selected{box-shadow:inset 3px 0 var(--tx-action)}.avatar{width:42px;height:42px;flex-shrink:0;border-radius:50%;display:grid;place-items:center;background:var(--tx-surface);color:var(--tx-action);font-weight:700}.thread-text{min-width:0;flex:1;display:grid;gap:4px}.thread-text>*{overflow:hidden;text-overflow:ellipsis;white-space:nowrap}.thread-text small,.thread-text span,.empty{color:var(--tx-text-muted);font-size:13px}.count{background:var(--tx-action);color:var(--tx-on-action);border-radius:20px;padding:4px 8px;font-size:11px}.conversation{min-width:0;display:flex;flex-direction:column;height:720px}.conversation-top{display:flex;align-items:center;gap:12px;padding:18px 24px;border-bottom:1px solid var(--tx-border)}.conversation-top div:nth-child(2){display:grid;gap:5px;min-width:0}.conversation-top a,.welcome a{color:var(--tx-action);font-size:13px}.profile{margin-left:auto}.product-strip{display:flex;gap:14px;align-items:center;background:var(--tx-surface-raised);padding:12px 24px}.product-strip img{width:60px;height:60px;object-fit:contain;border-radius:8px;background:var(--tx-surface-white)}.product-strip div{display:grid;gap:5px}.history{flex:1;min-height:0;overflow:auto;padding:24px;display:flex;flex-direction:column;gap:16px;background:var(--tx-background)}.message{align-self:flex-start;max-width:78%;display:grid;gap:5px}.message.mine{align-self:flex-end;text-align:right}.bubble{white-space:pre-wrap;overflow-wrap:anywhere;text-align:left;background:var(--tx-surface-white);border:1px solid var(--tx-border);padding:12px 16px;border-radius:14px 14px 14px 4px;line-height:1.5}.mine .bubble{background:var(--tx-accent);color:#fff;border-color:var(--tx-accent);border-radius:14px 14px 4px 14px}.message small,.composer small{font-size:11px;color:var(--tx-text-muted)}.composer{padding:16px 24px;border-top:1px solid var(--tx-border)}.composer form{display:flex;gap:12px;align-items:center;margin-bottom:8px}.composer textarea{resize:vertical;max-height:140px}.send,.welcome a{background:var(--tx-action);color:var(--tx-on-action);border:0;border-radius:10px;padding:13px 20px;text-decoration:none;cursor:pointer}.send:disabled{opacity:.45;cursor:not-allowed}.older,.notice button,.pending button{border:0;background:transparent;color:var(--tx-action);cursor:pointer;text-decoration:underline}.empty{padding:20px;text-align:center}.welcome{display:grid;place-content:center;justify-items:center;text-align:center;padding:30px}.welcome h2{font-family:var(--tx-font-heading)}.welcome p{color:var(--tx-text-muted)}.welcome-icon{font-size:48px;color:var(--tx-accent)}.notice,.pending{padding:10px;background:var(--tx-surface);color:var(--tx-text-primary);margin-bottom:10px;border-radius:8px}
@media(max-width:760px){.chat-page{padding:16px}.intro h1{font-size:32px}.workspace{grid-template-columns:1fr}.inbox{max-height:270px;border-right:0;border-bottom:1px solid var(--tx-border)}.conversation{height:600px}.history,.composer,.conversation-top{padding:14px}.message{max-width:90%}.intro{align-items:flex-start}.connection{max-width:120px}}
</style>
