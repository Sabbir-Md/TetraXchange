
<template>
  <div class="user-management">

    <!-- Header -->
    <header class="topbar">
      <h2>Tetra<span>X</span>change</h2>
      <span class="header-label">{{ $t('batchAiAdmin.s71') }}</span>
    </header>

    <main class="main-content">

      <!-- Page heading -->
      <section class="page-heading">
        <div>
          <p class="breadcrumb">{{ $t('batchAiAdmin.s72') }}</p>
          <h1>{{ $t('batchAiAdmin.s73') }}</h1>
          <p class="muted">
            {{ $t('batchAiAdmin.s74') }}
          </p>
        </div>

        <el-button
          type="primary"
          :loading="userStore.loading"
          @click="loadUsers"
        >
          {{ $t('batchAiAdmin.s18') }}
        </el-button>
      </section>

      <!-- Statistics -->
      <section class="stats-grid">
        <div class="stat-card">
          <p>{{ $t('batchAiAdmin.s75') }}</p>
          <h2>{{ userStore.totalUsers }}</h2>
          <span class="muted">{{ $t('batchAiAdmin.s76') }}</span>
        </div>

        <div class="stat-card">
          <p>{{ $t('batchAiAdmin.s77') }}</p>

          <h2 :class="connected ? 'online' : 'muted'">
            {{ connected ? 'Connected' : 'Unavailable' }}
          </h2>

          <span class="muted">
            Port: {{ servicePort ?? '—' }}
          </span>
        </div>
      </section>

      <!-- Error message -->
      <el-alert
        v-if="userStore.error"
        :title="userStore.error"
        type="error"
        show-icon
        :closable="false"
        class="error-alert"
      />

      <!-- Users table -->
      <section class="table-card">

        <div class="table-header">
          <h2>{{ $t('batchAiAdmin.s78') }}</h2>

          <el-input
            v-model="search"
            :placeholder="$t('batchAiAdmin.s84')"
            clearable
            class="search-input"
          />
        </div>

        <el-table
          v-loading="userStore.loading"
          :data="paginatedUsers"
          style="width: 100%"
          empty-text="No users found"
        >

          <el-table-column
            prop="id"
            label="ID"
            width="70"
          />

          <el-table-column
            :label="$t('batchAiAdmin.s85')"
            min-width="230"
          >
            <template #default="{ row }">
              <div class="user-cell">

                <UserAvatar :user="row" />

                <div>
                  <div class="full-name">
                    {{ row.firstName }}
                    {{ row.lastName }}
                  </div>

                  <div class="muted username">
                    @{{ row.username }}
                  </div>
                </div>

              </div>
            </template>
          </el-table-column>

          <el-table-column
            prop="bio"
            :label="$t('batchAiAdmin.s82')"
            min-width="280"
            show-overflow-tooltip
          />

          <el-table-column
            :label="$t('batchAiAdmin.s86')"
            width="240"
          >
            <template #default="{ row }">
              <div class="action-buttons">

                <el-button
                  class="view-btn"
                  size="small"
                  @click="viewUser(row.id)"
                >
                  <Eye :size="15" />
                  <span>{{ $t('batchAiAdmin.s79') }}</span>
                </el-button>

                <router-link
                  class="profile-btn"
                  :to="{
                    name: 'user-profile',
                    params: { id: row.id }
                  }"
                >
                  <UserRound :size="15" />
                  <span>{{ $t('batchAiAdmin.s80') }}</span>
                </router-link>

              </div>
            </template>
          </el-table-column>

        </el-table>

        <!-- Pagination -->
        <div class="pagination">
          <span class="muted">
            {{ filteredUsers.length }} users found
          </span>

          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[5, 10, 20, 50]"
            :total="filteredUsers.length"
            layout="sizes, prev, pager, next"
            background
          />
        </div>

      </section>

    </main>

    <!-- User details dialog -->
    <el-dialog align-center append-to-body
      class="tx-user-details-dialog"
      v-model="dialogVisible"
      :title="$t('batchAiAdmin.s87')"
      width="min(480px, 92vw)"
    >
      <div
        v-loading="detailsLoading"
        class="profile-dialog"
      >

        <el-alert
          v-if="detailsError"
          :title="detailsError"
          type="error"
          :closable="false"
          show-icon
        />

        <template v-if="selectedUser">

          <UserAvatar
            :user="selectedUser"
            :size="88"
          />

          <h2>
            {{ selectedUser.firstName }}
            {{ selectedUser.lastName }}
          </h2>

          <p class="muted">
            @{{ selectedUser.username }}
          </p>

          <el-divider />

          <div class="profile-info">
            <label>{{ $t('batchAiAdmin.s81') }}</label>
            <p>{{ selectedUser.id }}</p>

            <label>{{ $t('batchAiAdmin.s82') }}</label>
            <p>
              {{ selectedUser.bio || 'No biography provided.' }}
            </p>
          </div>

        </template>

      </div>

      <template #footer>
        <el-button @click="dialogVisible = false">
          {{ $t('batchAiAdmin.s83') }}
        </el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import {
  ref,
  computed,
  watch,
  onMounted
} from 'vue'

