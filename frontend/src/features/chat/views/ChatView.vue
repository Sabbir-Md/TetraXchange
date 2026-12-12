<template>
  <div class="chat-page">
    <div class="intro"><div><small>{{ $t('batchAccount.s0') }}</small><h1>{{ $t('batchAccount.s1') }}</h1><p>{{ $t('batchAccount.s2') }}</p></div><span class="connection" :class="{ online: connected }">{{ connected ? 'Live connection' : 'Reconnecting / offline' }}</span></div>
    <div v-if="error" class="notice" role="alert">{{ error }} <button @click="refresh">{{ $t('batchAccount.s3') }}</button></div>
    <div class="workspace">
      <aside class="inbox">
        <div class="inbox-top">
          <div class="inbox-heading">
            <h2>{{ $t('batchAccount.s4') }}</h2>
            <MessageSquare :size="20" />
          </div>
          <div class="search-box">
            <Search :size="17" />
            <input v-model="search" :placeholder="$t('batchAccount.s25')" :aria-label="$t('batchAccount.s26')" />
            <button v-if="search" type="button" class="clear-search" :aria-label="$t('batchAccount.s7')" @click="search = ''">
              <X :size="15" />
            </button>
          </div>
          <div class="inbox-label"><span>{{ $t('batchAccount.s5') }}</span><span>{{ filtered.length }}</span></div>
        </div>
        <div v-if="loading" class="inbox-empty" role="status">
          <LoaderCircle :size="24" class="loading-icon" />
          <p>{{ $t('batchAccount.s6') }}</p>
        </div>
        <div v-else-if="!filtered.length" class="inbox-empty">
          <MessageSquare :size="32" />
          <h3>{{ search ? 'No matching conversations' : 'No conversations yet' }}</h3>
          <p>{{ search ? 'Try another name or username.' : 'Start a conversation from a product page.' }}</p>
          <button v-if="search" type="button" class="reset-search" @click="search = ''">{{ $t('batchAccount.s7') }}</button>
        </div>
        <div v-else class="thread-list">
          <div v-for="c in filtered" :key="c.id" class="thread-row" :class="{ selected: same(c.id, selectedId) }">
            <button type="button" class="thread" :disabled="operationBusy || !!pending || actionDialogBusy" :aria-pressed="same(c.id, selectedId)" @click="select(c.id)">
              <UserAvatar :user="participant(c)" :size="46" />
              <div class="thread-text">
                <strong class="participant-name" :title="name(c)">{{ name(c) }}</strong>
                <span v-if="username(c)" class="participant-username" :title="username(c)">{{ username(c) }}</span>
                <div class="participant-meta">
                  <span class="participant-role" :class="{ 'role-buyer': participantRole(c) === 'Buyer' }">{{ participantRole(c) }}</span>
                </div>
              </div>
              <span v-if="c.unreadCount > 0" class="count">{{ c.unreadCount > 99 ? '99+' : c.unreadCount }}</span>
            </button>
            <el-dropdown trigger="click" placement="bottom-end" :disabled="operationBusy || !!pending || actionDialogBusy" @command="command => handleConversationAction(command, c)">
              <button type="button" class="thread-menu" :disabled="operationBusy || !!pending || actionDialogBusy" :aria-label="`Manage conversation with ${name(c)}`">
                <MoreVertical :size="18" />
              </button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile"><UserRound :size="15" /> {{ $t('batchAccount.s8') }}</el-dropdown-item>
                  <el-dropdown-item command="product"><Package :size="15" /> {{ $t('batchAccount.s9') }}</el-dropdown-item>
                  <el-dropdown-item command="delete" divided class="chat-danger-menu-item"><Trash2 :size="15" /> {{ $t('batchAccount.s10') }}</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </aside>
      <section v-if="current" class="conversation">
        <header class="conversation-top">
          <UserAvatar :user="participant(current)" :size="48" />
          <div class="conversation-identity">
            <strong class="conversation-name">{{ name(current) }}</strong>
            <div class="conversation-meta">
              <span v-if="username(current)">{{ username(current) }}</span>
              <span v-if="participantRole(current)" class="participant-role">{{ participantRole(current) }}</span>
            </div>
          </div>
          <router-link class="profile" :aria-label="$t('batchAccount.s8')" :to="{ name: 'user-profile', params: { id: current.otherUserId } }">
            <UserRound :size="16" /><span>{{ $t('batchAccount.s8') }}</span>
          </router-link>
        </header>
        <router-link class="product-strip" :to="{ name: 'product-details', params: { id: current.productId } }">
          <img v-if="image(current)" :key="image(current)" :src="image(current)" alt="" @error="hideImage" />
          <div v-else class="product-placeholder"><Package :size="26" /></div>
          <div class="product-information">
            <small>{{ $t('batchAccount.s11') }}</small>
            <strong>{{ productName(current) }}</strong>
            <span v-if="products[current.productId]" class="product-price">¥{{ products[current.productId].price }}</span>
          </div>
          <ExternalLink :size="18" class="product-link-icon" />
        </router-link>
        <div ref="historyBox" class="history" :aria-label="$t('batchAccount.s27')">
          <button v-if="more" class="older" :disabled="historyLoading" @click="older">{{ $t('batchAccount.s12') }}</button>
          <p v-if="historyLoading && !messages.length" class="empty">{{ $t('batchAccount.s13') }}</p>
          <p v-else-if="!messages.length" class="empty">{{ $t('batchAccount.s14') }}</p>
          <div v-for="m in messages" :key="m.id" class="message" :class="{ mine: isMine(m) }">
            <div class="message-line">
              <div class="bubble" :class="{ 'deleted-bubble': isDeleted(m) }">
                <Ban v-if="isDeleted(m)" :size="15" />
                <span>{{ messageContent(m) }}</span>
              </div>
              <el-dropdown trigger="click" placement="bottom-end" :disabled="operationBusy || !!pending || actionDialogBusy" @command="command => handleMessageAction(command, m)">
                <button type="button" class="message-menu" :aria-label="$t('batchAccount.s28')" :disabled="operationBusy || !!pending || actionDialogBusy">
                  <MoreVertical :size="17" />
                </button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item v-if="canEdit(m)" command="edit"><Pencil :size="15" /> {{ $t('batchAccount.s15') }}</el-dropdown-item>
                    <el-dropdown-item command="me"><Trash2 :size="15" /> {{ $t('batchAccount.s16') }}</el-dropdown-item>
                    <el-dropdown-item v-if="canDeleteForEveryone(m)" command="everyone" divided class="chat-danger-menu-item"><Trash2 :size="15" /> {{ $t('batchAccount.s17') }}</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
            <small>{{ formatTime(m.createdAt) }}<span v-if="isEdited(m)"> {{ $t('batchAccount.s18') }}</span><span v-if="isMine(m) && !isDeleted(m)"> · {{ m.isRead ? 'Read' : 'Sent' }}</span></small>
          </div>
        </div>
        <div class="composer"><div v-if="pending" class="pending">{{ pending.failed ? 'Delivery not confirmed. Retry the same message.' : 'Sending…' }} <button v-if="pending.failed" :disabled="!connected" @click="retry">{{ $t('batchAccount.s19') }}</button><button v-if="pending.failed" @click="discard">{{ $t('batchAccount.s20') }}</button></div>
          <form @submit.prevent="send"><textarea v-model="draft" maxlength="2000" rows="2" :placeholder="$t('batchAccount.s29')" :aria-label="$t('batchAccount.s30')" @keydown.enter.exact.prevent="send"></textarea><button class="send" :disabled="!connected || !draft.trim() || !!pending || operationBusy || actionDialogBusy">{{ $t('batchAccount.s21') }}</button></form><small>{{ draft.length }}/2000 · Enter to send, Shift+Enter for a new line</small>
        </div>
      </section>
      <section v-else class="welcome"><div class="welcome-icon">✉</div><h2>{{ $t('batchAccount.s22') }}</h2><p>{{ $t('batchAccount.s23') }}</p><router-link :to="{name:'product-catalog'}">{{ $t('batchAccount.s24') }}</router-link></section>
    </div>
  </div>
