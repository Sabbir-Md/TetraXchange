
<template>
  <div class="admin-audit-page">

    <AdminPageHeader
      :title="$t('admin.auditLogs')"
      :description="$t('admin.auditLogsPage.description')"
    >
      <template #actions>
        <el-button :loading="loading" @click="load">
          <RefreshCw :size="16" class="admin-button-icon" />
          {{ $t('admin.refresh') }}
        </el-button>
      </template>
    </AdminPageHeader>

    <el-alert
      class="admin-form-notice"
      type="info"
      :title="$t('admin.auditLogsPage.readOnlyNotice')"
      :closable="false"
      show-icon
    />

    <el-alert
      v-if="error"
      class="admin-error"
      type="error"
      :title="error"
      :closable="false"
      show-icon
    />

    <section class="admin-panel">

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

        <template #actionType="{ value }">
          <span class="admin-audit-action">
            {{ value || '—' }}
          </span>
        </template>

        <template #result="{ value }">
          <AdminStatusBadge :status="value" />
        </template>

        <template #createdAt="{ value }">
          {{ formatDate(value) }}
        </template>

        <template #actions="{ row }">
          <el-button
            link
            type="primary"
            @click="inspectLog(row)"
          >
            {{ $t('admin.details') }}
          </el-button>
        </template>

      </AdminDataTable>

    </section>

    <AdminDetailDialog
      v-model="detailOpen"
      :title="$t('admin.auditLogsPage.logDetails')"
      :record="selectedLog"
      :fields="detailFields"
    >

      <template #result="{ value }">
        <AdminStatusBadge :status="value" />
      </template>

      <template #createdAt="{ value }">
        {{ formatDate(value) }}
      </template>

      <template #actionDescription="{ value }">
        <div class="admin-long-text">
          {{ value || '—' }}
        </div>
      </template>

    </AdminDetailDialog>

  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { RefreshCw } from 'lucide-vue-next'

import { adminOperationsApi as api } from '../api/adminOperationsApi'
import { useManagementPage } from '../composables/useManagementPage'

import AdminPageHeader from '../components/AdminPageHeader.vue'
import AdminDataTable from '../components/AdminDataTable.vue'
import AdminStatusBadge from '../components/AdminStatusBadge.vue'
import AdminDetailDialog from '../components/AdminDetailDialog.vue'

const { t, locale } = useI18n()

const detailOpen = ref(false)
const selectedLog = ref(null)

const {
  rows,
  total,
  page,
  size,
  loading,
  error,
  load,
  changePage,
  changeSize
} = useManagementPage({
  list: api.getAuditLogs
})

const columns = computed(() => [
  {
    key: 'id',
    label: 'ID',
    width: 75
  },
  {
    key: 'administratorIdentityId',
    label: t('admin.fields.administratorIdentityId'),
    minWidth: 160
  },
  {
    key: 'actionType',
    label: t('admin.fields.actionType'),
    minWidth: 190
  },
  {
    key: 'targetService',
    label: t('admin.fields.targetService'),
    minWidth: 150
  },
  {
    key: 'targetId',
    label: t('admin.fields.targetId'),
    width: 100
  },
  {
    key: 'result',
    label: t('admin.fields.result'),
    minWidth: 110
  },
  {
    key: 'createdAt',
    label: t('admin.fields.createdAt'),
    minWidth: 190
  },
  {
    key: 'actions',
    label: t('admin.actions'),
    width: 100,
    fixed: 'right'
  }
])

const detailFields = computed(() => [
  ...columns.value.filter(item => item.key !== 'actions'),
  {
    key: 'administratorUserId',
    label: t('admin.fields.administratorUserId')
  },
  {
    key: 'targetType',
    label: t('admin.fields.targetType')
  },
  {
    key: 'actionDescription',
    label: t('admin.fields.actionDescription')
  }
])

function inspectLog(row) {
  selectedLog.value = row
  detailOpen.value = true
}

function formatDate(value) {

  if (!value) return '—'

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) {
    return String(value)
  }

  return new Intl.DateTimeFormat(locale.value, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  }).format(date)
}
</script>