import { useUserStore } from '../stores/userStore'
import { userApi } from '../api/userApi'
import UserAvatar from '../components/UserAvatar.vue'
import { Eye, UserRound } from 'lucide-vue-next'

const userStore = useUserStore()

const search = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

const connected = ref(false)
const servicePort = ref(null)

const dialogVisible = ref(false)
const selectedUser = ref(null)
const detailsLoading = ref(false)
const detailsError = ref('')

let detailsRequestId = 0

const filteredUsers = computed(() => {
  const keyword = search.value.trim().toLowerCase()

  if (!keyword) {
    return userStore.users
  }

  return userStore.users.filter(user => {
    const searchable = [
      user.id,
      user.firstName,
      user.lastName,
      user.username,
      user.bio
    ].join(' ').toLowerCase()

    return searchable.includes(keyword)
  })
})

const paginatedUsers = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value

  return filteredUsers.value.slice(
    start,
    start + pageSize.value
  )
})

watch([search, pageSize], () => {
  currentPage.value = 1
})

watch(() => filteredUsers.value.length, total => {
  const lastPage = Math.max(
    1,
    Math.ceil(total / pageSize.value)
  )

  currentPage.value = Math.min(
    currentPage.value,
    lastPage
  )
})

async function loadUsers() {
  connected.value = false
  servicePort.value = null

  await userStore.fetchUsers()

  try {
    servicePort.value = await userApi.getServicePort()
    connected.value = true
  } catch {
    connected.value = false
  }
}

async function viewUser(id) {
  const requestId = ++detailsRequestId

  dialogVisible.value = true
  selectedUser.value = null
  detailsError.value = ''
  detailsLoading.value = true

  try {
    const user = await userApi.getUserById(id)

    if (requestId === detailsRequestId) {
      selectedUser.value = user
    }
  } catch (error) {
    if (requestId === detailsRequestId) {
      detailsError.value = error.message
    }
  } finally {
    if (requestId === detailsRequestId) {
      detailsLoading.value = false
    }
  }
}

onMounted(loadUsers)
</script>

<style scoped>
/* ==========================================
   User Management
   Warm Neutrals & Earthy
========================================== */

.user-management {
  min-height: 100vh;
  background: var(--tx-background);
  color: var(--tx-text-primary);
}

/* ==========================================
   Management Header
========================================== */

.topbar {
  min-height: var(--tx-header-height);
  padding: 16px 40px;

  background: var(--tx-surface-white);
  border-bottom: 1px solid var(--tx-border);
  box-shadow: var(--tx-shadow-sm);

  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.topbar h2 {
  margin: 0;

  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: 28px;
  font-weight: 700;
  letter-spacing: -1px;
}

.topbar h2 span {
  color: var(--tx-primary);
}

.header-label {
  color: var(--tx-text-muted);
  background: var(--tx-surface);

  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-full);

  padding: 7px 14px;

  font-size: 12px;
  font-weight: 500;
}