</template>

<script setup>

import {
  ref,
  computed,
  watch,
  onMounted,
  onBeforeUnmount,
  nextTick
} from 'vue'

import {
  useRoute,
  useRouter
} from 'vue-router'

import { Client } from '@stomp/stompjs'
import { MessageSquare, Search, X, LoaderCircle, MoreVertical, UserRound, Package, Trash2, ExternalLink, Pencil, Ban } from 'lucide-vue-next'
import { ElMessage, ElMessageBox } from 'element-plus'
import UserAvatar from '@/features/user/components/UserAvatar.vue'

import { useAuthStore }
  from '@/features/auth/stores/authStore'

import { useAccountStore }
  from '@/features/user/stores/accountStore'

import { chatApi } from '../api/chatApi'

import { userApi }
  from '@/features/user/api/userApi'

import { productApi }
  from '@/features/product/api/productApi'

import { mediaApi }
  from '@/features/media/api/mediaApi'

// ========================================
// Stores and Router
// ========================================

const auth = useAuthStore()

const account = useAccountStore()

const route = useRoute()

const router = useRouter()

// ========================================
// Conversation State
// ========================================

const conversations = ref([])

const current = ref(null)

const selectedId = ref(null)

const messages = ref([])

const users = ref({})

const products = ref({})

// ========================================
// Interface State
// ========================================

const search = ref('')

const draft = ref('')

const error = ref('')

const connected = ref(false)

const loading = ref(false)

const historyLoading = ref(false)

const more = ref(false)

const pending = ref(null)

const historyBox = ref(null)

const operationBusy = ref(false)
const actionDialogBusy = ref(false)
const clock = ref(Date.now())
let clockTimer = null

// ========================================
// Connection and Request State
// ========================================

let alive = true

let mounted = false

let client = null

let poll = null

let ackTimer = null

let listVersion = 0

let selectionVersion = 0

let historyVersion = 0

let readBusy = false

let historySyncing = false

let historySyncRequested = false

let session = auth.sessionVersion

let generation = 0

// ========================================
// Session Validation
// ========================================

const valid = () =>

  alive &&

  auth.isAuthenticated &&

  auth.sessionVersion === session

const same = (a, b) =>

  a !== null &&

  a !== undefined &&

  b !== null &&

  b !== undefined &&

  String(a) === String(b)

function validGeneration(value) {

  return valid() && value === generation

}

// ========================================
// Participant Profile Helpers
// ========================================

function participant(c) {

  if (!c) return {}

  const cached = users.value[c.otherUserId] || {}

  return {

    id: c.otherUserId,

    firstName:
      c.otherUserFirstName ||
      cached.firstName ||
      '',

    lastName:
      c.otherUserLastName ||
      cached.lastName ||
      '',

    username:
      c.otherUsername ||
      cached.username ||
      '',

    avatarUrl:
      c.otherUserAvatarUrl ??
      cached.avatarUrl ??
      '',

    role:
      c.otherUserRole ||
      (
        same(c.otherUserId, c.buyerId)
          ? 'BUYER'
          : 'SELLER'
      )

  }

}

function name(c) {

  const user = participant(c)

  const fullName = [

    user.firstName,

    user.lastName

  ]

    .filter(Boolean)

    .join(' ')

    .trim()

  return (

    fullName ||

    user.username ||

    `User #${c.otherUserId}`

  )

}

function username(c) {

  const value = participant(c).username

  return value ? `@${value}` : ''

}

function participantRole(c) {

  const role = participant(c).role

  if (role === 'BUYER') return 'Buyer'

  if (role === 'SELLER') return 'Seller'

  return ''

}

function avatarUrl(c) {

  return participant(c).avatarUrl || ''

}

function initials(c) {

  const user = participant(c)

  const value = [

    user.firstName?.charAt(0),

    user.lastName?.charAt(0)

  ]

    .filter(Boolean)

    .join('')

  return (

    value ||

    user.username?.charAt(0) ||

    '?'

  ).toUpperCase()

}

// ========================================
// Product Helpers
// ========================================

function productName(c) {

  return (

    products.value[c.productId]?.name ||

    `Product #${c.productId}`

  )

}

function image(c) {

  const id =
    products.value[c.productId]?.imageId

  return id
    ? mediaApi.getImageUrl(id)
    : ''

}

function hideImage(event) {

  event.target.style.display = 'none'

}

// ========================================
// Conversation Search
// ========================================

const filtered = computed(() => {

  const query = search.value

    .trim()

    .toLowerCase()

  if (!query) return conversations.value

  return conversations.value.filter(c => {

    const searchable = [

      name(c),

      username(c),

      participantRole(c),

      productName(c)

    ]

      .join(' ')

      .toLowerCase()

    return searchable.includes(query)

  })

})

// ========================================
// Message Helpers
// ========================================

function formatTime(value) {

  return value

    ? String(value)
        .replace('T', ' ')
        .slice(0, 16)

    : ''

}

function isMine(message) {

  return same(
    message?.senderId,
    account.userId
  )

}

function isDeleted(message) {

  return Boolean(message?.deletedAt)

}

function isEdited(message) {

  return Boolean(

    message?.editedAt &&

    !message?.deletedAt

  )

}

function messageContent(message) {

  if (isDeleted(message)) {

    return 'This message was deleted.'

  }

  return message?.content || ''

}

// ========================================
// Message Operation Restrictions
// ========================================

function withinEditWindow(message) {

  if (!message?.createdAt) return false

  const createdAt = new Date(
    message.createdAt
  ).getTime()

  if (!Number.isFinite(createdAt)) {

    return false

  }

  const elapsed = clock.value - createdAt

  return (

    elapsed >= 0 &&

    elapsed <= 10 * 60 * 1000

  )

}

function canEdit(message) {

  return (

    isMine(message) &&

    !isDeleted(message) &&

    withinEditWindow(message)

  )

}

function canDeleteForEveryone(message) {

  return canEdit(message)

}

function canDeleteForMe(message) {

  return Boolean(

    valid() &&

    message?.id &&

    current.value &&

    same(
      message.conversationId,
      current.value.id
    )

  )

}

// ========================================
// Notify Global Unread Counter
// ========================================

