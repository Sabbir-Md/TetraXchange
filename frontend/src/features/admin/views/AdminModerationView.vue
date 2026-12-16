
<template>
  <div class="admin-moderation-page">

    <AdminPageHeader
      :title="$t('admin.moderation')"
      :description="$t('admin.moderationPage.description')"
    >
      <template #actions>
        <el-button :loading="loading || summaryLoading" :disabled="busy" @click="refresh">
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

    <el-alert
      v-if="summaryError"
      class="admin-error"
      type="warning"
      :title="summaryError"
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

        <el-select
          v-model="filters.category"
          :placeholder="$t('admin.moderationPage.allCategories')"
          clearable
        >
          <el-option
            v-for="category in categories"
            :key="category"
            :label="categoryLabel(category)"
            :value="category"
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

        <template #category="{ value }">
          {{ categoryLabel(value) }}
        </template>

        <template #createdAt="{ value }">
          {{ formatDate(value) }}
        </template>

        <template #actions="{ row }">
          <div class="moderation-row-actions">
            <el-button link type="primary" @click="inspectReport(row)">
              {{ $t('admin.details') }}
            </el-button>

            <el-dropdown
              v-if="['PENDING', 'UNDER_REVIEW'].includes(row.status)"
              trigger="click"
              placement="bottom-end"
              :disabled="busy || loading"
              @command="command => handleRowAction(command, row)"
            >
              <el-button link type="primary" :disabled="busy || loading">
                {{ words.moreActions }}
                <ChevronDown :size="13" />
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item
                    v-if="row.status === 'PENDING' || (row.status === 'UNDER_REVIEW' && !row.assignedAdminId)"
                    command="assign"
                  >
                    {{ row.status === 'PENDING' ? words.startReview : $t('admin.moderationPage.assign') }}
                  </el-dropdown-item>
                  <el-dropdown-item v-if="row.status === 'UNDER_REVIEW'" command="decision">
                    {{ $t('admin.moderationPage.makeDecision') }}
                  </el-dropdown-item>
                  <el-dropdown-item v-if="row.status === 'UNDER_REVIEW'" command="dismiss">
                    {{ $t('admin.moderationPage.dismiss') }}
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </template>

      </AdminDataTable>

    </section>

    <!-- Report Details -->

    <AdminDetailDialog
      v-model="reportOpen"
      class="tx-moderation-dialog"
      :title="$t('admin.moderationPage.reportDetails')"
      :record="selectedReport"
      :fields="detailFields"
    >
      <template #status="{ value }">
        <AdminStatusBadge :status="value" />
      </template>

      <template #category="{ value }">
        {{ categoryLabel(value) }}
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
      class="tx-moderation-dialog"
      :title="$t('admin.moderationPage.reportHistory')"
      width="min(760px, 92vw)"
    >

      <div v-loading="historyLoading">

        <el-alert
          v-if="historyError"
          :title="historyError"
          type="error"
          :closable="false"
          show-icon
        />

        <AdminEmptyState
          v-else-if="!history.length && !historyLoading"
          :description="$t('admin.moderationPage.noHistory')"
        />

        <el-timeline v-else-if="history.length">

          <el-timeline-item
            v-for="(entry, index) in history"
            :key="entry.id || index"
            :timestamp="formatDate(entry.createdAt || entry.timestamp)"
          >

            <div class="admin-history-entry">

              <strong>
                {{ actionLabel(entry.actionType || entry.action) }}
              </strong>

              <p v-if="entry.adminId">
                {{ words.actionAdmin }}: {{ entry.adminId }}
              </p>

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
      class="tx-moderation-dialog"
      :title="decision.outcome === 'DISMISSED' ? words.dismiss : $t('admin.moderationPage.makeDecision')"
      width="min(600px, 92vw)"
      :close-on-click-modal="false"
      :close-on-press-escape="!busy"
      :show-close="!busy"
    >

      <el-form label-position="top" :disabled="busy">

        <el-form-item
          :label="$t('admin.fields.reportId')"
        >
          <el-input
            :model-value="String(decisionReportId ?? '')"
            disabled
          />
        </el-form-item>

        <el-alert
          :title="words.reviewTarget + ' ' + decisionTarget + ' #' + decisionTargetId"
          type="info"
          :closable="false"
          show-icon
        />

        <el-form-item
          :label="words.publicResolution"
          required
        >
          <el-input
            v-model="decision.resolution"
            type="textarea"
            :rows="4"
            maxlength="1000"
            show-word-limit
            :placeholder="$t('admin.moderationPage.resolutionPlaceholder')"
          />
        </el-form-item>

        <el-form-item
          :label="words.privateNotes"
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

        <el-form-item v-if="decision.outcome === 'RESOLVED'" :label="words.enforcement">
          <el-select v-model="decision.enforcement" style="width: 100%">
            <el-option v-for="option in enforcementOptions" :key="option.value" :label="option.label" :value="option.value" />
          </el-select>
          <small>{{ words.hint }}</small>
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
          :disabled="!decision.resolution.trim() || !decision.adminNotes.trim()"
          @click="submitDecision"
        >
          {{ $t('admin.moderationPage.submitDecision') }}
        </el-button>

      </template>

    </el-dialog>

  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'