/* ==========================================
   Main Content
========================================== */

.main-content {
  max-width: var(--tx-container-width);
  margin: auto;
  padding: 40px;
}

.page-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;

  margin-bottom: 32px;
}

.page-heading h1 {
  margin: 12px 0;

  color: var(--tx-text-primary);
  font-size: 34px;
  font-weight: 700;
}

.breadcrumb {
  color: var(--tx-action);
  font-size: 13px;
  font-weight: 500;
}

.muted {
  color: var(--tx-text-muted);
}

/* ==========================================
   Statistics
========================================== */

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 24px;

  margin-bottom: 32px;
}

.stat-card {
  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  box-shadow: var(--tx-shadow-sm);

  padding: 24px;
}

.stat-card p {
  color: var(--tx-text-muted);
  font-size: 14px;
  font-weight: 500;

  margin-top: 0;
}

.stat-card h2 {
  color: var(--tx-text-primary);
  font-size: 28px;
  font-weight: 700;

  margin: 12px 0;
}

.stat-card h2.online {
  color: var(--tx-success);
}

.stat-card h2.muted {
  color: var(--tx-text-muted);
}

.error-alert {
  margin-bottom: 24px;
  border-radius: var(--tx-radius-md);
}

/* ==========================================
   Users Table
========================================== */

.table-card {
  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  box-shadow: var(--tx-shadow-sm);

  padding: 24px;
  min-width: 0;
}

.table-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;

  margin-bottom: 24px;
}

.table-header h2 {
  margin: 0;

  color: var(--tx-text-primary);
  font-size: 20px;
  font-weight: 600;
}

.search-input {
  max-width: 300px;
}

.search-input :deep(.el-input__wrapper) {
  background: var(--tx-input-background);
  border-radius: var(--tx-radius-md);

  box-shadow:
    0 0 0 1px var(--tx-border) inset;
}

.search-input :deep(.el-input__wrapper.is-focus) {
  box-shadow:
    0 0 0 1px var(--tx-action) inset;
}

/* Element Plus table */

:deep(.el-table) {
  --el-table-bg-color: var(--tx-surface-white);
  --el-table-tr-bg-color: var(--tx-surface-white);

  --el-table-header-bg-color: var(--tx-surface);
  --el-table-header-text-color: var(--tx-text-primary);

  --el-table-text-color: var(--tx-text-primary);
  --el-table-border-color: var(--tx-border);

  --el-table-row-hover-bg-color:
    var(--tx-surface-hover);

  border-radius: var(--tx-radius-md);
}

:deep(.el-table th.el-table__cell) {
  font-weight: 600;
  padding: 14px 0;
}

:deep(.el-table td.el-table__cell) {
  padding: 12px 0;
}

:deep(.el-table__empty-text) {
  color: var(--tx-text-muted);
}

/* ==========================================
   User Information Cell
========================================== */

.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;

  padding: 8px 0;
}

.full-name {
  color: var(--tx-text-primary);
  font-weight: 600;
  overflow-wrap: anywhere;
}

.username {
  color: var(--tx-text-muted);
  font-size: 13px;

  margin-top: 4px;
  overflow-wrap: anywhere;
}

/* ==========================================
   User Action Buttons
========================================== */

.action-buttons {
  display: flex;
  align-items: center;
  gap: 12px;
}

.view-btn,
.profile-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;

  height: 34px;
  padding: 0 12px;

  border-radius: var(--tx-radius-sm);

  font-size: 13px;
  font-weight: 600;
  white-space: nowrap;

  cursor: pointer;

  transition:
    background var(--tx-transition),
    border-color var(--tx-transition),
    color var(--tx-transition),
    box-shadow var(--tx-transition);
}