function changed() {

  window.dispatchEvent(

    new Event('tx-chat-changed')

  )

}

// ========================================
// Message Normalization
// ========================================

function normalizeMessage(message) {

  if (!message) return null

  return {

    ...message,

    content: message.deletedAt

      ? 'This message was deleted.'

      : message.content

  }

}

function sortMessages(items) {

  return [...items].sort((a, b) => {

    const first = BigInt(String(a.id))

    const second = BigInt(String(b.id))

    if (first === second) return 0

    return first < second ? -1 : 1

  })

}

// ========================================
// Merge Incoming Messages
// ========================================

function merge(items) {

  const map = new Map(

    messages.value.map(message => [

      String(message.id),

      message

    ])

  )

  for (const item of items || []) {

    const message = normalizeMessage(item)

    if (!message?.id) continue

    const key = String(message.id)

    const previous = map.get(key)

    // A delayed message event must not restore
    // the original content of a deleted message.

    if (previous?.deletedAt && !message.deletedAt) {

      continue

    }

    // Preserve newer edited content when an
    // older acknowledgement arrives.

    if (

      previous?.editedAt &&

      !message.deletedAt &&

      (

        !message.editedAt ||

        String(previous.editedAt) >
        String(message.editedAt)

      )

    ) {

      map.set(key, {

        ...previous,

        isRead:
          previous.isRead || message.isRead,

        readAt:
          previous.readAt || message.readAt

      })

      continue

    }

    if (previous?.isRead && !message.isRead) {

      map.set(key, {

        ...message,

        isRead: true,

        readAt: previous.readAt

      })

    } else {

      map.set(key, message)

    }

  }

  messages.value = sortMessages(

    [...map.values()]

  )

}

// ========================================
// Replace History With Server State
// ========================================

function replaceHistory(items) {

  const map = new Map()

  for (const item of items || []) {

    const message = normalizeMessage(item)

    if (!message?.id) continue

    map.set(String(message.id), message)

  }

  messages.value = sortMessages(

    [...map.values()]

  )

}

// ========================================
// Scroll Management
// ========================================

async function bottom() {

  await nextTick()

  if (historyBox.value) {

    historyBox.value.scrollTop =

      historyBox.value.scrollHeight

  }

}

// ========================================
// Load Participant and Product Details
// ========================================

async function enrich(c) {

  const requestGeneration = generation

  const hasParticipantProfile = Boolean(

    c.otherUsername ||

    c.otherUserFirstName ||

    c.otherUserLastName

  )

  const [userResult, productResult] =

    await Promise.allSettled([

      hasParticipantProfile

        ? Promise.resolve(participant(c))

        : users.value[c.otherUserId]

          ? Promise.resolve(
              users.value[c.otherUserId]
            )

          : userApi.getUserById(c.otherUserId),

      products.value[c.productId]

        ? Promise.resolve(
            products.value[c.productId]
          )

        : productApi.getProductById(c.productId)

    ])

  if (!validGeneration(requestGeneration)) {

    return

  }

  if (

    userResult.status === 'fulfilled' &&

    userResult.value

  ) {

    users.value[c.otherUserId] =

      userResult.value

  }

  if (

    productResult.status === 'fulfilled' &&

    productResult.value

  ) {

    products.value[c.productId] =

      productResult.value

  }

}

// ========================================
// Refresh Conversation List
// ========================================

async function refresh() {

  if (!valid()) return

  const requestGeneration = generation

  const version = ++listVersion

  loading.value = !conversations.value.length

  try {

    const list = await chatApi.list()

    if (

      !validGeneration(requestGeneration) ||

      version !== listVersion

    ) {

      return

    }

    conversations.value =

      Array.isArray(list) ? list : []

    // Refresh the selected conversation's
    // participant information when available.

    if (current.value) {

      const updated = conversations.value.find(

        c => same(c.id, current.value.id)

      )

      if (updated) {

        current.value = {

          ...current.value,

          ...updated

        }

      }

    }

    // Limit concurrent enrichment requests.

    for (

      let i = 0;

      i < conversations.value.length &&

      validGeneration(requestGeneration) &&

      version === listVersion;

      i += 5

    ) {

      await Promise.all(

        conversations.value

          .slice(i, i + 5)

          .map(enrich)

      )

    }

  } catch (exception) {

    if (

      validGeneration(requestGeneration) &&

      version === listVersion

    ) {

      error.value =

        exception.message ||

        'Unable to load conversations'

    }

  } finally {

    if (

      validGeneration(requestGeneration) &&

      version === listVersion

    ) {

      loading.value = false

    }

  }

}

// ========================================
// Mark Conversation as Read
// ========================================

async function markRead() {

  if (

    !valid() ||

    !current.value ||

    readBusy ||

    document.visibilityState !== 'visible'

  ) {

    return

  }

  const requestGeneration = generation

  const id = current.value.id

  readBusy = true

  try {

    await chatApi.read(id)

    if (validGeneration(requestGeneration)) {

      changed()

      refresh()

    }

  } catch {

    // A temporary read failure must not
    // prevent access to conversation history.

  } finally {

    if (requestGeneration === generation) {

      readBusy = false

    }

  }

}

// ========================================
// Clear Selected Conversation
// ========================================

function clearSelection() {

  selectionVersion++

  historyVersion++

  clearTimeout(ackTimer)

  selectedId.value = null

  current.value = null

  messages.value = []

  draft.value = ''

  pending.value = null

  more.value = false

  historyLoading.value = false

  historySyncRequested = false

}

// ========================================
// Select Conversation
// ========================================

async function select(id) {

  if (!valid()) return

  if (operationBusy.value) {

    error.value =

      'Please wait until the current operation is complete.'

    return

  }

  if (pending.value) {

    error.value =

      'Finish or dismiss the pending message before switching conversations.'

    return

  }

  const requestGeneration = generation

  const version = ++selectionVersion

  historyVersion++

  selectedId.value = id

  current.value = null

  messages.value = []

  draft.value = ''

  more.value = false

  historyLoading.value = true

  error.value = ''

  try {

    const [conversation, items] =

      await Promise.all([

        chatApi.detail(id),

        chatApi.history(id)

      ])

    if (

      !validGeneration(requestGeneration) ||

      version !== selectionVersion

    ) {

      return

    }

    current.value = conversation

    replaceHistory(items)

    more.value = items.length === 50

    enrich(conversation)

    await bottom()

    if (

      validGeneration(requestGeneration) &&

      version === selectionVersion

    ) {

      markRead()

    }

  } catch (exception) {

    if (

      validGeneration(requestGeneration) &&

      version === selectionVersion

    ) {

      error.value =

        exception.message ||

        'Unable to load conversation'

    }

  } finally {

    if (

      validGeneration(requestGeneration) &&

      version === selectionVersion

    ) {

      historyLoading.value = false

      if (historySyncRequested) {

        syncHistory()

      }

    }

  }

}

// ========================================
// Load Older Messages
// ========================================

