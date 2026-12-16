
<template>
  <div class="admin-announcements-page">

    <AdminPageHeader
      :title="$t('admin.announcements')"
      :description="$t('admin.announcementsPage.description')"
    >
      <template #actions>

        <el-button :loading="loading" @click="load">
          {{ $t('admin.refresh') }}
        </el-button>

        <el-button type="primary" @click="openCreate">
          <Plus :size="16" class="admin-button-icon" />
          {{ $t('admin.announcementsPage.createAnnouncement') }}
        </el-button>

      </template>
    </AdminPageHeader>

    <section class="admin-stat-grid">

      <AdminStatCard
        :label="$t('admin.announcementsPage.totalAnnouncements')"
        :value="error || loading ? null : total"
        :icon="Megaphone"
      />

    </section>

    <el-alert
      class="admin-form-notice"
      type="info"
      :title="$t('admin.announcementsPage.deliveryNotice')"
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

        <template #status="{ value }">
          <AdminStatusBadge :status="value" />
        </template>

        <template #delivered_count="{ row }">

          <div class="admin-delivery-progress">

            <span>
              {{ row.delivered_count ?? '—' }}
              /
              {{ row.recipient_count ?? '—' }}
            </span>

            <el-progress
              v-if="row.recipient_count > 0"
              :percentage="deliveryPercentage(row)"
              :show-text="false"
              :stroke-width="5"
            />

          </div>

        </template>

        <template #actions="{ row }">

          <el-button
            link
            type="primary"
            @click="inspectAnnouncement(row)"
          >
            {{ $t('admin.details') }}
          </el-button>

        </template>

      </AdminDataTable>

    </section>

    <!-- Announcement Details -->

    <AdminDetailDialog
      v-model="detailOpen"
      :title="$t('admin.announcementsPage.announcementDetails')"
      :record="selectedAnnouncement"
      :fields="detailFields"
    >

      <template #status="{ value }">
        <AdminStatusBadge :status="value" />
      </template>

      <template #message="{ value }">
        <div class="admin-long-text">
          {{ value }}
        </div>
      </template>

    </AdminDetailDialog>

    <!-- Create Announcement -->

    <el-dialog align-center append-to-body
      v-model="createOpen"
      :title="$t('admin.announcementsPage.createAnnouncement')"
      width="min(680px, 92vw)"
      :close-on-click-modal="false"
    >

      <el-form label-position="top">

        <el-form-item
          :label="$t('admin.announcementsPage.title')"
          required
        >
          <el-input
            v-model="form.title"
            maxlength="200"
            show-word-limit
            :placeholder="$t('admin.announcementsPage.titlePlaceholder')"
          />
        </el-form-item>

        <el-form-item
          :label="$t('admin.announcementsPage.message')"
          required
        >
          <el-input
            v-model="form.message"
            type="textarea"
            :rows="6"
            maxlength="2000"
            show-word-limit
            :placeholder="$t('admin.announcementsPage.messagePlaceholder')"
          />
        </el-form-item>

        <el-form-item
          :label="$t('admin.announcementsPage.recipientUserIds')"
          required
        >

          <el-input
            v-model="form.recipients"
            type="textarea"
            :rows="3"
            :placeholder="$t('admin.announcementsPage.recipientsPlaceholder')"
          />

          <div class="admin-form-help">
            {{ $t('admin.announcementsPage.recipientHelp') }}
          </div>

        </el-form-item>

        <div class="admin-recipient-summary">

          <span>
            {{ $t('admin.announcementsPage.recipientCount') }}
          </span>

          <strong>
            {{ recipientIds.length }} / 100
          </strong>

        </div>

      </el-form>

      <template #footer>

        <el-button
          :disabled="publishing"
          @click="createOpen = false"
        >
          {{ $t('admin.cancel') }}
        </el-button>

        <el-button
          type="primary"
          :loading="publishing"
          @click="publishAnnouncement"
        >
          <Send :size="16" class="admin-button-icon" />
          {{ $t('admin.announcementsPage.publish') }}
        </el-button>

      </template>

    </el-dialog>

  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'

import {
  Megaphone,
  Plus,
  Send
} from 'lucide-vue-next'

import { adminOperationsApi as api } from '../api/adminOperationsApi'
import { useManagementPage } from '../composables/useManagementPage'