/* View button */

.view-btn {
  background: var(--tx-action);
  border: 1px solid var(--tx-action);
  color: var(--tx-on-action);
}

.view-btn:hover,
.view-btn:focus {
  background: var(--tx-action-hover);
  border-color: var(--tx-action-hover);
  color: var(--tx-on-action);

  box-shadow: var(--tx-shadow-sm);
}

.view-btn:active {
  background: var(--tx-action-active);
  border-color: var(--tx-action-active);
}

/* Public profile button */

.profile-btn {
  background: var(--tx-accent-soft);
  border: 1px solid var(--tx-accent);
  color: var(--tx-accent-hover);

  text-decoration: none;
}

.profile-btn:hover {
  background: var(--tx-surface);
  border-color: var(--tx-accent-hover);
  color: var(--tx-text-primary);

  box-shadow: var(--tx-shadow-sm);
}

.view-btn:focus-visible,
.profile-btn:focus-visible {
  outline: 2px solid var(--tx-action);
  outline-offset: 3px;
}

/* ==========================================
   Pagination
========================================== */

.pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;

  margin-top: 24px;
}

:deep(.el-pagination) {
  --el-pagination-bg-color:
    var(--tx-surface-white);

  --el-pagination-text-color:
    var(--tx-text-primary);

  --el-pagination-hover-color:
    var(--tx-action);
}

:deep(.el-pagination.is-background .el-pager li) {
  background: var(--tx-surface-raised);
  color: var(--tx-text-primary);

  border-radius: var(--tx-radius-sm);
}

:deep(.el-pagination.is-background .el-pager li.is-active) {
  background: var(--tx-action);
  color: var(--tx-on-action);
}

:deep(.el-pagination.is-background .el-pager li:not(.is-active):hover) {
  background: var(--tx-surface-hover);
  color: var(--tx-action);
}

/* ==========================================
   User Details Dialog
========================================== */

:global(.tx-user-details-dialog.el-dialog) {
  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  box-shadow: var(--tx-shadow-lg);
}

:global(.tx-user-details-dialog .el-dialog__title) {
  color: var(--tx-text-primary);
  font-weight: 600;
}

.profile-dialog {
  text-align: center;
  min-height: 160px;
  padding: 16px;

  color: var(--tx-text-primary);
}

.profile-dialog h2 {
  color: var(--tx-text-primary);
  margin-bottom: 4px;

  overflow-wrap: anywhere;
}

.profile-dialog > .muted {
  color: var(--tx-action);
}

.profile-info {
  text-align: left;
}

.profile-info label {
  color: var(--tx-text-muted);
  font-size: 13px;
  font-weight: 500;
}

.profile-info p {
  color: var(--tx-text-primary);

  margin: 8px 0 24px;
  line-height: 1.6;

  overflow-wrap: anywhere;
  white-space: pre-wrap;
}

:deep(.el-divider) {
  border-color: var(--tx-border);
}

/* ==========================================
   Responsive Design
========================================== */

@media (max-width: 768px) {
  .main-content {
    padding: 20px;
  }

  .topbar {
    padding: 16px 20px;
  }

  .topbar h2 {
    font-size: 25px;
  }

  .header-label {
    display: none;
  }

  .stats-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .page-heading,
  .table-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .page-heading h1 {
    font-size: 28px;
  }

  .search-input {
    max-width: 100%;
  }

  .table-card {
    padding: 16px;
  }

  .stat-card {
    padding: 20px;
  }
}

@media (max-width: 480px) {
  .main-content {
    padding: 16px;
  }

  .page-heading > .el-button {
    width: 100%;
  }

  .pagination {
    align-items: flex-start;
    flex-direction: column;
  }

  .pagination :deep(.el-pagination) {
    max-width: 100%;
    flex-wrap: wrap;
    gap: 6px;
  }
}
</style>