async function older() {

  if (

    !valid() ||

    historyLoading.value ||

    historySyncing ||

    operationBusy.value ||

    !messages.value.length ||

    !more.value

  ) {

    return

  }

  const requestGeneration = generation

  const version = selectionVersion

  const revision = historyVersion

  const id = selectedId.value

  const box = historyBox.value

  const height = box?.scrollHeight || 0

  historyLoading.value = true

  try {

    const items = await chatApi.history(

      id,

      messages.value[0].id

    )

    if (

      !validGeneration(requestGeneration) ||

      version !== selectionVersion ||

      revision !== historyVersion

    ) {

      return

    }

    merge(items)

    more.value = items.length === 50

    await nextTick()

    if (

      box &&

      validGeneration(requestGeneration) &&

      version === selectionVersion

    ) {

      box.scrollTop +=

        box.scrollHeight - height

    }

  } catch (exception) {

    if (

      validGeneration(requestGeneration) &&

      version === selectionVersion

    ) {

      error.value =

        exception.message ||

        'Unable to load older messages'

    }

  } finally {

    if (

      validGeneration(requestGeneration) &&

      version === selectionVersion

    ) {

      historyLoading.value = false

      if (historySyncRequested) {

        syncHistory()

      }

    }

  }

}

// ========================================
// Authoritative History Synchronization
// ========================================

async function syncHistory() {

  if (!valid() || !selectedId.value) {

    return

  }

  historySyncRequested = true

  if (

    !current.value ||

    historySyncing ||

    historyLoading.value ||

    operationBusy.value

  ) {

    return

  }

  historySyncing = true

  const requestGeneration = generation

  try {

    while (

      validGeneration(requestGeneration) &&

      historySyncRequested &&

      current.value &&

      !historyLoading.value &&

      !operationBusy.value

    ) {

      historySyncRequested = false

      const id = selectedId.value

      const version = selectionVersion

      const revision = historyVersion

      // Preserve the number of history pages
      // the user has already loaded.

      const targetCount = Math.max(

        50,

        messages.value.length

      )

      const collected = []

      let before = null

      let hasMore = true

      try {

        while (

          collected.length < targetCount &&

          hasMore

        ) {

          const page = await chatApi.history(

            id,

            before

          )

          if (

            !validGeneration(requestGeneration) ||

            version !== selectionVersion ||

            revision !== historyVersion

          ) {

            break

          }

          if (!Array.isArray(page)) {

            throw new Error(
              'Invalid message history response'
            )

          }

          collected.push(...page)

          hasMore = page.length === 50

          if (!page.length) break

          const ordered = sortMessages(page)

          const nextBefore = ordered[0].id

          if (same(before, nextBefore)) {

            hasMore = false

            break

          }

          before = nextBefore

        }

        if (

          !validGeneration(requestGeneration) ||

          version !== selectionVersion ||

          revision !== historyVersion

        ) {

          continue

        }

        // Replace instead of only merging.
        // Messages hidden by the server must
        // disappear from the local history.

        replaceHistory(collected)

        more.value = hasMore

        const hasUnread = collected.some(

          message =>

            !message.isRead &&

            !message.deletedAt &&

            !isMine(message)

        )

        if (hasUnread) {

          markRead()

        }

      } catch {

        // Preserve existing history if the
        // synchronization request fails.
        // The next poll will retry.

      }

    }

  } finally {

    if (requestGeneration === generation) {

      historySyncing = false

    }

  }

}

// ========================================
// Remove Conversation From Local State
// ========================================

function removeConversationLocally(id) {

  listVersion++

  conversations.value =

    conversations.value.filter(

      c => !same(c.id, id)

    )

  if (same(selectedId.value, id)) {

    clearSelection()

    if (same(route.query.conversation, id)) {

      router.replace({

        name: 'my-messages',

        query: {}

      }).catch(() => {})

    }

  }

}

// ========================================
// Handle Chat Management Events
// ========================================

function handleChatChange(event) {

  if (!valid() || !event?.type) return

  switch (event.type) {

    case 'MESSAGE_EDITED':

    case 'MESSAGE_DELETED':

      if (

        same(
          event.conversationId,
          selectedId.value
        )

      ) {

        historyVersion++

        syncHistory()

      }

      break

    case 'MESSAGE_HIDDEN':

      // This event contains a message ID
      // but may not contain a conversation ID.

      historyVersion++

      messages.value =

        messages.value.filter(

          message => !same(

            message.id,

            event.messageId

          )

        )

      syncHistory()

      break

    case 'CONVERSATION_HIDDEN':

      removeConversationLocally(

        event.conversationId

      )

      break

    default:

      return

  }

  refresh()

  changed()

}

// ========================================
// Edit Message
// ========================================

async function editMessage(message, content) {

  if (

    !valid() ||

    operationBusy.value ||

    pending.value ||

    !canEdit(message) ||

    !same(
      message.conversationId,
      selectedId.value
    )

  ) {

    return false

  }

  const text =

    typeof content === 'string'

      ? content.trim()

      : ''

  if (!text || text.length > 2000) {

    error.value =

      'Message must contain 1–2000 characters.'

    return false

  }

  if (text === message.content) {

    return true

  }

  const requestGeneration = generation

  const version = selectionVersion

  operationBusy.value = true

  error.value = ''

  historyVersion++

  try {

    const updated = await chatApi.editMessage(

      message.id,

      text

    )

    if (

      !validGeneration(requestGeneration) ||

      version !== selectionVersion

    ) {

      return false

    }

    merge([updated])

    refresh()

    changed()

    return true

  } catch (exception) {

    if (validGeneration(requestGeneration)) {

      error.value =

        exception.message ||

        'Unable to edit message'

    }

    return false

  } finally {

    if (requestGeneration === generation) {

      operationBusy.value = false

      syncHistory()

    }

  }

}

// ========================================
// Delete Message For Me
// ========================================

async function deleteMessageForMe(message) {

  if (

    !valid() ||

    operationBusy.value ||

    pending.value ||

    !canDeleteForMe(message)

  ) {

    return false

  }

  const requestGeneration = generation

  const version = selectionVersion

  operationBusy.value = true

  error.value = ''

  historyVersion++

  try {

    await chatApi.deleteMessageForMe(

      message.id

    )

    if (

      !validGeneration(requestGeneration) ||

      version !== selectionVersion

    ) {

      return false

    }

    messages.value =

      messages.value.filter(

        item => !same(item.id, message.id)

      )

    refresh()

    changed()

    return true

  } catch (exception) {

    if (validGeneration(requestGeneration)) {

      error.value =

        exception.message ||

        'Unable to delete message'

    }

    return false

  } finally {

    if (requestGeneration === generation) {

      operationBusy.value = false

      syncHistory()

    }

  }

}

// ========================================
// Delete Message For Everyone
// ========================================

async function deleteMessageForEveryone(message) {

  if (

    !valid() ||

    operationBusy.value ||

    pending.value ||

    !canDeleteForEveryone(message) ||

    !same(
      message.conversationId,
      selectedId.value
    )

  ) {

    return false

  }

  const requestGeneration = generation

  const version = selectionVersion

  operationBusy.value = true

  error.value = ''

  historyVersion++

  try {

    const updated =

      await chatApi.deleteMessageForEveryone(

        message.id

      )

    if (

      !validGeneration(requestGeneration) ||

      version !== selectionVersion

    ) {

      return false

    }

    merge([updated])

    refresh()

    changed()

    return true

  } catch (exception) {

    if (validGeneration(requestGeneration)) {

      error.value =

        exception.message ||

        'Unable to delete message for everyone'

    }

    return false

  } finally {

    if (requestGeneration === generation) {

      operationBusy.value = false

      syncHistory()

    }

  }

}

