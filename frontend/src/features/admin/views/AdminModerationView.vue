
<template>
  <div class="admin-moderation-page">

    <AdminPageHeader
      :title="$t('admin.moderation')"
      :description="$t('admin.moderationPage.description')"
    >
      <template #actions>
        <el-button :loading="loading" @click="refresh">
          {{ $t('admin.refresh') }}
        </el-button>
      </template>
    </AdminPageHeader>

    <section class="admin-stat-grid">

      <AdminStatCard
        :label="$t('admin.moderationPage.pendingReports')"
        :value="summary?.pending ?? null"
        :icon="Flag"
      />

      <AdminStatCard
        :label="$t('admin.moderationPage.underReview')"
        :value="summary?.underReview ?? null"
        :icon="Search"
      />

      <AdminStatCard
        :label="$t('admin.moderationPage.resolvedReports')"
        :value="summary?.resolved ?? null"
        :icon="CheckCircle"
      />

      <AdminStatCard
        :label="$t('admin.moderationPage.dismissedReports')"
        :value="summary?.dismissed ?? null"
        :icon="XCircle"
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

        <el-input
          v-model="filters.category"
          :placeholder="$t('admin.fields.category')"
          clearable
          @keyup.enter="search"
        />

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
            @click="inspectReport(row)"
          >
            {{ $t('admin.details') }}
          </el-button>

          <el-button
            v-if="row.status === 'PENDING'"
            link
            type="primary"
            :disabled="busy"
            @click="assignReport(row)"
          >
            {{ $t('admin.moderationPage.assign') }}
          </el-button>

          <el-button
            v-if="row.status === 'PENDING'"
            link
            type="warning"
            :disabled="busy"
            @click="startReview(row)"
          >
            {{ $t('admin.moderationPage.startReview') }}
          </el-button>

          <el-button
            v-if="row.status === 'UNDER_REVIEW'"
            link
            type="success"
            :disabled="busy"
            @click="openDecision(row)"
          >
            {{ $t('admin.moderationPage.makeDecision') }}
          </el-button>

          <el-button
            v-if="row.status === 'UNDER_REVIEW'"
            link
            type="danger"
            :disabled="busy"
            @click="dismissReport(row)"
          >
            {{ $t('admin.moderationPage.dismiss') }}
          </el-button>

        </template>

      </AdminDataTable>

    </section>

    <!-- Report Details -->

    <AdminDetailDialog
      v-model="reportOpen"
      :title="$t('admin.moderationPage.reportDetails')"
      :record="selectedReport"
      :fields="detailFields"
    >
      <template #status="{ value }">
        <AdminStatusBadge :status="value" />
      </template>

      <template #actions>
        <el-button @click="showHistory">
          {{ $t('admin.moderationPage.reportHistory') }}
        </el-button>
      </template>

    </AdminDetailDialog>

    <!-- Moderation History -->

    <el-dialog align-center append-to-body
      v-model="historyOpen"
      :title="$t('admin.moderationPage.reportHistory')"
      width="min(760px, 92vw)"
    >

      <div v-loading="historyLoading">

        <AdminEmptyState
          v-if="!history.length && !historyLoading"
          :description="$t('admin.moderationPage.noHistory')"
        />

        <el-timeline v-else>

          <el-timeline-item
            v-for="(entry, index) in history"
            :key="entry.id || index"
            :timestamp="entry.createdAt || entry.timestamp"
          >

            <div class="admin-history-entry">

              <strong>
                {{ entry.actionType || entry.action || '—' }}
              </strong>

              <p v-if="entry.status">
                <AdminStatusBadge :status="entry.status" />
              </p>

              <p>
                {{
                  entry.details ||
                  entry.description ||
                  entry.adminNotes ||
                  entry.resolution ||
                  '—'
                }}
              </p>

            </div>

          </el-timeline-item>

        </el-timeline>

      </div>

    </el-dialog>

    <!-- Moderation Decision -->

    <el-dialog align-center append-to-body
      v-model="decisionOpen"
      :title="$t('admin.moderationPage.makeDecision')"
      width="min(600px, 92vw)"
      :close-on-click-modal="false"
    >

      <el-form label-position="top">

        <el-form-item
          :label="$t('admin.fields.reportId')"
        >
          <el-input
            :model-value="decisionReportId"
            disabled
          />
        </el-form-item>

        <el-form-item
          :label="$t('admin.moderationPage.resolution')"
          required
        >
          <el-input
            v-model="decision.resolution"
            type="textarea"
            :rows="4"
            maxlength="100"
            show-word-limit
            :placeholder="$t('admin.moderationPage.resolutionPlaceholder')"
          />
        </el-form-item>

        <el-form-item
          :label="$t('admin.moderationPage.adminNotes')"
          required
        >
          <el-input
            v-model="decision.adminNotes"
            type="textarea"
            :rows="4"
            maxlength="400"
            show-word-limit
            :placeholder="$t('admin.moderationPage.notesPlaceholder')"
          />
        </el-form-item>

      </el-form>

      <template #footer>

        <el-button
          :disabled="busy"
          @click="decisionOpen = false"
        >
          {{ $t('admin.cancel') }}
        </el-button>

        <el-button
          type="primary"
          :loading="busy"
          @click="submitDecision"
        >
          {{ $t('admin.moderationPage.submitDecision') }}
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
  Flag,
  Search,
  CheckCircle,
  XCircle
} from 'lucide-vue-next'

