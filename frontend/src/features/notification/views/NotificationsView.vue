<template>
  <section class="notifications">

    <header>
      <h1>{{ $t('batchAiAdmin.s65') }}</h1>
      <p>{{ $t('batchAiAdmin.s66') }}</p>
    </header>

    <div class="actions">

      <el-checkbox
        v-model="unreadOnly"
        @change="reset"
      >
        {{ $t('batchAiAdmin.s67') }}
      </el-checkbox>

      <el-button
        :disabled="busy"
        @click="load"
      >
        {{ $t('batchAiAdmin.s18') }}
      </el-button>

      <el-button
        type="primary"
        :disabled="busy"
        @click="markAll"
      >
        {{ $t('batchAiAdmin.s68') }}
      </el-button>

    </div>

    <el-alert
      v-if="error"
      :title="error"
      type="error"
      :closable="false"
      show-icon
    />

    <div v-loading="busy">

      <el-empty
        v-if="!busy && !error && !records.length"
        description="No notifications"
      />

      <article
        v-for="item in records"
        :key="item.id"
        :class="{ unread: !item.read }"
      >

        <div>

          <small>
            {{ item.type.replace(/_/g, ' ') }}
            · {{ item.createdAt }}
          </small>

          <h3>{{ item.title }}</h3>

          <p>{{ item.message }}</p>
          <router-link v-if="item.referenceType === 'MODERATION_REPORT'" :to="{ name: 'my-reports' }">
            {{ $i18n.locale.startsWith('zh') ? '查看我的举报' : 'View My Reports' }}
          </router-link>

        </div>

        <div class="actions">

          <el-button
            v-if="!item.read"
            :disabled="busy"
            @click="mark(item.id)"
          >
            {{ $t('batchAiAdmin.s69') }}
          </el-button>

          <el-button
            type="danger"
            plain
            :disabled="busy"
            @click="remove(item.id)"
          >
            {{ $t('batchAiAdmin.s70') }}
          </el-button>

        </div>

      </article>

    </div>

    <el-pagination
      v-model:current-page="page"
      :page-size="20"
      :total="total"
      layout="prev, pager, next"
      @current-change="load"
    />

  </section>
</template>

<script setup>
import {
  ref,
  onMounted,
  onBeforeUnmount
} from 'vue'

import { notificationApi } from '../api/notificationApi'

import { useNotificationStore } from
  '../stores/notificationStore'

import { useAuthStore } from
  '@/features/auth/stores/authStore'

// ========================================
// Store initialization
// ========================================

const notificationStore = useNotificationStore()
const authStore = useAuthStore()

// ========================================
// Notification state
// ========================================

const records = ref([])
const page = ref(1)
const total = ref(0)
const unreadOnly = ref(false)
const busy = ref(false)
const error = ref('')

let active = true
let requestVersion = 0

// ========================================
// Load notifications
// ========================================

async function load() {

  if (!active || !authStore.isAuthenticated) {
    return
  }

  const version = ++requestVersion
  const session = authStore.sessionVersion

  busy.value = true
  error.value = ''

  try {

    const data = unreadOnly.value

      ? await notificationApi.getUnread(page.value, 20)

      : await notificationApi.getAll(page.value, 20)

    if (
      !active ||
      version !== requestVersion ||
      session !== authStore.sessionVersion
    ) {
      return
    }

    records.value = (data?.records || []).map(item => ({
      ...item,
      read: Boolean(item.read ?? item.isRead)
    }))

    total.value = Number(data?.total) || 0

  } catch (e) {

    if (
      active &&
      version === requestVersion &&
      session === authStore.sessionVersion
    ) {

      error.value = e.message

      records.value = []
      total.value = 0

    }

  } finally {

    if (
      active &&
      version === requestVersion &&
      session === authStore.sessionVersion
    ) {

      busy.value = false

    }

  }

}

// ========================================
// Reset pagination
// ========================================

function reset() {

  page.value = 1

  return load()

}

// ========================================
// Notification mutations
// ========================================

async function mutate(action) {

  if (
    busy.value ||
    !active ||
    !authStore.isAuthenticated
  ) {
    return
  }

  const session = authStore.sessionVersion

  busy.value = true
  error.value = ''

  try {

    await action()

    if (
      !active ||
      session !== authStore.sessionVersion
    ) {
      return
    }

    await reset()

    if (
      active &&
      session === authStore.sessionVersion
    ) {

      await notificationStore.refresh()

    }

  } catch (e) {

    if (
      active &&
      session === authStore.sessionVersion
    ) {

      error.value = e.message

    }

  } finally {

    if (
      active &&
      session === authStore.sessionVersion
    ) {

      busy.value = false

    }

  }

}

// ========================================
// Mark individual notification as read
// ========================================

const mark = id => mutate(
  () => notificationApi.markAsRead(id)
)

// ========================================
// Mark all notifications as read
// ========================================

const markAll = () => mutate(
  () => notificationApi.markAllAsRead()
)

// ========================================
// Delete notification
// ========================================

const remove = id => {

  if (window.confirm('Delete this notification?')) {

    return mutate(
      () => notificationApi.remove(id)
    )

  }

}

// ========================================
// Component lifecycle
// ========================================

onMounted(load)

onBeforeUnmount(() => {

  active = false
  requestVersion++

})

</script>

<style scoped>
.notifications {
  max-width: 960px;
  margin: auto;
  padding: 32px 20px;
}

.actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin: 16px 0;
}

article {
  border: 1px solid #8885;
  border-radius: 12px;
  padding: 18px;
  margin: 12px 0;
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 12px;
}

article.unread {
  border-left: 4px solid #6366f1;
}

article p {
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

small {
  opacity: .75;
}
</style>