// ========================================
// Delete Conversation For Current User
// ========================================

async function deleteConversation(conversation) {

  const id =

    typeof conversation === 'object'

      ? conversation?.id

      : conversation

  if (

    !valid() ||

    !id ||

    operationBusy.value ||

    pending.value

  ) {

    return false

  }

  const requestGeneration = generation

  operationBusy.value = true

  error.value = ''

  historyVersion++

  try {

    await chatApi.deleteConversation(id)

    if (!validGeneration(requestGeneration)) {

      return false

    }

    removeConversationLocally(id)

    refresh()

    changed()

    return true

  } catch (exception) {

    if (validGeneration(requestGeneration)) {

      error.value =

        exception.message ||

        'Unable to delete conversation'

    }

    return false

  } finally {

    if (requestGeneration === generation) {

      operationBusy.value = false

      syncHistory()

    }

  }

}

// ========================================
// Conversation Action Menu
// ========================================

// Message action dialogs. Revalidate against current history after confirmation.
async function handleMessageAction(command, message) {
  if (!valid() || operationBusy.value || pending.value || actionDialogBusy.value) return
  const requestGeneration = generation
  const version = selectionVersion
  const findMessage = () => messages.value.find(item => same(item.id, message.id))
  const stillCurrent = () => validGeneration(requestGeneration) && version === selectionVersion && !operationBusy.value && !pending.value
  clock.value = Date.now()
  if (!canDeleteForMe(message)) return
  if (!['edit', 'me', 'everyone'].includes(command)) return
  if (command !== 'me' && !canEdit(message)) return
  actionDialogBusy.value = true
  try {
    let content
    if (command === 'edit') {
      const result = await ElMessageBox.prompt('Update your message. Editing is available for 10 minutes after sending.', 'Edit message', {
        inputType: 'textarea', inputValue: message.content,
        confirmButtonText: 'Save changes', cancelButtonText: 'Cancel',
        closeOnClickModal: false,
        inputValidator: value => typeof value === 'string' && value.trim().length > 0 && value.trim().length <= 2000 ? true : 'Enter 1–2000 characters.'
      })
      content = result.value
    } else {
      await ElMessageBox.confirm(command === 'me' ? 'Remove this message from your own history? The other participant will still see it.' : 'Delete this message for both participants?', command === 'me' ? 'Delete for me' : 'Delete for everyone', {
        type: 'warning', confirmButtonText: 'Delete', cancelButtonText: 'Cancel', closeOnClickModal: false
      })
    }
    if (!stillCurrent()) return
    clock.value = Date.now()
    const latest = findMessage()
    if (!latest || !canDeleteForMe(latest)) return
    if (command !== 'me' && !canEdit(latest)) {
      ElMessage.warning('The message is no longer eligible for this action.')
      return
    }
    if (command === 'edit' && latest.content !== message.content) {
      ElMessage.warning('The message changed. Open the editor again.')
      return
    }
    const success = command === 'edit' ? await editMessage(latest, content) : command === 'me' ? await deleteMessageForMe(latest) : await deleteMessageForEveryone(latest)
    if (!validGeneration(requestGeneration) || version !== selectionVersion) return
    if (success) ElMessage.success(command === 'edit' ? 'Message saved' : 'Message deleted')
    else ElMessage.error(error.value || 'Unable to complete message action')
  } catch {
    // Cancellation closes the dialog without changing history.
  } finally {
    actionDialogBusy.value = false
  }
}

async function handleConversationAction(command, conversation) {
  if (!valid() || !conversation || operationBusy.value || pending.value) return

  if (command === 'profile' || command === 'product') {
    await router.push(command === 'profile'
      ? { name: 'user-profile', params: { id: conversation.otherUserId } }
      : { name: 'product-details', params: { id: conversation.productId } })
    return
  }

  if (command !== 'delete') return
  const requestGeneration = generation

  try {
    await ElMessageBox.confirm(
      `Delete your conversation with ${name(conversation)}? Your existing history will be removed from your inbox. The other participant will retain their conversation.`,
      'Delete Conversation',
      {
        confirmButtonText: 'Delete Conversation',
        cancelButtonText: 'Cancel',
        type: 'warning',
        confirmButtonClass: 'el-button--danger',
        closeOnClickModal: false
      }
    )
  } catch {
    return
  }

  if (!validGeneration(requestGeneration) || operationBusy.value || pending.value) return
  const success = await deleteConversation(conversation)
  if (!validGeneration(requestGeneration)) return
  if (success) ElMessage.success('Conversation deleted from your inbox')
  else ElMessage.error(error.value || 'Unable to delete conversation')
}

// ========================================
// Receive WebSocket Events
// ========================================

function receive(frame, kind) {

  if (!valid()) return

  try {

    const message = JSON.parse(frame.body)

    // New message management events.

    if (kind === 'change') {

      handleChatChange(message)

      return

    }

    // Server-side message rejection.

    if (kind === 'error') {

      error.value =

        message.message ||

        'Message rejected'

      if (pending.value) {

        pending.value.failed = true

        clearTimeout(ackTimer)

      }

      return

    }

    // Read receipts.
    // Refresh from the server rather than
    // assuming every earlier message was read.

    if (kind === 'read') {

      if (

        same(

          message.conversationId,

          selectedId.value

        )

      ) {

        historyVersion++

        syncHistory()

      }

      changed()

      return

    }

    // Match the acknowledgement with the
    // pending outgoing message.

    if (

      pending.value &&

      same(

        message.requestId,

        pending.value.requestId

      ) &&

      same(

        message.senderId,

        account.userId

      ) &&

      same(

        message.conversationId,

        pending.value.conversationId

      )

    ) {

      clearTimeout(ackTimer)

      pending.value = null

      draft.value = ''

    }

    // Refresh authoritative history.
    // Avoid restoring hidden messages from
    // delayed WebSocket deliveries.

    if (

      same(

        message.conversationId,

        selectedId.value

      )

    ) {

      historyVersion++

      syncHistory()

      if (!historyLoading.value) {

        bottom()

      }

    }

    refresh()

    changed()

  } catch {

    error.value =

      'Unable to process a chat update.'

  }

}

// ========================================
// Establish WebSocket Connection
// ========================================