import { adminOperationsApi as api } from '../api/adminOperationsApi'
import { useManagementPage } from '../composables/useManagementPage'

import AdminPageHeader from '../components/AdminPageHeader.vue'
import AdminStatCard from '../components/AdminStatCard.vue'
import AdminDataTable from '../components/AdminDataTable.vue'
import AdminStatusBadge from '../components/AdminStatusBadge.vue'
import AdminDetailDialog from '../components/AdminDetailDialog.vue'
import AdminEmptyState from '../components/AdminEmptyState.vue'

const { t } = useI18n()

const statuses = [
  'PENDING',
  'UNDER_REVIEW',
  'RESOLVED',
  'DISMISSED'
]

const summary = ref(null)
const busy = ref(false)

const reportOpen = ref(false)
const selectedReport = ref(null)

const historyOpen = ref(false)
const historyLoading = ref(false)
const history = ref([])

const decisionOpen = ref(false)
const decisionReportId = ref(null)

const decision = reactive({
  resolution: '',
  adminNotes: ''
})

const {
  rows, total, page, size,
  loading, error, filters,
  load, search, reset,
  changePage, changeSize
} = useManagementPage(
  {
    list: api.getReports
  },
  {
    status: '',
    category: ''
  }
)

const columns = computed(() => [
  {
    key: 'id',
    label: 'ID',
    width: 75
  },
  {
    key: 'reporterId',
    label: t('admin.fields.reporterUserId'),
    minWidth: 125
  },
  {
    key: 'targetType',
    label: t('admin.fields.targetType'),
    minWidth: 120
  },
  {
    key: 'targetId',
    label: t('admin.fields.targetId'),
    width: 100
  },
  {
    key: 'category',
    label: t('admin.fields.category'),
    minWidth: 130
  },
  {
    key: 'status',
    label: t('admin.fields.status'),
    minWidth: 130
  },
  {
    key: 'createdAt',
    label: t('admin.fields.createdAt'),
    minWidth: 175
  },
  {
    key: 'actions',
    label: t('admin.actions'),
    width: 300,
    fixed: 'right'
  }
])

const detailFields = computed(() => [
  ...columns.value.filter(item => item.key !== 'actions'),
  {
    key: 'evidenceReference',
    label: t('admin.fields.evidenceReference')
  },
  {
    key: 'description',
    label: t('admin.fields.description')
  },
  {
    key: 'assignedAdminId',
    label: t('admin.fields.assignedAdminId')
  },
  {
    key: 'resolution',
    label: t('admin.fields.resolution')
  },
  {
    key: 'adminNotes',
    label: t('admin.fields.adminNotes')
  }
])

async function loadSummary() {

  try {
    summary.value = await api.getModerationSummary()
  } catch {
    summary.value = null
  }
}

async function refresh() {

  await Promise.all([
    load(),
    loadSummary()
  ])
}

function inspectReport(row) {

  selectedReport.value = row
  reportOpen.value = true
}

async function showHistory() {

  const id = selectedReport.value?.id

  if (!id) return

  historyOpen.value = true
  historyLoading.value = true
  history.value = []

  try {

    const result = await api.getReportHistory(id)

    history.value = Array.isArray(result)
      ? result
      : result?.items || result?.content || []

  } catch (err) {

    ElMessage.error(
      err.message || t('admin.requestFailed')
    )

  } finally {

    historyLoading.value = false
  }
}

async function runAction(action, confirmation) {

  if (busy.value) return

  busy.value = true

  try {

    await ElMessageBox.confirm(
      confirmation,
      t('admin.confirm'),
      {
        type: 'warning',
        confirmButtonText: t('admin.confirm'),
        cancelButtonText: t('admin.cancel')
      }
    )

    await action()

    ElMessage.success(t('admin.operationSuccess'))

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

function assignReport(row) {

  return runAction(
    () => api.assignReport(row.id),
    t('admin.moderationPage.confirmAssignment')
  )
}

function startReview(row) {

  return runAction(
    () => api.updateReportStatus(
      row.id,
      'UNDER_REVIEW'
    ),
    t('admin.confirmOperation')
  )
}

function dismissReport(row) {

  return runAction(
    () => api.updateReportStatus(row.id, 'DISMISSED'),
    t('admin.moderationPage.confirmDismissal')
  )
}

function openDecision(row) {

  decisionReportId.value = row.id

  decision.resolution = ''
  decision.adminNotes = ''

  decisionOpen.value = true
}

async function submitDecision() {

  if (busy.value) return

  if (!decision.resolution.trim() || !decision.adminNotes.trim()) {

    ElMessage.warning(t('admin.requiredField'))
    return
  }

  busy.value = true

  try {

    await api.submitDecision(
      decisionReportId.value,
      {
        resolution: decision.resolution.trim(),
        adminNotes: decision.adminNotes.trim()
      }
    )

    decisionOpen.value = false

    ElMessage.success(
      t('admin.moderationPage.decisionSuccess')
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

onMounted(loadSummary)
</script>