import AdminPageHeader from '../components/AdminPageHeader.vue'
import AdminStatCard from '../components/AdminStatCard.vue'
import AdminDataTable from '../components/AdminDataTable.vue'
import AdminStatusBadge from '../components/AdminStatusBadge.vue'
import AdminDetailDialog from '../components/AdminDetailDialog.vue'

const { t } = useI18n()

const createOpen = ref(false)
const publishing = ref(false)

const detailOpen = ref(false)
const selectedAnnouncement = ref(null)

const form = reactive({
  title: '',
  message: '',
  recipients: ''
})

const {
  rows, total, page, size,
  loading, error,
  load, changePage, changeSize
} = useManagementPage({
  list: api.getAnnouncements
})

const recipientTokens = computed(() => {

  return form.recipients
    .split(/[\s,，;；]+/)
    .map(value => value.trim())
    .filter(Boolean)
})

const recipientsValid = computed(() => {

  return recipientTokens.value.every(value => {

    return /^\d+$/.test(value) &&
      Number.isSafeInteger(Number(value)) &&
      Number(value) > 0
  })
})

const recipientIds = computed(() => {

  return [...new Set(
    recipientTokens.value
      .filter(value =>
        /^\d+$/.test(value) &&
        Number.isSafeInteger(Number(value)) &&
        Number(value) > 0
      )
      .map(Number)
  )]
})

const columns = computed(() => [
  {
    key: 'id',
    label: 'ID',
    width: 75
  },
  {
    key: 'title',
    label: t('admin.fields.title'),
    minWidth: 220
  },
  {
    key: 'recipient_count',
    label: t('admin.fields.recipientCount'),
    minWidth: 125
  },
  {
    key: 'delivered_count',
    label: t('admin.fields.deliveredCount'),
    minWidth: 150
  },
  {
    key: 'status',
    label: t('admin.fields.status'),
    minWidth: 130
  },
  {
    key: 'created_at',
    label: t('admin.fields.createdAt'),
    minWidth: 175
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
    key: 'message',
    label: t('admin.fields.message')
  },
  {
    key: 'administrator_id',
    label: t('admin.fields.administratorId')
  }
])

function deliveryPercentage(row) {

  const total = Number(row.recipient_count)
  const delivered = Number(row.delivered_count)

  if (
    !Number.isFinite(total) ||
    !Number.isFinite(delivered) ||
    total <= 0
  ) return 0

  return Math.max(
    0,
    Math.min(100, Math.round(delivered / total * 100))
  )
}

function inspectAnnouncement(row) {

  selectedAnnouncement.value = row
  detailOpen.value = true
}

function openCreate() {

  Object.assign(form, {
    title: '',
    message: '',
    recipients: ''
  })

  createOpen.value = true
}

async function publishAnnouncement() {

  if (publishing.value) return

  if (!form.title.trim() || !form.message.trim()) {

    ElMessage.warning(t('admin.requiredField'))
    return
  }

  if (
    !recipientsValid.value ||
    recipientIds.value.length < 1 ||
    recipientIds.value.length > 100
  ) {

    ElMessage.warning(
      t('admin.announcementsPage.invalidRecipients')
    )

    return
  }

  publishing.value = true

  try {

    await ElMessageBox.confirm(
      t('admin.announcementsPage.confirmPublish'),
      t('admin.confirm'),
      {
        type: 'warning',
        confirmButtonText: t('admin.confirm'),
        cancelButtonText: t('admin.cancel')
      }
    )

    const result = await api.publishAnnouncement({

      recipientUserIds: recipientIds.value,

      title: form.title.trim(),

      message: form.message.trim()
    })

    createOpen.value = false

    if (result?.status === 'PARTIAL') {

      ElMessage.warning(
        t('admin.announcementsPage.partialDelivery')
      )

    } else if (result?.status === 'UNCONFIRMED') {

      ElMessage.warning(
        t('admin.announcementsPage.unconfirmedDelivery')
      )

    } else {

      ElMessage.success(
        t('admin.announcementsPage.publishSuccess')
      )
    }

    await load()

  } catch (err) {

    if (err !== 'cancel' && err !== 'close') {

      ElMessage.error(
        err?.message || t('admin.requestFailed')
      )

      // Refresh records without automatically
      // retrying the publication request.
      await load()
    }

  } finally {

    publishing.value = false
  }
}
</script>