function connect() {

  if (!valid()) return

  const requestGeneration = generation

  const url =

    process.env.VUE_APP_CHAT_WS_URL ||

    'ws://localhost:8082/ws/chat'

  const socket = new Client({

    brokerURL: url,

    reconnectDelay: 5000,

    connectionTimeout: 10000,

    heartbeatIncoming: 10000,

    heartbeatOutgoing: 10000,

    debug: () => {}

  })

  client = socket

  const activeSocket = () =>

    validGeneration(requestGeneration) &&

    client === socket

  socket.beforeConnect = () => {

    if (!activeSocket()) {

      socket.deactivate()

      return

    }

    socket.connectHeaders = {

      Authorization:

        'Bearer ' + auth.accessToken

    }

  }

  socket.onConnect = () => {

    if (!activeSocket()) {

      socket.deactivate()

      return

    }

    connected.value = true

    const subscriptions = [

      ['messages', 'message'],

      ['ack', 'ack'],

      ['read', 'read'],

      ['errors', 'error'],

      ['changes', 'change']

    ]

    for (const [queue, kind] of subscriptions) {

      socket.subscribe(

        '/user/queue/chat/' + queue,

        frame => {

          if (activeSocket()) {

            receive(frame, kind)

          }

        }

      )

    }

    refresh()

    syncHistory()

    changed()

  }

  socket.onWebSocketClose = () => {

    if (!activeSocket()) return

    connected.value = false

    clearTimeout(ackTimer)

    if (pending.value) {

      pending.value.failed = true

    }

  }

  socket.onStompError = () => {

    if (!activeSocket()) return

    connected.value = false

    error.value =

      'Chat connection rejected. Check your session and Chat Service.'

    if (pending.value) {

      pending.value.failed = true

      clearTimeout(ackTimer)

    }

  }

  socket.activate()

}

// ========================================
// Publish Outgoing Message
// ========================================

function publish() {

  if (

    !valid() ||

    !connected.value ||

    !client?.connected ||

    !pending.value ||

    operationBusy.value

  ) {

    return

  }

  pending.value.failed = false

  clearTimeout(ackTimer)

  const requestGeneration = generation

  const requestId = pending.value.requestId

  try {

    const {

      conversationId,

      content

    } = pending.value

    client.publish({

      destination: '/app/chat/send',

      body: JSON.stringify({

        conversationId,

        requestId,

        content

      })

    })

    ackTimer = setTimeout(() => {

      if (

        validGeneration(requestGeneration) &&

        pending.value &&

        same(
          pending.value.requestId,
          requestId
        )

      ) {

        pending.value.failed = true

      }

    }, 10000)

  } catch {

    if (pending.value) {

      pending.value.failed = true

    }

  }

}

// ========================================
// Send Message
// ========================================

function send() {
  if (actionDialogBusy.value) return

  const content = draft.value.trim()

  if (

    !valid() ||

    !connected.value ||

    !current.value ||

    pending.value ||

    operationBusy.value ||

    !content ||

    content.length > 2000

  ) {

    return

  }

  pending.value = {

    conversationId: current.value.id,

    requestId: crypto.randomUUID(),

    content,

    failed: false

  }

  publish()

}

// ========================================
// Retry or Dismiss Pending Message
// ========================================

function retry() {

  publish()

}

function discard() {

  clearTimeout(ackTimer)

  pending.value = null

}

// ========================================
// Open Conversation From Product Page
// ========================================

async function openProduct() {

  const id = String(

    route.query.product || ''

  )

  if (

    !/^[1-9][0-9]*$/.test(id) ||

    !valid() ||

    pending.value ||

    operationBusy.value

  ) {

    return

  }

  const requestGeneration = generation

  try {

    const conversation =

      await chatApi.create(Number(id))

    if (!validGeneration(requestGeneration)) {

      return

    }

    await router.replace({

      name: 'my-messages',

      query: {

        conversation: String(conversation.id)

      }

    })

    if (validGeneration(requestGeneration)) {

      await refresh()

      if (validGeneration(requestGeneration)) {

        await select(conversation.id)

      }

    }

  } catch (exception) {

    if (validGeneration(requestGeneration)) {

      error.value =

        exception.message ||

        'Unable to open conversation'

    }

  }

}

// ========================================
// Stop Connection and Clear Session State
// ========================================

function stopSession() {

  generation++

  listVersion++

  selectionVersion++

  historyVersion++

  connected.value = false

  clearInterval(poll)

  clearTimeout(ackTimer)

  poll = null

  ackTimer = null

  const previousClient = client

  client = null

  previousClient?.deactivate()

    .catch(() => {})

  conversations.value = []

  messages.value = []

  current.value = null

  selectedId.value = null

  pending.value = null

  draft.value = ''

  users.value = {}

  products.value = {}

  search.value = ''

  error.value = ''

  loading.value = false

  historyLoading.value = false

  operationBusy.value = false

  more.value = false

  readBusy = false

  historySyncing = false

  historySyncRequested = false

}

// ========================================
// Initialize Authenticated Chat Session
// ========================================

async function startSession(preferredId = null) {

  if (!valid()) return

  const requestGeneration = generation

  connect()

  await refresh()

  if (!validGeneration(requestGeneration)) {

    return

  }

  if (route.query.product) {

    await openProduct()

  } else {

    const id =

      preferredId ||

      route.query.conversation

    if (id) {

      await select(id)

    }

  }

  if (!validGeneration(requestGeneration)) {

    return

  }

  poll = setInterval(() => {

    if (!validGeneration(requestGeneration)) {

      return

    }

    refresh()

    syncHistory()

  }, 15000)

}

// ========================================
// Authentication Session Changes
// ========================================

watch(

  () => auth.sessionVersion,

  () => {

    // Preserve the selected conversation
    // only when the authenticated identity
    // remains the same.

    const previousId = selectedId.value

    const sameIdentity = same(

      account.profile?.identityId,

      auth.identityId

    )

    stopSession()

    session = auth.sessionVersion

    if (

      mounted &&

      alive &&

      auth.isAuthenticated

    ) {

      startSession(

        sameIdentity ? previousId : null

      )

    }

  },

  { flush: 'sync' }

)

// ========================================
// Product Route Changes
// ========================================

watch(

  () => route.query.product,

  () => {

    if (

      mounted &&

      route.name === 'my-messages' &&

      route.query.product

    ) {

      openProduct()

    }

  }

)

// ========================================
// Browser Visibility Changes
// ========================================

function handleVisibilityChange() {

  if (

    valid() &&

    document.visibilityState === 'visible'

  ) {

    refresh()

    syncHistory()

    markRead()

  }

}

// ========================================
// Initialize Component
// ========================================

onMounted(() => {
  clock.value = Date.now()
  clockTimer = setInterval(() => { clock.value = Date.now() }, 1000)

  mounted = true

  document.addEventListener(

    'visibilitychange',

    handleVisibilityChange

  )

  startSession()

})

// ========================================
// Component Cleanup
// ========================================

onBeforeUnmount(() => {
  clearInterval(clockTimer)

  mounted = false

  alive = false

  document.removeEventListener(

    'visibilitychange',

    handleVisibilityChange

  )

  stopSession()

})

</script>


<style scoped>

/* ========================================
   Chat Page
======================================== */

.chat-page {
  max-width: 1440px;
  margin: auto;
  padding: 32px;
  color: var(--tx-text-primary);
}

/* ========================================
   Page Introduction
======================================== */

.intro {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;

  margin-bottom: 24px;
}

.intro small,
.product-strip small {
  font-size: 11px;
  letter-spacing: 1.5px;
  color: var(--tx-accent);
  font-weight: 700;
}