import {
  Flag,
  Search,
  CheckCircle,
  XCircle,
  ChevronDown
} from 'lucide-vue-next'

import { adminOperationsApi as api } from '../api/adminOperationsApi'
import { useManagementPage } from '../composables/useManagementPage'

import AdminPageHeader from '../components/AdminPageHeader.vue'
import AdminStatCard from '../components/AdminStatCard.vue'
import AdminDataTable from '../components/AdminDataTable.vue'
import AdminStatusBadge from '../components/AdminStatusBadge.vue'
import AdminDetailDialog from '../components/AdminDetailDialog.vue'
import AdminEmptyState from '../components/AdminEmptyState.vue'

const { t, locale } = useI18n()
const words = computed(() => locale.value.startsWith('zh') ? {
  publicResolution: '公开审核结果（举报人可见）', privateNotes: '内部管理员备注（仅管理员可见）',
  enforcement: '执行操作', none: '无操作', warning: '发送警告', suspend: '暂停用户账号', restrict: '限制商品',
  hint: '只有执行操作时，被举报方才会收到通知。不会透露举报人或内部备注。', dismiss: '驳回举报',
  confirmEnforcement: '确认执行此操作并提交审核结果？',
  startReview: '开始审核并分配给我', moreActions: '更多', summaryFailed: '无法加载举报统计',
  commandFailed: '审核操作未完成。请刷新确认最新状态。', reviewTarget: '举报对象：',
  historyFailed: '无法加载审核历史', actionAdmin: '操作管理员 ID', uncertain: '操作结果尚未确认，请先刷新并检查举报状态。'
} : {
  publicResolution: 'Public resolution (visible to reporter)', privateNotes: 'Private admin notes (administrators only)',
  enforcement: 'Enforcement action', none: 'No enforcement', warning: 'Send warning', suspend: 'Suspend user account', restrict: 'Restrict product listing',
  hint: 'The affected user is notified only when enforcement is selected. Reporter identity and internal notes are not disclosed.', dismiss: 'Dismiss report',
  confirmEnforcement: 'Apply this enforcement action and close the report?',
  startReview: 'Start review / assign', moreActions: 'More', summaryFailed: 'Could not load report statistics',
  commandFailed: 'The moderation operation did not succeed. Refresh to check the current status.',
  reviewTarget: 'Reported target:', historyFailed: 'Could not load moderation history', actionAdmin: 'Acting admin ID',
  uncertain: 'The outcome is not confirmed. Refresh and check the report status before retrying.'
})

const statuses = [
  'PENDING',
  'UNDER_REVIEW',
  'RESOLVED',
  'DISMISSED'
]

const categoryLabels = {
  SCAM: ['Scam or fraud', '诈骗'],
  PROHIBITED_ITEM: ['Prohibited item', '违禁商品'],
  MISLEADING_LISTING: ['Misleading listing', '误导性商品信息'],
  HARASSMENT: ['Harassment', '骚扰'],
  SPAM: ['Spam', '垃圾信息'],
  INAPPROPRIATE_CONTENT: ['Inappropriate content', '不当内容'],
  OTHER: ['Other', '其他']
}
const categories = Object.keys(categoryLabels)
const actionLabels = {
  ASSIGNED: ['Assigned', '已分配'],
  STATUS_CHANGED: ['Status changed', '状态已更新'],
  DECISION: ['Decision recorded', '审核决定'],
  ENFORCEMENT: ['Enforcement applied', '已执行操作'],
  AI_ADVISORY: ['AI advisory requested', '已请求 AI 建议'],
  NOTIFICATION_PENDING: ['Notification pending', '通知待发送'],
  NOTIFICATION_SENT: ['Notification delivered', '通知已发送']
}
const localized = (labels, value) => labels[value]?.[locale.value.startsWith('zh') ? 1 : 0] || value || '—'
const categoryLabel = value => localized(categoryLabels, value)
const actionLabel = value => localized(actionLabels, value)
const formatDate = value => value ? String(value).replace('T', ' ').slice(0, 19) : '—'

