
<template>
  <div class="admin-disputes-page">

    <AdminPageHeader
      :title="$t('admin.disputes')"
      :description="$t('admin.disputesPage.description')"
    >
      <template #actions>

        <el-button :loading="loading" @click="refresh">
          {{ $t('admin.refresh') }}
        </el-button>

        <el-button type="primary" @click="openCreate">
          <Plus :size="16" class="admin-button-icon" />
          {{ $t('admin.disputesPage.createDispute') }}
        </el-button>

      </template>
    </AdminPageHeader>

    <section class="admin-stat-grid">

      <AdminStatCard
        :label="$t('admin.disputesPage.totalDisputes')"
        :value="statistics?.totalDisputes ?? null"
        :icon="Scale"
      />

      <AdminStatCard
        :label="$t('admin.disputesPage.openDisputes')"
        :value="statistics?.openDisputes ?? null"
        :icon="FolderOpen"
      />

      <AdminStatCard
        :label="$t('admin.disputesPage.underReview')"
        :value="statistics?.underReview ?? null"
        :icon="Search"
      />

      <AdminStatCard
        :label="$t('admin.disputesPage.resolvedDisputes')"
        :value="statistics?.resolvedDisputes ?? null"
        :icon="CheckCircle"
      />

    </section>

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

        <el-select
          v-model="filters.status"
          :placeholder="$t('admin.management.allStatuses')"
          clearable
        >
          <el-option
            v-for="status in statuses"
            :key="status"
            :label="$t(`admin.status.${status}`)"
            :value="status"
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

        <template #status="{ value }">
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

          <el-button
            v-if="row.status === 'OPEN'"
            link
            type="warning"
            :disabled="busy"
            @click="reviewDispute(row.id)"
          >
            {{ $t('admin.disputesPage.startReview') }}
          </el-button>

          <el-button
            v-if="row.status === 'UNDER_REVIEW'"
            link
            type="success"
            :disabled="busy"
            @click="openResolve(row.id)"
          >
            {{ $t('admin.disputesPage.resolve') }}
          </el-button>

        </template>

      </AdminDataTable>

    </section>

    <!-- Dispute Details -->

    <AdminDetailDialog
      v-model="detailOpen"
      :title="$t('admin.disputesPage.disputeDetails')"
      :record="detailRecord"
      :fields="detailFields"
      :loading="detailLoading"
    >

      <template #status="{ value }">
        <AdminStatusBadge :status="value" />
      </template>

    </AdminDetailDialog>

    <!-- Create Dispute -->

    <el-dialog align-center append-to-body
      v-model="createOpen"
      :title="$t('admin.disputesPage.createDispute')"
      width="min(600px, 92vw)"
      :close-on-click-modal="false"
    >

      <el-form label-position="top">

        <el-form-item
          :label="$t('admin.fields.orderId')"
          required
        >
          <el-input-number
            v-model="form.orderId"
            :min="1"
            :precision="0"
            controls-position="right"
            class="admin-full-width"
          />
        </el-form-item>

        <el-form-item
          :label="$t('admin.fields.subject')"
          required
        >
          <el-input
            v-model="form.subject"
            maxlength="200"
            show-word-limit
            :placeholder="$t('admin.disputesPage.subjectPlaceholder')"
          />
        </el-form-item>

        <el-form-item
          :label="$t('admin.fields.description')"
          required
        >
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="5"
            maxlength="2000"
            show-word-limit
            :placeholder="$t('admin.disputesPage.descriptionPlaceholder')"
          />
        </el-form-item>

      </el-form>

      <template #footer>

        <el-button
          :disabled="busy"
          @click="createOpen = false"
        >
          {{ $t('admin.cancel') }}
        </el-button>

        <el-button
          type="primary"
          :loading="busy"
          @click="createDispute"
        >
          {{ $t('admin.create') }}
        </el-button>

      </template>

    </el-dialog>

    <!-- Resolve Dispute -->

    <el-dialog align-center append-to-body
      v-model="resolveOpen"
      :title="$t('admin.disputesPage.resolve')"
      width="min(600px, 92vw)"
      :close-on-click-modal="false"
    >

      <el-alert
        class="admin-form-notice"
        type="info"
        :title="$t('admin.disputesPage.orderNotice')"
        :closable="false"
        show-icon
      />

      <el-form label-position="top">

        <el-form-item
          :label="$t('admin.fields.disputeId')"
        >
          <el-input
            :model-value="resolveId"
            disabled
          />
        </el-form-item>

        <el-form-item
          :label="$t('admin.fields.resolution')"
          required
        >
          <el-input
            v-model="resolution"
            type="textarea"
            :rows="5"
            :placeholder="$t('admin.disputesPage.resolutionPlaceholder')"
          />
        </el-form-item>

      </el-form>

      <template #footer>

        <el-button
          :disabled="busy"
          @click="resolveOpen = false"
        >
          {{ $t('admin.cancel') }}
        </el-button>

        <el-button
          type="primary"
          :loading="busy"
          @click="resolveDispute"
        >
          {{ $t('admin.confirm') }}
        </el-button>

      </template>

    </el-dialog>

  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'