.intro h1 {
  font-family: var(--tx-font-heading);
  font-size: 42px;

  margin: 8px 0;
}

.intro p {
  color: var(--tx-text-muted);
  margin: 0;
}

/* ========================================
   Connection Status
======================================== */

.connection {
  font-size: 12px;

  border: 1px solid var(--tx-border);
  border-radius: 24px;

  padding: 8px 12px;
}

.online {
  color: var(--tx-success);
}

/* ========================================
   Chat Workspace
======================================== */

.workspace {
  display: grid;
  grid-template-columns:
    minmax(240px, 330px)
    minmax(0, 1fr);

  border: 1px solid var(--tx-border);
  border-radius: 18px;

  background: var(--tx-surface-white);

  overflow: hidden;
  min-height: 620px;
}

/* ========================================
   Conversation Sidebar
======================================== */

.inbox {
  border-right: 1px solid var(--tx-border);

  max-height: 720px;
  overflow: auto;
}

.inbox-top {
  padding: 20px;
}

.inbox h2 {
  font-family: var(--tx-font-heading);
  font-size: 22px;

  margin: 0 0 14px;
}

/* ========================================
   Search and Message Inputs
======================================== */

.inbox input,
.composer textarea {
  box-sizing: border-box;

  width: 100%;

  border: 1px solid var(--tx-border);
  border-radius: 10px;

  padding: 12px;

  background: var(--tx-input-background);
  color: var(--tx-text-primary);

  font: inherit;
}

/* ========================================
   Conversation Thread
======================================== */

.thread {
  width: 100%;

  display: flex;
  align-items: center;
  gap: 12px;

  text-align: left;

  border: 0;
  border-bottom: 1px solid var(--tx-border);

  background: transparent;
  color: inherit;

  padding: 16px;

  cursor: pointer;
}

.thread:hover,
.selected {
  background: var(--tx-surface-hover);
}

.selected {
  box-shadow: inset 3px 0 var(--tx-action);
}

/* ========================================
   Participant Avatar
======================================== */

.avatar {
  width: 42px;
  height: 42px;

  flex-shrink: 0;

  border-radius: 50%;

  display: grid;
  place-items: center;

  background: var(--tx-surface);
  color: var(--tx-action);

  font-weight: 700;
}

/* ========================================
   Conversation Thread Information
======================================== */

.thread-text {
  min-width: 0;

  flex: 1;

  display: grid;
  gap: 4px;
}

