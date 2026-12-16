<template>
  <div class="admin-auctions-page">

    <AdminPageHeader
      :title="$t('admin.auctions')"
      :description="$t('admin.management.auctionsDescription')"
    >
      <template #actions>
        <el-button :loading="loading || requestLoading" @click="refresh">
          {{ $t('admin.refresh') }}
        </el-button>
      </template>
    </AdminPageHeader>

    <el-tabs v-model="tab">
      <el-tab-pane :label="tr('Auction requests', '拍卖申请')" name="requests" />
      <el-tab-pane :label="tr('Auctions', '拍卖列表')" name="auctions" />
    </el-tabs>
    <section v-if="tab === 'requests'" class="admin-panel">
      <el-alert v-if="requestError" :title="requestError" type="error" :closable="false" />
      <el-table v-loading="requestLoading" :data="requests" row-key="id">
        <el-table-column prop="id" label="ID" width="75" />
        <el-table-column prop="product_id" :label="$t('admin.fields.productId')" />
        <el-table-column prop="seller_id" :label="$t('admin.fields.sellerId')" />
        <el-table-column prop="proposed_starting_price" :label="$t('admin.fields.startingPrice')" />
        <el-table-column prop="seller_note" :label="tr('Seller note', '卖家备注')" show-overflow-tooltip />
        <el-table-column prop="review_note" :label="tr('Review note', '审核备注')" show-overflow-tooltip />
        <el-table-column prop="auction_id" :label="$t('admin.fields.auctionId')" />
        <el-table-column :label="$t('admin.fields.status')">
          <template #default="{ row }"><AdminStatusBadge :status="row.status" /></template>
        </el-table-column>
        <el-table-column :label="$t('admin.actions')" width="230" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'PENDING'">
              <el-button link type="primary" @click="decide(row, 'approve')">{{ tr('Approve & schedule', '批准并安排') }}</el-button>
              <el-button link type="danger" @click="decide(row, 'reject')">{{ tr('Reject', '拒绝') }}</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
    </section>
    <el-dialog align-center append-to-body v-model="decisionOpen" :title="mode === 'approve' ? tr('Approve & schedule', '批准并安排') : mode === 'reject' ? tr('Reject request', '拒绝申请') : tr('Cancel auction', '取消拍卖')" width="min(520px, 95vw)" :close-on-click-modal="false" :show-close="!busy" :close-on-press-escape="!busy">
      <el-form label-position="top" :disabled="busy">
        <template v-if="mode === 'approve'">
          <el-form-item :label="tr('Start time (your local time)', '开始时间（本地时间）')">
            <el-date-picker v-model="startsAt" type="datetime" style="width: 100%" />
          </el-form-item>
          <el-form-item :label="$t('admin.fields.capacity')"><el-input-number v-model="capacity" :min="5" :max="10" :step="1" step-strictly /></el-form-item>
        </template>
        <el-form-item :label="mode === 'approve' ? tr('Optional note', '可选备注') : $t('admin.reason')">
          <el-input v-model="note" type="textarea" maxlength="1000" show-word-limit />
        </el-form-item>
      </el-form>
      <el-alert v-if="decisionError" :title="decisionError" type="error" :closable="false" />
      <template #footer>
        <el-button :disabled="busy" @click="decisionOpen = false">{{ $t('admin.close') }}</el-button>
        <el-button :type="mode === 'approve' ? 'primary' : 'danger'" :loading="busy" @click="submitDecision">{{ $t('admin.confirm') }}</el-button>
      </template>
    </el-dialog>
    <el-alert
      v-if="tab === 'auctions' && error"
      class="admin-error"
      type="error"
      :title="error"
      :closable="false"
      show-icon
    />

    <section v-if="tab === 'auctions'" class="admin-panel">

      <div class="admin-toolbar">

        <el-input
          v-model="filters.status"
          :placeholder="$t('admin.fields.status')"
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

        <template #startingPrice="{ value }">
          {{ value == null ? '—' : $n(Number(value), 'currency') }}
        </template>

        <template #highestAmount="{ value }">
          <span class="admin-price">
            {{ value == null ? '—' : $n(Number(value), 'currency') }}
          </span>
        </template>

        <template #joinedCount="{ row }">
          {{ row.joinedCount ?? '—' }} / {{ row.capacity ?? '—' }}
        </template>

        <template #actions="{ row }">
          <el-button
            link
            type="primary"
            @click="openDetail(row.id)"
          >
            {{ $t('admin.details') }}
          </el-button>
          <el-button v-if="row.status === 'SCHEDULED'" link type="danger" @click="decide(row, 'cancel')">{{ $t('admin.cancel') }}</el-button>
        </template>

      </AdminDataTable>

    </section>

    <AdminDetailDialog
      v-model="detailOpen"
      :title="$t('admin.management.auctionDetails')"
      :record="detailRecord"
      :fields="detailFields"
      :loading="detailLoading"
    >

      <template #status="{ value }">
        <AdminStatusBadge :status="value" />
      </template>

      <template #startingPrice="{ value }">
        {{ value == null ? '—' : $n(Number(value), 'currency') }}
      </template>

      <template #highestAmount="{ value }">
        {{ value == null ? '—' : $n(Number(value), 'currency') }}
      </template>

    </AdminDetailDialog>

  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'