const summary = ref(null)
const summaryError = ref('')
const summaryLoading = ref(false)
let summaryVersion = 0
let historyVersion = 0
const busy = ref(false)

const reportOpen = ref(false)
const selectedReport = ref(null)

const historyOpen = ref(false)
const historyLoading = ref(false)
const history = ref([])
const historyError = ref('')

const decisionOpen = ref(false)
const decisionReportId = ref(null)
const decisionTarget = ref(null)
const decisionTargetId = ref(null)

const decision = reactive({
  resolution: '',
  adminNotes: '',
  enforcement: 'NONE',
  outcome: 'RESOLVED'
})
const enforcementOptions = computed(() => {
  const options = [{ value: 'NONE', label: words.value.none }]
  if (['USER', 'PRODUCT', 'REVIEW'].includes(decisionTarget.value)) options.push({ value: 'WARNING', label: words.value.warning })
  if (decisionTarget.value === 'USER') options.push({ value: 'SUSPEND_USER', label: words.value.suspend })
  if (decisionTarget.value === 'PRODUCT') options.push({ value: 'RESTRICT_PRODUCT', label: words.value.restrict })
  return options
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
  { key: 'id', label: 'ID', width: 58 },
  {
    key: 'reporterId',
    label: locale.value.startsWith('zh') ? '举报人 ID' : 'Reporter ID',
    minWidth: 104
  },
  { key: 'targetType', label: t('admin.fields.targetType'), minWidth: 102 },
  { key: 'targetId', label: t('admin.fields.targetId'), width: 86 },
  { key: 'category', label: t('admin.fields.category'), minWidth: 125 },
  { key: 'status', label: t('admin.fields.status'), minWidth: 115 },
  {
    key: 'assignedAdminId',
    label: locale.value.startsWith('zh') ? '管理员 ID' : 'Admin ID',
    minWidth: 95
  },
  { key: 'createdAt', label: t('admin.fields.createdAt'), minWidth: 154 },
  // Keep Actions in the normal scrollable table, never overlay adjacent columns.
  { key: 'actions', label: t('admin.actions'), minWidth: 134 }
])