import {
  Scale,
  FolderOpen,
  Search,
  CheckCircle,
  Plus
} from 'lucide-vue-next'

import { adminOperationsApi as api } from '../api/adminOperationsApi'
import { useManagementPage } from '../composables/useManagementPage'

import AdminPageHeader from '../components/AdminPageHeader.vue'
import AdminStatCard from '../components/AdminStatCard.vue'
import AdminDataTable from '../components/AdminDataTable.vue'
import AdminStatusBadge from '../components/AdminStatusBadge.vue'
import AdminDetailDialog from '../components/AdminDetailDialog.vue'

const { t } = useI18n()

const statuses = [
  'OPEN',
  'UNDER_REVIEW',
  'RESOLVED'
]

const statistics = ref(null)
const busy = ref(false)

const createOpen = ref(false)
const resolveOpen = ref(false)

const resolveId = ref(null)
const resolution = ref('')

const form = reactive({
  orderId: undefined,
  subject: '',
  description: ''
})

const {
  rows, total, page, size,
  loading, error, filters,
  detailOpen, detailLoading, detailRecord,
  load, search, reset,
  changePage, changeSize, openDetail
} = useManagementPage(
  {
    list: api.getDisputes,
    detail: api.getDispute
  },
  {
    status: ''
  }
)

const columns = computed(() => [
  {
    key: 'id',
    label: 'ID',
    width: 75
  },
  {
    key: 'order_id',
    label: t('admin.fields.orderId'),
    width: 110
  },
  {
    key: 'subject',
    label: t('admin.fields.subject'),
    minWidth: 200
  },
  {
    key: 'status',
    label: t('admin.fields.status'),
    minWidth: 135
  },
  {
    key: 'assigned_admin_id',
    label: t('admin.fields.assignedAdminId'),
    minWidth: 150
  },
  {
    key: 'created_at',
    label: t('admin.fields.createdAt'),
    minWidth: 175
  },
  {
    key: 'actions',
    label: t('admin.actions'),
    width: 220,
    fixed: 'right'
  }
])

const detailFields = computed(() => [
  ...columns.value.filter(item => item.key !== 'actions'),
  {
    key: 'description',
    label: t('admin.fields.description')
  },
  {
    key: 'resolution',
    label: t('admin.fields.resolution')
  },
  {
    key: 'updated_at',
    label: t('admin.fields.updatedAt')
  }
])

async function loadStatistics() {

  try {

    statistics.value = await api.getDisputeStatistics()

  } catch {

    statistics.value = null
  }
}

async function refresh() {

  await Promise.all([
    load(),
    loadStatistics()
  ])
}

function openCreate() {

  Object.assign(form, {
    orderId: undefined,
    subject: '',
    description: ''
  })

  createOpen.value = true
}

async function createDispute() {

  if (busy.value) return

  if (
    !Number.isSafeInteger(form.orderId) ||
    form.orderId <= 0 ||
    !form.subject.trim() ||
    !form.description.trim()
  ) {

    ElMessage.warning(t('admin.invalidInput'))
    return
  }

  busy.value = true

  try {

    await api.createDispute({
      orderId: form.orderId,
      subject: form.subject.trim(),
      description: form.description.trim()
    })

    createOpen.value = false

    ElMessage.success(
      t('admin.disputesPage.createSuccess')
    )

    await refresh()

  } catch (err) {

    ElMessage.error(
      err.message || t('admin.requestFailed')
    )

  } finally {

    busy.value = false
  }
}

async function reviewDispute(id) {

  if (busy.value) return

  busy.value = true

  try {

    await ElMessageBox.confirm(
      t('admin.disputesPage.confirmReview'),
      t('admin.confirm'),
      {
        type: 'warning',
        confirmButtonText: t('admin.confirm'),
        cancelButtonText: t('admin.cancel')
      }
    )

    await api.reviewDispute(id)

    ElMessage.success(
      t('admin.disputesPage.reviewSuccess')
    )

    await refresh()

  } catch (err) {

    if (err !== 'cancel' && err !== 'close') {
      ElMessage.error(
        err?.message || t('admin.requestFailed')
      )
    }

  } finally {

    busy.value = false
  }
}

function openResolve(id) {

  resolveId.value = id
  resolution.value = ''

  resolveOpen.value = true
}

async function resolveDispute() {

  if (busy.value) return

  if (!resolution.value.trim()) {

    ElMessage.warning(t('admin.requiredField'))
    return
  }

  busy.value = true

  try {

    await api.resolveDispute(
      resolveId.value,
      resolution.value.trim()
    )

    resolveOpen.value = false

    ElMessage.success(
      t('admin.disputesPage.resolveSuccess')
    )

    await refresh()

  } catch (err) {

    ElMessage.error(
      err.message || t('admin.requestFailed')
    )

  } finally {

    busy.value = false
  }
}

onMounted(loadStatistics)
</script>