import { adminManagementApi as api } from '../api/adminManagementApi'
import { useManagementPage } from '../composables/useManagementPage'

import AdminPageHeader from '../components/AdminPageHeader.vue'
import AdminDataTable from '../components/AdminDataTable.vue'
import AdminDetailDialog from '../components/AdminDetailDialog.vue'
import AdminStatusBadge from '../components/AdminStatusBadge.vue'

const { t, locale } = useI18n()
const tr = (en, zh) => locale.value === 'zh-CN' ? zh : en
const tab = ref('requests')
const requests = ref([])
const requestLoading = ref(false)
const requestError = ref('')
const decisionOpen = ref(false)
const busy = ref(false)
const decisionError = ref('')
const mode = ref('approve')
const selected = ref(null)
const startsAt = ref(null)
const capacity = ref(5)
const note = ref('')
async function loadRequests() {
  requestLoading.value = true
  requestError.value = ''
  try { requests.value = await api.getAuctionRequests() }
  catch (e) { requestError.value = e.message }
  finally { requestLoading.value = false }
}
function refresh() { return tab.value === 'requests' ? loadRequests() : load() }
function decide(row, action) {
  selected.value = row; mode.value = action; startsAt.value = null
  capacity.value = 5; note.value = ''; decisionError.value = ''; decisionOpen.value = true
}
async function submitDecision() {
  if (busy.value) return
  decisionError.value = ''
  if (mode.value === 'approve' && (!startsAt.value || new Date(startsAt.value).getTime() <= Date.now())) {
    decisionError.value = tr('Choose a future start time.', '请选择未来的开始时间。'); return
  }
  if (mode.value !== 'approve' && !note.value.trim()) {
    decisionError.value = tr('A reason is required.', '请输入原因。'); return
  }
  busy.value = true
  try {
    const id = selected.value.id
    const body = { note: note.value.trim() }
    if (mode.value === 'approve') await api.approveAuctionRequest(id, { ...body, startsAt: new Date(startsAt.value).toISOString(), capacity: capacity.value })
    else if (mode.value === 'reject') await api.rejectAuctionRequest(id, body)
    else await api.cancelAuction(id, body)
    decisionOpen.value = false
    await Promise.all([loadRequests(), load()])
  } catch (e) { decisionError.value = e.message }
  finally { busy.value = false }
}
onMounted(loadRequests)

const {
  rows, total, page, size, loading, error, filters,
  detailOpen, detailLoading, detailRecord,
  load, search, reset, changePage, changeSize,
  openDetail
} = useManagementPage(
  {
    list: api.getAuctions,
    detail: api.getAuction
  },
  {
    status: ''
  }
)

const columns = computed(() => [
  { key: 'id', label: 'ID', width: 75 },
  { key: 'productId', label: t('admin.fields.productId'), width: 110 },
  { key: 'sellerId', label: t('admin.fields.sellerId'), width: 100 },
  { key: 'startingPrice', label: t('admin.fields.startingPrice'), minWidth: 125 },
  { key: 'highestAmount', label: t('admin.fields.highestAmount'), minWidth: 125 },
  { key: 'joinedCount', label: t('admin.fields.participants'), width: 110 },
  { key: 'status', label: t('admin.fields.status'), minWidth: 125 },
  { key: 'auctionDate', label: t('admin.fields.auctionDate'), width: 130 },
  { key: 'actions', label: t('admin.actions'), width: 180, fixed: 'right' }
])

const detailFields = computed(() => [
  ...columns.value.filter(column => column.key !== 'actions'),
  {
    key: 'capacity',
    label: t('admin.fields.capacity')
  },
  {
    key: 'startsAt',
    label: t('admin.fields.startsAt')
  },
  {
    key: 'entryClosesAt',
    label: t('admin.fields.entryClosesAt')
  },
  {
    key: 'endsAt',
    label: t('admin.fields.endsAt')
  },
  {
    key: 'winnerUserId',
    label: t('admin.fields.winnerUserId')
  }
])
</script>