const detailFields = computed(() => [
  ...columns.value.filter(item => item.key !== 'actions').map(item => ({
    ...item,
    label: item.key === 'reporterId'
      ? (locale.value.startsWith('zh') ? '举报人登录账号 ID' : 'Reporter identity ID')
      : item.key === 'assignedAdminId' ? t('admin.fields.assignedAdminId') : item.label
  })),
  {
    key: 'evidenceReference',
    label: t('admin.fields.evidenceReference')
  },
  {
    key: 'description',
    label: t('admin.fields.description')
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
  const version = ++summaryVersion
  summaryLoading.value = true
  summaryError.value = ''
  try {
    const result = await api.getModerationSummary()
    if (version === summaryVersion) summary.value = result
  } catch (err) {
    if (version === summaryVersion) {
      summary.value = null
      summaryError.value = words.value.summaryFailed + ': ' + (err.message || t('admin.requestFailed'))
    }
  } finally {
    if (version === summaryVersion) summaryLoading.value = false
  }
}

async function refresh() {
  await Promise.all([load(), loadSummary()])
}

function inspectReport(row) {
  selectedReport.value = row
  reportOpen.value = true
}

async function showHistory() {
  const id = selectedReport.value?.id
  if (!id) return

  const version = ++historyVersion
  historyOpen.value = true
  historyLoading.value = true
  history.value = []
  historyError.value = ''

  try {
    const result = await api.getReportHistory(id)
    if (version !== historyVersion) return
    history.value = [result, result?.items, result?.records, result?.content].find(Array.isArray) || []
  } catch (err) {
    if (version === historyVersion) {
      historyError.value = words.value.historyFailed + ': ' + (err.message || t('admin.requestFailed'))
    }
  } finally {
    if (version === historyVersion) historyLoading.value = false
  }
}

function requireCompleted(result) {
  if (result !== true) throw new Error(words.value.commandFailed)
}

function reportActionError(err) {
  if (err === 'cancel' || err === 'close') return
  if (!err?.status || err.status >= 500 || err.status === 409) {
    ElMessage.error((err?.message || t('admin.requestFailed')) + ' ' + words.value.uncertain)
  } else {
    ElMessage.error(err?.message || t('admin.requestFailed'))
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

    requireCompleted(await action())

    ElMessage.success(t('admin.operationSuccess'))

    await refresh()

  } catch (err) {

    reportActionError(err)
    if (err === 'cancel' || err === 'close') return
    await refresh()

  } finally {

    busy.value = false
  }
}

function handleRowAction(command, row) {
  if (busy.value || loading.value) return
  if (command === 'assign' && (row.status === 'PENDING' || (row.status === 'UNDER_REVIEW' && !row.assignedAdminId))) {
    assignReport(row)
  } else if (command === 'decision' && row.status === 'UNDER_REVIEW') {
    openDecision(row)
  } else if (command === 'dismiss' && row.status === 'UNDER_REVIEW') {
    dismissReport(row)
  }
}

function assignReport(row) {

  return runAction(
    () => api.assignReport(row.id),
    t('admin.moderationPage.confirmAssignment')
  )
}

function dismissReport(row) {

  openDecision(row, 'DISMISSED')
}

function openDecision(row, outcome = 'RESOLVED') {

  if (busy.value || loading.value || row.status !== 'UNDER_REVIEW') return

  decisionReportId.value = row.id
  decisionTarget.value = row.targetType
  decisionTargetId.value = row.targetId
  decision.outcome = outcome
  decision.enforcement = 'NONE'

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

    if (decision.enforcement !== 'NONE') await ElMessageBox.confirm(words.value.confirmEnforcement, t('admin.confirm'), { type: 'warning' })

    requireCompleted(await api.submitDecision(
      decisionReportId.value,
      {
        resolution: decision.resolution.trim(),
        adminNotes: decision.adminNotes.trim(),
        enforcement: decision.enforcement,
        outcome: decision.outcome
      }
    ))

    decisionOpen.value = false

    ElMessage.success(
      t('admin.moderationPage.decisionSuccess')
    )

    await refresh()

  } catch (err) {

    reportActionError(err)
    if (err !== 'cancel' && err !== 'close') {
      await refresh()
      const current = rows.value.find(row => row.id === decisionReportId.value)
      if (current && current.status !== 'UNDER_REVIEW') decisionOpen.value = false
    }

  } finally {

    busy.value = false
  }
}

onMounted(loadSummary)
onBeforeUnmount(() => {
  summaryVersion++
  historyVersion++
})
</script>

<style>
.admin-moderation-page {
  min-width: 0;
  max-width: 100%;
}
.admin-moderation-page .admin-data-table {
  max-width: 100%;
}
.admin-moderation-page .moderation-row-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}
.admin-moderation-page .moderation-row-actions .el-button {
  margin: 0;
}
.admin-moderation-page .moderation-row-actions .el-button svg {
  margin-left: 3px;
}

/* Element Plus dialogs are teleported to body. Limit scrolling to the dialog body. */
.tx-moderation-dialog {
  max-width: calc(100vw - 24px);
  max-height: calc(100vh - 32px);
  max-height: calc(100dvh - 32px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-sizing: border-box;
}
.tx-moderation-dialog .el-dialog__header,
.tx-moderation-dialog .el-dialog__footer {
  flex-shrink: 0;
}
.tx-moderation-dialog .el-dialog__body {
  flex: 1 1 auto;
  min-height: 0;
  overflow-y: auto;
  overflow-wrap: anywhere;
  overscroll-behavior: contain;
}
.tx-moderation-dialog .el-form > .el-alert {
  margin-bottom: 16px;
}
.tx-moderation-dialog .admin-history-entry p {
  white-space: pre-wrap;
}
</style>
