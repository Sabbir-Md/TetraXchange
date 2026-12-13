
<template>
  <div class="admin-users-page">

    <AdminPageHeader
      :title="$t('admin.users')"
      :description="$t('admin.management.usersDescription')"
    >
      <template #actions>
        <el-button :loading="loading" @click="load">
          {{ $t('admin.refresh') }}
        </el-button>
      </template>
    </AdminPageHeader>

    <el-alert
      v-if="error"
      class="admin-error"
      type="error"
      :title="error"
      :closable="false"
      show-icon
    />

    <section class="admin-panel">

      <div class="admin-toolbar">

        <el-input
          v-model="filters.keyword"
          :placeholder="$t('admin.management.userSearch')"
          clearable
          @keyup.enter="search"
        >
          <template #prefix>
            <Search :size="16" />
          </template>
        </el-input>

        <el-select
          v-model="filters.role"
          :placeholder="$t('admin.management.allRoles')"
          clearable
        >
          <el-option
            v-for="role in roles"
            :key="role"
            :label="$t(`admin.status.${role}`)"
            :value="role"
          />
        </el-select>

        <el-select
          v-model="filters.active"
          :placeholder="$t('admin.management.allStatuses')"
          clearable
        >
          <el-option
            :label="$t('admin.status.ACTIVE')"
            :value="true"
          />

          <el-option
            :label="$t('admin.status.SUSPENDED')"
            :value="false"
          />
        </el-select>

        <el-button type="primary" @click="search">
          {{ $t('admin.search') }}
        </el-button>

        <el-button @click="reset">
          {{ $t('admin.reset') }}
        </el-button>

      </div>

      <AdminDataTable
        :rows="rows"
        :columns="columns"
        :loading="loading"
        :page="page"
        :size="size"
        :total="total"
        @page-change="changePage"
        @size-change="changeSize"
      >

        <template #role="{ value }">
          <AdminStatusBadge :status="value" />
        </template>

        <template #isActive="{ value }">
          <AdminStatusBadge :status="value" />
        </template>

        <template #actions="{ row }">

          <el-button
            link
            type="primary"
            @click="openDetail(row.id)"
          >
            {{ $t('admin.details') }}
          </el-button>

          <template v-if="row.role !== 'ADMIN'">

            <el-button
              v-if="row.isActive === true"
              link
              type="danger"
              :disabled="actionLoading"
              @click="suspend(row.id)"
            >
              {{ $t('admin.management.suspend') }}
            </el-button>

            <el-button
              v-else-if="row.isActive === false"
              link
              type="success"
              :disabled="actionLoading"
              @click="activate(row.id)"
            >
              {{ $t('admin.management.activate') }}
            </el-button>

          </template>

        </template>

      </AdminDataTable>

    </section>

    <AdminDetailDialog
      v-model="detailOpen"
      :title="$t('admin.management.userDetails')"
      :record="detailRecord"
      :fields="detailFields"
      :loading="detailLoading"
    >

      <template #isActive="{ value }">
        <AdminStatusBadge :status="value" />
      </template>

      <template #role="{ value }">
        <AdminStatusBadge :status="value" />
      </template>

    </AdminDetailDialog>

  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { Search } from 'lucide-vue-next'

import { adminManagementApi as api } from '../api/adminManagementApi'
import { useManagementPage } from '../composables/useManagementPage'

import AdminPageHeader from '../components/AdminPageHeader.vue'
import AdminDataTable from '../components/AdminDataTable.vue'
import AdminDetailDialog from '../components/AdminDetailDialog.vue'
import AdminStatusBadge from '../components/AdminStatusBadge.vue'

const { t } = useI18n()

const roles = ['BUYER', 'SELLER', 'ADMIN']

const {
  rows, total, page, size, loading, error, filters,
  detailOpen, detailLoading, detailRecord, actionLoading,
  load, search, reset, changePage, changeSize,
  openDetail, executeAction
} = useManagementPage(
  {
    list: api.getUsers,
    detail: api.getUser
  },
  {
    keyword: '',
    role: '',
    active: ''
  }
)

const columns = computed(() => [
  { key: 'id', label: 'ID', width: 75 },
  { key: 'username', label: t('admin.fields.username'), minWidth: 140 },
  { key: 'email', label: t('admin.fields.email'), minWidth: 200 },
  { key: 'role', label: t('admin.fields.role'), width: 130 },
  { key: 'isActive', label: t('admin.fields.status'), width: 120 },
  { key: 'createdAt', label: t('admin.fields.createdAt'), minWidth: 175 },
  { key: 'actions', label: t('admin.actions'), width: 175, fixed: 'right' }
])

const detailFields = computed(() =>
  columns.value.filter(column => column.key !== 'actions')
)

function suspend(id) {
  return executeAction(
    id,
    api.suspendUser,
    t('admin.management.suspend')
  )
}

function activate(id) {
  return executeAction(
    id,
    api.activateUser,
    t('admin.management.activate')
  )
}
</script>