.thread-text > * {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.thread-text small,
.thread-text span,
.empty {
  color: var(--tx-text-muted);
  font-size: 13px;
}

/* ========================================
   Unread Message Counter
======================================== */

.count {
  background: var(--tx-action);
  color: var(--tx-on-action);

  border-radius: 20px;

  padding: 4px 8px;

  font-size: 11px;
}

/* ========================================
   Active Conversation
======================================== */

.conversation {
  min-width: 0;

  display: flex;
  flex-direction: column;

  height: 720px;
}

/* ========================================
   Conversation Header
======================================== */

.conversation-top {
  display: flex;
  align-items: center;
  gap: 12px;

  padding: 18px 24px;

  border-bottom: 1px solid var(--tx-border);
}

.conversation-top div:nth-child(2) {
  display: grid;
  gap: 5px;

  min-width: 0;
}

.conversation-top a,
.welcome a {
  color: var(--tx-action);
  font-size: 13px;
}

.profile {
  margin-left: auto;
}

/* ========================================
   Product Information Strip
======================================== */

.product-strip {
  display: flex;
  align-items: center;
  gap: 14px;

  background: var(--tx-surface-raised);

  padding: 12px 24px;
}

.product-strip img {
  width: 60px;
  height: 60px;

  object-fit: contain;

  border-radius: 8px;

  background: var(--tx-surface-white);
}

.product-strip div {
  display: grid;
  gap: 5px;
}

/* ========================================
   Message History
======================================== */

.history {
  flex: 1;

  min-height: 0;
  overflow: auto;

  padding: 24px;

  display: flex;
  flex-direction: column;
  gap: 16px;

  background: var(--tx-background);
}

/* ========================================
   Individual Message
======================================== */

.message {
  align-self: flex-start;

  max-width: 78%;

  display: grid;
  gap: 5px;
}

/* Outgoing message */

.message.mine {
  align-self: flex-end;
  text-align: right;
}

/* ========================================
   Message Bubble
======================================== */

.bubble {
  white-space: pre-wrap;
  overflow-wrap: anywhere;

  text-align: left;

  background: var(--tx-surface-white);

  border: 1px solid var(--tx-border);
  border-radius: 14px 14px 14px 4px;

  padding: 12px 16px;

  line-height: 1.5;
}

/* Outgoing message bubble */

.mine .bubble {
  background: var(--tx-accent);
  color: #fff;

  border-color: var(--tx-accent);
  border-radius: 14px 14px 4px 14px;
}

/* ========================================
   Message Metadata
======================================== */

.message small,
.composer small {
  font-size: 11px;
  color: var(--tx-text-muted);
}

/* ========================================
   Message Composer
======================================== */

.composer {
  padding: 16px 24px;

  border-top: 1px solid var(--tx-border);
}

.composer form {
  display: flex;
  align-items: center;
  gap: 12px;

  margin-bottom: 8px;
}

.composer textarea {
  resize: vertical;
  max-height: 140px;
}

/* ========================================
   Primary Action Buttons
======================================== */

.send,
.welcome a {
  background: var(--tx-action);
  color: var(--tx-on-action);

  border: 0;
  border-radius: 10px;

  padding: 13px 20px;

  text-decoration: none;

  cursor: pointer;
}

.send:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

/* ========================================
   Secondary Action Buttons
======================================== */

.older,
.notice button,
.pending button {
  border: 0;

  background: transparent;
  color: var(--tx-action);

  cursor: pointer;

  text-decoration: underline;
}

/* ========================================
   Empty State
======================================== */

.empty {
  padding: 20px;

  text-align: center;
}

/* ========================================
   Welcome Screen
======================================== */

.welcome {
  display: grid;

  place-content: center;
  justify-items: center;

  text-align: center;

  padding: 30px;
}

.welcome h2 {
  font-family: var(--tx-font-heading);
}

.welcome p {
  color: var(--tx-text-muted);
}

.welcome-icon {
  font-size: 48px;
  color: var(--tx-accent);
}

/* ========================================
   Error and Pending Notifications
======================================== */

.notice,
.pending {
  padding: 10px;

  background: var(--tx-surface);
  color: var(--tx-text-primary);

  margin-bottom: 10px;

  border-radius: 8px;
}

/* ========================================
   Responsive Design
   Mobile and Small Tablet
======================================== */

@media (max-width: 760px) {

  /* Chat page */

  .chat-page {
    padding: 16px;
  }

  /* Page introduction */

  .intro {
    align-items: flex-start;
  }

  .intro h1 {
    font-size: 32px;
  }

  /* Chat workspace */

  .workspace {
    grid-template-columns: 1fr;
  }

  /* Conversation sidebar */

  .inbox {
    max-height: 270px;

    border-right: 0;
    border-bottom: 1px solid var(--tx-border);
  }

  /* Active conversation */

  .conversation {
    height: 600px;
  }

  /* Conversation spacing */

  .history,
  .composer,
  .conversation-top {
    padding: 14px;
  }

  /* Message bubble width */

  .message {
    max-width: 90%;
  }

  /* Connection status */

  .connection {
    max-width: 120px;
  }

}


/* ========================================
   Phase 9: Conversation Interface
======================================== */
.workspace {
  grid-template-columns: minmax(260px, 340px) minmax(0, 1fr);
  box-shadow: var(--tx-shadow-sm);
}
.inbox {
  display: flex;
  flex-direction: column;
  min-width: 0;
  height: 720px;
  max-height: none;
  overflow: hidden;
}
.inbox-top {
  flex-shrink: 0;
  padding: 22px 20px 16px;
  border-bottom: 1px solid var(--tx-border);
}
.inbox-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 20px;
  color: var(--tx-action);
}
.inbox-heading h2 {
  margin: 0;
  color: var(--tx-text-primary);
}
.search-box {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 12px;
  border: 1px solid var(--tx-border);
  border-radius: 10px;
  background: var(--tx-input-background);
  color: var(--tx-text-muted);
}
.search-box:focus-within {
  border-color: var(--tx-action);
  box-shadow: 0 0 0 1px var(--tx-action);
}
.search-box input {
  flex: 1;
  min-width: 0;
  padding: 12px 0;
  border: 0;
  outline: none;
  background: transparent;
  font-size: 13px;
}
.clear-search, .thread-menu {
  display: grid;
  place-items: center;
  flex-shrink: 0;
  width: 30px;
  height: 34px;
  padding: 0;
  border: 0;
  border-radius: 7px;
  background: transparent;
  color: var(--tx-text-muted);
  cursor: pointer;
}
.clear-search:hover, .thread-menu:hover {
  background: var(--tx-surface-hover);
  color: var(--tx-action);
}
.inbox-label {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 1px;
  color: var(--tx-text-muted);
}
.thread-list {
  flex: 1;
  min-height: 0;
  overflow: auto;
}
.thread-row {
  display: flex;
  align-items: center;
  min-width: 0;
  padding-right: 10px;
  border-bottom: 1px solid var(--tx-border);
}
.thread-row:hover, .thread-row.selected {
  background: var(--tx-surface-hover);
}
.thread {
  flex: 1;
  width: auto;
  min-width: 0;
  border: 0;
  padding: 16px 8px 16px 16px;
  font: inherit;
}
.thread :deep(.user-avatar), .conversation-top :deep(.user-avatar) {
  flex-shrink: 0;
}
.thread:disabled, .thread-menu:disabled {
  opacity: .6;
  cursor: not-allowed;
}
.thread-text {
  display: flex;
  flex-direction: column;
  gap: 5px;
}
.participant-name {
  font-size: 14px;
  font-weight: 600;
}
.thread-text .participant-username {
  font-size: 12px;
  color: var(--tx-text-muted);
}
.participant-meta {
  display: flex;
  align-items: center;
}
.thread-text .participant-role, .participant-role {
  display: inline-flex;
  padding: 3px 8px;
  border: 1px solid var(--tx-border);
  border-radius: 5px;
  background: var(--tx-surface-raised);
  color: var(--tx-action);
  font-size: 10px;
  font-weight: 600;
}
.thread-text .role-buyer {
  color: var(--tx-accent);
}
.count {
  flex-shrink: 0;
  min-width: 22px;
  text-align: center;
}
:global(.chat-danger-menu-item) {
  color: var(--tx-danger) !important;
}
.inbox-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 36px 20px;
  text-align: center;
  color: var(--tx-text-muted);
  font-size: 13px;
}
.inbox-empty h3, .inbox-empty p {
  margin: 0;
}
.inbox-empty svg { color: var(--tx-action); }
.reset-search {
  border: 0;
  background: transparent;
  color: var(--tx-action);
  text-decoration: underline;
  cursor: pointer;
}
.loading-icon { animation: chat-spin 1s linear infinite; }
@keyframes chat-spin { to { transform: rotate(360deg); } }
.conversation-top, .product-strip, .composer { flex-shrink: 0; }
.conversation-top .conversation-identity {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.conversation-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 16px;
}
.conversation-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  font-size: 12px;
  color: var(--tx-text-muted);
  overflow-wrap: anywhere;
}
.profile {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  flex-shrink: 0;
  padding: 9px 13px;
  border: 1px solid var(--tx-border);
  border-radius: 8px;
  text-decoration: none;
}
.profile:hover, .product-strip:hover { background: var(--tx-surface-hover); }
.product-strip {
  min-width: 0;
  color: var(--tx-text-primary);
  text-decoration: none;
  border-bottom: 1px solid var(--tx-border);
}
.product-strip img, .product-placeholder {
  width: 60px;
  height: 60px;
  flex-shrink: 0;
  border-radius: 8px;
  background: var(--tx-surface-white);
}
.product-strip .product-placeholder {
  display: grid;
  place-items: center;
  color: var(--tx-action);
}
.product-information { flex: 1; min-width: 0; }
.product-information strong {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.product-price { color: var(--tx-accent); font-weight: 600; }
.product-link-icon { flex-shrink: 0; color: var(--tx-action); }
.composer textarea { min-width: 0; }
.thread:focus-visible, .thread-menu:focus-visible, .profile:focus-visible, .product-strip:focus-visible, .clear-search:focus-visible {
  outline: 2px solid var(--tx-action);
  outline-offset: -2px;
}
@media (max-width: 1000px) {
  .workspace { grid-template-columns: minmax(240px, 290px) minmax(0, 1fr); }
}
@media (max-width: 760px) {
  .workspace { grid-template-columns: 1fr; }
  .inbox { height: 320px; }
  .inbox-top { padding: 16px; }
  .inbox-heading { margin-bottom: 14px; }
  .product-strip { padding: 12px 14px; }
}
@media (max-width: 420px) {
  .profile { padding: 8px; }
  .profile span { display: none; }
  .product-strip img, .product-placeholder { width: 48px; height: 48px; }
}
@media (prefers-reduced-motion: reduce) {
  .loading-icon { animation: none; }
}

/* Phase 10: message management */
.message-line {
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
}
.mine .message-line { flex-direction: row-reverse; }
.message-line .bubble { min-width: 0; }
.message-menu {
  display: grid;
  place-items: center;
  width: 28px;
  height: 32px;
  padding: 0;
  border: 0;
  border-radius: 7px;
  background: transparent;
  color: var(--tx-text-muted);
  cursor: pointer;
}
.message-menu:hover { background: var(--tx-surface-hover); color: var(--tx-action); }
.message-menu:disabled { opacity: .45; cursor: not-allowed; }
.message-menu:focus-visible { outline: 2px solid var(--tx-action); }
.message .deleted-bubble {
  display: flex;
  align-items: center;
  gap: 8px;
  background: var(--tx-surface-raised);
  color: var(--tx-text-muted);
  border-color: var(--tx-border);
  font-style: italic;
}
.deleted-bubble svg { flex-shrink: 0; }
</style>